"""Drives KitchenLab through Appium and adb. Needs nothing beyond Python's standard library."""

import base64
import json
import re
import shlex
import struct
import subprocess
import tempfile
import time
import urllib.error
import urllib.request
import zlib
from pathlib import Path

RELEASE_PACKAGE = "io.buszi.kitchenlab"
MAIN_ACTIVITY = "io.buszi.kitchenlab.MainActivity"
SHARE_SHEET_TEXT = "com.android.intentresolver:id/content_preview_text"
ALLOW_BUTTON = "com.android.permissioncontroller:id/permission_allow_button"
PICTURES = "/sdcard/Pictures/KitchenLabTest"

# Test pictures have one colour each, which the app itself never uses, so that they are recognised on the screen.
MAGENTA = (255, 0, 255)
CYAN = (0, 255, 255)


class AppDriver:
    """Finds elements by test tag only, so the checks work in every language."""

    def __init__(self, udid: str, appium_url: str, package: str):
        self.udid = udid
        self.package = package
        self.appium_url = appium_url.rstrip("/")
        session = self._call("POST", "/session", {"capabilities": {"alwaysMatch": {
            "platformName": "Android",
            "appium:automationName": "UiAutomator2",
            "appium:udid": udid,
            "appium:autoLaunch": False,
            "appium:noReset": True,
        }}})
        self.session = f"/session/{session['sessionId']}"
        self.show_log_button(False)

    def quit(self):
        self._call("DELETE", self.session)

    # App and device

    def adb(self, *args: str, check: bool = True) -> str:
        return adb(self.udid, *args, check=check)

    def show_log_button(self, is_shown: bool):
        """The test app's button would cover others. This counts from the next start of the app."""
        self.adb("shell", "setprop", "log.tag.KitchenLabLogs", "INFO" if is_shown else "SUPPRESS")

    def start_fresh(self, locale: str = "en-US"):
        """Opens the app as if it had just been installed."""
        self.adb("shell", "pm", "clear", self.package)
        self.adb("shell", "cmd", "locale", "set-app-locales", self.package, "--locales", locale)
        self.launch()

    def launch(self):
        """Opens the app on Home and goes to DoughLab, where most tests start."""
        self.adb("shell", "am", "start", "-W", "-n", f"{self.package}/{MAIN_ACTIVITY}")
        self.wait_for("home_screen", seconds=20)
        self.tap("section_dough")
        self.wait_for("home_search_bar")

    def restart(self):
        self.adb("shell", "am", "force-stop", self.package)
        self.launch()

    def return_after_process_death(self):
        """Android ends the app in the background, and the user comes back to it from the launcher."""
        self.leave_until_process_death()
        self.come_back()

    def leave_until_process_death(self):
        self.adb("shell", "input", "keyevent", "KEYCODE_HOME")
        # Only a stopped app has saved its state, and only then can it be ended like this.
        self.wait_until(self._is_ended_in_background, "the app to be ended in the background")

    def come_back(self):
        self.adb("shell", "am", "start", "-W", "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER",
                 "-n", f"{self.package}/{MAIN_ACTIVITY}")

    def _is_ended_in_background(self) -> bool:
        self.adb("shell", "am", "kill", self.package)
        return not self.adb("shell", "pidof", self.package, check=False)

    def copy(self, text: str):
        """Puts text in the clipboard, as if it was copied in another app."""
        content = base64.b64encode(text.encode()).decode()
        self._call("POST", f"{self.session}/execute/sync", {"script": "mobile: setClipboard", "args": [{"content": content}]})

    def share(self, text: str):
        """Shares text to the app, as if it was picked in the share menu of another app."""
        self.adb("shell", "am", "start", "-W", "-a", "android.intent.action.SEND", "-t", "text/plain", "-p", self.package,
                 "--es", "android.intent.extra.TEXT", shlex.quote(text))

    def shared_lines(self) -> list[str]:
        """Taps the share button, which must be on the screen, and reads the list from Android's share sheet."""
        self.tap("btn_share_list")
        lines = self.text(SHARE_SHEET_TEXT).split("\n")
        self.adb("shell", "input", "keyevent", "KEYCODE_BACK")
        self.wait_until_gone(SHARE_SHEET_TEXT)
        return lines

    def copied_text(self) -> str:
        return base64.b64decode(self._call("POST", f"{self.session}/execute/sync", {"script": "mobile: getClipboard", "args": [{}]})).decode()

    def notifications(self) -> str:
        """The app's part of the notification dump."""
        dump = self.adb("shell", "dumpsys", "notification", "--noredact")
        records = dump.split("NotificationRecord(")[1:]
        return "\n".join(record for record in records if f"pkg={self.package} " in record[:200])

    # Elements

    def is_shown(self, tag: str) -> bool:
        return self._find(tag) is not None

    def wait_for(self, tag: str, seconds: float = 10):
        self.wait_until(lambda: self.is_shown(tag), f"{tag} to appear", seconds)

    def wait_until_gone(self, tag: str):
        self.wait_until(lambda: not self.is_shown(tag), f"{tag} to disappear")

    def tap(self, tag: str):
        """Scrolls to the element if needed. Waits until it stands still, since moving pages take the taps on them."""
        self.scroll_to(tag)
        bounds = []

        def stands_still() -> bool:
            bounds.append(self.attribute(tag, "bounds"))
            return bounds[-2:-1] == bounds[-1:]

        self.wait_until(stands_still, f"{tag} to stand still")
        self._on_element(tag, "POST", "click", {})

    def tap_text(self, tag: str, text: str):
        """Taps the one of several elements with the same tag that shows a text the test has typed itself."""
        query = {"using": "-android uiautomator", "value": f'new UiSelector().resourceId("{tag}").text("{text}")'}

        def tap() -> bool:
            found = self._call("POST", f"{self.session}/elements", query)
            if found:
                self._call("POST", f"{self.session}/element/{next(iter(found[0].values()))}/click", {})
            return bool(found)

        self.wait_until(tap, f"{tag} with {text}")

    def tap_quickly(self, *tags: str):
        """Taps one after another without waiting for the app in between."""
        taps = []
        for tag in tags:
            left, top, right, bottom = map(int, re.findall(r"\d+", self.attribute(tag, "bounds")))
            taps.append(f"input tap {(left + right) // 2} {(top + bottom) // 2}")
        self.adb("shell", "; ".join(taps))

    def type(self, tag: str, text: str):
        self._on_element(tag, "POST", "value", {"text": text})

    def replace_text(self, tag: str, text: str):
        """Appium's own typing may add to the text that is already there."""
        self._on_element(tag, "POST", "clear", {})
        self.type(tag, text)

    def text(self, tag: str) -> str:
        return self._on_element(tag, "GET", "text")

    def attribute(self, tag: str, name: str) -> str:
        return self._on_element(tag, "GET", f"attribute/{name}")

    def source(self) -> str:
        """Everything on the screen as XML."""
        return self._call("GET", f"{self.session}/source")

    def scroll_to(self, tag: str):
        selector = f'new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().resourceId("{tag}"))'

        def scroll() -> bool:
            if self.is_shown(tag):
                return True
            query = {"using": "-android uiautomator", "value": selector}
            self._call("POST", f"{self.session}/elements", query, may_fail=True)
            return self.is_shown(tag)

        self.wait_until(scroll, f"{tag} to scroll into view")

    def scroll_in(self, container: str, tag: str):
        """Like scroll_to, but from where the list is now, which is much faster in a long one."""
        for direction in ["down"] * 8 + ["up"] * 25:
            if self.is_shown(tag):
                return
            gesture = {"elementId": self._find(container), "direction": direction, "percent": 0.5, "speed": 4000}
            self._call("POST", f"{self.session}/execute/sync", {"script": "mobile: scrollGesture", "args": [gesture]})
        self.wait_for(tag)

    def swipe_sideways(self, to: str):
        """Swipes to the `next` or `previous` tab, below the middle of the screen, where only its content is."""
        size = self.adb("shell", "wm", "size").split()[-1]
        width, height = (int(side) for side in size.split("x"))
        left, right = str(width // 6), str(width * 5 // 6)
        start, end = (right, left) if to == "next" else (left, right)
        self.adb("shell", "input", "swipe", start, str(height * 3 // 4), end, str(height * 3 // 4), "250")

    def back_until(self, tag: str):
        """Goes back until something shows, since the first time may only hide the keyboard."""
        for _ in range(2):
            self.adb("shell", "input", "keyevent", "KEYCODE_BACK")
            try:
                self.wait_for(tag, seconds=3)
                return
            except AssertionError:
                pass
        self.wait_for(tag, seconds=0)

    def expect_text(self, tag: str, expected: str):
        self.scroll_to(tag)
        try:
            self.wait_until(lambda: self.text(tag) == expected, "")
        except AssertionError:
            raise AssertionError(f"{tag} shows {self.text(tag)!r} instead of {expected!r}") from None

    @staticmethod
    def wait_until(condition, description: str, seconds: float = 10):
        deadline = time.monotonic() + seconds
        while not condition():
            if time.monotonic() > deadline:
                raise AssertionError(f"Waited {seconds} s for {description}")
            time.sleep(0.2)

    def save_screenshot(self, path: Path):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(base64.b64decode(self._call("GET", f"{self.session}/screenshot")))

    # Photos

    def add_pictures(self, *colors: tuple[int, int, int]):
        """Puts a picture of each colour among the photos of the device."""
        self.adb("shell", "mkdir", "-p", PICTURES)
        for color in colors:
            with tempfile.NamedTemporaryFile(suffix=".png") as file:
                file.write(png(color))
                file.flush()
                self.adb("push", file.name, self._picture(color))
            self._scan(color)

    def remove_pictures(self, *colors: tuple[int, int, int]):
        for color in colors:
            self.adb("shell", "rm", "-f", self._picture(color))
            self._scan(color)

    def pick_photos(self, *colors: tuple[int, int, int]):
        """Picks pictures in the system's photo picker, which has no ids and is in the language of the device."""
        spots = []

        def finds_all() -> bool:
            screen = self._screen()
            spots[:] = [screen.find(color) for color in colors]
            return None not in spots

        self.wait_until(finds_all, "the test pictures in the photo picker")
        # The thumbnails may still be moving.
        time.sleep(1)
        self.wait_until(finds_all, "the test pictures in the photo picker")
        for x, y in spots:
            self.adb("shell", "input", "tap", str(x), str(y))
            time.sleep(0.5)
        # The button that confirms is the last one on the screen.
        buttons = self._call("POST", f"{self.session}/elements", {"using": "xpath", "value": "(//*[@clickable='true'])[last()]"})
        self._call("POST", f"{self.session}/element/{next(iter(buttons[0].values()))}/click", {})

    def expect_color(self, tag: str, color: tuple[int, int, int]):
        """Expects a test picture, and no other one, somewhere inside an element."""
        self.wait_for(tag)
        others = {MAGENTA, CYAN} - {color}

        def shows_it() -> bool:
            area = tuple(map(int, re.findall(r"\d+", self.attribute(tag, "bounds"))))
            screen = self._screen()
            return screen.find(color, area) is not None and all(screen.find(other, area) is None for other in others)

        self.wait_until(shows_it, f"{tag} to show the picture with the colour {color}")

    def shows_picture(self) -> bool:
        """Whether any of the test pictures is on the screen."""
        screen = self._screen()
        return any(screen.find(color) for color in (MAGENTA, CYAN))

    @staticmethod
    def _picture(color: tuple[int, int, int]) -> str:
        return f"{PICTURES}/{bytes(color).hex()}.png"

    def _scan(self, color: tuple[int, int, int]):
        """Tells the device about a picture that was added or removed."""
        self.adb("shell", "am", "broadcast", "-a", "android.intent.action.MEDIA_SCANNER_SCAN_FILE", "-d", f"file://{self._picture(color)}")

    def _screen(self) -> "Screen":
        raw = subprocess.run(["adb", "-s", self.udid, "exec-out", "screencap"], capture_output=True, check=True).stdout
        return Screen(raw)

    # WebDriver

    def _find(self, tag: str) -> str | None:
        query = {"using": "-android uiautomator", "value": f'new UiSelector().resourceId("{tag}")'}
        found = self._call("POST", f"{self.session}/elements", query)
        return next(iter(found[0].values())) if found else None

    def _on_element(self, tag: str, method: str, action: str, body: dict | None = None):
        """Looks the element up again if the screen changed in between."""
        for _ in range(3):
            self.wait_for(tag)
            element = self._find(tag)
            if element is None:
                continue
            try:
                return self._call(method, f"{self.session}/element/{element}/{action}", body)
            except AppiumError as error:
                if error.code != "stale element reference":
                    raise
        raise AssertionError(f"{tag} keeps changing")

    def _call(self, method: str, path: str, body: dict | None = None, may_fail: bool = False):
        request = urllib.request.Request(
            self.appium_url + path,
            method=method,
            data=None if body is None else json.dumps(body).encode(),
            headers={"Content-Type": "application/json"},
        )
        try:
            with urllib.request.urlopen(request, timeout=180) as response:
                return json.load(response)["value"]
        except urllib.error.HTTPError as error:
            if may_fail:
                return None
            value = json.load(error)["value"]
            raise AppiumError(value["error"], value["message"]) from None


class Screen:
    """What `screencap` returns: the size, two more numbers, and four bytes for each pixel."""

    STEP = 12

    def __init__(self, raw: bytes):
        self.width, self.height = struct.unpack_from("<II", raw)
        self.pixels = raw[len(raw) - self.width * self.height * 4:]

    def find(self, color: tuple[int, int, int], area: tuple[int, int, int, int] | None = None) -> tuple[int, int] | None:
        """A point inside the first patch of a colour, which may differ a little after the picture was saved as a JPEG."""
        left, top, right, bottom = area or (0, 0, self.width, self.height)
        for y in range(max(top, 0), min(bottom, self.height) - self.STEP, self.STEP):
            for x in range(max(left, 0), min(right, self.width) - self.STEP, self.STEP):
                if self._is(color, x, y) and self._is(color, x + self.STEP, y + self.STEP):
                    return x + self.STEP, y + self.STEP
        return None

    def _is(self, color: tuple[int, int, int], x: int, y: int) -> bool:
        start = (y * self.width + x) * 4
        return all(abs(actual - expected) < 40 for actual, expected in zip(self.pixels[start:start + 3], color))


def png(color: tuple[int, int, int], width: int = 1200, height: int = 900) -> bytes:
    """A picture of a single colour."""
    def chunk(kind: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    rows = (b"\0" + bytes(color) * width) * height
    header = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(rows)) + chunk(b"IEND", b"")


class AppiumError(Exception):
    def __init__(self, code: str, message: str):
        super().__init__(f"{code}: {message}")
        self.code = code


def adb(udid: str, *args: str, check: bool = True) -> str:
    result = subprocess.run(["adb", "-s", udid, *args], capture_output=True, text=True)
    if check and result.returncode != 0:
        raise RuntimeError(f"adb {' '.join(args)} failed: {result.stdout}{result.stderr}")
    return result.stdout.strip()
