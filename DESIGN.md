# Design Specification: KitchenLab (Compose Multiplatform / Material 3)

## 1. Visual Direction & Kitchen Ergonomics

* **Aesthetic:** Warm and expressive — a modern craft bakery with the precision of a kitchen scale. Filled cards in colour, big titles and key numbers, and an icon for each category, step and kind of ingredient.
* **Phase 17:** screens are redone one task at a time. Those that aren't yet still have outlined cards.
* **Readability:** High contrast, generous whitespace, and clear visual hierarchy designed to be read from across a kitchen counter with floury hands.
* **Touch Targets:** Minimum `48.dp` height/width for all interactive controls (steppers, chips, checkboxes, segmented buttons).
* **Tabular Numerals:** ALL gram weights, hydration percentages, baker's percentages, temperatures, and timers MUST use `fontFeatureSettings = "tnum"` (tabular numerals) so numbers never jitter when sliders or steppers update.
* **Adaptive Layouts:** Layouts must gracefully handle standard phones, narrow floating **Android 17 App Bubbles**, and wider screens (using `WindowSizeClass` / responsive padding).
* **App Icon:** A cooking pot whose lid is the top of a lab flask, with sauce, bubbles and a basil leaf, in cream on Terracotta Oven. The source is `design/kitchenlab-icon.svg`. In `:androidApp` it is an adaptive icon: `ic_launcher_foreground`, plus `ic_launcher_monochrome` for themed icons. `ic_notification` is the same pot without details. Change them together.

---

## 2. Color System (`:core:ui` Material 3 `ColorScheme`)

### Light Theme (Primary)

| Token | Hex | Compose Role | Usage |
| --- | --- | --- | --- |
| Flour Canvas | `#FAF7F2` | `background` | Main screen canvas |
| Surface Card | `#FFFFFF` | `surfaceContainerLowest` | Cards, search bar, inactive chips |
| Warm Stone | `#F3EDE4` | `surfaceContainerLow` / `surfaceVariant` | Input containers |
| Elevated Stone | `#EAE1D5` | `surfaceContainerHigh` | Pressed states, dividers, slider tracks |
| Terracotta Oven | `#B04F2C` | `primary` | Primary CTAs, active chips, hydration slider, key highlights |
| On Primary | `#FFFFFF` | `onPrimary` | Text/icons on Terracotta |
| Terracotta Tint | `#F9DDD1` | `primaryContainer` | Everything pizza, selected segmented control, active preset chip fill |
| On Primary Container | `#5C220D` | `onPrimaryContainer` | Text/icons on Terracotta Tint |
| Olive Sage | `#5C6E58` | `secondary` | Active fermentation status, checked states |
| Olive Tint | `#D9E4D4` | `secondaryContainer` | The step that is running, count badges |
| On Secondary Container | `#212B1F` | `onSecondaryContainer` | Text/icons on Olive Tint |
| Espresso Charcoal | `#1E1A17` | `onBackground` / `onSurface` | Primary headings, gram values |
| Warm Umber | `#5E554E` | `onSurfaceVariant` | Subtitles, baker's %, secondary metadata |
| Hairline Border | `#DED6CA` | `outlineVariant` | Subtle 1.dp card borders & table dividers |
| Error Brick | `#B3261E` | `error` | Out-of-range warnings, destructive actions |

### Dark Theme (Secondary)

| Token | Hex | Compose Role |
| --- | --- | --- |
| Charcoal Hearth | `#161311` | `background` |
| Dark Card Fill | `#26211D` | `surfaceContainerLowest` |
| Dark Surface | `#211D1A` | `surfaceContainerLow` |
| Dark Card | `#2A2521` | `surfaceContainer` |
| Warm Terracotta | `#E07A54` | `primary` |
| On Primary Dark | `#3B1305` | `onPrimary` |
| Terracotta Dark Container | `#542413` | `primaryContainer` |
| Soft Olive | `#8FA38A` | `secondary` |
| Olive Dark Container | `#283326` | `secondaryContainer` |
| Cream Text | `#F5EFE8` | `onBackground` / `onSurface` |
| Muted Stone | `#B8AEA4` | `onSurfaceVariant` |
| Dark Border | `#3D3630` | `outlineVariant` |

### Categories

**Contrast:** text has at least 4.5:1 and icons 3:1 (WCAG AA) in both themes. `primary` reaches that on every surface up to `surfaceContainerLow`. On darker ones, use it only for icons and write in `onSurface` or `onPrimaryContainer`; that is why dialogs are `surfaceContainerLow` instead of Material's default.

**Headings:** the parts of a screen start with `PartTitle` (`titleLarge` with an icon), and groups of inputs with a `titleMedium` heading.

`PlannerCategory.colors` in `:core:ui` gives a container for cards and an accent for the shape behind the icon: pizza is terracotta (`primary`), focaccia wheat (`tertiary`, `#F7E3B8` / `#7A5C2E`), pasta olive (`secondary`), and the others neutral. What is active or done is always olive, whatever the category.

---

## 3. Typography & Spacing Tokens (`:core:ui`)

### Typography

* **Display / Headings:** Geometric sans-serif (e.g., `Plus Jakarta Sans` or `DM Sans` bundled in `composeResources/font`, falling back to `FontFamily.SansSerif`).
* **Numeric / Data Readouts:** Monospace or tabular sans-serif (`JetBrains Mono` or primary font with `fontFeatureSettings = "tnum"`).
* **Scale:**
  * `headlineLarge`: `32.sp`, Bold — The name of a section, and the key numbers of the running timer.
  * `headlineMedium`: `24.sp`, Bold — Screen titles, Total Dough Weight readout.
  * `titleLarge`: `20.sp`, Bold — Titles of cards for planners, plans and bakes.
  * `titleMedium`: `16.sp`, SemiBold — Section headers, planner card titles.
  * `bodyLarge`: `16.sp`, Regular — Ingredient names, checklist items.
  * `bodyMedium`: `14.sp`, Regular — Subtitles, fermentation summaries.
  * `labelLarge`: `14.sp`, SemiBold — Buttons, chips, right-aligned gram values (`tnum`).
  * `labelSmall`: `11.sp`, Medium — Baker's % badges, spec tags (`60–75% hydr.`).

### Spacing & Shapes

* **Screen horizontal padding:** `16.dp`
* **Section vertical gap:** `20.dp`
* **Card internal padding:** `16.dp`
* **Card corner radius:** `24.dp` (`shapes.large`), and `32.dp` (`shapes.extraLarge`) for the main card of a screen
* **Pill / Chip / Search bar radius:** `RoundedCornerShape(50)`
* **Card elevation:** Flat, without a border. A card stands out by its fill.

### Icons

* Single-colour vectors, Material Symbols rounded and filled. Foods that are missing there are drawn in the same style on a `24` grid.
* `ShapeIcon` puts the icon of a category or step on one of the expressive `MaterialShapes`. Each category has its own (`PlannerCategory.shape`): pizza a round scalloped one, focaccia a square one. Ingredient icons stand in a plain circle.
* An icon is decoration next to a label, so it has no content description, unless it is a button of its own.

### Motion

* Every animation takes its spec from `MaterialTheme.motionScheme` (expressive): the *spatial* specs, which bounce a little, for things that move or change size, and the *effects* specs for colour, fading, and whole pages and screens, where a bounce would show what is behind.
* **Screens:** a card marked with `Modifier.growsInto(route)` grows into the screen it opens and back. Otherwise the upper screen slides a little to the side while fading. The screen below only fades and never moves, so that everything around a shrinking card stays where it is. The sections fade into each other. While the user drags a screen back, it moves evenly with the finger (`followFinger`), the only exception to the rule above.
* **Tabs** swipe sideways, and their line follows the finger (`rememberTabPagerState` with `CountedTabRow`).
* **Shapes answer to touch:** cards get rounder while pressed (`pressShape`, `ListSegment`), and buttons and icon buttons squarer (`ButtonDefaults.shapes()`, `IconButtonDefaults.shapes()`).
* **Numbers roll:** in a `RollingText`, changed digits roll up if the number grows and down if it shrinks. Only the drawing is animated: the text is the new one at once, for the layout, screen readers and tests alike.
* **Lists:** items slide when one is added, removed or moved, with `itemMotion` in lazy lists and by themselves in a `SegmentedList`.
* Nothing waits for an animation, nothing moves by itself, and everything changes at once when Android's animations are off.

---

## 4. Shared Components (`:core:ui`)

1. **`KitchenLabSearchBar`**
   * Pill-shaped (`height >= 56.dp`), `surfaceContainerLowest` fill, leading search icon, and a trailing clear button that springs in when non-empty.
2. **`MetricStripCard`** (Active Fermentation Banner)
   * Filled with `secondary`: the **Stage** on top, and under it the **Remaining** time and **Target Temp** in `headlineLarge`, to be read from across the kitchen.
   * The same three values as in the Android 17 Live Update (`MetricStyle`). On Home, where it stands without its bake's card, the plan's title is above them.
3. **`TactileStepperCard`**
   * Used for Ball Count, Ball Weight, Dimensions.
   * Filled with `surfaceContainerLowest`, without an outline, like all input cards. Label with an optional icon on top, large `RollingText` value in center, `-` and `+` circular `48.dp` icon buttons on left/right.
4. **`IngredientRow`**
   * Checkable row (`minHeight = 52.dp`) with custom rounded checkbox, whose tick springs in, an optional icon of the kind of ingredient, ingredient name (left, `weight(1f)`), optional baker's % pill, and bold tabular gram value (right). Can have a small second line, and no checkbox where there is nothing to tick.
   * Checked state applies `0.7f` alpha + strikethrough on label.
5. **`PrepTimelineItem`**
   * Vertical rail (`3.dp` line) with the step's icon on a `ShapeIcon`: active in `secondary` on a burst, upcoming in `primaryContainer`, and completed as a grey circle with a tick instead.
   * A card with the clock time (e.g., `Fri 18:00`), step title, duration, and target temperature badge. The active one is filled with `secondaryContainer` and has a `ProgressWave` that shows how much of the step is over.
6. **`EmptyState`**
   * Used wherever a screen or tab has nothing to show. Centered in the free space, above the keyboard if it is open.
   * Icon on a `128.dp` `ShapeIcon` in `primaryContainer`, a `titleLarge` title and an optional `bodyMedium` hint on what to do next.
7. **`RatingInput`**
   * Five stars with `48.dp` touch targets, springing into `primary` up to the chosen one. Tapping the chosen one again takes the rating away.
8. **`FinishSheet`**
   * The same for bakes and planned recipes: what finishing does, `RatingInput`, a note for next time, photos (11) and a `Finish` button, which works with all of them empty. What was typed is still there after a swipe closes the sheet.
   * `EditResultSheet` is the same sheet for something in the archive: it starts with the saved result and photos, and its button is `Save`.
9. **`RatingStars`** and **`ResultCard`**
   * `RatingStars` shows a rating to read, with `20.dp` stars. `ResultCard` shows it with the whole note and an edit button, or says that there is neither.
10. **`ArchiveContent`**
   * The archive screen of either section: a top bar, a search bar and white cards with the icon the bake or recipe has elsewhere, title, a summary line, the date and year, `RatingStars` and up to two lines of the note on `surfaceContainerLow`. A card grows into the archived item. An `EmptyState` says how something gets there, without a search bar.
11. **Photos** (Phase 21)
   * Photos are cropped to fill their place, except full screen, and fade in over `surfaceContainerHigh`. Text never lies on a photo.
   * In the finish and edit sheets, `Take photo` and `Choose photo` stand side by side above a row of `80.dp` previews, each with a remove button in its corner. With large text, the buttons are below each other.
   * An archive card or list shows a photo in place of its icon, in the icon's size and shape.
   * An archived item has its main photo on top, `4:3` with `extraLarge` corners, and the others in a row of `80.dp` ones below. A recipe, plan or anything copied from it that isn't finished has its picture on top of the header card, `16:9`, and the icon next to the title goes.
   * Full screen, a photo is shown whole on black, and the others are a swipe away. The top bar closes it and deletes the photo, and two buttons at the bottom make it the main photo or the picture of the recipe or plan. A chosen one is filled. A single photo is the main one anyway, so it has no button for that.
12. **`LastResultCard`**
   * `Last time: Sat 26 Dec 2026` with `RatingStars` and the whole note on `secondaryContainer`, so that it stands out from what is planned. Tapping it opens the archived item. Not shown without a result, or in the archive.
   * `ChangedSinceCard` has the same colour and shape. In the sheet that makes something from the archive again, it says that the plan or recipe has changed since then, and tapping it opens today's version.
13. **`SegmentedList`** and **`ListSegment`**
   * Rows that belong together, such as ingredients: one card cut by `2.dp` gaps, round outside and with `6.dp` corners inside. A row turns into a round card of its own while pressed, and stays one on `secondaryContainer` when ticked.
14. **`ProgressWave`**
   * Material's wavy progress bar with waves that stand still. A text next to it says the same.
15. **`KitchenLabSheet`** with **`SheetContent`** and **`SheetButton`**
   * Every bottom sheet: an icon on a `56.dp` `ShapeIcon` beside a `headlineMedium` title, an optional line on what the sheet is for, and one main button as wide as the sheet (`56.dp`). It always opens fully.
16. **`KitchenLabDialog`**
   * Every dialog: an icon, a title, a text or input, a text button to cancel and a filled one to confirm, which is in `error` if something will be deleted. If it goes to the trash, the text says that it can be brought back for 90 days.
17. **`SegmentedControl`** and **`PresetChips`**
   * `SegmentedControl` picks one of a few options with connected buttons, of which the chosen one is round. `PresetChips` are quick picks for a number, and the chosen one is squarer. Both in `primary` when chosen, else `surfaceContainerHigh`.
18. **`SliderCard`**
   * Label with an optional icon, a large `RollingText` value, a slider and optional `PresetChips`.
19. **`ProportionBar`** and **`FermentationBar`** (`:core:planner`)
   * Parts next to each other, as wide as their share. The smallest stay wide enough to be seen, and an icon shows only where it fits. Screen readers skip it, so a text nearby must say the same.
   * `FermentationBar` shows the first rise, the fridge and the final rise. Warm parts are `tertiaryContainer`, the cold one `secondaryContainer`.
20. **`Unfold`** and **`SlideIn`**
   * `Unfold` opens and closes a part of a screen that isn't always there, and moves what is below it.
   * `SlideIn` brings in something new from the side, such as a message in a chat.

---

## 5. Screen Specifications

### Screen 1: DoughLab & Planner Catalog (`:feature:dough`)

**Layout:** The section's name (left out in windows lower than `480.dp`), search, category chips and tabs fixed at the top, and below them the list of the selected tab, which scrolls by itself and can be swiped sideways to the next tab. `16.dp` horizontal padding and `12.dp` item spacing.

1. **Top Search Bar:** `KitchenLabSearchBar` with localized placeholder (*"Search planners or saved plans"*). Filters all tabs at once. An icon button beside it (`ic_history`) opens the archive of bakes.
2. **Category Filter Row:** Horizontally scrollable row of connected `ToggleButton`s, of which the chosen one is round (`All`, `Pizza`, `Bread`, `Focaccia`, `Pasta` — dynamically populated from `PlannerRegistry`), each with the icon of its first planner. Filters all tabs too.
3. **Tabs:** `Baking`, `Plans` and `New plan`, underlined, each with the number of its items in a small `secondaryContainer` pill. `New plan` has one only while filtering. A tab without items shows an `EmptyState`, which says so if a search has matches in other tabs.
   * It starts on `Baking` if something is baking, else on `Plans`, or on `New plan` if there are none. Saving a plan leads to `Plans`, starting a bake to `Baking`, and ending the last bake back to `Plans`.
4. **Baking Tab:**
   * **Active Fermentation Banner (Conditional):** `MetricStripCard` shown only when a fermentation timer is running. Tapping opens the active plan's Timeline tab.
   * Bakes, the next one first, on cards filled with their category's colour, with their bake time and a `ProgressWave` for the shopping list (`1/3 prepped`). Tapping opens the Timeline tab.
5. **Plans Tab:** Plans kept as templates, without dates. They stay here while they are being baked.
   * Vertical list of compact cards showing: the planner's icon, Plan Title (`Friday Napoletana`), and batch metadata (`4 balls · 65%`). No progress, since they are only templates.
6. **New Plan Tab:** `LazyVerticalGrid` of planners (adaptive columns, 2 on phones).
   * Cards filled with their category's colour, min height `208.dp`.
   * Each card: a `72.dp` `ShapeIcon`, planner title (`Pizza Napoletana`, `Teglia alla Romana`), and 1-line spec tag (`60–75% hydr.` / `Pan area · 80% hydr.`).

### Screen 2: Pizza Calculator (`:feature:pizza`)

**Layout:** `Scaffold` with TopAppBar, scrollable input body, and a sticky bottom **Live Results Summary** card (or expandable bottom sheet).

1. **Top Bar:** Back button, title (`Pizza Calculator`), and primary `Save Plan` button that asks for a name; the saved plan then replaces the calculator, so Back leads home.
2. **Mode Switcher:** `SegmentedControl` (`Napoletana` | `Teglia`). The inputs of the other style slide in from the side its button is on. Its numbers and the results change at once.
3. **Input Controls (Napoletana mode):** in groups with a heading (`InputGroup`: `Size` or `Pans`, then `Dough`). Every stepper and slider has an icon.
   * Row of 2 `TactileStepperCard`s: **Ball Count** (`4`) and **Ball Weight** (`260 g`).
   * **Hydration Card:** Bold tabular readout (`65%`) + Material 3 `Slider` (`55..75`) + quick-tap preset chips (`62%`, `65%`, `68%`, `70%`).
   * **Dough Profile Card:**
     * Preferment segmented chips (`Direct` | `Biga`) + biga flour % slider that unfolds when Biga is selected.
     * Salt compact stepper (`2.8%`).
   * **Fermentation Summary Row:** Tappable card with a `FermentationBar` (`72 h in total: 66 h in the fridge (4°C) and 6 h at room temperature (24°C)`) opening a bottom sheet with the same bar at the top: total time first, then the first and final rise taken out of it, the calculated fridge time, and temperatures. Dates are picked only when baking starts.
4. **Input Controls (Teglia mode):**
   * Replaces Ball Count/Weight with a list of pans, each with a Shape toggle (`Rect` | `Round`), its own Dimensions (`40 × 30 cm`), its dough weight and a remove button, plus an `Add pan` button and a Surface Factor slider (`0.45–0.75 g/cm²`). Adds Olive Oil % stepper (`2.5%`).
   * Each pan has a `PanDrawing`: the pan from above in its real proportions, all to the same scale, so that a smaller pan looks smaller. It changes together with the dimensions.
5. **Live Results Card (Sticky bottom / expandable):**
   * High-contrast `surfaceContainerLowest` card with `Total Dough: 1,040 g` header and clean tabular rows for Flour, Water, Salt, Yeast (with both grams and `%`). A `ProportionBar` below the total shows what the dough is made of, in the colours of the ingredients' icons, and the numbers are `RollingText`. With a biga it unfolds to a Biga / Final dough table.
   * When the window is wider than tall, the card sits beside the inputs instead of below them.

**Focaccia Calculator (`:feature:focaccia`):** The same frame without a mode switcher. Inputs as in Teglia mode, with a hydration slider of `70..100` (chips `75%`, `80%`, `90%`, `100%`) and a surface factor of `0.60–1.30 g/cm²`.

### Screen 3: Plan Detail — Checklist & Timeline (`:core:planner`)

**Layout:** `Scaffold` with a top bar whose title shrinks into it while scrolling. The header scrolls away, the tabs stay at the top, and their pages can be swiped. A page always starts at its top, even if the last one was scrolled far down. A floating `"Ask Assistant"` extended FAB / pill.

1. **Header Block:**
   * Delete button in the top bar, with a confirmation dialog.
   * Plan title (`Friday Napoletana`) in the top bar. Everything else is on one big card in the category's colour: the planner's `ShapeIcon`, the batch (`4 balls × 260 g`), chips (`65%`, `Biga`), and the times and buttons below. The main button takes the whole width.
   * **Saved plan:** the total time (`Takes 24 h from start to baking`) and a `"Start baking"` button.
   * **From a plan to a bake:** the screen stays and turns into the bake: the sheet slides away, the icon turns around once, the dates and buttons change in the same place, and the tabs move to the timeline.
   * **While baking:** `Start Wed 19:00 · Bake Sat 19:00`, a prominent `"Start Live Timer"` button and a `"Finish"` text button, which opens the finish sheet and then leads back to where it was opened from. The delete button is for a bake started by mistake, and its dialog says that the plan stays.
   * **In the archive:** the day of the bake with its year, the planned `Start … · Bake …` line, and a `ResultCard` above the tabs. The tabs look the same but can only be read: no checkboxes, edit, add, remove or share buttons, and no assistant. Every stage of the timeline is completed. The main button is `Bake again`, which opens the start baking sheet under that name. The archived bake turns into the new one in the same place.
   * `LastResultCard` is above the tabs, on a saved plan and while baking.
   * **Start Baking Sheet:** day and time steppers (30 min) for both the start and the bake. Moving one moves the other by the same amount, since the dough's total time is fixed. Opens on the first 19:00 that leaves enough time. A start in the past shows a warning in `error`; a bake time in the past also disables the button.
2. **Tab Switcher:** The same underlined tabs as in DoughLab, for **Toppings**, **Dough** and **Timeline**.
3. **Toppings Tab:**
   * **Pizzas** (or **Pans**): one `ListSegment` for each ball or pan with its number, the name of its toppings and what is in them. Tapping opens the toppings sheet.
   * **Shopping list:** `IngredientRow`s with total grams and `for 4 pizzas`, ticked with instant Room persistence while baking and without checkboxes in a saved plan, and an `Add item` button. While baking, a `ProgressWave` above the rows shows how much is ready (`1 of 3 ready`). A share button is next to the heading, disabled when there is nothing left to buy. Only items added by hand have a remove button. A line above says that essentials aren't listed.
   * **Toppings sheet:** the classic and own sets, each with the icons of its ingredients above their names and an edit button, the current one ticked, and `Create your own`. Choosing one closes the sheet.
   * **Toppings editor:** covers the screen, so that a swipe can't lose what was typed. A name, then for each ingredient a card with its icon and name, grams for this ball or pan, an `Always at home` chip and a remove button. Own sets can be deleted and changed classics restored.
   * **Dough Tab:** Flour, Water, Salt, Yeast and Oil as `ListSegment`s without a checkbox, with a line above saying what goes into the biga, or how much dough each of several pans gets.
4. **Timeline Tab:**
   * Vertical list of `PrepTimelineItem`s with dates and the current stage highlighted while baking. Otherwise each shows how long after the start it begins (`After 2 h`).
5. **Assistant Action:**
   * Floating bottom pill (`Ask Assistant` with sparkle icon) opening a modal bottom sheet to send prompts to `CulinaryAssistant` (e.g., *"When do I start the dough?"*). Hidden on phones that can't run it.
   * Questions are `primaryContainer` bubbles on the right, and answers white ones on the left next to a sparkle `ShapeIcon`. Both slide in from their side. A `LoadingIndicator` shows that the assistant is thinking.
   * Before the assistant changes anything, a card in the chat asks the user to allow it.

### Screens 4–6: Recipes (`:feature:recipes`)

**Bottom Bar:** Material 3 `ShortNavigationBar` with `Home`, `DoughLab` and `Recipes`, each with an icon and a label. Shown only on the first screen of each section, so calculators, plans, recipes and the editor use the full height. It slides away over the screens, so that nothing is laid out again.

**Look:** a recipe has the icon and colour of its first tag that has them (`BuiltInTag.look` in `:feature:recipes`), so that kinds of food are told apart at a glance: wheat (`tertiary`) for sweet things, bread, pasta, grains, eggs and cheese, olive (`secondary`) for vegetables, salads and preserves, and terracotta (`primary`) for the rest. Tags such as `Dinner` or a cuisine have none, and a recipe without a look has a fork and spoon on terracotta. The `ShapeIcon` of every recipe is a four-leaf clover. A planned recipe looks like the one it was copied from.

1. **Recipe List:** a `headlineLarge` title (hidden in a low window), `KitchenLabSearchBar` and the same tabs as in DoughLab fixed at the top, and below them the lists, which can be swiped sideways. Search filters both tabs, and a tab without items shows an `EmptyState`, which says so if a search has matches in the other one. Icon buttons beside the search open the tags and the archive (`ic_history`).
   * Opens on `Planned` if something is planned, else on `Recipes`. Planning a recipe leads to `Planned`, and finishing the last one or saving a new recipe to `Recipes`.
   * **Tags:** only on `Recipes`, a scrolling row of filter chips under the tabs for the tags in use, with their icons. While any is chosen, a clear button slides in at its start. Swiping past the last chip doesn't turn to the other tab. If nothing matches, the `EmptyState` suggests choosing fewer.
   * **Planned:** cards filled with the colour of the recipe, with its icon, the title, when to eat it and a `ProgressWave` (`3/8 prepped`), the next one first.
   * **Recipes:** white cards with the recipe's icon, the title and the main ingredient or servings (`Orzo 500 g · 8 servings`), each with a menu to duplicate or delete the recipe. Deleting asks first. Only this tab has the floating `+` button, which grows out of its corner and expands into the ways to add a recipe.
2. **Recipe Screen:**
   * An edit action in the top bar. Everything about the recipe is on one big card in its colour (`RecipeHeader`): a `72.dp` icon with the title, which goes below the icon if the text is large, the description, the servings, the tags as white pills that can't be tapped, and as wide as the card a `Plan` button and an outlined `Change with Gemini`. A recipe is a template, always shown in its original size.
   * `LastResultCard` under the header.
   * **Plan sheet:** the scaling card, which starts at the original size, and day and time steppers (30 min) for when to eat. Opens on the next 19:00 at least an hour away. A time in the past shows a warning in `error` and disables the button. Planning leads to the planned recipe, which takes the recipe's place in the back stack.
   * Scaling card: the main ingredient and the servings as `TactileStepperCard`s with icons that move together. Tapping a value lets the user type it, always in grams or milliliters and never in kilograms or liters. The number the user chose is shown as it is, and only what is calculated from it is rounded. While scaled, the card shows the factor (`× 1.6`) and a button back to the original.
   * Ingredients as `IngredientRow`s in a `SegmentedList` for each section, with the amount, the note as the second line and optional section headings. Text-only quantities have a small `Won't scale` label. No checkboxes, since there is nothing to tick until it is planned. A share button is next to the heading.
   * Steps, each on a white card of its own, so that the place is found again after looking away: a large number on a `52.dp` scalloped shape, a `titleLarge` title and `19.sp` text as wide as the card. Amounts that scale are bold and in `primary`.
3. **Planned Recipe Screen:**
   * The same header, with when to eat it (`Sat 26 Dec, 19:00`) and a `ProgressWave` (`3/8 prepped`). `Finish` in the top bar opens the finish sheet. The delete button next to it, for one planned by mistake, also asks.
   * `Cook` at the bottom of the header, as wide as the card and in the recipe's colour. Once cooking has gone past the first step, it says `Continue from step 3`. Left out if there are no steps.
   * `LastResultCard`, above the scaling card.
   * The same scaling card. A changed size is saved and the ticks stay.
   * Ingredients with checkboxes, which turn olive and round once ticked, `Clear ticks` next to their heading once something is ticked, and the share button, disabled once everything is. Steps as on the recipe screen.
   * **In the archive:** in the header the day with its year and the size (`Pearl barley 800 g · about 13 servings`), and a `ResultCard` below it. No scaling card, checkboxes, progress or share button, and only the delete button in the top bar. `Cook again` stands where `Cook` was and opens the plan sheet under that name, in the size of that time.
4. **Recipe Editor:** covers the screen, so that a swipe can't lose what was typed. Leaving with unsaved changes asks first.
   * **Look:** the title, servings and description are grouped on `surfaceContainerLow` with an icon each. Below them every entry is a white card without a border, section headings are `surfaceContainerHigh`, and steps show their number. The labels of a card (`Main ingredient`, `Won't scale`, `Check this`, `Needs correcting`) are small pills, and only the last two also give it a border.
   * **Motion:** a card unfolds its fields and gets rounder. The cards below stay attached to it, and slide only when the order changes, so a field that is being typed in never leaves its place over the keyboard. A dragged card is lifted with a shadow, stays under the finger while others close or move, and settles in its place when it is let go.
   * Title, servings and an optional description, then tags, ingredients and steps. Both lists can be reordered, also with buttons and not only by dragging, and can have section headings.
   * Only one card is open at a time. The others show one or two lines, so a long recipe stays easy to follow. A card removed by mistake can be brought back with `Undo`.
   * Tags are a card like the others. Closed, it names the chosen ones. Open, it has a filter chip for each tag in groups, the user's own first. After pasting, or when a saved recipe is opened, the closed card also suggests tags that could fit, as unselected chips. They appear one after another while the check runs, the user's own first. The card says so if none do, or if the AI couldn't be used.
   * Each ingredient has a segmented choice between `Amount` (one number or two for a range, and unit) and `Text only`. The second shows `Won't scale` under the field while typing, and a label on the closed card.
   * Recognised amounts in steps and notes are highlighted in `primaryContainer` while they scale. Each is also a chip under the field, and tapping that turns its scaling off or on. A tap in the text itself only moves the cursor.
   * One ingredient with a single amount can be marked as the main one.
   * Mistakes are pointed out only after the first attempt to save, which also opens the first one.
5. **Tags:** opened with the tag button next to the search on the recipe list.
   * The user's own tags come first, with `Add tag` under them, then the built-in ones by group, each group as a segmented list. Each row has the tag's icon and the number of its recipes. A name that is taken is pointed out while typing.
   * A tag's screen lists all recipes by title with checkboxes and the icon of their food, olive and round once ticked, and `Save` in the top bar. Leaving with unsaved changes asks first. The user's own tags can also be renamed and deleted there, and deleting asks. A new tag opens at once, so that its recipes can be chosen.
   * `Check recipes again` asks the phone's AI which recipes fit, and a new tag starts with it. Both are in a `tertiaryContainer` card, where a wave counts the recipes, with `Cancel` next to it. Then the list has the parts `Fit` (ticked), `Maybe`, `Already tagged` and `Other recipes`, the likeliest first in each. A line above says if names were compared because there is no AI.
6. **Recipe From the Clipboard:**
   * The `+` button of the list expands into `Create in editor` and `Create from clipboard`. The second opens the editor with a card at the top that says to copy the recipe Gemini wrote, and has a `Paste from clipboard` button. It waits while the user copies the recipe in another app. If there is no recipe in the clipboard, the card says so and stays.
   * After pasting, a preview shows what the app understood, in the look the recipe will have: a header with title, description, servings, main ingredient and tags if there are any, ingredients with `Won't scale` labels, and steps with the scaling amounts in bold. `Continue in editor` is always at the bottom, also with problems left. Going back leads to the waiting editor, with anything typed there before.
   * Tags the app doesn't know are chips in a `New tags` card. They are chosen from the start and become the user's own when the recipe is saved, and a tap leaves one out.
   * Problems are listed above it in a `tertiaryContainer` card, each with its line, the text of that line and what is wrong. `Copy problems for Gemini` copies them as a message for the chat, and `Paste from clipboard` takes the corrected recipe. If there is no recipe in the clipboard, the preview stays and says so.
   * In the editor, lines that couldn't be fully read have a `tertiary` border and a `Check this` pill, and a card at the top counts them and opens them one by one. A line counts as checked once its card has been closed. If something was typed before pasting, `Undo` brings it back.
   * Sharing text to KitchenLab from another app shows the same preview. A waiting editor or an open preview takes the shared recipe, so a corrected one replaces the first. Over a recipe being edited it opens on top, and closing or saving it leads back to that recipe.
   * **Change with Gemini** on a saved recipe opens a screen with two numbered cards, `Copy prompt` and `Paste from clipboard`, which waits like the editor. The preview then has a `What changed` card in `secondaryContainer`, which names the changed basics and tags and counts changed, added and removed lines, or says that nothing changed.
   * In that preview, new and changed lines have a small label with an icon: `Added` in `secondaryContainer`, `Changed` in `tertiaryContainer` with only what is different after `Before:`. Removed ones are listed under the ingredients and steps, with `Removed` in `errorContainer`. The old title, servings, description and main ingredient are under the new ones.

7. **Cooking Screen:** made to be read from a distance and used with dirty hands. The screen stays on.
   * The recipe's title and a basket button in the top bar, and under it a `ProgressWave` with `Step 2 of 6`.
   * One step per page, which can be swiped: its number on a `64.dp` scalloped shape, the section's name in `primary`, a `headlineMedium` title and `26.sp` text. A long step scrolls.
   * Always at the bottom, `72.dp` high: a round button to the previous step and a wide `Next`, which is `Finish` on the last step.
   * Times in the text are bold and underlined in `tertiary`, and tapping one starts a timer. The timer button in the top bar opens a sheet for a time of one's own: a stepper, quick picks from 1 min to 1 h 30 min and the name of the step.
   * All timers lie between the progress and the step on every page, in `tertiaryContainer` rows with the step's name, the time left in `headlineSmall`, `+1 min` and a round stop button, both `56.dp` high. A ringing one is `tertiary`, says `Time’s up` and moves to the top. More than three scroll, so that the step keeps its place.
   * The basket opens a sheet with all ingredients in the planned size, without checkboxes, because a ticked one is dimmed and here its amount is looked up.

### Screen 7: Home (`:feature:home`)

**Layout:** `KitchenLab` in `headlineLarge` (hidden in a low window) with a settings icon at the end, and below it one list, in as many columns of at least `320.dp` as fit. Parts start with a `PartTitle` and are left out when empty.

1. **Update Card (Conditional):** First on the list when a newer version is out. `primaryContainer` card with a download `ShapeIcon`, the version, a status line and an `Update` button, disabled while downloading. With large text the button goes below them. Progress and installing are left to Android's own notification and dialogs.
   A card on `errorContainer` in the same layout warns when syncing has failed for 3 days, and its `Check` button opens the sync screen.
2. **Now:** the `MetricStripCard` of the running timer, then a card for everything else that has started: the current step in `titleMedium` and `Next: Shape the balls, 14:30`, with the weekday if that isn't today.
3. **Shopping card:** white, with the basket on `secondaryContainer`, and `5 left to buy`. Left out when everything is ticked.
4. **Coming up:** under `Today`, `Tomorrow` or the date in `titleMedium`. A bake shows its first and last step (`Knead the dough: 10:00`, `Bake: Sat 19:00`), a recipe its time.
5. **How did it turn out?** The same cards on white, with the date and without the shopping progress, since they are no longer active.
6. **Cards** have the colours, icon and shape of their own section, and a `ProgressWave` for the shopping.
7. **Nothing planned:** an `EmptyState` and two tonal buttons, `DoughLab` and `Recipes`.

**Shopping list:** a back button, `Shopping list` and a share button at the top. Below, for each bake or recipe its icon, title and time, and its ingredients as `IngredientRow`s with checkboxes in `LazyListSegment`s, olive and round once ticked. An `EmptyState` says when there is nothing left to buy.

### Screen 8: Settings (`:feature:settings`)

**Settings:** a top bar and one `SegmentedList`. Each row has a `ShapeIcon`, a title and its current state: `Sync` and `Trash` open their own screens, `App version` only shows the version.

**Sync without a server:** what is copied and why, then the address, the hidden key and `Connect`. Errors say what to do and show below the field or above the button.

**Sync with a server:** a card on `primaryContainer`, or `errorContainer` when the last sync failed, with a cloud `ShapeIcon`, the state in `titleLarge`, the reason, the photos that are waiting, the last sync, the server’s last encrypted copy and the address. If that copy was 3 days old or more at the last sync, a `WarningCard` below says so. If only photos wait, they are the state. Below it `Sync now` and a text button `Disconnect`, which asks first. While photos wait for Wi-Fi, a tonal `Send photos now` unfolds above them, or `Download photos now` if all of them are on the server.

**Trash:** one sentence about the 90 days, then all items in one list, the latest deleted first: the first photo or an icon of its kind, its name, its kind and the day it was deleted. A wavy line under the top bar shows that more may come from the server or that something is being done. If the server doesn’t answer or is too old, a `WarningCard` says why, that this is only what is on the phone, and has `Try again`. A tap opens a sheet with the photos, a note about what comes back, `Bring back` and `Delete for good` as a text button in `error`. `Empty trash` is in the top bar. Both ways of deleting ask first and mention the server’s copies.

---

## 6. Agent Implementation Checklist

* \[ \] Put all color, typography, shape, and shared component definitions in `:core:ui`.
* \[ \] Apply `fontFeatureSettings = "tnum"` via a reusable `TabularTextStyle` helper for every numeric display.
* \[ \] Keep all screen composables split into stateful `*Screen` (Koin ViewModel) and stateless `*Content(uiState, onEvent)` with `@Preview` functions for both Light and Dark themes.
* \[ \] Ensure every label and unit string comes from Compose Multiplatform Resources (`values/strings.xml` + `values-pl/strings.xml`).
