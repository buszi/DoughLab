#!/usr/bin/env python3
"""End-to-end checks of syncing with a server on this computer. See "End-to-end tests" in README.md.

Builds an app of its own, `io.buszi.kitchenlab.synctest`, so it never touches the test app or its data.
"""

import argparse
import subprocess
import time
import unittest
import xml.etree.ElementTree as ElementTree

from app_driver import CYAN, MAGENTA, AppDriver, adb
from app_test import ROOT, AppTest
from local_server import LocalServer, make_certificate

PACKAGE = "io.buszi.kitchenlab.synctest"
APK = ROOT / "androidApp/build/outputs/apk/trial/androidApp-trial.apk"
PHONE_PORT = 8443

options = argparse.Namespace()


class SyncTest(AppTest):
    @classmethod
    def setUpClass(cls):
        adb(options.udid, "uninstall", PACKAGE, check=False)
        adb(options.udid, "install", str(APK))
        cls.app = AppDriver(options.udid, options.appium_url, PACKAGE)

    @classmethod
    def tearDownClass(cls):
        cls.app.quit()
        adb(options.udid, "uninstall", PACKAGE)

    def setUp(self):
        self.server = LocalServer()
        self.server.start()
        self.addCleanup(self.server.close)
        self.app.adb("reverse", f"tcp:{PHONE_PORT}", f"tcp:{self.server.https_port}")
        self.addCleanup(self.app.adb, "reverse", "--remove", f"tcp:{PHONE_PORT}")

    def test_new_phone_gets_everything_back_in_english(self):
        self.check_restore("en-US", own_tag="For work")

    def test_new_phone_gets_everything_back_in_polish(self):
        self.check_restore("pl-PL", own_tag="Do pracy")

    def check_restore(self, locale: str, own_tag: str):
        app = self.app
        app.add_pictures(MAGENTA, CYAN)
        self.addCleanup(app.remove_pictures, MAGENTA, CYAN)
        app.start_fresh(locale)
        self.cook_something(own_tag)
        self.connect()
        self.wait_for_kinds({"plan": 2, "recipe": 1, "planned_recipe": 2, "tag": 1, "photo": 2})
        self.wait_for_photos(2)
        before = self.screens()
        documents = self.server.documents()

        app.start_fresh(locale)
        self.connect()
        app.wait_until(lambda: app.is_shown("btn_sync_now") and app.attribute("btn_sync_now", "enabled") == "true", "the first sync to end", 30)
        self.assertEqual(before, self.screens())
        self.open_archived()
        app.expect_color("photo_main", MAGENTA)
        app.expect_color("photo_2", CYAN)
        self.sync_now()
        # Restoring sends nothing back.
        self.assertEqual(documents, self.server.documents())
        self.check_changes_on_both_sides()

    def check_changes_on_both_sides(self):
        """Another device changes a recipe, and the phone deletes a plan while the server is off."""
        app = self.app
        recipe = next(item for (kind, _), item in self.server.documents().items() if kind == "recipe")
        self.server.change(recipe, title="Changed elsewhere")
        self.sync_now()
        self.open_recipes()
        app.expect_text("recipe_title", "Changed elsewhere")

        self.server.stop()
        self.leave_to_section("section_dough")
        app.tap("home_tab_plans")
        app.tap("saved_plan_card")
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.wait_for("home_tab_plans")
        self.open_sync()
        app.tap("btn_sync_now")
        app.wait_for("sync_failure", seconds=30)
        app.wait_for("sync_waiting")
        self.server.start()
        app.tap("btn_sync_now")
        app.wait_until_gone("sync_failure")
        # The bake that was started from the plan stays.
        self.wait_for_kinds({"plan": 1, "recipe": 1, "planned_recipe": 2, "tag": 1, "photo": 2})
        app.wait_for("sync_last_copy")
        self.check_trash()

    def check_trash(self):
        """The plan deleted before, and a dish with photos, come back from the server. An emptied trash stays empty."""
        app = self.app
        self.open_archived()
        app.tap("btn_delete_planned")
        app.tap("btn_confirm_delete")
        app.wait_for("archive_empty")
        self.sync_now()
        self.wait_for_kinds({"plan": 1, "recipe": 1, "planned_recipe": 1, "tag": 1})

        self.leave_to_section("section_home")
        self.open_trash()
        self.assertEqual(["Orzotto", "Teglia"], self.trash_names())
        self.server.stop()
        app.tap("trash_item_name")
        app.tap("btn_bring_back")
        app.wait_for("trash_problem", seconds=30)
        self.server.start()
        app.tap("btn_back")
        app.tap("settings_trash")
        app.wait_until_gone("trash_progress")
        self.assertFalse(app.is_shown("trash_failure"))
        self.bring_back("Orzotto")
        self.bring_back("Teglia")
        app.wait_for("trash_empty")
        self.wait_for_kinds({"plan": 2, "recipe": 1, "planned_recipe": 2, "tag": 1, "photo": 2})
        self.sync_now()
        self.open_archived()
        app.expect_color("photo_main", MAGENTA)
        app.expect_color("photo_2", CYAN)

        app.tap("btn_delete_planned")
        app.tap("btn_confirm_delete")
        app.wait_for("archive_empty")
        self.leave_to_section("section_home")
        self.open_trash()
        app.tap("btn_empty_trash")
        app.tap("btn_confirm_delete_for_good")
        app.wait_for("trash_empty", seconds=30)
        self.assertEqual([], self.server.trash())
        self.wait_for_photos(0)
        self.sync_now()
        self.leave_to_section("section_home")
        self.open_trash()
        app.wait_for("trash_empty")

    def cook_something(self, own_tag: str):
        """A saved plan with a bake, and a recipe that was cooked once, with photos, and is planned again."""
        app = self.app
        app.tap("planner_card_pizza_teglia")
        self.save_plan("Teglia")
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        app.share(f"# Orzotto\nservings: 8\ntags: soup, {own_tag}\n## Ingredients\n- Barley | 500 g | main\n- Sage | 5 g\n## Steps\n1. Cook | Cook it slowly.")
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        self.plan_recipe()
        app.tap("btn_finish_planned")
        app.tap("btn_choose_photo")
        app.pick_photos(MAGENTA, CYAN)
        app.scroll_to("added_photo_2")
        app.tap("btn_confirm_finish")
        app.wait_until_gone("btn_confirm_finish")
        self.open_recipes()
        app.tap("recipe_card")
        self.plan_recipe()

    def plan_recipe(self):
        self.app.tap("btn_plan_recipe")
        self.app.tap("btn_confirm_plan")
        self.app.wait_for("btn_finish_planned")

    def connect(self):
        app = self.app
        self.open_sync()
        app.type("input_sync_address", f"localhost:{PHONE_PORT}")
        app.type("input_sync_key", "wrong")
        app.tap("btn_sync_connect")
        app.wait_for("error_sync_connect")
        app.replace_text("input_sync_key", self.server.key)
        app.tap("btn_sync_connect")
        app.wait_for("sync_status_card", seconds=20)

    def open_sync(self):
        self.leave_to_section("section_home")
        self.app.tap("btn_open_settings")
        self.app.tap("settings_sync")
        self.app.wait_for("sync_screen")

    def sync_now(self):
        self.open_sync()
        last = self.server.documents()
        self.app.tap("btn_sync_now")
        self.app.wait_until(lambda: self.app.attribute("btn_sync_now", "enabled") == "true", "the sync to end", 30)
        self.assertFalse(self.app.is_shown("sync_failure"), last.keys())

    def leave_to_section(self, section: str):
        """To the first screen of a section, from whatever is open there and here."""
        app = self.app

        def leave():
            for _ in range(4):
                try:
                    return app.wait_for(section, seconds=2)
                except AssertionError:
                    app.adb("shell", "input", "keyevent", "KEYCODE_BACK")
            app.wait_for(section)

        leave()
        app.tap(section)
        # Each section keeps its own place, and what was open there has no bottom bar.
        time.sleep(1)
        leave()

    def open_recipes(self):
        self.leave_to_section("section_recipes")
        self.app.tap("recipe_tab_recipes")
        self.app.wait_for("recipe_card")

    def open_archived(self):
        self.leave_to_section("section_recipes")
        self.app.tap("btn_open_recipe_archive")
        self.app.tap("archive_card")

    def screens(self) -> dict[str, list[str]]:
        """The texts of screens that don't depend on the time of the day."""
        app = self.app
        found = {}
        self.open_recipes()
        app.wait_for("recipe_title")
        found["recipes"] = self.texts()
        app.tap("recipe_card")
        app.wait_for("recipe_heading")
        app.expect_color("header_photo", MAGENTA)
        found["recipe"] = self.texts()
        self.open_archived()
        app.wait_for("photo_main")
        found["archived"] = self.texts()
        self.leave_to_section("section_dough")
        app.tap("home_tab_plans")
        app.tap("saved_plan_card")
        app.wait_for("plan_title")
        found["plan"] = self.texts()
        return found

    def texts(self) -> list[str]:
        """Once the screen no longer changes."""
        last = []

        def is_still() -> bool:
            source = ElementTree.fromstring(self.app.source())
            nodes = [node for node in source.iter() if node.get("package") == PACKAGE and node.get("text")]
            last.append([node.get("text") for node in nodes])
            return last[-1:] == last[-2:-1]

        self.app.wait_until(is_still, "the screen to stand still")
        return last[-1]

    def wait_for_kinds(self, expected: dict[str, int]):
        def count() -> dict[str, int]:
            kinds = [kind for kind, _ in self.server.documents()]
            return {kind: kinds.count(kind) for kind in set(kinds)}

        self.app.wait_until(lambda: count() == expected, f"the server to have {expected}", 30)

    def wait_for_photos(self, count: int):
        self.app.wait_until(lambda: len(self.server.photo_ids()) == count, f"the server to have {count} photos", 30)


def main():
    parser = argparse.ArgumentParser(description="End-to-end checks of syncing with a server on this computer.")
    parser.add_argument("--udid", required=True, help="emulator to test on, such as emulator-5586")
    parser.add_argument("--appium-url", default="http://127.0.0.1:4723")
    parser.add_argument("tests", nargs="*", help="names of single tests to run")
    parser.parse_args(namespace=options)
    make_certificate()
    subprocess.run(["./gradlew", "-q", ":androidApp:assembleTrial", ":server:installDist", "-Pkitchenlab.syncTest=true"], cwd=ROOT, check=True)
    unittest.main(argv=["sync_test.py"], defaultTest=[f"SyncTest.{name}" for name in options.tests] or None, verbosity=2)


if __name__ == "__main__":
    main()
