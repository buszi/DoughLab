"""What the end-to-end tests have in common."""

import sys
import unittest
import xml.etree.ElementTree as ElementTree
from pathlib import Path

from app_driver import AppDriver

ROOT = Path(__file__).resolve().parent.parent
SCREENSHOTS = ROOT / "e2e" / "build"


class AppTest(unittest.TestCase):
    app: AppDriver

    def run(self, result=None):
        """Saves a screenshot when a test goes wrong."""
        problems = len(result.failures) + len(result.errors)
        super().run(result)
        if len(result.failures) + len(result.errors) > problems:
            path = SCREENSHOTS / f"{self._testMethodName}.png"
            self.app.save_screenshot(path)
            print(f"Screenshot: {path}", file=sys.stderr)

    def open_trash(self):
        """From the first screen of any section."""
        self.app.tap("section_home")
        self.app.tap("btn_open_settings")
        self.app.tap("settings_trash")
        self.app.wait_until_gone("trash_progress")
        self.app.wait_until(lambda: self.trash_names() or self.app.is_shown("trash_empty") or self.app.is_shown("trash_failure"), "the trash to show")

    def trash_names(self) -> list[str]:
        """What is on the screen, the latest deleted first."""
        source = ElementTree.fromstring(self.app.source())
        return [node.get("text") for node in source.iter() if (node.get("resource-id") or "").endswith("trash_item_name")]

    def bring_back(self, name: str):
        self.app.tap_text("trash_item_name", name)
        self.app.tap("btn_bring_back")
        self.app.wait_until(lambda: name not in self.trash_names(), f"{name} to leave the trash", 30)
        self.assertFalse(self.app.is_shown("trash_problem"))

    def save_plan(self, title: str):
        self.app.tap("btn_save_plan")
        self.app.type("input_plan_title", title)
        self.app.tap("btn_confirm_save")
        self.app.expect_text("plan_title", title)
