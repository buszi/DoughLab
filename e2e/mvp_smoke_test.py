#!/usr/bin/env python3
"""End-to-end checks of the MVP on a clean install. See "End-to-end tests" in README.md.

Every test starts without any app data, so they can run alone and in any order.
"""

import argparse
import json
import re
import subprocess
import sys
import time
import unittest
from pathlib import Path

from app_driver import ALLOW_BUTTON, CYAN, MAGENTA, RELEASE_PACKAGE, AppDriver, adb
from app_test import ROOT, AppTest

NAPOLETANA = "planner_card_pizza_napoletana"
TEGLIA = "planner_card_pizza_teglia"
FOCACCIA = "planner_card_focaccia"

options = argparse.Namespace()


class MvpSmokeTest(AppTest):
    @classmethod
    def setUpClass(cls):
        adb(options.udid, "uninstall", options.package, check=False)
        adb(options.udid, "install", str(options.apk))
        cls.app = AppDriver(options.udid, options.appium_url, options.package)

    @classmethod
    def tearDownClass(cls):
        cls.app.quit()
        adb(options.udid, "uninstall", options.package)

    def test_search_and_category_filter_in_english(self):
        self.app.start_fresh("en-US")
        self.check_search(teglia_query="roman pan", napoletana_query="NEAPOLITAN")

    def test_search_and_category_filter_in_polish(self):
        self.app.start_fresh("pl-PL")
        self.check_search(teglia_query="blacha", napoletana_query="neapolitanska")

    def check_search(self, teglia_query: str, napoletana_query: str):
        app = self.app
        app.wait_for(NAPOLETANA)
        app.wait_for(TEGLIA)

        app.type("home_search_bar", teglia_query)
        app.wait_until_gone(NAPOLETANA)
        app.wait_for(TEGLIA)
        app.tap("home_search_bar_clear")
        app.type("home_search_bar", napoletana_query)
        app.wait_until_gone(TEGLIA)
        app.wait_for(NAPOLETANA)
        app.tap("home_search_bar_clear")
        app.type("home_search_bar", "sushi")
        app.wait_for("home_no_results")
        app.tap("home_search_bar_clear")
        app.wait_for(TEGLIA)

        app.tap("category_chip_pizza")
        app.wait_until(lambda: app.attribute("category_chip_pizza", "checked") == "true", "the pizza filter")
        self.assertEqual("false", app.attribute("category_chip_all", "checked"))
        app.wait_for(NAPOLETANA)
        app.wait_for(TEGLIA)
        app.tap("category_chip_all")
        app.wait_until(lambda: app.attribute("category_chip_all", "checked") == "true", "the filter to clear")

    def test_sections_keep_their_place(self):
        app = self.app
        app.start_fresh()
        app.type("home_search_bar", "roman pan")
        app.wait_until_gone(NAPOLETANA)
        app.tap("section_recipes")
        app.wait_for("recipes_empty")
        app.wait_until_gone("home_search_bar")
        app.type("recipe_search_bar", "soup")
        app.tap("section_dough")
        app.expect_text("home_search_bar", "roman pan")
        app.wait_for(TEGLIA)
        self.assertFalse(app.is_shown(NAPOLETANA))

        app.tap("section_recipes")
        app.expect_text("recipe_search_bar", "soup")
        app.return_after_process_death()
        app.expect_text("recipe_search_bar", "soup")
        app.tap("section_dough")
        app.expect_text("home_search_bar", "roman pan")

        # Screens above the first one have no bottom bar. Back from Recipes leads to Home.
        app.tap(TEGLIA)
        app.wait_until_gone("section_recipes")
        app.return_after_process_death()
        app.wait_for("btn_save_plan")
        app.tap("btn_back")
        app.tap("section_recipes")
        app.wait_for("recipes_empty")
        app.adb("shell", "input", "keyevent", "KEYCODE_BACK")
        app.wait_for("home_empty")
        app.tap("btn_open_dough")
        app.wait_for("home_search_bar")
        app.tap("section_home")
        app.tap("btn_open_recipes")
        app.wait_for("recipes_empty")

    def test_home_shows_what_is_planned_in_english(self):
        self.check_home("en-US", next_step=r"^Next: .+, (\w+ )?\d\d:\d\d$", bake=r"^Bake: \w+ \d\d:\d\d$")

    def test_home_shows_what_is_planned_in_polish(self):
        self.check_home("pl-PL", next_step=r"^Następnie: .+, (\w+\.? )?\d\d:\d\d$", bake=r"^Pieczenie: \w+\.? \d\d:\d\d$")

    def check_home(self, locale: str, next_step: str, bake: str):
        app = self.app
        app.start_fresh(locale)

        def go_back():
            app.adb("shell", "input", "keyevent", "KEYCODE_BACK")

        def bake_dough(days_earlier: int):
            app.tap("btn_start_baking")
            for _ in range(days_earlier):
                app.tap("stepper_bake_day_minus")
            app.tap("btn_confirm_baking")
            app.wait_for("btn_finish_bake")

        # One whose preparation is under way, and one that starts later.
        app.tap(TEGLIA)
        self.save_plan("Started")
        bake_dough(days_earlier=1)
        app.tap("btn_back")
        app.wait_for("active_plan_card")
        app.tap("home_tab_create")
        # Looking for the card by scrolling would stop the pages on their way.
        app.wait_for(NAPOLETANA)
        app.tap(NAPOLETANA)
        self.save_plan("Later")
        bake_dough(days_earlier=0)
        app.tap("btn_back")
        app.wait_for("active_plan_card")

        # And a recipe.
        app.share("# Beans\nservings: 4\n## Ingredients\n- Beans | 500 g | main\n- Oil | 2 tbsp\n## Steps\n1. Boil | Boil 'em.")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        app.tap("btn_plan_recipe")
        app.tap("btn_confirm_plan")
        app.wait_for("btn_finish_planned")
        app.tap("btn_back")
        app.wait_for("section_home")

        app.tap("section_home")
        app.wait_for("home_now_card")
        self.assertEqual("Started", app.text("home_item_title"))
        self.assertTrue(app.text("home_current_step"))
        self.assertRegex(app.text("home_next_step"), next_step)
        app.scroll_in("home_list", "home_last_step")
        self.assertRegex(app.text("home_last_step"), bake)

        # What is opened from Home leads back to it, also after Android ended the app.
        app.scroll_in("home_list", "home_now_card")
        app.tap("home_now_card")
        app.expect_text("plan_title", "Started")
        app.return_after_process_death()
        app.expect_text("plan_title", "Started")
        app.tap("btn_start_live_timer")
        app.tap(ALLOW_BUTTON)
        app.wait_for("btn_stop_live_timer")
        go_back()
        app.wait_for("home_timer_card")
        app.expect_text("metric_title", "Started")
        self.assertFalse(app.is_shown("home_now_card"))
        app.tap("home_timer_card")
        self.finish("btn_finish_bake", rating=4, note="Good")
        app.wait_until_gone("home_timer_card")

        # The same recipe is open here and in its section. Finishing it there closes it here too.
        app.tap_text("home_item_title", "Beans")
        app.wait_for("btn_finish_planned")
        app.share("Just a message")
        app.wait_for("error_paste")
        go_back()
        app.tap("recipe_tab_planned")
        app.wait_for("planned_recipe_card")
        app.tap("planned_recipe_card")
        self.finish("btn_finish_planned", rating=5, note="Good")
        app.tap("section_home")
        app.wait_for("home_coming_card")
        app.expect_text("home_item_title", "Later")
        self.assertFalse(app.is_shown("result_note"))

        app.tap("home_coming_card")
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.wait_for("home_empty")

    def test_shopping_list_has_everything_that_is_planned(self):
        app = self.app
        app.start_fresh()
        app.tap(TEGLIA)
        self.save_plan("Teglia")
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        app.tap("btn_back")
        app.share("# Beans\nservings: 4\n## Ingredients\n- Beans | 500 g | main\n- Oil | 2 tbsp | for frying\n## Steps\n1. Boil | Boil 'em.")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        app.tap("btn_plan_recipe")
        app.tap("size_servings_plus")
        app.expect_text("size_servings_value", "5")
        app.tap("btn_confirm_plan")
        app.wait_for("btn_finish_planned")
        app.tap("btn_back")

        app.tap("section_home")
        app.expect_text("home_to_buy", "5 left to buy")
        app.tap("home_shopping_card")
        app.wait_for("shopping_item_4")
        lines = app.shared_lines()
        self.assertEqual(5, len(lines))
        # In the planned size.
        beans = next(index for index, line in enumerate(lines) if line.startswith("Beans"))
        self.assertRegex(lines[beans], r"^Beans – 6[23]\d g$")

        def is_ticked(tag: str) -> bool:
            return app.attribute(tag, "checked") == "true"

        for index in (beans, (beans + 2) % 5):
            app.tap(f"shopping_item_{index}")
            app.wait_until(lambda: is_ticked(f"shopping_item_{index}"), f"item {index} to be ticked")
        self.assertEqual(3, len(app.shared_lines()))
        # Ticked ones stay until the list is closed, so that a mistake can be undone.
        app.return_after_process_death()
        app.wait_until(lambda: is_ticked(f"shopping_item_{beans}"), "the tick to stay")
        app.tap("btn_back")
        app.expect_text("home_to_buy", "3 left to buy")

        # The recipe has the tick too, and one taken away there is back on the list.
        app.tap_text("home_item_title", "Beans")
        app.scroll_in("recipe_content", "recipe_ingredient_0")
        self.assertTrue(is_ticked("recipe_ingredient_0"))
        app.tap("recipe_ingredient_0")
        app.wait_until(lambda: not is_ticked("recipe_ingredient_0"), "the tick to go")
        app.tap("btn_back")
        app.expect_text("home_to_buy", "4 left to buy")
        app.tap("home_shopping_card")
        app.wait_for("shopping_item_3")
        self.assertFalse(app.is_shown("shopping_item_4"))
        for index in range(4):
            app.tap(f"shopping_item_{index}")
            app.wait_until(lambda: is_ticked(f"shopping_item_{index}"), f"item {index} to be ticked")
        app.tap("btn_back")
        app.wait_until_gone("home_shopping_card")

    def test_tabs_are_swiped(self):
        app = self.app
        app.start_fresh()
        app.tap(NAPOLETANA)
        self.save_plan("Swiped")
        app.swipe_sideways("next")
        app.wait_for("ingredient_flour")
        app.wait_until(lambda: app.attribute("tab_dough", "selected") == "true", "the dough tab")
        app.wait_until_gone("ingredient_tomatoes")
        app.return_after_process_death()
        app.wait_for("ingredient_flour")
        app.swipe_sideways("next")
        app.wait_for("timeline")

        # The last of several quick taps counts, also while the pages are still moving.
        app.tap_quickly("tab_dough", "tab_toppings", "tab_dough", "tab_toppings")
        app.wait_for("ingredient_tomatoes")
        app.wait_until_gone("ingredient_flour")

        app.tap("btn_back")
        app.wait_for("saved_plan_card")
        app.swipe_sideways("previous")
        app.wait_for("home_baking_empty")
        app.return_after_process_death()
        app.wait_for("home_baking_empty")
        self.assertEqual("true", app.attribute("home_tab_baking", "selected"))
        app.tap("home_tab_create")
        app.wait_for(NAPOLETANA)
        app.wait_until_gone("home_baking_empty")

    def test_recipe_is_written_and_planned_in_english(self):
        self.check_recipe_editor("en-US", decimal="1.5", stock="Bring 1.3 l of stock to a boil in a 3 l pot.", copy="Barley with squash (copy)",
                                 scaled={"servings": "about 13", "factor": "× 1.6", "squash": "2.4 kg", "garlic": "about 6–8 cloves",
                                         "stock": "Bring 2.1 l of stock to a boil in a 3 l pot.", "progress": "{}/9 prepped"})

    def test_recipe_is_written_and_planned_in_polish(self):
        self.check_recipe_editor("pl-PL", decimal="1,5", stock="Zagotuj 1,3 l bulionu w garnku 3 l.", copy="Barley with squash (kopia)",
                                 scaled={"servings": "ok. 13", "factor": "× 1,6", "squash": "2,4 kg", "garlic": "ok. 6–8 ząbków",
                                         "stock": "Zagotuj 2,1 l bulionu w garnku 3 l.", "progress": "Gotowe {}/9"})

    def check_recipe_editor(self, locale: str, decimal: str, stock: str, copy: str, scaled: dict[str, str]):
        """Writes an invented recipe with every kind of quantity, a note and six steps, and plans it from 800 g."""
        app = self.app
        app.start_fresh(locale)
        app.tap("section_recipes")
        app.tap("btn_add_recipe")
        app.wait_for("menu_create_in_editor")
        app.tap("menu_create_in_editor")
        self.fill("input_recipe_title", "Barley with squash")
        self.fill("input_servings", "8")

        self.add_ingredient("Pearl barley", "500")
        self.press("switch_main")
        self.add_ingredient("Squash", decimal, unit="kilogram")
        self.add_ingredient("Cream", "200", unit="milliliter")
        self.add_ingredient("Shallots", "2", unit="none")
        self.add_ingredient("Garlic", "4", "5", unit="clove", note="about 20 g, sliced")
        self.find("input_note_amount_0")
        self.add_ingredient("Oil", "2", unit="tablespoon")
        self.add_ingredient("Salt", "0.5", unit="teaspoon")
        self.add_ingredient("Lemons", "1", unit="piece")
        self.press("btn_add_ingredient_section")
        self.fill("input_section", "To serve")
        self.press("btn_add_ingredient")
        self.fill("input_ingredient_name", "Thyme")
        self.press("quantity_text")
        self.fill("input_words", "a few sprigs")

        # The app ends in the background in the middle of a card.
        app.return_after_process_death()
        app.wait_for("input_words")
        self.assertEqual("a few sprigs", app.text("input_words"))

        self.add_step("Stock", stock)
        self.press("input_step_text_amount_1")
        for number in range(2, 7):
            self.add_step(f"Step {number}", f"Cook for {number} min.")
        self.find("input_recipe_title")
        self.press("ingredient_9")
        app.wait_for("input_words")
        self.press("ingredient_9")
        app.wait_for("label_wont_scale")

        app.tap("btn_save_recipe")
        app.expect_text("recipe_title", "Barley with squash")
        summary = app.text("recipe_summary")
        self.assertIn("500", summary)
        self.assertIn("8", summary)

        app.tap("recipe_card")
        self.check_planning(stock, scaled)
        app.tap("btn_back")
        self.assertEqual(summary, app.text("recipe_summary"))

        app.tap("recipe_menu")
        app.tap("menu_duplicate")
        app.expect_text("recipe_title", copy)
        app.tap("recipe_card")
        app.expect_text("recipe_heading", copy)
        app.tap("btn_edit_recipe")
        app.expect_text("input_recipe_title", copy)
        app.tap("btn_close_editor")
        app.tap("btn_back")
        app.tap("recipe_menu")
        app.tap("menu_delete")
        app.tap("btn_confirm_delete")
        app.expect_text("recipe_title", "Barley with squash")

        # Unsaved changes aren't lost without asking.
        app.tap("recipe_card")
        app.tap("btn_edit_recipe")
        app.replace_text("input_servings", "6")
        app.back_until("btn_keep_editing")
        app.tap("btn_keep_editing")
        app.expect_text("input_servings", "6")
        app.tap("btn_close_editor")
        app.tap("btn_discard")
        app.expect_text("recipe_servings", summary.split(" · ")[-1])
        app.tap("btn_back")
        app.wait_for("recipe_card")
        self.assertEqual(summary, app.text("recipe_summary"))

    def test_recipe_is_pasted_in_english(self):
        self.check_pasted_recipe("en-US", """Here is your recipe:
```
# Pea soup
servings: 4
description: A thick soup of green peas.
tags: dinner, soup, For work, Autumn

## Ingredients
- Peas | 1.5 kg | about {200 g} of pods | main
- Garlic | 4-5 cloves
### To serve
- Oil | 2 glugs

## Steps
1. Boil | Boil {1.5 l} of water in a 3 l pot.
### To serve
2. Finish | Add the oil.
```""", title="Pea soup", description="A thick soup of green peas.",
                                 tags=["Dinner", "Quick (up to 30 min)", "For work"], unclear="2 glugs", amounts=["1.5 kg", "4–5 cloves"], doubled=["3 kg", "8–10 cloves", "Boil 3 l of water in a 3 l pot."])

    def test_recipe_is_pasted_in_polish(self):
        self.check_pasted_recipe("pl-PL", """# Zupa z groszku
servings: 4
description: Gęsta zupa z zielonego groszku.
tags: dinner, soup, Do pracy, Jesień

## Ingredients
- Groszek | 1.5 kg | około {200 g} strąków | main
- Czosnek | 4-5 cloves
### Do podania
- Oliwa | 2 chlusty

## Steps
1. Ugotuj | Zagotuj {1,5 l} wody w garnku 3 l.
### Do podania
2. Podaj | Dodaj oliwę.""", title="Zupa z groszku", description="Gęsta zupa z zielonego groszku.",
                                 tags=["Obiad", "Szybkie (do 30 min)", "Do pracy"], unclear="2 chlusty", amounts=["1,5 kg", "4–5 ząbków"],
                                 doubled=["3 kg", "8–10 ząbków", "Zagotuj 3 l wody w garnku 3 l."])

    def check_pasted_recipe(self, locale: str, text: str, title: str, description: str, tags: list[str], unclear: str, amounts: list[str], doubled: list[str]):
        """Copies an invented recipe outside the app while the editor waits for it."""
        app = self.app
        app.start_fresh(locale)
        app.tap("section_recipes")
        app.tap("btn_add_recipe")
        app.wait_for("menu_create_in_editor")
        app.adb("shell", "input", "keyevent", "KEYCODE_BACK")
        app.wait_until_gone("menu_create_in_editor")
        app.tap("btn_add_recipe")
        app.wait_for("menu_create_in_editor")
        app.tap("menu_create_in_editor")
        app.wait_for("input_recipe_title")
        self.assertFalse(app.is_shown("btn_paste_recipe"))
        app.tap("btn_close_editor")

        app.copy("Shall I write the recipe down?")
        app.tap("btn_add_recipe")
        app.wait_for("menu_create_from_clipboard")
        app.tap("menu_create_from_clipboard")
        app.wait_for("btn_paste_recipe")
        self.assertFalse(app.is_shown("error_paste"))
        app.tap("btn_paste_recipe")
        app.wait_for("error_paste")
        self.assertEqual("", app.text("input_recipe_title").replace(app.attribute("input_recipe_title", "hint") or "", ""))

        app.leave_until_process_death()
        app.copy(text)
        app.come_back()
        app.tap("btn_paste_recipe")
        app.wait_for("problem_count")
        app.scroll_in("preview_content", "preview_tag_soup")
        self.assertEqual(description, app.text("preview_description"))
        self.assertEqual(tags[0], app.text("preview_tag_dinner"))
        app.scroll_in("preview_content", "preview_new_tag_1")
        app.tap("preview_new_tag_1")
        app.wait_until(lambda: app.attribute("preview_new_tag_1", "checked") == "false", "the second new tag to be left out")
        self.assertEqual("true", app.attribute("preview_new_tag_0", "checked"))
        app.tap("btn_continue_in_editor")
        app.expect_text("input_recipe_title", title)
        app.wait_until_gone("btn_paste_recipe")
        app.expect_text("input_servings", "4")
        count = app.text("unclear_count")
        self.assertIn("1", count)
        self.find("input_description")
        self.assertEqual(description, app.text("input_description"))
        self.press("tags_card")
        self.press("tag_soup")
        self.press("tag_quick")

        app.return_after_process_death()
        app.wait_for("editor_list")
        self.find("tag_quick")
        self.assertEqual("true", app.attribute("tag_quick", "checked"))
        self.find("chosen_tags")
        self.assertEqual(" · ".join(tags), app.text("chosen_tags"))
        self.find("input_recipe_title")
        app.expect_text("input_recipe_title", title)
        app.expect_text("unclear_count", count)
        app.tap("btn_show_unclear")
        self.find("hint_unclear")
        self.find("input_words")
        self.assertEqual(unclear, app.text("input_words"))
        self.press("ingredient_3")
        app.wait_until_gone("hint_unclear")
        self.find("input_recipe_title")
        self.assertFalse(app.is_shown("unclear_count"))

        app.tap("btn_save_recipe")
        app.expect_text("recipe_title", title)
        app.tap("recipe_card")
        app.wait_for("recipe_servings")
        self.assertIn("4", app.text("recipe_servings"))
        self.assertEqual(description, app.text("recipe_description"))
        self.assertEqual(tags, [app.text(f"recipe_tag_{tag}") for tag in ("dinner", "quick", "own_0")])
        self.assertFalse(app.is_shown("recipe_tag_soup") or app.is_shown("recipe_tag_own_1"))
        app.tap("btn_edit_recipe")
        app.wait_for("editor_list")
        self.find("chosen_tags")
        self.assertEqual(" · ".join(tags), app.text("chosen_tags"))
        self.press("tags_card")
        self.find("tag_own_0")
        self.assertEqual("true", app.attribute("tag_own_0", "checked"))
        app.tap("btn_close_editor")
        app.wait_for("recipe_servings")
        app.scroll_in("recipe_content", "recipe_ingredient_1_amount")
        self.assertEqual(amounts, [app.text(f"recipe_ingredient_{index}_amount") for index in range(2)])
        self.assertEqual("false", app.attribute("recipe_ingredient_0", "checkable"), "Only planned recipes have something to tick")
        app.tap("btn_plan_recipe")
        app.tap("size_servings_value")
        app.replace_text("input_size", "8")
        app.tap("btn_set_size")
        app.expect_text("size_main_value", doubled[0])
        app.tap("btn_confirm_plan")
        app.wait_for("btn_finish_planned")
        app.expect_text("size_main_value", doubled[0])
        app.scroll_in("recipe_content", "recipe_ingredient_1_amount")
        app.expect_text("recipe_ingredient_1_amount", doubled[1])
        app.scroll_in("recipe_content", "recipe_step_1_text")
        self.assertEqual(doubled[2], app.text("recipe_step_1_text"))

        # Planned by mistake.
        app.tap("btn_delete_planned")
        app.tap("btn_confirm_delete")
        app.wait_for("recipe_card")
        self.assertFalse(app.is_shown("planned_recipe_card"))

    def test_recipes_are_found_by_tag_in_english(self):
        self.check_tag_filter("en-US", own="For work", queries=["chicken", "slowly", "for work"])

    def test_recipes_are_found_by_tag_in_polish(self):
        self.check_tag_filter("pl-PL", own="Do pracy", queries=["kurczak", "slowly", "do pracy"])

    def check_tag_filter(self, locale: str, own: str, queries: list[str]):
        """Filters three invented recipes by their tags, and finds one by a tag or description that isn't in its title."""
        app = self.app

        def expect_recipes(count: int):
            app.wait_until(lambda: app.is_shown("recipe_tab_recipes_count") and app.text("recipe_tab_recipes_count") == str(count), f"{count} recipes")

        app.start_fresh(locale)
        for title, details in (
            ("Pea bowl", "tags: dinner, soup"),
            ("Sunday roast", f"description: Baked slowly.\ntags: dinner, chicken, {own}"),
            ("Apple tray", "tags: dessert"),
        ):
            app.share(f"# {title}\nservings: 4\n{details}\n## Ingredients\n- Butter | 100 g | main\n## Steps\n1. Bake | Bake it.")
            app.wait_for("preview_content")
            app.tap("btn_continue_in_editor")
            app.tap("btn_save_recipe")
            app.wait_for("recipe_card")
        expect_recipes(3)
        self.assertFalse(app.is_shown("btn_clear_tags") or app.is_shown("filter_tag_beef"))
        app.tap("filter_tag_dinner")
        expect_recipes(2)
        app.wait_for("filter_tag_chicken")
        app.tap("filter_tag_soup")
        expect_recipes(1)
        app.expect_text("recipe_title", "Pea bowl")

        app.return_after_process_death()
        app.wait_for("recipe_card")
        expect_recipes(1)
        for tag in ("dinner", "soup"):
            self.assertEqual("true", app.attribute(f"filter_tag_{tag}", "checked"))
        app.swipe_sideways("previous")
        app.wait_for("planned_empty")
        app.wait_until_gone("tag_filter")
        app.wait_until_gone("btn_add_recipe")
        app.swipe_sideways("next")
        app.wait_for("btn_add_recipe")
        app.tap("recipe_tab_planned")
        app.wait_until_gone("tag_filter")
        app.tap("recipe_tab_recipes")
        app.type("recipe_search_bar", "roast")
        app.wait_for("recipes_no_results_tags")
        app.tap("btn_clear_tags")
        app.expect_text("recipe_title", "Sunday roast")
        app.wait_until_gone("btn_clear_tags")

        for query in queries:
            app.replace_text("recipe_search_bar", "pea")
            app.expect_text("recipe_title", "Pea bowl")
            app.replace_text("recipe_search_bar", query)
            app.expect_text("recipe_title", "Sunday roast")
            expect_recipes(1)

    def test_tags_are_managed_in_english(self):
        self.check_tag_management("en-US", taken=" SOUP", own="For work", renamed="butter", counts=["1 recipe", "2 recipes"])

    def test_tags_are_managed_in_polish(self):
        self.check_tag_management("pl-PL", taken="zupa", own="Do pracy", renamed="butter", counts=["1 przepis", "2 przepisy"])

    def check_tag_management(self, locale: str, taken: str, own: str, renamed: str, counts: list[str]):
        """Adds a tag, checks which recipes it fits, renames and deletes it, with the app ended in between.

        Emulators have no AI, so the check compares names. Both recipes contain butter.
        """
        app = self.app

        def open_tags():
            app.tap("btn_manage_tags")
            app.wait_for("tag_list")

        app.start_fresh(locale)
        for title, details in (("Pea bowl", "tags: soup\n"), ("Sunday roast", "")):
            app.share(f"# {title}\nservings: 4\n{details}## Ingredients\n- Butter | 100 g | main\n## Steps\n1. Bake | Bake it.")
            app.wait_for("preview_content")
            app.tap("btn_continue_in_editor")
            app.tap("btn_save_recipe")
            app.wait_for("recipe_card")

        open_tags()
        app.tap("btn_add_tag")
        app.type("input_tag_name", taken)
        app.wait_for("error_tag_name")
        self.assertEqual("false", app.attribute("btn_save_tag_name", "enabled"))
        app.replace_text("input_tag_name", own)
        app.wait_until_gone("error_tag_name")
        app.tap("btn_save_tag_name")
        app.expect_text("tag_heading", own)
        app.wait_for("tag_check_note")
        self.assertEqual(["false", "false"], [app.attribute(f"tag_recipe_{index}", "checked") for index in range(2)])
        app.tap("tag_recipe_1")
        app.return_after_process_death()
        app.expect_text("tag_heading", own)
        self.assertEqual(["false", "true"], [app.attribute(f"tag_recipe_{index}", "checked") for index in range(2)])
        app.tap("btn_save_tag")
        app.expect_text("tag_row_own_0_count", counts[0])

        app.restart()
        app.tap("section_recipes")
        app.tap("filter_tag_own_0")
        app.expect_text("recipe_title", "Sunday roast")
        app.tap("btn_clear_tags")
        open_tags()
        app.expect_text("tag_row_own_0_name", own)
        app.tap("tag_row_own_0")
        app.tap("btn_rename_tag")
        app.replace_text("input_tag_name", renamed)
        app.tap("btn_save_tag_name")
        app.expect_text("tag_heading", renamed)
        self.assertEqual("false", app.attribute("tag_recipe_0", "checked"))
        app.tap("btn_check_recipes")
        app.wait_until(lambda: app.attribute("tag_recipe_0", "checked") == "true", "the recipe with butter to be ticked")
        app.tap("btn_back")
        app.tap("btn_discard")
        app.expect_text("tag_row_own_0_name", renamed)
        app.expect_text("tag_row_own_0_count", counts[0])

        # Built-in tags have recipes too, but can't be renamed or deleted.
        app.scroll_in("tag_list", "tag_row_soup")
        app.tap("tag_row_soup")
        app.wait_for("tag_recipe_1")
        self.assertFalse(app.is_shown("btn_rename_tag") or app.is_shown("btn_delete_tag"))
        app.tap("tag_recipe_1")
        app.tap("btn_save_tag")
        app.wait_for("tag_list")
        app.scroll_in("tag_list", "tag_row_soup_count")
        app.expect_text("tag_row_soup_count", counts[1])

        # The user's own tags are suggested for a pasted recipe.
        app.share("# Toast\nservings: 1\n## Ingredients\n- Butter | 10 g\n## Steps\n1. Toast | Toast it.")
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.wait_for("tag_suggested_0")
        self.assertEqual("false", app.attribute("tag_suggested_0", "checked"))
        app.tap("tag_suggested_0")
        app.expect_text("chosen_tags", renamed)
        app.tap("btn_save_recipe")
        app.wait_for("tag_list")

        # And for a saved recipe that doesn't have them. Looking at them changes nothing, so the editor just closes.
        app.tap("btn_back")
        app.type("recipe_search_bar", "pea")
        app.expect_text("recipe_title", "Pea bowl")
        app.tap("recipe_card")
        app.tap("btn_edit_recipe")
        app.wait_for("tag_suggested_0")
        self.assertEqual("false", app.attribute("tag_suggested_0", "checked"))
        app.tap("btn_close_editor")
        app.tap("btn_back")
        open_tags()

        app.scroll_in("tag_list", "tag_row_own_0")
        app.expect_text("tag_row_own_0_count", counts[1])
        app.tap("tag_row_own_0")
        app.tap("btn_delete_tag")
        app.tap("btn_confirm_delete")
        app.wait_for("btn_add_tag")
        app.wait_until_gone("tag_row_own_0")
        app.restart()
        app.tap("section_recipes")
        app.expect_text("recipe_tab_recipes_count", "3")
        app.wait_for("filter_tag_soup")
        self.assertFalse(app.is_shown("filter_tag_own_0"))

    def test_logs_are_copied_from_the_test_app(self):
        app = self.app
        button = f"{app.package}:id/btn_copy_logs"
        app.start_fresh()
        self.assertFalse(app.is_shown(button))
        app.show_log_button(True)
        self.addCleanup(app.show_log_button, False)
        app.restart()
        # Not before, because Android's preview of what was copied covers the bottom bar.
        app.copy("nothing yet")
        # Dragging it away from the edge neither goes back nor copies.
        app.wait_for(button)
        left, top, right, bottom = map(int, re.findall(r"\d+", app.attribute(button, "bounds")))
        app.adb("shell", "input", "swipe", str((left + right) // 2), str((top + bottom) // 2), str(left - 500), str(bottom + 200), "600")
        app.wait_until(lambda: int(re.findall(r"\d+", app.attribute(button, "bounds"))[0]) < left - 300, "the button to be dragged")
        self.assertEqual("nothing yet", app.copied_text())
        app.tap(button)
        app.wait_until(lambda: app.copied_text().startswith("KitchenLab "), "the logs to be copied")
        self.assertNotIn("Couldn't read the logs", app.copied_text())
        # What is below it still works.
        app.tap("section_recipes")
        app.wait_for("btn_manage_tags")

    def test_recipe_is_shared_from_another_app(self):
        app = self.app
        def recipe(title: str) -> str:
            return f"# {title}\nservings: 4\n## Ingredients\n- Beans | 500 g | main\n## Steps\n1. Boil | Boil 'em in {{1.5 l}} of water."

        app.start_fresh()
        app.adb("shell", "am", "force-stop", app.package)
        app.share(recipe("First").replace("| main", ""))
        app.wait_for("problem_count", seconds=20)
        self.assertEqual("First", app.text("preview_title"))
        # The corrected recipe takes its place, also after the app was ended.
        app.leave_until_process_death()
        app.share(recipe("Second"))
        app.wait_until(lambda: app.is_shown("preview_title") and app.text("preview_title") == "Second", "the second recipe")
        self.assertFalse(app.is_shown("problem_count"))
        app.tap("btn_continue_in_editor")
        app.expect_text("input_recipe_title", "Second")
        app.replace_text("input_recipe_title", "Edited")

        # Another one opens on top of the recipe being edited, even from the other section and twice in a row.
        app.share(recipe("Third"))
        app.wait_for("preview_title")
        self.assertEqual("Third", app.text("preview_title"))
        app.share(recipe("Third"))
        app.wait_for("preview_title")
        app.tap("btn_continue_in_editor")
        app.expect_text("input_recipe_title", "Third")
        app.return_after_process_death()
        app.expect_text("input_recipe_title", "Third")
        app.tap("btn_save_recipe")
        app.expect_text("input_recipe_title", "Edited")
        app.tap("btn_save_recipe")
        app.wait_for("recipe_card")

        app.tap("section_dough")
        app.tap(NAPOLETANA)
        app.wait_for("result_total_dough_weight")
        app.share("Just a message")
        app.wait_for("error_paste")
        app.adb("shell", "input", "keyevent", "KEYCODE_BACK")
        app.wait_for("recipe_card")
        # There is only one copy of the app.
        activities = app.adb("shell", "dumpsys", "activity", "activities")
        self.assertEqual(1, len(set(re.findall(r"Hist +#\d+: ActivityRecord\{(\S+) .*?MainActivity", activities))))

    def test_problems_are_corrected_in_english(self):
        self.check_corrections("en-US", """# Bean stew
## Ingredients
- Beans | 500 g
- Oil | 2 glugs
## Steps
1. Boil | Boil {1.5 l of water.""", """# Bean stew
servings: 4
## Ingredients
- Beans | 500 g | main
- Oil | 2 tbsp
## Steps
1. Boil | Boil {1.5 l} of water.""", title="Bean stew", main="Beans", oil="2 tbsp", step="Boil 1.5 l of water.", message=["Line 4", "- Oil | 2 glugs", "Line 6", "{1.5 l of water"])

    def test_problems_are_corrected_in_polish(self):
        self.check_corrections("pl-PL", """# Gulasz z fasoli
## Ingredients
- Fasola | 500 g
- Oliwa | 2 chlusty
## Steps
1. Ugotuj | Zagotuj {1,5 l wody.""", """# Gulasz z fasoli
servings: 4
## Ingredients
- Fasola | 500 g | main
- Oliwa | 2 tbsp
## Steps
1. Ugotuj | Zagotuj {1,5 l} wody.""", title="Gulasz z fasoli", main="Fasola", oil="2 łyżki", step="Zagotuj 1,5 l wody.",
                               message=["Linia 4", "- Oliwa | 2 chlusty", "Linia 6", "{1,5 l wody"])

    def check_corrections(self, locale: str, wrong: str, corrected: str, title: str, main: str, oil: str, step: str, message: list[str]):
        """Takes the problems of an invented recipe back to the chat, and pastes the corrected one."""
        app = self.app
        app.start_fresh(locale)
        app.tap("section_recipes")
        app.copy(wrong)
        app.tap("btn_add_recipe")
        app.wait_for("menu_create_from_clipboard")
        app.tap("menu_create_from_clipboard")
        app.tap("btn_paste_recipe")
        app.wait_for("problem_count")
        count = app.text("problem_count")
        self.assertIn("4", count)

        app.tap("btn_copy_problems")
        app.wait_until(lambda: title not in app.copied_text() and "KitchenLab" in app.copied_text(), "the problems to be copied")
        copied = app.copied_text()
        for part in message:
            self.assertIn(part, copied)
        self.assertEqual(4, sum(line.startswith("- ") for line in copied.splitlines()))
        # The list of problems isn't a recipe, so the preview stays.
        app.tap("btn_paste_recipe")
        app.scroll_in("preview_content", "error_paste")
        app.scroll_in("preview_content", "preview_title")
        self.assertEqual(title, app.text("preview_title"))

        app.leave_until_process_death()
        app.copy(corrected)
        app.come_back()
        app.wait_for("preview_content")
        app.scroll_in("preview_content", "problem_count")
        self.assertEqual(count, app.text("problem_count"))
        app.scroll_in("preview_content", "btn_paste_recipe")
        app.tap("btn_paste_recipe")
        app.wait_until_gone("problem_count")
        self.assertFalse(app.is_shown("error_paste"))
        app.return_after_process_death()
        app.wait_for("preview_title")
        self.assertEqual([title, "4", main], [app.text(tag) for tag in ("preview_title", "preview_servings", "preview_main")])
        app.scroll_in("preview_content", "preview_ingredient_1_amount")
        self.assertEqual(oil, app.text("preview_ingredient_1_amount"))
        app.scroll_in("preview_content", "recipe_step_1_text")
        self.assertEqual(step, app.text("recipe_step_1_text"))

        # Going back leads to the editor, which still waits.
        app.adb("shell", "input", "keyevent", "KEYCODE_BACK")
        app.tap("btn_paste_recipe")
        app.tap("btn_continue_in_editor")
        app.expect_text("input_recipe_title", title)
        self.assertFalse(app.is_shown("unclear_count"))
        app.tap("btn_save_recipe")
        app.expect_text("recipe_title", title)

    def test_recipe_is_changed_with_gemini_in_english(self):
        self.check_change("en-US", """# Barley with squash
servings: 4
description: Creamy barley.
tags: dinner, vegetarian
## Ingredients
- Barley | 500 g | rinsed | main
- Squash | 1.5 kg
- Butter | 2 tbsp
## Steps
1. Roast | Roast the squash for 30 min.
2. Cook | Pour in {1.3 l} of stock.""", new=("Mushrooms", "Fry | Fry the mushrooms."), before=["Before: Barley with squash", "Before: 2 tbsp"], removed_tag="Vegetarian")

    def test_recipe_is_changed_with_gemini_in_polish(self):
        self.check_change("pl-PL", """# Pęczak z dynią
servings: 4
description: Kremowy pęczak.
tags: dinner, vegetarian
## Ingredients
- Pęczak | 500 g | przepłukany | main
- Dynia | 1.5 kg
- Masło | 2 tbsp
## Steps
1. Upiecz | Piecz dynię przez 30 min.
2. Ugotuj | Wlej {1,3 l} bulionu.""", new=("Pieczarki", "Usmaż | Smaż pieczarki."), before=["Wcześniej: Pęczak z dynią", "Wcześniej: 2 łyżki"], removed_tag="Wegetariańskie")

    def check_change(self, locale: str, text: str, new: tuple[str, str], before: list[str], removed_tag: str):
        """Changes a saved recipe the way Gemini would, from the prompt that the app copies."""
        app = self.app
        title = text.splitlines()[0].removeprefix("# ")
        app.start_fresh(locale)
        app.tap("section_recipes")
        app.copy(text)
        app.tap("btn_add_recipe")
        app.wait_for("menu_create_from_clipboard")
        app.tap("menu_create_from_clipboard")
        app.tap("btn_paste_recipe")
        app.wait_for("preview_title")
        self.assertFalse(app.is_shown("changes_card"), "A new recipe has nothing to compare")
        app.tap("btn_continue_in_editor")
        app.wait_for("editor_list")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        app.tap("btn_change_with_gemini")
        app.expect_text("gemini_recipe_title", title)
        app.tap("btn_copy_prompt")
        app.wait_until(lambda: title in app.copied_text(), "the prompt to be copied")
        # The prompt explains the format, but it holds the recipe, so only its last block is the answer.
        written = app.copied_text().split("```")[-2].strip()

        ingredient, step = new
        lines = written.splitlines()
        squash = next(index for index, line in enumerate(lines) if "1.5 kg" in line)
        lines[squash] = f"- {ingredient} | 1 kg"
        lines[squash + 1] = lines[squash + 1].replace("2 tbsp", "3 tbsp")
        roast = next(index for index, line in enumerate(lines) if line.startswith("1. "))
        lines[roast] = f"1. {step}"
        lines[0] = f"# {ingredient}"
        answer = "\n".join(lines).replace("tags: dinner, vegetarian", "tags: dinner, mushrooms")

        app.leave_until_process_death()
        app.copy(answer)
        app.come_back()
        app.tap("btn_paste_recipe")
        app.wait_for("changes_card")
        self.assertIn(removed_tag, app.text("changes_tags_removed"))
        for tag, count in (("changes_changed", "1"), ("changes_added", "2"), ("changes_removed", "2")):
            self.assertIn(count, app.text(tag))
        app.return_after_process_death()
        app.wait_for("changes_card")
        app.scroll_in("preview_content", "preview_title_before")
        self.assertEqual(before[0], app.text("preview_title_before"))
        app.scroll_in("preview_content", "preview_ingredient_2_change_before")
        self.assertEqual(before[1], app.text("preview_ingredient_2_change_before"))
        self.assertFalse(app.is_shown("preview_ingredient_0_change"))
        app.scroll_in("preview_content", "preview_removed_ingredient_0")
        app.scroll_in("preview_content", "preview_step_1_change")
        app.scroll_in("preview_content", "preview_removed_step_0_change")

        app.tap("btn_continue_in_editor")
        app.expect_text("input_recipe_title", ingredient)
        app.tap("btn_save_recipe")
        app.expect_text("recipe_heading", ingredient)
        app.wait_for("recipe_tag_mushrooms")
        self.assertFalse(app.is_shown("recipe_tag_vegetarian"))
        app.tap("btn_back")
        app.expect_text("recipe_title", ingredient)

    def check_planning(self, stock: str, scaled: dict[str, str]):
        """Plans the open recipe from 800 g, ticks two ingredients and finishes it. Ends on the recipe, which hasn't changed."""
        app = self.app
        app.wait_for("btn_plan_recipe")
        # The squash, the garlic and the step with the stock.
        tags = ("recipe_ingredient_1_amount", "recipe_ingredient_4_amount", "recipe_step_1_text")

        def texts() -> list[str]:
            found = []
            for tag in tags:
                app.scroll_in("recipe_content", tag)
                found.append(app.text(tag))
            app.scroll_in("recipe_content", "recipe_heading")
            return found

        original = texts()
        self.assertEqual(stock, original[-1])
        self.assertFalse(app.is_shown("size_main"), "A recipe is a template, so its size is chosen while planning")
        self.assertEqual("false", app.attribute("recipe_ingredient_0", "checkable"), "Only planned recipes have something to tick")
        app.scroll_in("recipe_content", "btn_share_list")
        self.assertEqual("Pearl barley – 500 g", app.shared_lines()[0])
        app.scroll_in("recipe_content", "recipe_heading")

        app.tap("btn_plan_recipe")
        app.expect_text("size_main_value", "500 g")
        app.tap("size_servings_plus")
        app.expect_text("size_servings_value", "9")
        app.tap("btn_original_size")
        app.wait_until_gone("btn_original_size")
        app.expect_text("size_servings_value", "8")
        app.tap("size_main_value")
        app.replace_text("input_size", "800")
        app.tap("btn_set_size")
        app.expect_text("size_main_value", "800 g")
        app.expect_text("size_servings_value", scaled["servings"])
        app.expect_text("recipe_factor", scaled["factor"])
        app.expect_text("stepper_plan_hour_value", "19:00")
        app.tap("stepper_plan_hour_minus")
        app.expect_text("stepper_plan_hour_value", "18:30")
        app.tap("stepper_plan_day_minus")
        app.tap("stepper_plan_day_minus")
        app.wait_for("plan_warning")
        self.assertEqual("false", app.attribute("btn_confirm_plan", "enabled"))
        for _ in range(3):
            app.tap("stepper_plan_day_plus")
        app.wait_until_gone("plan_warning")
        day = app.text("stepper_plan_day_value")
        app.return_after_process_death()
        app.expect_text("size_main_value", "800 g")
        app.expect_text("stepper_plan_day_value", day)
        app.tap("btn_confirm_plan")

        app.wait_for("btn_finish_planned")
        time = f"{day}, 18:30"
        app.expect_text("planned_time", time)
        app.expect_text("planned_progress", scaled["progress"].format(0))
        self.assertEqual([scaled["squash"], scaled["garlic"], scaled["stock"]], texts())
        for index, count in ((0, 1), (1, 2)):
            app.scroll_in("recipe_content", f"recipe_ingredient_{index}")
            app.tap(f"recipe_ingredient_{index}")
            app.wait_until(lambda: app.attribute(f"recipe_ingredient_{index}", "checked") == "true", f"ingredient {index} to be ticked")
            app.scroll_in("recipe_content", "recipe_heading")
            app.expect_text("planned_progress", scaled["progress"].format(count))

        # Only what isn't ready yet is shared, in the planned size and without the section heading.
        app.scroll_in("recipe_content", "btn_share_list")
        shared = app.shared_lines()
        self.assertEqual(7, len(shared), shared)
        self.assertEqual("Cream – 320 ml", shared[0])
        self.assertTrue(shared[2].startswith(f"Garlic – {scaled['garlic']} ("), shared[2])
        self.assertEqual("Thyme – a few sprigs", shared[-1])
        app.scroll_in("recipe_content", "recipe_heading")

        # Planning leads to its tab, although the app ended in the meantime. The chosen tab survives the same.
        app.tap("btn_back")
        app.wait_for("planned_recipe_card")
        app.expect_text("recipe_tab_planned_count", "1")
        self.assertFalse(app.is_shown("btn_add_recipe"))
        app.tap("recipe_tab_recipes")
        app.wait_for("recipe_card")
        app.wait_for("btn_add_recipe")
        app.return_after_process_death()
        app.wait_for("recipe_card")
        self.assertFalse(app.is_shown("planned_recipe_card"))

        app.restart()
        app.tap("section_recipes")
        app.expect_text("planned_time", time)
        app.type("recipe_search_bar", "sushi")
        app.wait_for("recipes_no_results")
        app.replace_text("recipe_search_bar", "barley")
        app.wait_for("planned_recipe_card")
        app.expect_text("recipe_tab_recipes_count", "1")
        app.tap("recipe_search_bar_clear")
        app.expect_text("planned_progress", scaled["progress"].format(2))
        app.tap("planned_recipe_card")
        app.expect_text("size_main_value", "800 g")
        self.assertEqual("true", app.attribute("recipe_ingredient_0", "checked"))

        # Another size is saved, and the ticks stay.
        app.tap("size_main_plus")
        app.expect_text("size_main_value", "850 g")
        app.expect_text("planned_progress", scaled["progress"].format(2))
        app.tap("btn_back")
        app.tap("planned_recipe_card")
        app.expect_text("size_main_value", "850 g")
        app.scroll_in("recipe_content", "btn_clear_ticks")
        app.tap("btn_clear_ticks")
        app.wait_until_gone("btn_clear_ticks")
        app.scroll_in("recipe_content", "recipe_heading")
        app.expect_text("planned_progress", scaled["progress"].format(0))

        self.finish("btn_finish_planned", rating=4, note="More sage")
        app.wait_for("recipe_card")
        self.assertFalse(app.is_shown("planned_recipe_card"))
        app.tap("recipe_card")
        app.wait_for("btn_plan_recipe")
        self.assertEqual(original, texts())

    def finish(self, button: str, rating: int, note: str):
        """Finishes what is open with a result, which is still there after a stray swipe and after Android ends the app."""
        app = self.app
        app.tap(button)
        app.wait_for("btn_confirm_finish")
        app.tap(f"rating_{rating}")
        app.type("input_result_note", note)
        app.back_until(button)
        app.tap(button)

        def expect_result():
            app.expect_text("input_result_note", note)
            app.wait_until(lambda: app.attribute(f"rating_{rating}", "checked") == "true", f"{rating} stars")

        expect_result()
        app.return_after_process_death()
        expect_result()
        app.tap("btn_confirm_finish")
        app.wait_until_gone("btn_confirm_finish")

    def fill(self, tag: str, text: str):
        self.find(tag)
        # The keyboard may still be sliding up, and cover the field after it was found.
        if not self.stays_shown(tag):
            self.find(tag)
        self.app.type(tag, text)

    def stays_shown(self, tag: str) -> bool:
        for _ in range(3):
            if not self.app.is_shown(tag):
                return False
            time.sleep(0.2)
        return True

    def press(self, tag: str):
        self.find(tag)
        self.app.tap(tag)

    def find(self, tag: str):
        self.app.scroll_in("editor_list", tag)

    def add_ingredient(self, name: str, amount: str, to: str = "", unit: str = "gram", note: str = ""):
        app = self.app
        self.press("btn_add_ingredient")
        self.fill("input_ingredient_name", name)
        self.fill("input_from", amount)
        if to:
            self.fill("input_to", to)
        if unit != "gram":
            self.press("input_unit")
            app.tap(f"unit_{unit}")
        if note:
            self.fill("input_note", note)

    def add_step(self, title: str, text: str):
        app = self.app
        self.press("btn_add_step")
        self.fill("input_step_title", title)
        self.fill("input_step_text", text)

    def test_napoletana_plan_survives_restart(self):
        app = self.app
        app.start_fresh()
        app.tap(NAPOLETANA)
        app.expect_text("result_total_dough_weight", "1,040 g")
        app.tap("stepper_ball_count_plus")
        app.expect_text("result_total_dough_weight", "1,300 g")
        app.expect_text("result_batch", "5 balls × 260 g")
        app.tap("hydration_preset_68")
        app.expect_text("hydration_value", "68%")

        self.save_plan("Friday Napoletana")
        app.expect_text("plan_batch", "5 balls × 260 g")
        app.tap("tab_dough")
        app.wait_for("ingredient_flour")
        app.tap("tab_toppings")
        # Five pizzas leave no room for the shopping list.
        app.scroll_to("ingredient_tomatoes")
        self.assertEqual("false", app.attribute("ingredient_tomatoes", "checkable"), "Only bakes have something to tick")
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        app.tap("tab_toppings")
        for ingredient in ("ingredient_tomatoes", "ingredient_basil"):
            app.scroll_to(ingredient)
            app.tap(ingredient)
            app.wait_until(lambda: app.attribute(ingredient, "checked") == "true", f"{ingredient} to be checked")

        app.restart()
        app.expect_text("saved_plan_summary", "5 balls · 68%")
        app.expect_text("saved_plan_progress", "2/3 prepped")
        app.tap("active_plan_card")
        app.expect_text("plan_title", "Friday Napoletana")
        app.tap("tab_toppings")
        app.scroll_to("ingredient_basil")
        checked = {name: app.attribute(f"ingredient_{name}", "checked") for name in ("tomatoes", "fior_di_latte", "basil")}
        self.assertEqual({"tomatoes": "true", "fior_di_latte": "false", "basil": "true"}, checked)

    def test_each_pizza_has_its_own_toppings(self):
        app = self.app
        app.start_fresh()
        app.tap(NAPOLETANA)
        self.save_plan("Party")
        self.assertFalse(app.is_shown("ingredient_flour"), "Essentials aren't on the shopping list")
        self.assertEqual(["San Marzano tomatoes – 300 g", "Fior di latte – 320 g", "Fresh basil – 8 g"], app.shared_lines())
        app.tap("portion_1")
        app.tap("topping_set_diavola")
        app.wait_until_gone("topping_set_diavola")
        app.scroll_to("ingredient_spicy_salami")

        # A pizza of the user's own, which other plans can use too.
        app.tap("portion_2")
        app.tap("btn_create_toppings")
        app.type("input_toppings_name", "Funghi")
        # Typing in the next field before this one is drawn would undo it.
        app.expect_text("input_toppings_name", "Funghi")
        app.type("topping_0_name", "Porcini")
        app.type("topping_0_grams", "45")
        app.tap("btn_save_toppings")
        app.wait_until_gone("btn_save_toppings")
        app.scroll_to("ingredient_custom")

        # The bake gets a copy, so its pizzas can change without the plan's.
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        app.tap("tab_toppings")
        app.tap("portion_1")
        app.tap("topping_set_margherita")
        app.wait_until_gone("topping_set_margherita")
        app.scroll_to("btn_add_topping")
        self.assertFalse(app.is_shown("ingredient_spicy_salami"))
        app.tap("ingredient_tomatoes")
        app.wait_until(lambda: app.attribute("ingredient_tomatoes", "checked") == "true", "the tomatoes to be ticked")
        shared = app.shared_lines()
        self.assertFalse([line for line in shared if line.startswith("San Marzano")], "What is bought isn't shared")
        self.assertIn("Porcini – 45 g", shared)
        app.scroll_to("btn_finish_bake")
        app.tap("btn_finish_bake")
        app.tap("btn_confirm_finish")
        app.tap("saved_plan_card")
        app.scroll_to("ingredient_spicy_salami")
        app.tap("btn_back")
        app.tap("home_tab_create")

        app.tap(TEGLIA)
        self.save_plan("Teglia")
        app.tap("portion_0")
        app.tap("topping_set_own")
        app.wait_until_gone("topping_set_own")
        app.scroll_to("ingredient_custom")

    def test_teglia_scales_with_pan_dimensions(self):
        app = self.app
        app.start_fresh()
        app.tap(TEGLIA)
        app.expect_text("pan_0_length_value", "40 cm")
        app.expect_text("pan_0_width_value", "30 cm")
        app.expect_text("result_total_dough_weight", "720 g")
        app.tap("pan_0_length_plus")
        app.expect_text("pan_0_length_value", "41 cm")
        app.expect_text("result_total_dough_weight", "738 g")
        app.tap("pan_0_length_minus")

        app.tap("btn_add_pan")
        app.tap("pan_1_round")
        app.expect_text("pan_1_diameter_value", "32 cm")
        app.expect_text("pan_1_dough_grams", "483 g")
        app.expect_text("result_total_dough_weight", "1,203 g")
        app.expect_text("result_batch", "2 pans")

    def test_focaccia_plan_at_full_hydration_survives_restart(self):
        app = self.app
        app.start_fresh()
        app.tap(FOCACCIA)
        app.expect_text("result_total_dough_weight", "960 g")
        app.expect_text("hydration_value", "80%")
        app.tap("hydration_preset_100")
        app.expect_text("hydration_value", "100%")
        app.expect_text("result_total_dough_weight", "960 g")

        self.save_plan("Friday focaccia")
        app.expect_text("plan_batch", "1 pan")
        app.wait_for("ingredient_rosemary")

        app.restart()
        app.expect_text("saved_plan_summary", "1 pan · 100%")
        self.assertFalse(app.is_shown("saved_plan_progress"), "Only bakes show what is prepped")
        app.tap("saved_plan_card")
        app.expect_text("plan_title", "Friday focaccia")

    def test_live_timer_shows_on_home_and_as_live_update(self):
        app = self.app
        app.start_fresh()
        app.tap(NAPOLETANA)
        self.save_plan("Timer test")
        self.assertFalse(app.is_shown("btn_start_live_timer"), "A saved plan has no timer until it is baked")
        # The suggested bake time leaves the dough's 24 hours free. A day earlier, preparation is under way.
        app.tap("btn_start_baking")
        app.tap("stepper_bake_day_minus")
        app.wait_for("bake_schedule_warning")
        app.tap("btn_confirm_baking")

        app.tap("btn_start_live_timer")
        app.tap(ALLOW_BUTTON)
        app.wait_for("btn_stop_live_timer")
        app.wait_until(lambda: "PROMOTED_ONGOING" in app.notifications(), "the Live Update")
        self.assertIn("MetricStyle", app.notifications())

        app.tap("btn_back")
        app.wait_for("home_active_fermentation_card")
        stages = {"Knead the dough", "First rise", "In the fridge", "Shape the balls", "Final rise"}
        self.assertIn(app.text("metric_stage"), stages)
        self.assertRegex(app.text("metric_remaining"), r"^\d+ (h|min)( \d+ min)?$")
        self.assertRegex(app.text("metric_target_temperature"), r"^(4°C|24°C|–)$")

        app.tap("home_active_fermentation_card")
        app.expect_text("plan_title", "Timer test")
        app.tap("btn_stop_live_timer")
        app.wait_for("btn_start_live_timer")
        app.wait_until(lambda: "PROMOTED_ONGOING" not in app.notifications(), "the Live Update to go away")
        app.tap("btn_back")
        app.wait_for("active_plan_card")
        self.assertFalse(app.is_shown("home_active_fermentation_card"))

    def test_saved_plan_can_be_baked_again(self):
        app = self.app
        app.start_fresh()
        app.tap(TEGLIA)
        self.save_plan("Sunday teglia")
        app.expect_text("plan_duration", "Takes 24 h from start to baking")
        app.tap("btn_start_baking")
        app.expect_text("stepper_bake_hour_value", "19:00")
        # Moving the start moves the bake time with it.
        app.tap("stepper_start_hour_plus")
        app.expect_text("stepper_bake_hour_value", "19:30")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_start_live_timer")

        # One started by mistake is deleted, and the plan stays.
        app.tap("btn_delete_plan")
        app.tap("btn_cancel")
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.tap("saved_plan_card")
        app.tap("btn_start_baking")
        app.tap("stepper_start_hour_plus")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_start_live_timer")

        app.restart()
        app.wait_for("active_plan_card")
        self.assertRegex(app.text("active_plan_bake_time"), r"^Bake \w+ \d+ \w+, 19:30$")
        app.expect_text("saved_plan_progress", "0/3 prepped")
        app.tap("home_tab_plans")
        app.wait_for("saved_plan_card")
        self.assertFalse(app.is_shown("active_plan_card"))

        # A search covers all tabs.
        app.tap("home_tab_create")
        app.type("home_search_bar", "sunday")
        app.wait_for("home_results_in_other_tabs")
        app.expect_text("home_tab_baking_count", "1")
        app.expect_text("home_tab_plans_count", "1")
        app.tap("home_search_bar_clear")
        app.wait_for(TEGLIA)

        app.tap("home_tab_baking")
        app.wait_for("active_plan_card")
        app.tap("active_plan_card")
        app.wait_for("timeline")
        self.finish("btn_finish_bake", rating=5, note="Bake it longer")
        # Finishing the bake leads home, where the plan is still saved with all its inputs.
        app.wait_for("saved_plan_card")
        self.assertFalse(app.is_shown("active_plan_card"))
        app.tap("saved_plan_card")
        app.expect_text("plan_title", "Sunday teglia")
        # The note written after one bake shows on the plan and on the next bake, and leads to the archive.
        app.expect_text("last_result_note", "Bake it longer")
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_start_live_timer")
        app.expect_text("last_result_note", "Bake it longer")
        app.wait_for("last_result_rating")
        app.tap("last_result")
        app.expect_text("result_note", "Bake it longer")
        self.assertFalse(app.is_shown("last_result"))
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.wait_for("btn_finish_bake")
        app.wait_until_gone("last_result")

    def test_finished_bake_is_kept_in_the_archive_in_english(self):
        self.check_bake_archive("en-US", title="Sunday teglia", summary="1 pan · 80%", note="Bake it longer", query="LONGER", changed="Less yeast")

    def test_finished_bake_is_kept_in_the_archive_in_polish(self):
        self.check_bake_archive("pl-PL", title="Niedzielna teglia", summary="1 blacha · 80%", note="Piec dłużej", query="dluzej", changed="Mniej drożdży")

    def check_bake_archive(self, locale: str, title: str, summary: str, note: str, query: str, changed: str):
        app = self.app
        app.start_fresh(locale)
        app.tap("btn_open_archive")
        app.wait_for("archive_empty")
        app.tap("btn_back")
        app.tap(TEGLIA)
        self.save_plan(title)
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")
        self.finish("btn_finish_bake", rating=4, note=note)

        app.tap("btn_open_archive")
        app.expect_text("archive_title", title)
        app.expect_text("archive_summary", summary)
        app.expect_text("archive_note", note)
        app.wait_for("archive_rating")
        # Finished long before its planned time, so it shows today.
        date = app.text("archive_date")
        self.assertRegex(date, r"^\w+\.? \d+ \w+ \d{4}$")
        app.type("archive_search_bar", "sushi")
        app.wait_for("archive_no_results")
        app.tap("archive_search_bar_clear")
        app.type("archive_search_bar", query)
        app.tap("archive_card")

        # Everything can be read, but only the result can be changed.
        app.expect_text("plan_title", title)
        app.expect_text("plan_baked_on", date)
        app.expect_text("result_note", note)
        for tag in ("btn_finish_bake", "btn_start_baking", "btn_start_live_timer", "btn_add_topping", "fab_ask_assistant"):
            self.assertFalse(app.is_shown(tag), f"{tag} in the archive")
        app.scroll_to("ingredient_tomatoes")
        self.assertEqual("false", app.attribute("ingredient_tomatoes", "checkable"))
        app.tap("tab_dough")
        app.wait_for("ingredient_flour")
        app.tap("tab_timeline")
        app.wait_for("timeline")
        app.tap("btn_edit_result")
        app.expect_text("input_result_note", note)
        app.wait_until(lambda: app.attribute("rating_4", "checked") == "true", "the saved rating")
        app.replace_text("input_result_note", changed)
        app.tap("btn_save_result")
        app.expect_text("result_note", changed)

        app.restart()
        app.tap("btn_open_archive")
        app.expect_text("archive_note", changed)
        app.return_after_process_death()
        app.expect_text("archive_note", changed)

        # It is baked again, and leads back to the archive.
        app.tap("archive_card")
        app.tap("btn_bake_again")
        app.wait_for("btn_confirm_baking")
        self.assertFalse(app.is_shown("changed_since"), "Nothing has changed")
        app.return_after_process_death()
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        app.expect_text("plan_title", title)
        app.expect_text("last_result_note", changed)
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.wait_for("archive_card")
        app.tap("btn_back")

        # Once its plan has changed, it leads there, and is still baked as it was then after the plan was deleted.
        app.tap("home_tab_plans")
        app.tap("saved_plan_card")
        app.tap("portion_0")
        app.tap("topping_set_diavola")
        app.wait_until_gone("topping_set_diavola")
        app.tap("btn_back")
        app.tap("btn_open_archive")
        app.tap("archive_card")
        app.tap("btn_bake_again")
        app.tap("changed_since")
        app.wait_for("btn_start_baking")
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.tap("btn_bake_again")
        app.wait_for("btn_confirm_baking")
        self.assertFalse(app.is_shown("changed_since"), "The plan is gone")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        app.tap("tab_toppings")
        app.scroll_to("ingredient_tomatoes")
        self.assertFalse(app.is_shown("ingredient_spicy_salami"), "The toppings of the changed plan")
        app.scroll_to("btn_finish_bake")
        app.tap("btn_back")

        app.tap("archive_card")
        app.tap("btn_delete_plan")
        app.tap("btn_cancel")
        app.expect_text("result_note", changed)
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.wait_for("archive_empty")
        app.tap("btn_back")
        app.tap("home_tab_baking")
        app.wait_for("active_plan_card")

    def test_planned_recipe_is_cooked_step_by_step_in_english(self):
        self.check_cooking("en-US", progress="Step {} of 3", stock="Bring 2.4 l of stock to a boil.")

    def test_planned_recipe_is_cooked_step_by_step_in_polish(self):
        self.check_cooking("pl-PL", progress="Krok {} z 3", stock="Bring 2,4 l of stock to a boil.")

    def check_timers(self):
        """On a step that says 20 min and 6 seconds."""
        app = self.app
        app.tap("cooking_step_2_time_0")
        app.tap(ALLOW_BUTTON)
        app.expect_text("timer_1_title", "Barley")
        app.tap("cooking_step_2_time_1")
        app.wait_until(lambda: "ringing_timer" in app.notifications(), "the short timer to ring", seconds=15)
        self.assertIn("isForeground=true", app.adb("shell", "dumpsys", "activity", "services", app.package))
        self.assertFalse(any(c.isdigit() for c in app.text("timer_2_remaining")))
        app.tap("timer_2_add_minute")
        app.wait_until(lambda: "ringing_timer" not in app.notifications(), "the ringing to end")
        self.assertRegex(app.text("timer_2_remaining"), r"^(1:00|0:5\d)$")
        app.tap("timer_2_stop")
        app.wait_until_gone("timer_2_remaining")

        app.tap("btn_own_timer")
        app.tap("own_timer_preset_5")
        app.tap("own_timer_plus")
        app.tap("btn_start_own_timer")
        app.wait_until_gone("btn_start_own_timer")
        app.tap("btn_next_step")
        app.wait_for("cooking_step_3_text")
        self.assertRegex(app.text("timer_1_remaining"), r"^19:\d\d$")
        self.assertRegex(app.text("timer_2_remaining"), r"^5:\d\d$")
        app.tap("btn_previous_step")
        app.wait_for("cooking_step_2_text")

    def check_cooking(self, locale: str, progress: str, stock: str):
        """The step is still the same after going back and after both ways the app can end."""
        app = self.app
        app.start_fresh(locale)
        app.share("# Orzotto\nservings: 8\n## Ingredients\n- Barley | 500 g | main\n- Stock | 1.5 l\n## Steps\n"
                  "1. Stock | Bring {1.5 l} of stock to a boil.\n2. Barley | Cook it for 20 min, then fry it for 6 seconds.\n### To serve\n3. Thyme | Add it.")
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        app.wait_for("btn_plan_recipe")
        self.assertFalse(app.is_shown("btn_cook"), "Only a planned recipe can be cooked")
        app.tap("btn_plan_recipe")
        app.tap("size_main_value")
        app.replace_text("input_size", "800")
        app.tap("btn_set_size")
        app.expect_text("size_main_value", "800 g")
        app.tap("btn_confirm_plan")

        def expect_step(number: int, tag: str = "cooking_step_{}_text"):
            app.expect_text("cooking_progress", progress.format(number))
            app.wait_for(tag.format(number))

        app.wait_for("btn_cook")
        app.tap("btn_cook")
        expect_step(1)
        app.expect_text("cooking_step_1_text", stock)
        self.assertEqual("false", app.attribute("btn_previous_step", "enabled"))
        self.assertFalse(app.is_shown("cooking_section_1"))
        self.assertIn("KEEP_SCREEN_ON", app.adb("shell", "dumpsys", "window", "windows"))

        app.tap("btn_cooking_ingredients")
        app.expect_text("recipe_ingredient_1_amount", "2.4 l" if locale == "en-US" else "2,4 l")
        self.assertEqual("false", app.attribute("recipe_ingredient_0", "checkable"))
        app.back_until("btn_next_step")

        app.tap("btn_next_step")
        expect_step(2)
        self.check_timers()
        app.tap("btn_back")
        app.wait_for("btn_finish_planned")
        app.wait_for("btn_cook")
        app.tap("btn_cook")
        expect_step(2)
        app.return_after_process_death()
        expect_step(2)
        app.swipe_sideways("next")
        expect_step(3)
        app.expect_text("cooking_section_3", "To serve")
        app.wait_for("btn_finish_cooking")
        app.tap("btn_previous_step")
        expect_step(2)
        app.tap("btn_next_step")
        expect_step(3)

        app.restart()
        app.tap("section_recipes")
        app.tap("planned_recipe_card")
        app.wait_for("btn_cook")
        app.tap("btn_cook")
        expect_step(3)
        self.assertRegex(app.text("timer_1_remaining"), r"^1\d:\d\d$", "It goes on after the app was closed")
        self.finish("btn_finish_cooking", rating=4, note="More sage")
        # The planned recipe closes together with its steps, and its timers end.
        app.wait_for("recipe_card")
        app.wait_until(lambda: "cooking_timer" not in app.notifications(), "the timers to end")
        self.assertFalse(app.is_shown("btn_finish_planned"))
        app.tap("btn_open_recipe_archive")
        app.expect_text("archive_note", "More sage")
        app.tap("archive_card")
        app.expect_text("recipe_heading", "Orzotto")
        self.assertFalse(app.is_shown("btn_cook"), "Cook in the archive")

    def test_finished_recipe_is_kept_in_the_archive_in_english(self):
        self.check_recipe_archive("en-US", size="Barley 800 g · about 13 servings", unscaled="Barley 500 g · 8 servings", stock="2.4 l")

    def test_finished_recipe_is_kept_in_the_archive_in_polish(self):
        self.check_recipe_archive("pl-PL", size="Barley 800 g · ok. 13 porcji", unscaled="Barley 500 g · 8 porcji", stock="2,4 l")

    def check_recipe_archive(self, locale: str, size: str, unscaled: str, stock: str):
        """A finished recipe stays as it was made after the original was changed and deleted."""
        app = self.app
        app.start_fresh(locale)
        app.share("# Orzotto\nservings: 8\n## Ingredients\n- Barley | 500 g | main\n- Stock | 1.5 l\n## Steps\n1. Cook | Cook it slowly.")
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.wait_for("recipe_card")
        app.expect_text("recipe_summary", unscaled)
        app.tap("btn_open_recipe_archive")
        app.wait_for("archive_empty")
        app.tap("btn_back")
        app.tap("recipe_card")
        app.tap("btn_plan_recipe")
        app.tap("size_main_value")
        app.replace_text("input_size", "800")
        app.tap("btn_set_size")
        app.expect_text("size_main_value", "800 g")
        app.tap("btn_confirm_plan")
        app.scroll_in("recipe_content", "recipe_ingredient_0")
        app.tap("recipe_ingredient_0")
        app.wait_until(lambda: app.attribute("recipe_ingredient_0", "checked") == "true", "the barley to be ticked")
        self.finish("btn_finish_planned", rating=4, note="More sage")

        def expect_archived(note: str):
            """Opens it from the first screen of the section, and stays there."""
            app.tap("btn_open_recipe_archive")
            app.expect_text("archive_title", "Orzotto")
            app.expect_text("archive_summary", size)
            app.expect_text("archive_note", note)
            date = app.text("archive_date")
            app.tap("archive_card")
            app.expect_text("recipe_heading", "Orzotto")
            app.expect_text("recipe_cooked_on", date)
            app.expect_text("archived_size", size)
            app.expect_text("result_note", note)
            app.scroll_in("recipe_content", "recipe_ingredient_1")
            app.expect_text("recipe_ingredient_0_amount", "800 g")
            app.expect_text("recipe_ingredient_1_amount", stock)
            for tag in ("btn_finish_planned", "size_main", "size_servings", "btn_clear_ticks", "btn_share_list", "planned_progress"):
                self.assertFalse(app.is_shown(tag), f"{tag} in the archive")
            self.assertEqual("false", app.attribute("recipe_ingredient_0", "checkable"))

        app.wait_for("recipe_card")
        expect_archived("More sage")
        app.scroll_in("recipe_content", "btn_edit_result")
        app.tap("btn_edit_result")
        app.expect_text("input_result_note", "More sage")
        app.replace_text("input_result_note", "Less salt")
        app.tap("btn_save_result")
        app.expect_text("result_note", "Less salt")
        app.tap("btn_back")
        app.tap("btn_back")

        # The note shows on the recipe and the next time it is planned, and leads to the archive.
        app.tap("recipe_card")
        app.expect_text("last_result_note", "Less salt")
        app.tap("btn_plan_recipe")
        app.tap("btn_confirm_plan")
        app.wait_for("btn_finish_planned")
        app.expect_text("last_result_note", "Less salt")
        app.tap("last_result")
        app.expect_text("archived_size", size)
        self.assertFalse(app.is_shown("last_result"))
        app.tap("btn_back")
        app.wait_for("btn_finish_planned")
        app.tap("btn_delete_planned")
        app.tap("btn_confirm_delete")
        app.wait_for("recipe_card")

        app.tap("recipe_card")
        app.tap("btn_edit_recipe")
        app.replace_text("input_recipe_title", "Risotto")
        app.replace_text("input_servings", "2")
        app.tap("btn_save_recipe")
        app.expect_text("recipe_heading", "Risotto")
        app.tap("btn_back")
        expect_archived("Less salt")
        app.scroll_in("recipe_content", "btn_cook_again")
        app.tap("btn_cook_again")
        app.expect_text("size_main_value", "800 g")
        app.tap("changed_since")
        app.expect_text("recipe_heading", "Risotto")
        app.tap("btn_back")
        app.expect_text("recipe_heading", "Orzotto")
        app.tap("btn_back")
        app.tap("btn_back")
        app.tap("recipe_menu")
        app.tap("menu_delete")
        app.tap("btn_confirm_delete")
        app.wait_until_gone("recipe_card")

        app.restart()
        app.tap("section_recipes")
        expect_archived("Less salt")

        # It is cooked again as it was then, although its recipe is gone.
        app.scroll_in("recipe_content", "btn_cook_again")
        app.tap("btn_cook_again")
        app.expect_text("size_main_value", "800 g")
        self.assertFalse(app.is_shown("changed_since"), "The recipe is gone")
        app.return_after_process_death()
        app.tap("btn_confirm_plan")
        app.wait_for("btn_finish_planned")
        app.expect_text("recipe_heading", "Orzotto")
        app.expect_text("last_result_note", "Less salt")
        app.scroll_in("recipe_content", "recipe_ingredient_1")
        app.expect_text("recipe_ingredient_1_amount", stock)
        self.assertEqual("false", app.attribute("recipe_ingredient_0", "checked"))
        app.tap("btn_delete_planned")
        app.tap("btn_confirm_delete")
        app.tap("archive_card")
        app.tap("btn_delete_planned")
        app.tap("btn_cancel")
        app.tap("btn_delete_planned")
        app.tap("btn_confirm_delete")
        app.wait_for("archive_empty")

    def test_photo_of_a_bake_becomes_the_picture_of_its_plan_in_english(self):
        self.check_bake_photos("en-US")

    def test_photo_of_a_bake_becomes_the_picture_of_its_plan_in_polish(self):
        self.check_bake_photos("pl-PL")

    def check_bake_photos(self, locale: str):
        app = self.app
        app.start_fresh(locale)
        app.tap(TEGLIA)
        self.save_plan("Teglia")
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")

        def open_plan():
            app.tap("section_dough")
            app.tap("home_tab_plans")
            app.wait_for("saved_plan_card")

        def make():
            app.tap("btn_start_baking")
            app.tap("btn_confirm_baking")
            app.wait_for("btn_finish_bake")

        self.check_photos("section_dough", "btn_finish_bake", "btn_open_archive", open_plan, "saved_plan_card", "btn_start_baking", make)

    def test_photo_of_a_recipe_becomes_its_picture_in_english(self):
        self.check_recipe_photos("en-US")

    def test_photo_of_a_recipe_becomes_its_picture_in_polish(self):
        self.check_recipe_photos("pl-PL")

    def check_recipe_photos(self, locale: str):
        app = self.app
        app.start_fresh(locale)
        app.share("# Orzotto\nservings: 8\n## Ingredients\n- Barley | 500 g | main\n## Steps\n1. Cook | Cook it slowly.")
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")

        def open_recipes():
            app.tap("section_recipes")
            app.tap("recipe_tab_recipes")
            app.wait_for("recipe_card")

        def make():
            app.tap("btn_plan_recipe")
            app.tap("btn_confirm_plan")
            app.wait_for("btn_finish_planned")

        app.tap("recipe_card")
        make()
        self.check_photos("section_recipes", "btn_finish_planned", "btn_open_recipe_archive", open_recipes, "recipe_card", "btn_plan_recipe", make)

    def test_deleted_items_come_back_from_the_trash_in_english(self):
        self.check_trash("en-US", "For work")

    def test_deleted_items_come_back_from_the_trash_in_polish(self):
        self.check_trash("pl-PL", "Do pracy")

    def check_trash(self, locale: str, own_tag: str):
        """Deletes one item of each kind without a server, brings them back, and then empties the trash."""
        app = self.app
        app.add_pictures(MAGENTA, CYAN)
        self.addCleanup(app.remove_pictures, MAGENTA, CYAN)
        app.start_fresh(locale)

        def back_to(section: str):
            for _ in range(4):
                if app.is_shown(section):
                    break
                app.tap("btn_back")
                time.sleep(1)
            app.tap(section)

        def open_archived():
            back_to("section_recipes")
            app.tap("btn_open_recipe_archive")

        app.tap(TEGLIA)
        self.save_plan("Teglia")
        app.tap("btn_start_baking")
        app.tap("btn_confirm_baking")
        app.wait_for("btn_finish_bake")
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.tap("home_tab_plans")
        app.tap("saved_plan_card")
        app.tap("btn_delete_plan")
        app.tap("btn_confirm_delete")
        app.wait_for("section_dough")

        app.share(f"# Orzotto\nservings: 8\ntags: soup, {own_tag}\n## Ingredients\n- Barley | 500 g | main\n## Steps\n1. Cook | Cook it slowly.")
        app.wait_for("preview_content")
        app.tap("btn_continue_in_editor")
        app.tap("btn_save_recipe")
        app.tap("recipe_card")
        app.tap("btn_plan_recipe")
        app.tap("btn_confirm_plan")
        app.tap("btn_finish_planned")
        app.tap("btn_choose_photo")
        app.pick_photos(MAGENTA, CYAN)
        app.scroll_to("added_photo_2")
        app.tap("btn_confirm_finish")
        app.wait_until_gone("btn_confirm_finish")

        # A single photo, and then the dish it belongs to.
        open_archived()
        app.tap("archive_card")
        app.tap("photo_2")
        app.tap("btn_delete_photo")
        app.tap("btn_confirm_delete_photo")
        app.tap("btn_close_photo")
        app.wait_until_gone("photo_2")
        app.tap("btn_delete_planned")
        app.tap("btn_confirm_delete")
        app.wait_for("archive_empty")
        back_to("section_recipes")
        app.tap("btn_manage_tags")
        app.tap("tag_row_own_0")
        app.tap("btn_delete_tag")
        app.tap("btn_confirm_delete")
        app.wait_until_gone("tag_row_own_0")
        back_to("section_recipes")
        app.tap("recipe_menu")
        app.tap("menu_delete")
        app.tap("btn_confirm_delete")
        app.wait_until_gone("recipe_card")

        app.restart()
        self.open_trash()
        self.assertEqual(["Orzotto", own_tag, "Orzotto", "Orzotto", "Teglia", "Teglia"], self.trash_names())
        if options.screenshots:
            app.save_screenshot(options.screenshots / f"trash-{locale}.png")
        app.tap_text("trash_item_name", own_tag)
        app.wait_for("trash_item_note")
        app.return_after_process_death()
        app.tap("btn_bring_back")
        app.wait_until(lambda: len(self.trash_names()) == 5, "the tag to leave the trash")
        # The recipe, and the dish with both photos.
        for left in (4, 3, 2):
            app.tap("trash_item_name")
            if left == 3:
                app.expect_color("trash_item_photos", MAGENTA)
                if options.screenshots:
                    app.save_screenshot(options.screenshots / f"trash-item-{locale}.png")
            app.tap("btn_bring_back")
            app.wait_until(lambda: len(self.trash_names()) == left, f"{left} items to be left")
        open_archived()
        app.tap("archive_card")
        app.expect_color("photo_main", MAGENTA)
        app.expect_color("photo_2", CYAN)
        back_to("section_recipes")
        app.expect_text("recipe_title", "Orzotto")
        app.wait_for("filter_tag_soup")
        app.tap("btn_manage_tags")
        app.expect_text("tag_row_own_0_name", own_tag)

        # The plan comes back, and the bake is deleted for good.
        back_to("section_dough")
        self.open_trash()
        app.tap("trash_item_name")
        app.tap("btn_bring_back")
        app.wait_until(lambda: len(self.trash_names()) == 1, "the plan to leave the trash")
        app.tap("btn_empty_trash")
        if options.screenshots:
            app.save_screenshot(options.screenshots / f"trash-empty-{locale}.png")
        app.tap("btn_confirm_delete_for_good")
        app.wait_for("trash_empty")
        back_to("section_dough")
        app.tap("home_tab_plans")
        app.expect_text("home_tab_plans_count", "1")
        app.restart()
        self.open_trash()
        app.wait_for("trash_empty")

    def check_photos(self, section: str, finish: str, archive: str, open_list, card: str, start: str, make):
        """Finishes what is open with two photos, and follows them everywhere until both are deleted.

        :param open_list: shows the list with the plan or recipe, which is a [card].
        :param start: the button on its screen that [make] uses to make it once more.
        """
        app = self.app
        app.add_pictures(MAGENTA, CYAN)
        self.addCleanup(app.remove_pictures, MAGENTA, CYAN)

        def leave_to(tag: str):
            for _ in range(3):
                if not app.is_shown(tag):
                    app.tap("btn_back")
                    time.sleep(1)
            app.wait_for(tag)

        def open_archived():
            leave_to(section)
            app.tap(section)
            app.tap(archive)
            app.wait_for("archive_card")

        def expect_picture(color):
            leave_to(section)
            open_list()
            app.expect_color(card, color)
            app.tap(card)
            app.wait_for(start)
            app.expect_color("header_photo", color)

        def delete(photo: str):
            app.tap(photo)
            app.tap("btn_delete_photo")
            app.tap("btn_confirm_delete_photo")

        # One is added by mistake, and the others are still there after Android ends the app.
        app.tap(finish)
        app.tap("btn_choose_photo")
        app.pick_photos(CYAN)
        app.wait_for("added_photo_1")
        app.tap("btn_remove_photo_1")
        app.wait_until_gone("added_photo_1")
        app.tap("btn_choose_photo")
        app.pick_photos(MAGENTA, CYAN)
        app.scroll_to("added_photo_2")
        app.return_after_process_death()
        app.scroll_to("added_photo_2")
        app.tap("btn_confirm_finish")
        app.wait_until_gone("btn_confirm_finish")

        # The first is the main photo, and so the picture.
        open_archived()
        app.expect_color("archive_card", MAGENTA)
        app.tap("archive_card")
        app.expect_color("photo_main", MAGENTA)
        app.expect_color("photo_2", CYAN)
        expect_picture(MAGENTA)

        # The other becomes the picture everywhere, and the archive keeps its main photo.
        open_archived()
        app.tap("archive_card")
        app.tap("photo_2")
        app.expect_color("photo_pages", CYAN)
        app.tap("btn_use_photo")
        app.wait_until(lambda: app.attribute("btn_use_photo", "checked") == "true", "the photo to be the picture")
        app.tap("btn_close_photo")
        app.expect_color("photo_main", MAGENTA)
        expect_picture(CYAN)
        make()
        app.expect_color("header_photo", CYAN)
        leave_to("section_home")
        app.tap("section_home")
        app.expect_color("home_list", CYAN)
        app.tap("home_shopping_card")
        app.expect_color("shopping_list", CYAN)
        app.restart()
        expect_picture(CYAN)

        # Then it becomes the main photo too, and once it is deleted, the one that is left is both.
        open_archived()
        app.tap("archive_card")
        app.tap("photo_2")
        app.tap("btn_main_photo")
        app.wait_until(lambda: app.attribute("btn_main_photo", "checked") == "true", "the photo to be the main one")
        app.tap("btn_close_photo")
        app.expect_color("photo_main", CYAN)
        delete("photo_main")
        app.tap("btn_close_photo")
        app.expect_color("photo_main", MAGENTA)
        expect_picture(MAGENTA)

        # Without photos, the icons are back.
        open_archived()
        app.tap("archive_card")
        delete("photo_main")
        app.wait_until_gone("photo_main")
        leave_to(section)
        open_list()
        app.wait_until(lambda: not app.shows_picture(), "the icon to replace the photo")
        app.tap(card)
        app.wait_for(start)
        self.assertFalse(app.is_shown("header_photo"))


def package_of(apk: Path) -> str:
    """The test app has another id than the others. Gradle writes it next to the APK."""
    metadata = apk.parent / "output-metadata.json"
    return json.loads(metadata.read_text())["applicationId"] if metadata.exists() else RELEASE_PACKAGE


def is_read_only(udid: str) -> bool:
    """Whether the emulator is a temporary copy, so that wiping the app can't delete anybody's plans."""
    port = udid.removeprefix("emulator-")
    commands = subprocess.run(["ps", "-axo", "command="], capture_output=True, text=True, check=True).stdout.splitlines()
    return any("qemu-system" in command and f" -port {port} " in f"{command} " and " -read-only" in command for command in commands)


def main():
    parser = argparse.ArgumentParser(description="End-to-end checks of the MVP on a clean install.")
    parser.add_argument("--udid", required=True, help="device to test on, such as emulator-5586")
    parser.add_argument("--appium-url", default="http://127.0.0.1:4723")
    parser.add_argument("--apk", type=Path, default=ROOT / "androidApp/build/outputs/apk/trial/androidApp-trial.apk")
    parser.add_argument("--wipe", action="store_true", help="delete the app and its data if it is already installed on an emulator started with -read-only and -port")
    parser.add_argument("--screenshots", type=Path, help="folder for pictures of some screens")
    parser.add_argument("tests", nargs="*", help="names of single tests to run")
    parser.parse_args(namespace=options)

    if not options.apk.exists():
        parser.error(f"{options.apk} is missing. Run ./gradlew :androidApp:assembleTrial first.")
    options.package = package_of(options.apk)
    installed = adb(options.udid, "shell", "pm", "list", "packages", options.package).split()
    if f"package:{options.package}" in installed and not options.wipe:
        parser.error(f"{options.package} is already installed on {options.udid}, and the tests delete its saved plans. "
                     "Use another emulator, or pass --wipe.")
    if f"package:{options.package}" in installed and not is_read_only(options.udid):
        parser.error(f"--wipe works only on an emulator started with -read-only and -port, and {options.udid} wasn't. "
                     "Uninstall the app there yourself if its saved plans can go.")

    names = [f"MvpSmokeTest.{name}" for name in options.tests] or None
    unittest.main(argv=[sys.argv[0]], defaultTest=names, verbosity=2)


if __name__ == "__main__":
    main()
