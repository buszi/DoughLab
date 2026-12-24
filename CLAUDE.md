# KitchenLab

Local-first cooking app: dough planners (pizza and focaccia) and written recipes. The app is called KitchenLab, and DoughLab is its dough section. Only the signing key alias (`doughlab`) keeps the old name for good: don't rename it. Kotlin Multiplatform + Compose Multiplatform, Android-only target for now (Android 17 / API 37).

## Source documents

Read the relevant section before starting a task; don't work from memory of them.

- `SPEC.md`: architecture, module boundaries, contracts, data layer, AI integrations.
- `DESIGN.md`: colors, typography, components, screen layouts. Read before any UI work.
- `PLAN.md`: ordered tasks with acceptance criteria. This is the progress tracker.

## Workflow

- Work one PLAN.md task at a time, in order. Tick its checkbox only after every acceptance criterion was actually run and passed; if one can't be run, say so and leave it unticked.
- Look up current library docs/versions before adding a dependency (Room KMP, Koin Annotations, AppFunctions, `MetricStyle` all move quickly). All versions go in `gradle/libs.versions.toml`.

## Build setup

- All modules from SPEC.md section 3 exist; those without a `src/` folder are still empty. `App()` lives in `:composeApp`.
- `build-logic/` holds the convention plugins. KMP modules apply `kitchenlab.kmp.library`, or `kitchenlab.kmp.compose` if they contain UI. SDK levels, namespace (derived from the module path) and `commonTest` are set there, not per module.
- `kitchenlab.module-rules` fails the build on forbidden module dependencies. A new module outside `:core:*` / `:feature:*` needs a rule in `ModuleRulesPlugin.kt`.
- Modules with Koin definitions also apply `kitchenlab.kmp.koin` (KSP with the compile-time config check). List the Koin modules you inject from in `@Module(includes = [...])`, or the check fails with "Unreachable definition". Add new feature Koin modules to `AppKoinModule` in `:composeApp`.
- The KSP-generated `.module` extension is only visible from Android source sets, so tests that need it go in `androidHostTest`.
- `:core:ui` holds `KitchenLabTheme`, the shared components (such as `DayAndTimeSteppers` and the tabs of both sections, `CountedTabRow`) and the font. Use `TextStyle.tabular()` for numbers. Dialogs and bottom sheets don't inherit the test tags from `App()`, so one that isn't a `KitchenLabSheet` or `KitchenLabDialog` needs `Modifier.exposeTestTags()` on its content.
- Generated resources are `<module namespace>.resources.Res`.
- `:core:planner` holds what dough planners share: `CalculatorViewModel`, `CalculatorScaffold`, inputs, the saved plan screen, the assistant chat and the dough texts. Its inputs go in `InputGroup`s, each with an icon. A new dough implements `EditableDoughConfig` and extends `DoughPlannerDescriptor`; its feature adds only its inputs, topping names and routes. `:feature:focaccia` is the shortest example.
- Feature modules apply `kitchenlab.feature` (Compose, Koin, serialization, `:core:model`, `:core:ui`). Navigation is Navigation 3: each feature exposes its `NavKey` routes, a `SerializersModule` listing all of them (a missing one crashes when the back stack is saved) and an `EntryProviderScope<NavKey>` extension, all wired in `AppNavigation.kt`; `:feature:home` opens planners and saved plans only through `PlannerDescriptor` (`route`, `planRoute`, `describePlan`).
- A card opens its screen with an animation if it has `Modifier.growsInto(route)` with the very route it opens (`:core:ui`). `AppNavigation` marks every screen with its own route, so nothing else is needed. Only one card on a screen may have the same route. The bottom bar lies above the screens, and `AppScreen` leaves room for it. A screen that is going back stays composed until its animation ends, but takes no taps. Its effects still run, so one that must not (such as taking a shared recipe) goes in `repeatOnLifecycle(RESUMED)`.
- Animations take their specs from `MaterialTheme.motionScheme`, never durations of their own (DESIGN.md section 3). Swiping tabs use `rememberTabPagerState`: tell it about taps with `select`, or one made during a swipe is lost.
- Every bottom sheet is a `KitchenLabSheet` with a `SheetContent`, and every dialog a `KitchenLabDialog` (`:core:ui`), which also expose the test tags. Numbers that change are shown with `RollingText`: it animates only the drawing, so never animate a value itself. A part of a screen that isn't always there opens with `Unfold`. An icon that several modules use goes in `:core:ui`.
- A category's colours and icon shape are `PlannerCategory.colors` and `shape` in `:core:ui`. Icons of steps and ingredients come from the planner (`stepIcon`, `ingredientIcon`): the common ones are in `DoughIcons.kt`, and a new topping key needs one next to its name.
- Home keeps the ids of plans and bakes with its tab in `HomeSelection`, as `RecipeListSelection` does, so that it notices changes made on another screen even if Android ended the app in the meantime.
- The app has two sections, `AppSection.DOUGH` and `AppSection.RECIPES`, each with a back stack of its own in `AppNavigator`. The bottom bar shows only on their first screens. `:feature:recipes` doesn't use `PlannerDescriptor`; its amounts are formatted by `amountText`.
- Screen state that must survive process death goes through Respawn: one small `@Serializable` class in `savedStateHandle.respawnMutableStateFlow(...)`, with derived values recalculated. Test it on a device, since JVM tests have no `Bundle`.
- Results passed back between screens go through Boomerang (`io.github.buszi.boomerang`), not yet added. For panes or sheets that stay visible, use its `ObservableBoomerangStore`.
- The current time, time zone and calendar maths come from the injected `core.model.time.TimeCalculator`, never from `Clock.System` or `TimeZoneContext` in a ViewModel. Tests give it a fixed clock and zone.
- Saved plans store localization keys (`DoughIngredientKeys`, `DoughStepKeys` and each category's own, such as `PizzaIngredientKeys`) and the category's `DoughConfig` as JSON. Never rename the keys, and give new config fields a default, or old plans stop loading. A new key also needs an entry in `DoughTexts.kt`, or in the feature's topping names.
- Saved plans are templates. `PlanRepository.startBake` copies one into a bake, a row of its own with a `targetBakeAt` and its own checklist. `finishBake` archives it, and `deletePlan` removes it for good. `observePlans` leaves out finished bakes, which `observeFinishedBakes` lists for the archive. The saved plan screen shows a finished bake read-only (`PlanDetailUiState.Ready.archived`, with `isBaking` false), so a new control there must be hidden for it. Nothing done to a bake may change or delete the plan. Dates belong to the bake, so don't put them in a `DoughConfig`.
- Each ball or pan of a plan has its own `ToppingSet` (`SavedPlan.toppings`, unscaled; read it through `DoughConfig.toppingsFrom`, since old plans have none). A category gives its classics in `classicToppings` and the size of each pan in `toppingScales`, and names both in its topping names. `SavedPlan.ingredients` is only the shopping list: change toppings together with it through `withToppings`. The dough's weights are always calculated.
- The live timer is `FermentationSessionTracker` in `:core:model`, implemented in `androidApp/.../session` and bound in `sessionModule`. Koin's config check can't see it, so inject it with `@Provided`. The stage is always calculated from the clock (`FermentationSession.stageAt`), and an exact alarm wakes the app at each change.
- AI integrations call the use cases in `:core:ai`, which return their own `@Serializable` models because `:androidApp` can't see the category modules. They read saved plans through `DoughPlanner.readConfig`, and `PizzaDoughRequest` also takes focaccia. They throw `IllegalArgumentException` for bad input and `NoSuchElementException` for missing plans or ingredients.
- AppFunctions live in `androidApp/.../appfunction`. KDoc there is read by agents, so keep ranges and defaults in it in step with the code, and document DTO properties inline. An omitted optional value arrives as null or empty, never as its declared default. Function IDs contain `BaseKitchenLabAppFunctionService`, so don't rename it.
- AppFunctions are the tools of the in-app assistant and closed to other apps (`ACCESS_LEVEL_SELF`), so `adb` can list them but not run them. A new function needs that annotation, and one that changes data must also ask the user in `PlanTool`.
- The assistant is `CulinaryAssistant` in `:core:ai`, implemented by `GeminiNanoAssistant` in `androidApp/.../assistant` and bound in `assistantModule` (`@Provided`, like the timer). It sends the whole open plan with every question (`DescribeSavedPlanUseCase`), so new plan data the model should know goes there, and only the functions in `PlanTool.NAMES` are given to it. Its calls are logged under `PlanTool`. The preview model sometimes writes a call into its answer instead of making it; `WrittenCallParser` finds those, and they go through `PlanTool` like the others. Emulators have no AICore, so the button is hidden there. To test the chat, run a copy of the project whose `ask` calls the tools directly, and use the test app, since R8 breaks ML Kit more easily than the rest.
- `PizzaConfig` and `FocacciaConfig` are the saved plan formats. Create plans with `DoughConfig.toDraft`, so the app and AI save the same thing.
- A Live Update shows about 6 characters per metric: use `stepShortTitle` there. Check it with `adb shell dumpsys notification --noredact` (`PROMOTED_ONGOING`, `MetricStyle`).
- The app updates itself from GitHub releases: `AppUpdater` in `:core:model`, implemented in `androidApp/.../update` and bound in `updateModule` (`@Provided`, like the timer). It works only in the `release` build type, since the others have another signature or id. To test it, install a release build (`-Pkitchenlab.release=true`) signed with a throwaway key on a separate emulator, and serve a newer one signed with the same key. Both need `GitHubRelease.RELEASES_URL` changed to `http://127.0.0.1:<port>` with `adb reverse`, since Android 17 blocks local network addresses such as `10.0.2.2`.
- The app's version is `kitchenlab` in `gradle/libs.versions.toml`. The user starts `.github/workflows/release.yml` by hand to release it as `v<version>`. The `versionCode` is calculated from it in both `androidApp/build.gradle.kts` and `GitHubRelease`: keep them the same. Raise the version only when the user asks.
- `GitHubReleaseClient` reads the latest tag from the redirect of `releases/latest`. Don't use GitHub's REST API there: its limit of 60 requests an hour is per IP address, which mobile networks share. The APK's URL is built from the tag, so keep its name the same in `GitHubRelease` and `release.yml`.
- Release builds are shrunk by R8, whose version is pinned in `libs.versions.toml`. Code reached only by reflection can break there while debug builds work, so after adding a library or serialization, run the end-to-end tests, which use the shrunk test app.
- The test app is the `trial` build type: `KitchenLab Test`, shrunk like a release, with the id `io.buszi.kitchenlab.trial` and data of its own next to the real app. It is the default, and the `release` build type exists only with `-Pkitchenlab.release=true`, which `release.yml` passes. It has a floating button that copies its logs (`androidApp/src/trial`), the way to learn what the AI does on the user's phone. Add a new log tag to `LogReader`, and log what the user cooks only if the build type isn't `release`. The end-to-end tests hide the button. When a feature is ready to try, build `:androidApp:assembleTrial`, check it on an emulator and give the user the full path of the APK. They install it themselves: never connect to their phone.
- `:core:recipe` holds written recipes and depends on no other module. `AmountRecognizer` turns typed steps and notes into `ScalableText`, `Recipe.scaled` gives a copy only for reading, and amounts are shown through `rounded()` if the recipe is scaled and `exact()` if not. Never rename the values of `RecipeUnit` or the serial names, since recipes are saved with them. Features read and save recipes through `RecipeRepository`, and new fields need a default.
- `gemini/kitchenlab-recipe/SKILL.md` is the skill the user imports into Gemini, and `RecipeTextReader` in `:core:recipe` reads what it writes. Change the format in both and in SPEC.md 5.6. What can't be read is kept and marked `isUnclear`, never dropped, and the editor points it out until its card was opened and closed (`RecipeDraft.unclearIds`). A new kind of mistake needs an `ImportProblemKind` and its text in `problemText`, which both the user and Gemini read. After changing the skill, remind the user to upload it again.
- A recipe is scaled only while planning it and on the planned recipe's screen. Both keep the size as the user chose it (`ChosenSize`: 800 g of the main ingredient, or 12 servings), calculate the factor from it with `Recipe.inSize` and change it with `ScaledRecipe.sizeAfter`. Show an ingredient's amount through `ScaledRecipe.displayAmount`, because the chosen number isn't rounded.
- A pasted recipe is kept as text (`RecipeDraft.pastedText`) while its preview is shown, and read again when needed. It replaces the draft only on `ContinueInEditor`.
- Shared text goes from `ShareActivity` through `MainActivity` and `AppNavigation` to `SharedRecipeInbox`, and the editor on the screen takes it if it is waiting or shows a preview. If not, it opens another editor on top (`RecipeEditorRoute.forShared`), so nothing being edited is replaced.
- Recipes are templates, like saved plans. `PlannedRecipeRepository.planRecipe` copies one with a `ChosenSize` and a date, and only the copy has ticks. `finish` archives it and `delete` removes it for good. Nothing done to one may change the other. `RecipeRoute` shows the template and `PlannedRecipeRoute` the copy, read-only once it is finished, so a new control there must be hidden for `archived`; they share `recipeIngredients` and `recipeSteps`. `RecipeListSelection` keeps the chosen tab and tags together with the ids on both lists, so that the list notices what was planned or saved on another screen even if Android ended the app in the meantime.
- How a bake or planned recipe turned out is its `CookingResult` (`:core:model`), saved in its own row. `FinishSheet` in `:core:ui` asks for it, and it must be saved before finishing, because the screen closes then. The last one is found through `sourcePlanId` or `recipeId`, which may point to something already deleted. For a plan or bake, get it with `observeLastResultFor`, which knows which of the two it was given.
- The archive screen is `ArchiveContent` in `:core:ui`, and each section fills it from a ViewModel of its own (`BakeArchiveViewModel` in `:feature:home`, `RecipeArchiveViewModel` in `:feature:recipes`). The usual screen shows an archived item read-only when its state has an `ArchivedUi`, and closes instead if the user has just finished it there. Date archived things with `cookedAt` and show them with `DateFormat.dayAndYear`.
- Tags are rows of their own, not part of a `Recipe`: read them from `SavedRecipe.tags`, and save them with the recipe through `RecipeRepository` or by tag through `TagRepository`. `BuiltInTag` in `:core:recipe` lists the built-in ones. Their keys are saved, so never change or remove one. A new one needs no migration, since `BuiltInTagSeeder` adds what is missing each time the database opens. Their names depend on the language, so callers pass them (`builtInTagNames()` in `:feature:recipes`) to `TagRepository`, which then refuses a name that is already taken. `hasName` in `:feature:recipes` tells the user about it while they type, and must compare names as `RoomTagRepository` does. A new built-in tag also needs its name in `TagName.kt` and both languages, and a line in the Gemini skill that says when it fits (`SkillExamplesTest` checks it).
- `TagJudge` in `:core:ai` is the AI that says which tags fit a recipe, implemented by `GeminiNanoTagJudge` in `androidApp/.../tagging` and bound in `taggingModule` (`@Provided`, like the timer). Its question, the limits in `TagLikelihood` and `MAX_TAGS` come from trials on the user's phone (PLAN.md 15.1), so don't change them without another one. `Recipe.toModelText` is what it reads. It may only suggest: a tag is assigned when the user saves. Emulators have no AICore, so there the use cases compare names.
- Lists go to other apps through `ShareListButton` in `:core:ui`, with lines made by `listLine`. Google Keep makes a checkbox of every line, so add no headings or list marks.
- Read the clipboard through `Clipboard.readText()` in `:core:ui`, and only when the user asks for it, since Android shows a notice each time.
- The recipe editor works on a `RecipeDraft`, which keeps what was typed even if it can't be saved yet, and `toDraft` and `toRecipe` convert it. A new recipe field needs both. Pasted tags the app doesn't know stay names in `RecipeDraft.newTags` and are added only when the recipe is saved. Change a `ScalableText` with `retyped` and `withScaling`, never by recognising it again, or the user's choice of what scales is lost.
- Numbers, units and dates are formatted with `core.ui.format`, never by hand.
- Koin silently ignores annotations on `actual` classes, and the config check doesn't notice. Provide them through an annotated function in `androidMain` instead.
- Room is Room 3: package `androidx.room3`, not `androidx.room`. Features use `PlanRepository`, never DAOs or entities. Changing an entity needs a version bump and a migration; commit the new file in `core/database/schemas/`.

## Commands

Base package and applicationId: `io.buszi.kitchenlab`. KMP modules use `com.android.kotlin.multiplatform.library`, which has no build variants, so there are no `*Debug*` test tasks in them.

```sh
./gradlew :androidApp:assembleTrial          # build the test app for the user's phone
./gradlew :androidApp:assembleDebug          # build the APK for development
./gradlew :androidApp:installDebug           # install on the running emulator
./gradlew :<module>:testAndroidHostTest      # commonTest + host tests on the JVM
./gradlew :<module>:connectedAndroidDeviceTest  # device tests (needs an API 37 emulator)
```

Pass several tasks to one `./gradlew` call rather than starting several: parallel execution and the configuration cache are on, and separate invocations block on the project lock.

```sh
python3 e2e/mvp_smoke_test.py --udid <emulator>  # whole test app through Appium, on a clean install
```

The end-to-end tests delete the app's data, so run them on a separate emulator, never on the one with the user's plans. Start one with `-read-only -port <port>`, which leaves the saved image alone, and check that it is yours and running before using it: if the user's own emulator is open, it won't start. Update them when a flow or test tag they use changes. Swipe between tabs with `swipe_sideways`. In a long list, use `scroll_in` instead of `scroll_to`, which starts from the top each time.

Appium skips installing an APK whose `versionCode` is already on the device, so it silently tests an old build. Set `appium:enforceAppInstall` to true, or run `:androidApp:installDebug` first.

## Hard rules

- No underscore prefixes. The private mutable side of a state is prefixed `mutable`: `mutableUiState` behind `uiState`.
- One model per file, named after the type. Group related models into subpackages (e.g. `core.model.ingredient`, `core.model.planner`).
- `commonMain` never imports `android.*` or `java.*`. Use `kotlin.uuid.Uuid`, `kotlinx.datetime`, `kotlinx.serialization`.
- `:feature:*` depends only on `:core:*`, never on another feature. Only `:composeApp` aggregates features.
- `:core:model`, `:core:math`, `:core:pizza` and `:core:focaccia` have no UI or database dependencies (`StringResource` references are the one exception).
- Before editing `:core:*` or `:feature:home` for a feature, ask whether adding `:feature:pasta` would need the same edit. If so, put it behind `PlannerDescriptor`.
- Pizza-only models and math go in `:core:pizza`, used only by `:feature:pizza` and `:core:ai`. A new category gets its own `:core:<category>` module, registered in `ModuleRulesPlugin.kt`. `:core:math` is for code any dough can use.
- `:core:math` and `:core:<category>` formulas get `commonTest` coverage before any UI uses them.
- Split screens into stateful `*Screen` (ViewModel) and stateless `*Content(uiState, onEvent)`.
- Every component and screen has at least one preview in its own file: `@PreviewLightDark`, wrapped in `PreviewSurface`, showing its meaningful states. Sample text in previews may be hardcoded.
- No hardcoded UI strings: every label, unit and search tag goes in both `values/` (EN) and `values-pl/` (PL). Don't escape apostrophes there: Compose resources would show the backslash. Use `’`.
- Every interactive element and key readout gets a stable `Modifier.testTag`; Appium locates by tag, never by text.
- Numeric readouts use tabular numerals (`tnum`); touch targets are at least `48.dp`.
- No `BundledSQLiteDriver` on Android. No API keys in version control: the repository is public.
