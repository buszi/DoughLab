# Implementation Plan: KitchenLab

## Entry Point & Verification Environment

* **Starting State:** Fresh Kotlin Multiplatform Wizard project with **Android target only** and Compose Multiplatform enabled.
* **Target Emulator:** Android 17 (API 37) AVD running locally, accessible via `adb`.
* **UI Verification Harness:** Appium (`UiAutomator2` driver) executing against the debug APK installed on the Android 17 emulator.
* **Agent Testability Rule:** Every interactive Compose element and key numeric readout MUST expose a stable `Modifier.testTag("...")` (with `semantics { testTagsAsResourceId = true }` enabled at the root `App()` composable) so Appium can locate elements deterministically via `resource-id` regardless of EN/PL locale.

---

## Phase 1: Project Scaffold, Tooling & Core Contracts

### Task 1.1: Configure Android 17 SDK, Version Catalog & Multi-Module Skeleton

* \[x\] **Task 1.1 Complete**
* **Scope:**
  * Set `minSdk = 37`, `compileSdk = 37`, `targetSdk = 37` across Android modules.
  * Populate `gradle/libs.versions.toml` with KMP, CMP, Navigation 3, Koin + Koin Annotations (`koin-ksp-compiler`), Room 3 KMP (`androidx.room3`), `androidx.sqlite:sqlite-framework`, `kotlinx-datetime`, `kotlinx-serialization`, and `androidx.appfunctions`.
  * Create empty Gradle modules per `SPEC.md`: `:androidApp`, `:composeApp`, `:core:model`, `:core:math`, `:core:database`, `:core:ui`, `:core:ai`, `:feature:home`, `:feature:pizza`.
  * Enforce strict dependency rules (no `:feature:*` to `:feature:*` dependencies).
* **Acceptance Criteria:**
  * `./gradlew :androidApp:assembleDebug` succeeds with zero errors.
  * App installs and launches on the Android 17 emulator; Appium starts a session and verifies the app process is in the foreground without crashing.

### Task 1.2: Koin Annotations Bootstrap & Plugin Contract (`:core:model`)

* \[x\] **Task 1.2 Complete**
* **Scope:**
  * Implement `PlannerCategory`, `IngredientRole`, `IngredientItem`, `PrepStep`, `CalculationResult`, `PlannerDescriptor`, and `@Single class PlannerRegistry(@Provided val planners: List<PlannerDescriptor>)` in `:core:model`.
  * Configure KSP for `koin-ksp-compiler` with `arg("KOIN_CONFIG_CHECK", "true")`.
  * Wire root `@Module` in `:composeApp` and initialize Koin in `:androidApp` (`Application` class).
* **Acceptance Criteria:**
  * `./gradlew :androidApp:assembleDebug` passes Koin compile-time config verification (`KOIN_CONFIG_CHECK`).
  * Unit test in `:core:model` verifies `PlannerRegistry` resolves bound `PlannerDescriptor` instances.
  * App launches on the Android 17 emulator with Koin initialized (verified via Appium session launch + zero `Logcat` crash/DI errors).

### Task 1.3: Design System, Theme & Shared Components (`:core:ui`)

* \[x\] **Task 1.3 Complete**
* **Scope:**
  * Implement Light & Dark `ColorScheme`, Typography (with `TabularTextStyle` using `fontFeatureSettings = "tnum"`), and Shapes from `DESIGN.md`.
  * Build stateless reusable components: `KitchenLabSearchBar`, `MetricStripCard`, `TactileStepperCard`, `IngredientRow`, `PrepTimelineItem`.
  * Enable Compose Multiplatform Resources (`publicResClass = true`) with baseline EN (`values/strings.xml`) and PL (`values-pl/strings.xml`) files.
  * Enable `semantics { testTagsAsResourceId = true }` at root `App()`.
* **Acceptance Criteria:**
  * `:core:ui` compiles cleanly with zero `android.*` or `java.*` imports in `commonMain`.
  * Render a temporary or debug catalog screen on the emulator; Appium verifies `KitchenLabSearchBar` and `TactileStepperCard` are visible and have touch targets `>= 48dp`.

---

## Phase 2: Pure Math Engine (`:core:math`, `:core:pizza`)

### Task 2.1: Napoletana Dough & Preferment Engine

* \[x\] **Task 2.1 Complete**
* **Scope:**
  * Implement pure KMP math for Napoletana dough: ball count × weight, hydration %, salt %, fresh yeast, and preferment modes (`DIRECT`, `BIGA`) with accurate flour/water subtraction from final dough.
  * Implement fermentation-aware yeast estimation (room temp + cold retardation hours/°C) with manual override support.
* **Acceptance Criteria:**
  * Comprehensive `commonTest` suite passes (`./gradlew :core:pizza:testAndroidHostTest`) verifying exact gram totals, effective hydration %, and Biga splits within `±0.1g` tolerance.

### Task 2.2: Teglia alla Romana Engine & Prep Timeline Generator

* \[x\] **Task 2.2 Complete**
* **Scope:**
  * Put the Teglia formula in `:core:pizza`; pan area and the timeline generator are generic, so they go in `:core:math`.
  * Implement Teglia pan-area calculator (`RECTANGULAR` `L × W` and `ROUND` `πr²`) × surface factor (`g/cm²`), summed over a list of different pans, including olive oil % and high-hydration (70–90%) breakdown.
  * Implement back-calculated `PrepStep` timeline generator anchored to a target bake `Instant` (using `kotlinx.datetime`).
* **Acceptance Criteria:**
  * `commonTest` suite passes verifying rectangular (`40×30 cm`) and round pan calculations, olive oil inclusion, and chronologically ordered timeline timestamps.

---

## Phase 3: Local-First Persistence (`:core:database`)

### Task 3.1: Room 3 KMP Schema & `expect/actual` OS SQLite Builder

* \[x\] **Task 3.1 Complete**
* **Scope:**
  * Define `SavedPlanEntity`, `PlanIngredientEntity` (with cascade delete FK), `BakeNoteEntity`, DAOs, and `AppDatabase` (`@ConstructedBy(AppDatabaseConstructor::class)`) in `commonMain`.
  * Implement `expect/actual` `DatabaseBuilderFactory` using `androidx.sqlite:sqlite-framework` (`AndroidSQLiteDriver`) in `androidMain`.
  * Expose `PlanRepository` via Koin Annotations (`@Single`).
  * Configure Room schema export directory.
* **Acceptance Criteria:**
  * `./gradlew :core:database:connectedAndroidDeviceTest` passes CRUD, cascade-delete, and ingredient check/uncheck persistence tests on the Android 17 emulator.
  * Verify APK does **not** bundle `libsqliteJni.so` / `BundledSQLiteDriver`.

---

## Phase 4: Core Features & EN/PL Localization

### Task 4.1: Home Screen, Planner Catalog & Global Search (`:feature:home`)

* \[x\] **Task 4.1 Complete**
* **Scope:**
  * Implement `HomeScreen` / `HomeContent` + `@KoinViewModel HomeViewModel` following `DESIGN.md`.
  * Display `KitchenLabSearchBar`, dynamic `PlannerCategory` filter chips, 2-column `Planners` grid from `PlannerRegistry`, and `Saved Plans` list from Room.
  * Implement live search across localized planner titles, subtitles, tags (EN & PL), and saved plan titles.
  * Wire type-safe Navigation 3 host in `:composeApp`.
* **Acceptance Criteria (Appium on Emulator):**
  * Appium launches app, asserts `home_search_bar` and `planner_card_pizza_napoletana` / `planner_card_pizza_teglia` are displayed.
  * Typing `"teglia"` into `home_search_bar` filters the grid to show only Teglia; clearing restores all planners.
  * Switching emulator locale to Polish (`pl-PL`) via `adb` and relaunching shows Polish labels and matches Polish search tags (e.g., `"blacha"`).

### Task 4.2: Pizza Calculator — Napoletana & Teglia UI (`:feature:pizza`)

* \[x\] **Task 4.2 Complete**
* **Scope:**
  * Register `NapoletanaPlannerDescriptor` and `TegliaPlannerDescriptor` with `@Single(binds = [PlannerDescriptor::class])` in `PizzaKoinModule`.
  * Build `PizzaCalculatorScreen` / `PizzaCalculatorContent` + `@KoinViewModel PizzaCalculatorViewModel` with `Napoletana | Teglia` segmented switcher, `TactileStepperCard`s, hydration slider + preset chips, preferment/yeast/salt controls, fermentation bottom sheet, and sticky **Live Results** card.
  * Add full EN & PL strings + Polish plurals (`values-pl/plurals.xml` for *kulka/kulki/kulek*).
* **Acceptance Criteria (Appium on Emulator):**
  * Appium taps `planner_card_pizza_napoletana`, increments `stepper_ball_count_plus` from `4` to `5`, and asserts `result_total_dough_weight` updates from `1,040 g` to `1,300 g`.
  * Tapping hydration preset chip `68%` updates `result_water_grams` immediately.
  * Switching segmented control to `Teglia` reveals pan dimension steppers (`40 × 30 cm`) and olive oil control, and updates `result_total_dough_weight` accordingly.
  * Adding a second pan with different dimensions updates the total and shows the dough weight for each pan.

### Task 4.3: Save Plan, Topping Planner & Ingredient Checklist (`:feature:pizza`)

* \[x\] **Task 4.3 Complete**
* **Scope:**
  * Wire `"Save Plan"` action to persist `SavedPlanEntity` + auto-scaled dough ingredients + default pizza toppings (San Marzano tomatoes, Fior di Latte, basil, olive oil) into Room.
  * Build `PlanDetailScreen` with `Ingredients` and `Timeline` tabs, grouped `IngredientRow` checklist, and `"+ Add Topping"` dialog.
* **Acceptance Criteria (Appium on Emulator):**
  * Appium calculates a Napoletana batch, taps `btn_save_plan`, enters `"Friday Napoletana"`, and confirms navigation to Plan Detail.
  * Checking 2 ingredients updates their checked state; force-stopping and relaunching the app shows `"Friday Napoletana"` on Home with updated progress pill (e.g., `2/8 prepped`) and preserved checkmarks.
  * Adding a custom topping persists it to the Toppings section.
  * Switching to the `Timeline` tab displays ordered `PrepTimelineItem` rows.

---

## Phase 5: Android 17 Platform & AI Integrations

### Task 5.1: Android 17 Live Updates (`MetricStyle`) Fermentation Timer (`:androidApp`)

* \[x\] **Task 5.1 Complete**
* **Scope:**
  * Define `FermentationSessionTracker` interface in `:core:model` (`commonMain`).
  * Implement `AndroidFermentationSessionTracker` in `:androidApp` using Android 17 Live Updates (`Notification.MetricStyle`) displaying 3 live metrics (**Stage**, **Remaining**, **Target Temp**) with Olive Sage semantic color.
  * Wire `"Start Live Timer"` button on `PlanDetailScreen` and reflect active session in Home's `MetricStripCard`.
* **Acceptance Criteria (Appium + `adb` on Emulator):**
  * Appium opens a saved plan and taps `btn_start_live_timer`.
  * Navigating back to Home displays `home_active_fermentation_card` with the 3 live metrics.
  * `adb shell dumpsys notification --noredact` confirms an active Live Update notification with `MetricStyle` metrics for the KitchenLab package.

### Task 5.2: Shared AI Use-Case Facade (`:core:ai`)

* \[x\] **Task 5.2 Complete**
* **Scope:**
  * Implement pure KMP use cases in `:core:ai`: `ListPlannersUseCase`, `CalculatePizzaDoughUseCase`, `CreateAndSavePizzaPlanUseCase`, `GetSavedPlanChecklistUseCase`, `UpdateIngredientCheckedUseCase`.
  * Define `interface CulinaryAssistant` (`suspend fun ask(prompt: String, activePlanId: String?): AssistantReply`) and wire the `"Ask Assistant"` bottom sheet UI on `PlanDetailScreen`.
* **Acceptance Criteria:**
  * `commonTest` suite passes for all 5 use cases, including validation error handling for out-of-range inputs.
  * Appium taps `fab_ask_assistant` on `PlanDetailScreen`, enters a prompt, and verifies the assistant sheet renders a response without crashing.

### Task 5.3: Jetpack AppFunctions Service (`:androidApp`, API 37)

* \[x\] **Task 5.3 Complete**
* **Scope:**
  * Implement `KitchenLabAppFunctionService` exposing the 5 MVP functions (`listPlanners`, `calculatePizzaDough`, `createAndSavePizzaPlan`, `getSavedPlanChecklist`, `updateIngredientChecked`) with `@AppFunctionSerializable` DTOs and thorough KDoc contracts.
  * Dispatch all function bodies onto `Dispatchers.Default` / `Dispatchers.IO` and map invalid inputs/missing IDs to `AppFunctionInvalidArgumentException` / `AppFunctionElementNotFoundException`.
* **Acceptance Criteria (`adb` + Appium on Emulator):**
  * `./gradlew :androidApp:assembleDebug` generates AppFunctions metadata XML via KSP with zero warnings/errors.
  * Verify registered AppFunctions schema on the Android 17 emulator via `adb` (AppFunctions inspection / test agent invocation) for `calculatePizzaDough` and `createAndSavePizzaPlan`.
  * After invoking `createAndSavePizzaPlan` via AppFunctions, Appium opens the app and verifies the newly created plan appears in the Home `Saved Plans` list.

### Task 5.4: End-to-End MVP Smoke Suite (Appium)

* \[x\] **Task 5.4 Complete**
* **Scope:**
  * Add a consolidated Appium E2E test script (`e2e/mvp_smoke_test.py`) covering:
    1. Search & category filtering on Home (EN + PL).
    2. Napoletana calculation -> Save Plan -> Check ingredients -> Restart persistence.
    3. Teglia calculation with pan dimensions.
    4. Start Live Update timer -> verify Home banner.
* **Acceptance Criteria:**
  * Full Appium E2E suite passes green against a clean install on the Android 17 emulator.

---

## Phase 6: Distribution

### Task 6.1: GitHub Releases & In-App Updates

* \[ \] **Task 6.1 Complete**
* **Scope:**
  * Manually started GitHub Actions workflow that tests, builds and signs the APK, then publishes it as a workflow artifact and a GitHub release.
  * `AppUpdater` contract in `:core:model`, its GitHub implementation in `:androidApp`, and an update card on Home.
* **Acceptance Criteria:**
  * On an emulator, a signed build finds a newer version, downloads it, opens the system's installer and is updated without losing data.
  * An APK signed with another key is refused, and the update can be tried again.
  * The workflow publishes a release, and an installed release updates itself to the next one.

---

## Phase 7: On-Device Assistant

### Task 7.1: Assistant With Gemini Nano

* \[ \] **Task 7.1 Complete**
* **Scope:**
  * `GeminiNanoAssistant` in `:androidApp` answers questions about the open plan with the ML Kit GenAI Agent API, using the AppFunctions as its tools.
  * New `getSavedPlan` function with the dough, bake time and timeline. All functions are closed to other apps.
  * The chat asks before saving a plan or ticking an ingredient, and explains why the assistant can't answer.
* **Acceptance Criteria:**
  * `commonTest` covers the new use case and the confirmation in the chat.
  * On an emulator, a release build calls every function used by the assistant, changes nothing when refused, and hides the button without AICore.
  * On a Pixel 10 Pro XL with the AICore Developer Preview, about 10 questions, half of them in Polish, use the right functions and repeat their numbers exactly.

---

## Phase 8: Focaccia

### Task 8.1: Focaccia Calculator

* \[x\] **Task 8.1 Complete**
* **Scope:**
  * Move the dough math to `:core:math`, and the calculator frame, saved plan and assistant chat to `:core:planner`, so that pizza and focaccia share them.
  * `:core:focaccia` and `:feature:focaccia`: pans, hydration up to 100%, 48 h in total with a 5 h final rise in the pan, and toppings of oil, rosemary and coarse salt.
  * The use cases in `:core:ai` calculate and read focaccia too.
* **Acceptance Criteria:**
  * `commonTest` covers the formula against a published recipe, the timeline, the toppings and reading saved plans.
  * The end-to-end suite passes on a shrunk build, including a focaccia plan at 100% hydration that survives a restart.
  * A pizza plan saved by the previous version opens unchanged after an update.

---

## Phase 9: Baking Flow

### Task 9.1: Start Baking From a Saved Plan

* \[x\] **Task 9.1 Complete**
* **Scope:**
  * Calculators save plans without dates. "Start baking" on a saved plan opens a sheet to pick when to start or bake.
  * Home lists plans being baked apart from saved ones. Only bakes have dates and the live timer.
  * A bake is a copy of the plan with a fresh checklist. Ending or changing it leaves the plan as it was.
* **Acceptance Criteria:**
  * `commonTest` covers choosing the time, a start in the past, ending a bake, and plans without dates in the use cases.
  * The end-to-end suite passes on a shrunk build, including a plan that is baked, ended and baked again.
  * Device tests cover the update from both earlier database versions.
  * After an update from the previous version, a plan with a running timer keeps its schedule and gets a saved plan of its own, and one whose bake time has passed is only saved.
  * The chosen time survives process death.

---

## Phase 10: Toppings and Shopping

### Task 10.1: Toppings for Each Pizza and a Shopping List

* \[x\] **Task 10.1 Complete**
* **Scope:**
  * Every ball or pan has its own toppings, chosen from classic sets and the user's own, on saved plans and on bakes.
  * The checklist becomes a shopping list: total grams of all toppings, without the dough and what is always at home. The dough's weights move to a tab of their own.
  * The assistant sees each pizza's toppings and ticks only what is on the shopping list.
* **Acceptance Criteria:**
  * `commonTest` covers adding up and scaling toppings, which ticks stay after a change, own and changed classic sets, and the assistant's text.
  * Device tests cover the update of old checklists and storing topping sets.
  * The end-to-end suite passes on a shrunk build, including different pizzas in one plan, an own set used in two plans, and a bake whose changes leave the plan alone.
  * An unfinished set survives process death.

---

## Phase 11: Home

### Task 11.1: Tabs on Home

* \[x\] **Task 11.1 Complete**
* **Scope:**
  * Bakes, saved plans and planners get a tab each instead of following one another, under the shared search and category chips.
  * Home starts on the tab that has something to show, and moves to a plan just saved or a bake just started.
* **Acceptance Criteria:**
  * `commonTest` covers the first tab, following saved plans and bakes, staying on the chosen tab, and matches in other tabs.
  * The end-to-end suite passes on a shrunk build, including a search with matches only in other tabs.
  * The chosen tab survives process death.

---

## Phase 12: Recipes

See `SPEC.md` section 5.5 and `DESIGN.md` screens 4–6. The repository is public, so tests use an invented recipe and never one of the user's.

### Task 12.1: Recipe Model and Scaling (`:core:recipe`)

* \[x\] **Task 12.1 Complete**
* **Scope:**
  * New `:core:recipe` module, with its rule in `ModuleRulesPlugin`.
  * Recipe, quantities, units, sections, recognising amounts in steps and notes, scaling and rounding.
* **Acceptance Criteria:**
  * `commonTest` scales an invented recipe from 500 to 800 g. It covers an exact amount, a range, a text-only quantity, a single piece with its weight in a note, and a liquid mentioned in a step, while times and `30%` stay the same.
  * `commonTest` covers scaling by servings, amounts written in English and Polish, and an amount whose scaling is turned off.
  * The build fails if `:core:recipe` depends on a UI or database module.

### Task 12.2: Recipe Storage (`:core:database`)

* \[x\] **Task 12.2 Complete**
* **Scope:**
  * `RecipeEntity`, a table for ticked ingredients, their DAO, `RecipeRepository` and the migration from version 4 to 5.
* **Acceptance Criteria:**
  * Device tests store, change and delete a recipe.
  * A device test updates a version 4 database and leaves its plans, bakes and topping sets unchanged.

### Task 12.3: DoughLab and Recipes Sections (`:composeApp`, `:feature:recipes`)

* \[x\] **Task 12.3 Complete**
* **Scope:**
  * Bottom bar with DoughLab and Recipes, each with its own back stack.
  * Recipe list with search and an empty state.
* **Acceptance Criteria:**
  * Each section keeps its place after switching and after process death.
  * The existing end-to-end suite passes on a shrunk build.

### Task 12.4: Rebrand to KitchenLab (`:androidApp`)

* \[x\] **Task 12.4 Complete**
* **Scope:**
  * The app is called KitchenLab. DoughLab stays as the name of the dough section in the bottom bar, next to Recipes.
  * New launcher icon from `design/kitchenlab-icon.svg` and its monochrome version, and a notification icon that fits them. Colors and typography stay.
  * Release title, APK file name and documents use the new name.
  * The application ID, signing key, database, code packages, Gradle names and GitHub repository keep the old one, so that the app updates without losing data.
* **Acceptance Criteria:**
  * On an emulator, a signed build of the previous version updates to the new one through the in-app updater, shows the new name and icon, and keeps its plans and bakes.
  * The icon is recognisable in round and square masks, and as a themed icon in light and dark.
  * The end-to-end suite passes on a shrunk build.

### Task 12.4a: Rename the Code and Application ID (all modules)

* \[x\] **Task 12.4a Complete**
* **Scope:**
  * The application ID, packages, class names, Gradle names, database file and updater address use KitchenLab. This replaces the last scope point of Task 12.4: nobody else uses the app, so nothing has to be carried over.
  * The database starts again at version 1, without the old migrations.
  * The signing key and its alias stay, and DoughLab stays as the name of the dough section.
* **Acceptance Criteria:**
  * All host and device tests pass, and the end-to-end suite passes on a shrunk build.
  * The old name is left only in the dough section, the key alias, and notes about the past.

### Task 12.5: Recipe Editor (`:feature:recipes`)

* \[x\] **Task 12.5 Complete**
* **Scope:**
  * Add, edit, duplicate and delete recipes, reorder ingredients and steps, add sections and choose the main ingredient.
  * A clear choice between an amount and text only, with a `Won't scale` label for the second.
  * Amounts found in steps and notes are highlighted, and scaling can be turned off for each.
* **Acceptance Criteria:**
  * `commonTest` covers saving, validation, reordering and duplicating.
  * A recipe with every kind of quantity, a note and six steps can be entered in full on an emulator, and its text-only quantities are marked as not scaling.
  * An unfinished recipe survives process death.

### Task 12.6: Recipe Screen (`:feature:recipes`)

* \[x\] **Task 12.6 Complete**
* **Scope:**
  * Set the amount of the main ingredient or the servings, and read the scaled ingredients and steps.
* **Acceptance Criteria:**
  * `commonTest` covers both ways of scaling and returning to the original.
  * The end-to-end suite scales the invented recipe to 800 g and back on a shrunk build, in EN and PL, and the saved recipe stays the same.
  * The chosen amount survives process death.

### Task 12.7: Shopping Ticks (`:feature:recipes`)

* \[x\] **Task 12.7 Complete**
* **Scope:**
  * Tick ingredients off and clear all ticks.
* **Acceptance Criteria:**
  * Ticks survive a restart and can be cleared at once.

## Phase 13: Recipes from Gemini

The user talks a recipe through with Gemini, a skill writes it in a fixed format, and KitchenLab opens it in the editor. See `SPEC.md` section 5.6. Task 13.1 comes first and alone: if Gemini's output isn't good enough, the phase stops before any app code. The user's real recipes and chats stay out of the repository.

### Task 13.1: Skill File (`gemini/`)

* \[ \] **Task 13.1 Complete**
* **Scope:**
  * `gemini/kitchenlab-recipe/SKILL.md` with the format, its rules, an example in English and in Polish, and how to answer a pasted list of problems. The same text works as a prompt to paste if skills don't.
  * Find out whether a skill uploaded on the web shows up on the phone, whether it sees the earlier conversation, and whether the phone app can share an answer as text.
* **Acceptance Criteria:**
  * The user runs it on a phone at the end of a real conversation, and the output has every ingredient and step agreed on.
  * A Polish conversation gives a recipe with no English in it except the markers.

### Task 13.2: Reading the Format (`:core:recipe`)

* \[x\] **Task 13.2 Complete**
* **Scope:**
  * Turn the text into a recipe that may be unfinished, without any UI.
  * Accept a decimal comma or point, different dashes in ranges, a code block or chat around the recipe, and missing fields.
  * Keep a line that can't be read as text and mark it for checking, never drop it.
* **Acceptance Criteria:**
  * `commonTest` covers both examples of the skill, invented recipes with the quirks seen in 13.1, damaged text, and text with no recipe in it.

### Task 13.3: Paste Recipe (`:feature:recipes`)

* \[x\] **Task 13.3 Complete**
* **Scope:**
  * The `+` button on the Recipes screen expands into `Create in editor` and `Create from clipboard`.
  * `Create from clipboard` opens the editor with a `Paste from clipboard` button. The clipboard is read only when it is tapped, so the user can go to Gemini and copy the text first.
  * Pasting fills in the editor and points out lines that couldn't be read. Text without a recipe gives a message, and the button stays. Nothing is saved until the user taps Save.
* **Acceptance Criteria:**
  * End-to-end tests open both options, leave the app to copy an invented recipe, come back, paste and save it on a shrunk build, in EN and PL.
  * The waiting editor and a pasted draft survive process death.

### Task 13.4: Validation and Preview (`:core:recipe`, `:feature:recipes`)

* \[x\] **Task 13.4 Complete**
* **Scope:**
  * Return every problem at once with its line number: no title, servings or steps, an unknown unit, an amount that can't be read, no main ingredient or more than one, and unclosed `{ }`.
  * After pasting, show a preview of what the app understood, with the problems above it.
  * `Copy problems for Gemini` copies them as a message for the chat, `Paste from clipboard` takes the corrected text, and `Continue in editor` works also with problems left.
* **Acceptance Criteria:**
  * `commonTest` covers each kind of problem.
  * End-to-end tests paste a text with mistakes, copy its problems, paste a corrected one and save it, in EN and PL.
  * The preview survives process death.

### Task 13.5: Share to KitchenLab (`:androidApp`)

* \[x\] **Task 13.5 Complete**
* **Scope:**
  * Optional, depending on what 13.1 finds. The app appears in Android's share menu for text and opens the same editor.
* **Acceptance Criteria:**
  * Sharing text works with the app closed and open, and doesn't replace a recipe being edited without asking.

### Task 13.6: Storing Planned Recipes (`:core:database`)

* \[x\] **Task 13.6 Complete**
* **Scope:**
  * A recipe is a template. Planning it for a date makes a separate copy with its own size, date and ticks, like a bake. Finishing one archives it with the time, and deleting removes it for good.
  * The database goes from version 1 to 2 with a migration. Ticks on recipes are dropped, and the recipe screen loses its checkboxes.
* **Acceptance Criteria:**
  * Device tests cover planning, ticking, resizing, finishing and deleting. A finished one is still stored but no longer listed as planned, and a changed or deleted recipe leaves its planned copy alone.
  * A version 1 database with data opens in version 2 and keeps its plans, bakes and recipes.

### Task 13.7: Planning a Recipe (`:feature:recipes`)

* \[x\] **Task 13.7 Complete**
* **Scope:**
  * The recipe is always shown in its original size, with a `Plan` button. Its sheet asks for the size, by the main ingredient or the servings, and for the day and time to eat.
  * The planned recipe has its date, progress, checkboxes, `Clear ticks`, steps and the size, which can still be changed. `Finish` asks first and archives it, `Delete` removes one planned by mistake.
  * The day and time steppers move from the baking sheet to `:core:ui`.
* **Acceptance Criteria:**
  * `commonTest` covers dates, size and progress.
  * End-to-end tests plan a recipe in another size, tick ingredients, restart the app and finish it, in EN and PL, and the original stays unchanged.

### Task 13.8: Tabs on the Recipes Screen (`:feature:recipes`)

* \[x\] **Task 13.8 Complete**
* **Scope:**
  * `Planned` lists the next one first, with its date and progress, and `Recipes` is the list from before. Search filters both, and the `+` button is only on `Recipes`.
  * The section opens on `Planned` if something is planned, else on `Recipes`. Planning leads to `Planned`, and finishing the last one back to `Recipes`.
  * The tab row moves from DoughLab's home to `:core:ui`, and DoughLab looks the same as before.
* **Acceptance Criteria:**
  * `commonTest` covers the order, search and starting tab.
  * The chosen tab survives process death, and the end-to-end suite passes on a shrunk build.

## Phase 14: Sharing Lists

### Task 14.1: Share Ingredients to Google Keep (`:core:ui`, `:core:planner`, `:feature:recipes`)

* \[x\] **Task 14.1 Complete**
* **Scope:**
  * A share button at the shopping list of plans and bakes, and at the ingredients of recipes and planned recipes. It opens Android's share menu with one ingredient per line, which Google Keep can turn into checkboxes.
  * What is ticked is left out.
* **Acceptance Criteria:**
  * `commonTest` covers the text.
  * The end-to-end suite reads the shared list of a plan, a bake, a recipe and a planned recipe on a shrunk build.
  * On the user's phone, the list opens in Google Keep with its title, and *Show checkboxes* makes one item of each ingredient.

## Phase 15: Recipe Tags

Gemini writes the tags when it writes a recipe, from the app's built-in list, through the skill and copy-paste of Phase 13. The user can add tags of their own, and adding one checks which existing recipes fit it. The skill can't do that, so it is done on the phone with ML Kit's Decisions API, an alpha whose support for Polish is unconfirmed. By hand always works too.

**Built-in tags**, saved with a fixed key that is never renamed and shown in EN or PL:

* **Meal:** breakfast, lunch, dinner, dessert, snack, drink.
* **Dish:** soup, stew, salad, side, casserole, pizza and savoury bakes, bread, cake and cookies, dumplings and pancakes, sandwich, sauce and dip, preserves.
* **Based on:** pasta, rice and groats, potatoes, beef, pork, chicken, other poultry, sausage, fish and seafood, vegetables, mushrooms, legumes, eggs, cheese and dairy, fruit.
* **Cuisine:** Polish, Italian, French, Mediterranean, Middle Eastern, Indian, East Asian, Mexican, American.
* **Good to know:** vegetarian, vegan, spicy, quick (up to 30 min), slow-cooked, one pot, grill, good for freezing, for guests, festive.

Every task updates the parts of SPEC.md, DESIGN.md and CLAUDE.md it changes.

### Task 15.0: Test App (`:androidApp`)

* \[x\] **Task 15.0 Complete**
* **Scope:**
  * A second app, `KitchenLab Test`, with its own id (`io.buszi.kitchenlab.trial`), name and icon color. It installs next to the real one, for trying a version on the user's phone before its release.
  * It is a `trial` build type, shrunk by R8 like the release, signed with the Mac's debug key, and never updates itself from GitHub.
  * It is the default: Android Studio selects it, and the release build type exists only with `-Pkitchenlab.release=true`, so that no release is built by accident. `release.yml` passes the property when it builds the signed APK.
  * No BuildKonfig, which only generates constants for shared code. If shared code needs to know that it is the test app, `:androidApp` passes that in through Koin.
  * The agent builds the APK, checks it on an emulator and gives its full path. The user installs it, and the agent never connects to the user's phone.
* **Acceptance Criteria:**
  * `assembleRelease` fails without the property. With it, the release APK has the same id, name and version code as before.
  * The end-to-end suite passes on the test app, on an emulator that also has the real one.
  * On the user's phone, both apps run side by side with separate data, timers, assistant and share menu entries.

### Task 15.1: On-Device Trial (`:androidApp`)

* \[x\] **Task 15.1 Complete**
* **Scope:**
  * A temporary screen in the test app asks the Decisions API about the recipes the user pasted there and about 10 tags. It is removed afterwards.
  * The result decides whether 15.6 uses AI or only its fallback.
* **Acceptance Criteria:**
  * The user has judged the answers on their phone, and the decision is written down here.
* **Decision:** 15.6 uses the AI.
  * Two rounds with four recipes and ten tags on the user's Pixel 10 Pro XL. Asked `Does the tag "Zupa" fit this recipe?` with the tag's name as the user typed it. Polish works.
  * With a limit of 50%, 37 of 40 answers were right and 3 tags were added wrongly. From 80%, none was added wrongly and 4 or 5 were missed, all of them above 50%.
  * One sentence at the top that says what the dish is helps a little, most of all with the user's own tag: `chińszczyzna` got 90% for the Chinese chicken and 25% for the pork, instead of 84% and 59%. So recipes get an optional description.
  * Without the steps the model made odd mistakes, such as 56% for vegetarian pork. Longer questions in English were worse than the name alone. Matters of taste, such as `for guests`, can't be told apart.
  * The model takes far less than documented. A whole recipe with 20 questions is too large (`REQUEST_TOO_LARGE`), and with 5 it works.

### Task 15.2: Storing Tags (`:core:database`)

* \[x\] **Task 15.2 Complete**
* **Scope:**
  * Table `tag`: `id`, `builtInKey` (null for the user's own), `name` (null for built-in ones), `tagGroup` and the creation time.
  * Table `recipe_tag`: `recipeId` and `tagId`, together the primary key, with an index on `tagId`. Deleting a recipe or a tag removes only the links.
  * Tags aren't in the recipe's JSON. Planned copies have none.
  * The database goes from version 2 to 3 with a migration that adds both tables. Built-in tags that are missing are added whenever the database is opened, so new installations and later versions get them too.
  * `TagRepository` adds, renames, deletes and assigns tags. A name that already exists, also as a built-in tag, isn't added twice. A recipe and its tags are saved together, and duplicating a recipe copies them.
* **Acceptance Criteria:**
  * Device tests cover all of this, and a version 2 database with data opens in version 3 and keeps everything.

### Task 15.3: Tags in Import and Editor (`:core:recipe`, `:feature:recipes`)

* \[x\] **Task 15.3 Complete**
* **Scope:**
  * `RecipeTextReader` takes an optional `tags:` line after `servings:`. A missing one is fine.
  * The editor has tag chips by group. Tags are also shown in the paste preview and on the recipe screen.
  * An unknown tag isn't dropped: the preview offers to add it as the user's own, which is chosen from the start, or to leave it out. It is added only when the recipe is saved.
  * A recipe has an optional description, a sentence that says what the dish is, in its JSON. The reader takes it from an optional `description:` line, the editor has a field for it, and the recipe screen shows it under the title.
* **Acceptance Criteria:**
  * `commonTest` covers the reader, unknown tags, the description and the draft.
  * End-to-end tests paste a recipe with tags, change them and save it, in EN and PL.
  * Chosen tags survive process death in the editor.

### Task 15.4: Finding Recipes by Tag (`:feature:recipes`)

* \[x\] **Task 15.4 Complete**
* **Scope:**
  * A scrolling row of chips on the `Recipes` tab, only for tags in use. Choosing several narrows the list.
  * Search also matches tag names and descriptions on that tab.
* **Acceptance Criteria:**
  * `commonTest` covers filtering together with search.
  * Chosen chips survive process death, and end-to-end tests filter by tag in EN and PL.

### Task 15.5: Managing Tags (`:feature:recipes`)

* \[x\] **Task 15.5 Complete**
* **Scope:**
  * A `Tags` screen, opened from the `Recipes` screen, lists all tags with their number of recipes.
  * The user can add, rename and delete their own, and open any tag to choose its recipes. Built-in tags can't be renamed or deleted.
* **Acceptance Criteria:**
  * `commonTest` covers names that already exist.
  * End-to-end tests add, rename, assign and delete a tag, and restart the app.

### Task 15.6: Checking Recipes for a Tag (`:core:ai`, `:androidApp`, `:feature:recipes`)

* \[x\] **Task 15.6 Complete**
* **Scope:**
  * Adding a tag asks ML Kit's Decisions API about each recipe, by the tag's name and with the whole recipe and its description, as decided in 15.1.
  * Recipes from 80% are ticked. Those from 50% follow as `Maybe`, and then the rest, both unticked and the likeliest first. Nothing is assigned before the user confirms. `Check recipes again` does the same for any tag.
  * The check runs only while the app is open and can be cancelled.
  * Without the phone's AI, recipes are ticked whose title or an ingredient contains the tag's name.
  * A pasted recipe is checked against all tags, and so is a saved one when it is edited. The user's own from 50% and built-in ones from 80% are suggested in the editor, unticked, as soon as each is found.
  * Tried with the user's five recipes and all built-in tags: from 80%, one of 34 was plainly wrong (`Napój` for a soup). Between 50% and 80% many were. The names as the user sees them did as well as with the group's name or in English. All tags take 9 to 20 seconds per recipe, depending on its length. In a sixth recipe, a risotto, all six suggestions were right, but `Ryż i kasze` was missed with 73%.
* **Acceptance Criteria:**
  * `commonTest` covers the check with a fake AI, its fallback and cancelling.
  * End-to-end tests cover the fallback on a shrunk build, since emulators have no AI.
  * The user has tried the AI check in the test app, if 15.1 chose it.

### Task 15.7: Tags in the Gemini Skill (`gemini/kitchenlab-recipe`)

* \[x\] **Task 15.7 Complete**
* **Scope:**
  * Add the `description:` line, the `tags:` line, the built-in keys and when to use each, and update both examples.
  * The user uploads it only after updating the app, since versions up to 2.2.0 read both lines as unclear steps.
* **Acceptance Criteria:**
  * The skill's examples are read without problems, and a test compares its keys with the app's.
  * A recipe written by Gemini with the new skill is imported with its tags on the user's phone.
  * Tried with a rosół: Gemini wrote six tags, all of them right (`dinner, soup, chicken, beef, polish, slow_cooked`). In the editor, the phone's AI also suggested `Makaron`, `Warzywa` and `Dla gości`, which the user found more or less right.

### Task 15.8: Copying Logs from the Test App (`:androidApp`)

A side task, because the phone's AI runs only on the user's own phone, which nobody else connects to.

* \[x\] **Task 15.8 Complete**
* **Scope:**
  * The test app has a floating button that copies its logs. It can be dragged away. The real app doesn't contain it.
  * The test app logs how likely the AI found each tag and how long it took.
* **Acceptance Criteria:**
  * An end-to-end test copies the logs with the button on a shrunk build, and the release build has no trace of it.
  * The user has copied the AI's answers for a recipe from their phone.

---

## Phase 16: Archive

Shows what was baked and cooked, when, and how it turned out, so that the next time can be better. Finished planned recipes are already kept but shown nowhere, and bakes are still deleted when they end.

**Decisions:**

* Each section has an archive of its own, opened with a button on its first screen. The archive isn't a tab, since it is needed less often than the others.
* A result is a rating from 1 to 5 and a note, both optional. Finishing asks for them, and they can be added or changed later in the archive.
* Archived items are read-only except for their result. Plans and recipes stay templates, and nothing done to an archived item changes them.
* The date shown is the planned one, or the time of finishing if that was earlier.

Every task updates the parts of SPEC.md, DESIGN.md and CLAUDE.md it changes.

### Task 16.1: Storing Finished Bakes and Results (`:core:model`, `:core:database`)

* \[x\] **Task 16.1 Complete**
* **Scope:**
  * `saved_plan` gets `sourcePlanId` (the plan a bake was copied from, without a foreign key, because the bake outlives it), `finishedAtEpochMillis`, `rating` and `note`. `planned_recipe` gets `rating` and `note`.
  * The database goes from version 3 to 4 with a migration. It removes `bake_note`, which the app has never written to.
  * `PlanRepository.finishBake` archives a bake with its toppings, shopping list and ticks. `deletePlan` still removes one for good.
  * `observePlans` leaves out finished bakes, so that Home and the assistant don't take them for active ones. Both repositories list the finished ones, the latest first, save a result, and give the latest result of a plan or recipe.
* **Acceptance Criteria:**
  * Device tests cover finishing, results, their order and deleting. A finished bake survives deleting its plan, and finishing twice keeps the first time.
  * A version 3 database with data opens in version 4 and keeps its plans, active bakes, recipes and tags, and the recipes already finished.

### Task 16.2: Finishing With a Result (`:core:ui`, `:core:planner`, `:feature:recipes`)

* \[x\] **Task 16.2 Complete**
* **Scope:**
  * `End baking` becomes `Finish`, which archives the bake and stops its timer. A separate delete button, which asks first, is for a bake started by mistake, as on a planned recipe.
  * On both screens `Finish` opens the same sheet from `:core:ui`, with the rating and the note. It can be confirmed with both empty.
* **Acceptance Criteria:**
  * `commonTest` covers finishing with and without a result, deleting, and stopping only the bake's own timer.
  * What was typed in the sheet survives process death.
  * The end-to-end suite passes on a shrunk build, including finishing a bake and a planned recipe with a result, and the plan and recipe stay unchanged.

### Task 16.3: Archive of Bakes (`:feature:home`, `:core:planner`)

* \[x\] **Task 16.3 Complete**
* **Scope:**
  * A list of finished bakes, the latest first, with the date, title, summary from `PlannerDescriptor.describePlan`, rating and the start of the note. It can be searched by title and note.
  * Tapping one opens the saved plan screen in a read-only form: result, toppings, dough and timeline with its dates, without the timer, the assistant or anything to tick. The result can be edited and the bake deleted, which asks first.
  * A new dough category needs no change here.
* **Acceptance Criteria:**
  * `commonTest` covers the order, the date shown, search, an empty archive, and a bake whose settings can't be read.
  * End-to-end tests finish a bake, find it in the archive, change its note, restart the app and delete it, in EN and PL.

### Task 16.4: Archive of Recipes (`:feature:recipes`)

* \[x\] **Task 16.4 Complete**
* **Scope:**
  * The same list for finished planned recipes, with the size they were made in. Those finished before this phase are there too, without a result.
  * Tapping one shows its result, ingredients in that size and steps, without checkboxes or scaling. The result can be edited and the item deleted, which asks first.
  * What both archives share, such as the card and the rating, is in `:core:ui`.
* **Acceptance Criteria:**
  * `commonTest` covers the order, the date shown, search, and a recipe that can't be read.
  * End-to-end tests find a finished recipe in its size, also after the original was changed and deleted.

### Task 16.5: Last Result on Plans and Recipes (`:core:planner`, `:feature:recipes`, `:core:ai`)

* \[ \] **Task 16.5 Complete**
* **Scope:**
  * A saved plan and a recipe show a card with the date, rating and note of the last time they were made and given a result. It is also on an active bake and a planned recipe, where the note is needed most. Tapping it opens the archived item.
  * Bakes started before version 4 don't know their plan, so they are only in the archive.
  * The assistant gets the last result with the open plan, through `DescribeSavedPlanUseCase`.
* **Acceptance Criteria:**
  * `commonTest` covers which result is shown, none at all, its deletion, and the assistant's text.
  * The end-to-end suite passes on a shrunk build, including a note written after one bake and shown on the next.
  * The user has finished a real bake or recipe with the test app and seen its note the next time.

---

## Phase 17: Visual Overhaul

The app works but looks basic: nearly every screen is flat outlined cards, there are few icons, and almost nothing moves. This phase redoes how every screen looks and moves. It changes nothing about what the app does or saves.

**Decisions:**

* **Look: warm and expressive.** The colours stay, but are used more boldly: filled cards in colour, bigger titles and key numbers, rounded shapes behind icons, and an icon for each category, step and kind of ingredient. No drawn illustrations.
* **Motion: lively.** Quick and springy, never in the way: nothing waits for an animation before it can be tapped. No celebrations or details that move by themselves.
* The look is tried on real screens first (17.1). The other tasks start only after the user has approved it in the test app.
* All of it comes from the Material 3, Compose and Navigation 3 versions already in the project. No new library.
* Animations use the theme's `MotionScheme`, never durations or springs written into a screen. They must respect Android's "Remove animations" setting.
* Prefer Material 3 Expressive components and shapes where they fit: connected button groups, segmented lists (`SegmentedList`), wavy progress (`ProgressWave`), and buttons and cards that change shape when pressed. The user asked for more of them after trying 17.1.
* Icons are single-colour vectors in one style (Material Symbols, rounded and filled). An icon never replaces a label that is needed to understand something.
* DESIGN.md section 1 still holds: readable from across the counter, `48.dp` touch targets, tabular numerals. Numbers that change by themselves must not jitter.
* Test tags stay. Where a swipe or transition shows two screens at once, a tag may briefly exist twice, so the tests wait for the old one to go.

Every task updates DESIGN.md, has previews in light and dark, and is checked with screenshots in both themes and both languages, with large text (font scale 1.5), and with the end-to-end tests its screens use.

### Task 17.1: Look and Motion on Real Screens (`:core:ui`, `:composeApp`, `:feature:home`, `:core:planner`)

* \[x\] **Task 17.1 Complete**
* **Scope:**
  * **Theme:** the expressive motion scheme, larger shapes and type, and which colour a card gets for what, all in `:core:ui`. DESIGN.md sections 1 to 4 describe them.
  * **DoughLab's first screen:** the tabs swipe sideways, with the underline following the finger. New cards for planners, plans, bakes and the running timer, and a new search and bottom bar.
  * **Plan screen:** a new header that shrinks while scrolling, swiping tabs, an icon for each step and ingredient, and a progress bar for the shopping list. Ticks spring, and the timeline shows how far the current step is.
  * **Navigation:** a card grows into the screen it opens and back, also while the back gesture is being dragged. Other screens slide. The two sections fade into each other.
  * Screens that aren't redone yet must still look right with the new theme.
* **Acceptance Criteria:**
  * The tabs can be swiped and tapped, and the chosen one still survives process death.
  * A new dough category needs no change on Home, and gets its colour and icon through `PlannerDescriptor` or its category.
  * With Android's animations turned off, every screen changes at once and nothing is lost.
  * On the shrunk test app, `dumpsys gfxinfo` shows no more slow frames than before while swiping tabs and opening a plan.
  * The full end-to-end suite passes.
  * **The user has tried it in the test app and approved the look and motion**, or said what to change.

### Task 17.2: Shared Components (`:core:ui`)

* \[x\] **Task 17.2 Complete**
* **Scope:**
  * The components in DESIGN.md section 4 in the approved look: steppers, ingredient rows, timeline items, rating, result cards, search bar, empty states, sheets and dialogs.
  * Numbers roll when changed, stars spring, sheets and dialogs share one layout with an icon, and list items slide when something is added, removed or reordered.
  * One set of icons in `:core:ui` for what several modules use. Copies elsewhere are removed.
* **Acceptance Criteria:**
  * Previews show every component in all its states.
  * Typing and dragging sliders and steppers stay instant: only what is shown is animated, never the value itself.
  * TalkBack reads the final number once, not every step of an animation.

### Task 17.3: Calculators (`:core:planner`, `:feature:pizza`, `:feature:focaccia`)

* \[x\] **Task 17.3 Complete**
* **Scope:**
  * Pizza and focaccia calculators: grouped inputs with icons, pans drawn to their real proportions, and switching between Napoletana and Teglia with a slide.
  * The results card shows what the dough is made of at a glance, expands smoothly, and its numbers roll while inputs change.
  * The fermentation sheet shows the phases as a bar in proportion to their length.
* **Acceptance Criteria:**
  * Results are never behind the inputs: the end-to-end tests read the right number without waiting longer than now.
  * The layout beside the inputs in wide windows still works.

### Task 17.4: Baking, Toppings and Assistant (`:core:planner`)

* \[x\] **Task 17.4 Complete**
* **Scope:**
  * The start baking and finish sheets, the toppings sheet and editor, and the assistant's chat, whose messages slide in and which shows that it is thinking.
  * The change from a saved plan to a bake: the screen turns into the bake instead of being replaced at once.
* **Acceptance Criteria:**
  * The end-to-end tests for toppings, baking again and the timer pass.
  * The assistant's chat is checked on the user's phone, since emulators have no AI.

### Task 17.5: Recipes to Read and Plan (`:feature:recipes`)

* \[x\] **Task 17.5 Complete**
* **Scope:**
  * The recipe list with swiping tabs, the recipe and planned recipe screens, the scaling card and the plan sheet.
  * A recipe's card shows an icon from its first tag that has one. Recipes without one get a common icon.
  * Steps are easy to follow while cooking: large numbers, and amounts that stand out.
* **Acceptance Criteria:**
  * Amounts change smoothly while scaling, and show the same numbers as before.
  * The end-to-end tests for recipes, planning and the archive pass.

### Task 17.6: Recipe Editor, Import and Tags (`:feature:recipes`)

* \[x\] **Task 17.6 Complete**
* **Scope:**
  * The editor's cards open and close smoothly, and reordering lifts the card being moved. The import preview, the problems card and the tag screens get the new look.
* **Acceptance Criteria:**
  * Nothing typed is lost or moved from under the keyboard by an animation.
  * The end-to-end tests for the editor, pasting, corrections and tags pass.

### Task 17.7: Archive and Final Pass (all modules)

* \[x\] **Task 17.7 Complete**
* **Scope:**
  * Both archives, and archived bakes and recipes.
  * All screens next to each other: the same spacing, icons, wording and motion everywhere. What is no longer used is removed.
  * The live timer's notification and the update card match the new look.
* **Acceptance Criteria:**
  * The full end-to-end suite passes on a shrunk build, and the app starts no slower than before the phase.
  * Text and icons have enough contrast in both themes (WCAG AA).
  * The user has used the finished app and is ready to release it.

---

## Phase 18: Home for the Whole App

The app opens on DoughLab, so what is planned in Recipes is easy to miss. A new first tab answers: what is happening now, what is next, and what do I need to buy?

**Decisions:**

* The bottom bar becomes **Home** (*Start* in Polish), **DoughLab**, **Recipes**. The app opens on Home, and back from the other two leads there.
* Home shows only active bakes and planned recipes. Templates, calculators, search and archives stay in their sections.
* A card opens its screen on top of Home, so back returns to Home. The timer's notification and shared recipes still open in their own sections.
* Each section gives Home its items through one contract in `:core:ui`, so Home knows neither doughs nor recipes. No database change and no new library.

### Task 18.1: Rename `:feature:home` to `:feature:dough`

* \[x\] **Task 18.1 Complete**
* **Scope:** the module is DoughLab's first screen, and its name is needed for the real Home. Module, package, `HomeRoute`, classes and docs. Only names change; test tags stay.
* **Acceptance Criteria:** all unit tests and the end-to-end suite pass without changes to the tests' steps.

### Task 18.2: Home Tab (`:composeApp`, new `:feature:home`, `:core:ui`, `:feature:dough`, `:feature:recipes`)

* \[x\] **Task 18.2 Complete**
* **Now:** the running timer's card, and the bakes whose preparation has begun, each with its current step and when the next one starts, even without a timer.
* **Coming up:** other bakes and planned recipes in one list by time, under *Today*, *Tomorrow* and dates, with the section's icon and colours and how much of the shopping is ticked.
* **How did it turn out?** Those whose time has passed. Tapping opens the item, where it is finished with a rating and a note.
* **Nothing planned:** buttons to DoughLab and to Recipes. The app update card moves here from DoughLab.
* **Acceptance Criteria:**
  * `commonTest` covers grouping by day (also around midnight), the current step, items whose time has passed, and items that can't be read.
  * The same bake can be open in Home and in DoughLab at once, and finishing or deleting it in one closes it in the other. This is the main technical risk, since both stacks are drawn by one `NavDisplay`.
  * The chosen section and all three back stacks survive process death, and a new dough category needs no change on Home.

### Task 18.3: One Shopping List (`:feature:home`, `:feature:dough`, `:feature:recipes`)

* \[x\] **Task 18.3 Complete**
* **Scope:** a card on Home with the number of things left to buy opens a list of everything unticked, grouped by bake or recipe, in the planned size. Ticking there ticks it in the bake or recipe too. One button shares the whole list to Keep.
* The same ingredient in two dishes stays two rows: names are free text and units differ, so adding them up could be wrong.
* **Acceptance Criteria:** `commonTest` covers both kinds of items and scaled amounts. A tick made on either screen shows on the other, and something ticked by mistake can be unticked before leaving the list.

Every task updates SPEC.md, DESIGN.md and CLAUDE.md, and passes the end-to-end suite on a shrunk build. 18.2 and 18.3 also get previews and screenshots in both themes, both languages and large text, and the user tries them in the test app before release.

## Phase 19: Edit a Recipe With Gemini

A saved recipe goes to Gemini as a prompt, the user talks the change through, and the answer is pasted back into the same recipe after a look at what changed. See `SPEC.md` section 5.6. Phases 19 to 21 are released together, after 21.4.

**Decisions:**

* Copy and paste through the clipboard. No documented way was found to open Gemini with a prompt filled in.
* The prompt works without the skill, so nobody has to upload a new one.
* Nothing is saved before the editor's Save, as with every pasted recipe.

### Task 19.1: Prompt (`:core:recipe`)

* \[x\] **Task 19.1 Complete**
* **Scope:**
  * `RecipeTextWriter` writes a saved recipe in the format `RecipeTextReader` reads.
  * `RecipeChangePrompt` puts it in a prompt with short format rules. Gemini first talks about the change and writes the whole recipe only when the user says so, in the recipe's language.
* **Acceptance Criteria:**
  * `commonTest` covers that writing and reading back loses nothing: sections, ranges, every unit, words, and amounts that don't scale.
  * The user makes two real changes in Gemini on their phone. The answers can be read without problems, and lines nobody talked about are the same. If not, the phase stops here.

### Task 19.2: Copy and Paste Back (`:feature:recipes`)

* \[x\] **Task 19.2 Complete**
* **Scope:**
  * `Change with Gemini` on the recipe screen opens a screen with `Copy prompt` and `Paste from clipboard`. An answer shared to KitchenLab is taken there too.
  * Saving updates the same recipe. Planned copies and the archive stay as they are, and so do the user's own tags, which Gemini doesn't know.
* **Acceptance Criteria:**
  * `commonTest` covers updating the recipe, keeping own tags, and a text without a recipe.
  * The waiting screen and the pasted answer survive process death.

### Task 19.3: What Changed (`:core:recipe`, `:feature:recipes`)

* \[x\] **Task 19.3 Complete**
* **Scope:**
  * The preview marks ingredients and steps that were added, removed or changed, with the old amount next to the new one, and changes of the title, servings, description and tags.
  * Ingredients are matched by name, so a renamed one shows as removed and added.
* **Acceptance Criteria:**
  * `commonTest` covers each kind of change and a recipe without any.
  * End-to-end tests change a recipe this way on a shrunk build, in EN and PL.

## Phase 20: Cooking Mode

A planned recipe can be followed step by step at the counter, with timers. See `SPEC.md` section 5.8.

**Decisions:**

* Only planned recipes have it. There is no `Cook now` on a recipe itself.
* The app doesn't guess which ingredients belong to a step, because Polish word endings make that unreliable.
* Timers ring like the one in a clock app, until they are stopped.

### Task 20.1: Steps (`:core:database`, `:feature:recipes`)

* \[x\] **Task 20.1 Complete**
* **Scope:**
  * `Cook` on a planned recipe opens one step per page in large text, in the planned size, with progress and the section's name. Swiping or large buttons move between steps, and all ingredients are in a sheet. The screen stays on.
  * The current step is saved with the planned recipe (database version 4 to 5, with a migration). The last page leads to `Finish`.
* **Acceptance Criteria:**
  * Device tests cover the migration with data and saving the step.
  * Closing the app and coming back opens the same step. An archived recipe has no `Cook`.

### Task 20.2: Finding Times (`:core:recipe`)

* \[x\] **Task 20.2 Complete**
* **Scope:**
  * `DurationRecognizer` finds times such as `20 min`, `1,5 godziny`, `1 h 30 min` and `20–25 min` in English and Polish texts. Nothing is saved, so it works on all recipes at once. Times never scale.
* **Acceptance Criteria:**
  * `commonTest` covers both languages, ranges, combined times, several in one text, and numbers that aren't times.

### Task 20.3: Timers (`:core:model`, `:androidApp`, `:feature:recipes`)

* \[x\] **Task 20.3 Complete**
* **Scope:**
  * Tapping a time in a step starts a timer named after the step. A range starts with the shorter time. The user can also set a time of their own and add minutes.
  * Several run at once and are shown on every page. Each rings until it is stopped or a minute is added, also on a locked phone, and survives a restart of the app or phone. The dough timer runs next to them.
* **Acceptance Criteria:**
  * `commonTest` covers starting, adding time, ringing and stopping.
  * On the Pixel 7 Pro, two timers and a dough timer ring on time with the phone locked and the app closed.

### Task 20.4: Final Pass (all modules)

* \[x\] **Task 20.4 Complete**
* **Acceptance Criteria:**
  * Previews and screenshots in both themes, both languages and large text.
  * End-to-end tests cook a planned recipe with a timer on a shrunk build, in EN and PL.
  * The user tries both phases in the test app before the release.

Every task updates SPEC.md, DESIGN.md and CLAUDE.md where they are affected.

## Phase 21: Photos of What You Made

Finished bakes and recipes can have photos, and one of them becomes the picture of the recipe or dough plan. See `SPEC.md` section 5.9. Released together with Phases 19 and 20.

**Decisions:**

* Several photos per finished item, added and removed while finishing it or later from the archive.
* One is the item's main photo: the first one, until the user picks another.
* One is the picture of the recipe or plan, from any time it was made. Until the user picks one, it is the main photo of the newest item that has any. If a picked photo is deleted, the app chooses by itself again.
* Without photos everything looks as before.
* The phone's camera app and the system's photo picker are used, so the app needs no permission.
* Photos stay out of Android's cloud backup, which stops for the whole app above 25 MB. A server of the user's own is to replace that backup in a later release.

### Task 21.1: Saving Photos (`:core:model`, `:core:database`, `:androidApp`)

* \[x\] **Task 21.1 Complete**
* **Scope:**
  * The app keeps its own copy of a photo, turned upright, scaled down to about 2000 px and without location data.
  * Photos have a table of their own, which also holds both choices (database version 5 to 6, with a migration). Deleting an item deletes its files, and files left over from a sheet that was never confirmed are cleaned up.
* **Acceptance Criteria:**
  * Device tests cover the migration with data, adding, both choices, deleting a chosen photo, deleting an item and cleaning up.
  * Device tests cover that a copy is upright, scaled and has no location.

### Task 21.2: Adding and Seeing Photos in the Archive (`:core:ui`, `:core:planner`, `:feature:dough`, `:feature:recipes`)

* \[x\] **Task 21.2 Complete**
* **Scope:**
  * Coil loads photos in the background at the size they are shown in.
  * The finish and edit sheets get `Take photo`, `Choose photo` (several at once) and a row of previews. What was typed survives the trip to the camera, also if Android ends the app meanwhile.
  * Archive cards show the main photo in place of the icon. An opened item shows it large on top, with the others in a row below. A tap opens a photo full screen, where the user swipes between them, makes one the main photo or the picture of the recipe or plan, and deletes it.
* **Acceptance Criteria:**
  * Both ways of adding a photo work on the Pixel 7 Pro, and a long archive scrolls smoothly there.

### Task 21.3: Picture of the Recipe and Plan (`:core:ui`, `:core:planner`, `:feature:*`)

* \[x\] **Task 21.3 Complete**
* **Scope:**
  * A wide photo on top of the header of a recipe, planned recipe, saved plan and bake, with the text below it.
  * A small photo in place of the icon in the lists of both sections and on Home.
* **Acceptance Criteria:**
  * A picked photo appears everywhere at once, and deleting it brings back the automatic one or the icon.

### Task 21.4: Final Pass (all modules)

* \[x\] **Task 21.4 Complete**
* **Acceptance Criteria:**
  * Previews and screenshots in both themes, both languages and large text.
  * End-to-end tests add a photo and use it as a picture on a shrunk build, in EN and PL.
  * The user tries it in the test app before the release.

Every task updates SPEC.md, DESIGN.md and CLAUDE.md where they are affected.

---

## Phase 22: Backup and Sync on the User's Own Server

Whoever loses the phone installs the app, enters the server's address and key and gets everything back, photos included. See `SPEC.md` section 5.10. It replaces Android's backup.

**Decisions:**

* The server is Ktor with JetBrains Exposed on one SQLite file and a photo folder. It runs in Docker on the user's NAS, which pulls the image from GitHub's container registry.
* The phone reaches it through Tailscale, at a subdomain of the user's with HTTPS. The user sets up DNS, the reverse proxy and the certificate, and the app only checks that the certificate is valid.
* The repository and the APKs are public, so no key and no address is in them. The server reads its keys from its configuration, and the user pastes one into the app once.
* The app doesn't ask for `ACCESS_LOCAL_NETWORK`: on the Pixel 7 Pro, syncing through Tailscale worked without it. An address in the home network itself would need it, and calls there time out.
* One phone for now, but what would be hard to change later is built for several devices.
* The server keeps old versions and deleted items for 90 days, with their photos.
* Photos are sent only on Wi-Fi, unless the user taps a button. Everything else syncs on any network.
* Android's backup is turned off last, once restoring from the server is proven.

### Task 22.1: Server (new `:core:syncmodel`, new `:server`)

* \[x\] **Task 22.1 Complete**
* **Scope:**
  * The API's models, shared by the app and the server, and the first JVM target.
  * Documents with revisions, deletion marks, history and keys, each key with data of its own.
* **Acceptance Criteria:**
  * Server tests cover two devices changing the same item, repeated requests, separate data for each key and a wrong key.

### Task 22.2: Photos and Running It (`:server`, `.github/workflows`)

* \[x\] **Task 22.2 Complete**
* **Scope:**
  * Storing photos, and removing old versions, deleted items and their photos after 90 days.
  * A Docker image for Intel and ARM, published by the release workflow, with a compose file, a setup guide and a command that brings back a deleted item.
* **Acceptance Criteria:**
  * The user's NAS runs the pulled image, and data survives replacing the container.
  * Tests cover the clean-up and bringing back a deleted item.

### Task 22.3: Upload From the Phone (`:core:database`, new `:core:sync`)

* \[x\] **Task 22.3 Complete**
* **Scope:**
  * Finding what changed since the last sync by comparing hashes, with tables of their own for the items and the server (database version 6 to 7, with a migration).
  * Sending it, and starting over if the server is empty, new or restored from an old copy.
* **Acceptance Criteria:**
  * Device tests cover the migration with data, each kind of item, deletion, being offline and an interrupted sync.

### Task 22.4: Settings, Sync Screen and Background Sync (new `:feature:settings`, `:feature:home`, `:composeApp`, `:androidApp`)

* \[x\] **Task 22.4 Complete**
* **Scope:**
  * A settings screen opened from an icon on Home, the entry point for this and later settings. It starts with `Sync` and the app's version.
  * The sync screen has the address and key, the last sync, errors, how many changes are waiting and `Sync now`. What concerns photos comes with 22.6.
  * Syncing when the app opens, shortly after a change and in the background through WorkManager.
  * A card on Home if syncing has failed for 3 days.
* **Acceptance Criteria:**
  * Changes sync after the app is closed.
  * Previews and screenshots in both themes and both languages.

### Task 22.5: Restore (`:core:sync`, `:core:database`)

* \[x\] **Task 22.5 Complete**
* **Scope:**
  * Downloading into an empty or used app, safe to interrupt. The same way brings changes from the server on every sync.
* **Acceptance Criteria:**
  * A wiped emulator shows the same data as before, including built-in and own tags on recipes.
  * A change made through the server's API appears in the app, and a document of a newer format is left alone.

### Task 22.6: Syncing Photos (`:core:sync`, `:core:database`)

* \[x\] **Task 22.6 Complete**
* **Scope:**
  * The sync screen shows how many photos are waiting, and `Send photos now` when they wait for Wi-Fi. This replaces its line that photos aren't copied yet (`sync_without_photos`).
  * Upload and download of photo files. `PhotoRepository.cleanUp` already keeps a photo whose file is missing if the server knows it, since 22.5: a restored phone would otherwise have deleted all of them there.
* **Acceptance Criteria:**
  * A restored phone gets every photo back, and a missing file is never taken for a deletion.
  * Photos wait for Wi-Fi until the button is tapped.

### Task 22.7: Final Pass (all modules)

* \[x\] **Task 22.7 Complete**
* **Scope:**
  * Turning off Android's backup, for the cloud and for moving to another phone, after everything else here has passed.
* **Acceptance Criteria:**
  * End-to-end tests against a local server on a shrunk build, in EN and PL.
  * A full restore on the Pixel 7 Pro.
  * With Android's backup off, a reinstalled app starts empty.
  * The user tries it in the test app before the release.

Every task updates SPEC.md, DESIGN.md and CLAUDE.md where they are affected.

---

## Phase 23: Make It Again, Server Copies and Trash

What was made once can be made again straight from the archive, the server's data survives losing the NAS, and what was deleted can be brought back in the app. The three parts don't depend on each other.

**Decisions:**

* `Bake again` and `Cook again` copy the dish as it was made that time, in the same size, even if its plan or recipe was changed or deleted since. A label says when it was changed and opens today's version.
* The server makes an encrypted copy of its data once a day into a folder of its own, which the user's NAS worker mirrors to Google Drive, deletions included. The server therefore removes old copies itself, and only after a new one was made and checked. It keeps the last 7.
* The copies are locked with one more key, `KITCHENLAB_BACKUP_KEY`, in the open `age` format, so that its usual tool opens them too. Without the key, no copies are made. After a change of the key, all copies are made again.
* The trash works offline and without a server: a deleted item stays on the phone with its photos until the server has it and can bring it back, or for 90 days if the server never had it.
* Emptying the trash removes the items from the phone and the server at once. The copies still hold them until the last of the 7 is replaced.
* Older versions of a recipe aren't needed in the app.

### Task 23.1: Make It Again (`:core:database`, `:core:planner`, `:feature:recipes`, `:core:ui`)

* \[x\] **Task 23.1 Complete**
* **Scope:**
  * `Bake again` on an archived bake and `Cook again` on an archived recipe, with the sheets that ask for the day and time, and for recipes also the size.
  * The new copy has no ticks, result or photos, and belongs to the same plan or recipe, so its last result and picture still show.
  * A label in the sheet if the plan or recipe was changed since. Tapping it opens today's version, which can be planned from there.
* **Acceptance Criteria:**
  * Both work from the archive in EN and PL, also after the plan or recipe was deleted.
  * The label shows only after a real change.

### Task 23.2: Server Copies (`:server`)

* \[x\] **Task 23.2 Complete**
* **Scope:**
  * Before anything else, checking that a maintained `age` library exists for the server.
  * A consistent, compressed and encrypted copy of the database once a day while the server runs, with the date in its name. Each photo is encrypted once into a file of its own, and its copy goes only when none of the 7 needs it. A file gets its final name only when it is complete.
  * A command that fills an empty `data` folder from the copies, and the folder and key in `compose.yaml` and the setup guide.
* **Acceptance Criteria:**
  * An empty server filled from the copies has the same data and photos.
  * A wrong key is refused, and old copies are removed only after a new one was made.

### Task 23.3: Trash on the Server (`:core:syncmodel`, `:server`)

* \[x\] **Task 23.3 Complete**
* **Scope:**
  * API calls that list what was deleted, bring an item back and delete it for good, with its old versions and photos. The date of the last copy is in the API too.
* **Acceptance Criteria:**
  * Tests cover listing, bringing back with photos, deleting for good without touching anything else, and separate data for each key.

### Task 23.4: Trash in the App (`:core:database`, `:core:sync`, `:feature:settings`)

* \[ \] **Task 23.4 Complete**
* **Scope:**
  * A table for deleted items (database version 8 to 9, with a migration), which keeps them with their photo files until the server has them.
  * `Trash` in Settings with recipes, planned recipes, plans, bakes, topping sets, own tags and single photos: `Bring back`, `Delete for good` and `Empty trash`. The dialogs that delete something say that it can be brought back for 90 days.
  * The sync screen shows when the server's last copy was made and warns after 3 days.
* **Acceptance Criteria:**
  * Each kind of item comes back from the phone while offline, and from the server after a sync.
  * No photo is lost if it was deleted before it was sent, and an emptied trash stays empty after a sync.
  * With an older server, the app says to update it.

### Task 23.5: Final Pass (all modules)

* \[ \] **Task 23.5 Complete**
* **Acceptance Criteria:**
  * End-to-end tests in EN and PL.
  * On the user's NAS: the new image runs with the key, the worker uploads a copy, and that copy from Google Drive was opened once.

Every task updates SPEC.md, DESIGN.md and CLAUDE.md where they are affected.

---

## Later, Not Planned Yet

* Search across both sections, and *Make it again* on Home with the best-rated bakes and recipes.
* Photos of a recipe that wasn't cooked yet, and cropping them.
* **Photos only on the server:** the app deletes its copies of older photos to save space, and Coil loads them from the server when they are shown. The copies of Phase 23 come first, because the server would then have the only one.
* **More devices and other apps:** accounts, a web or desktop app and an MCP server on the API of Phase 22. Then also merging two versions of an item, asking which to keep, and live updates.
* **Gemini saving recipes directly:** needs acceptance into Google's Connected Apps preview, a paid developer account and every version uploaded to Google Play's internal testing. Publishing isn't needed. Judged too complicated for now.
* **Recipe from a link or free text:** read the recipe data many sites embed in their pages first, and use on-device AI only for the rest. The result always opens in the editor before it is saved.
* Pasta dough calculator in the Dough section, linked from recipes such as lasagna. `DoughConfig` first needs to allow doughs without yeast and fermentation.
* Assistant on the recipe screen.
