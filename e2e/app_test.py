"""What the end-to-end tests have in common."""

import sys
import unittest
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

    def save_plan(self, title: str):
        self.app.tap("btn_save_plan")
        self.app.type("input_plan_title", title)
        self.app.tap("btn_confirm_save")
        self.app.expect_text("plan_title", title)
