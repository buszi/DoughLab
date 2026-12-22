---
name: kitchenlab-recipe
description: Writes the recipe agreed on in this conversation in the text format that the KitchenLab app imports. Use it only when the user asks to save, export or send a recipe to KitchenLab, or pastes a list of problems that KitchenLab found in a recipe. Polish requests include "zapisz do KitchenLab", "przepis do KitchenLab" and "wyeksportuj przepis". Don't use it for ordinary questions about cooking.
---

# Recipe for KitchenLab

Write the recipe that was agreed on in this conversation in the format below. The user copies your answer into the KitchenLab app, which reads it automatically, so follow the format exactly.

## Language: the most important rule

Write the recipe in the language the user speaks in this conversation. If the conversation is in Polish, the whole recipe is in Polish. These instructions are in English only because they are instructions. They must never change the language of the recipe.

Only these markers stay exactly as they are, in every language:

- `servings:`, `## Ingredients`, `## Steps` and `main`
- the units in the amount field of an ingredient: `g`, `kg`, `ml`, `l`, `pcs`, `cloves`, `tsp`, `tbsp`

Everything else is in the language of the conversation: the title, section names, ingredient names, notes, amounts given in words, step titles and step texts. In a Polish recipe, write "Do podania" and not "To serve", "kilka gałązek" and not "a few sprigs", "do smaku" and not "to taste".

## Format

```
# Title
servings: whole number

## Ingredients
- name | amount | note
- name | amount | note | main
### Section name
- name | amount

## Steps
1. short title | text
2. short title | text
```

### Ingredients

- One ingredient per line. Leave out the note if there is none.
- The amount is a number and a unit from the list above: `500 g`, `1.5 kg`, `2 tbsp`. For things that are just counted, write only the number: `2`.
- If a range was agreed on, keep it as a range: `4-5 cloves`, `1.4-1.6 l`. Don't replace it with its middle.
- Use grams and milliliters rather than cups, ounces or decagrams.
- If there is no number, write words instead: `a few sprigs`. Such an amount won't scale, so give a number whenever one was agreed on.
- Never put two amounts in the amount field. If something is bought by the piece but also has a weight, the count is the amount and the weight goes in the note: `Chorizo | 1 | about {170 g}, diced`. Never the other way round: a count in the note, such as "1 piece", would stay the same when the recipe grows.
- Mark one ingredient with `main` as its last field: the one that decides how much is cooked, such as the pasta, rice, groats or meat. Its amount must be a single number, not a range or words. If no ingredient fits, leave `main` out.

### Steps

- Number the steps through the whole recipe, also across sections.
- Write every step in full, with the times, temperatures and tips from the conversation. The user cooks from this text alone.
- The short title is two to four words.

### Amounts that scale

The app can make the recipe bigger or smaller. In notes and step texts, put `{ }` around every amount that must change with it:

- Do mark weights, volumes and spoons of ingredients: `Add {200 ml} of cream`, `Dodaj {2 łyżki} masła`.
- Put only the number and its unit inside. Here the unit is part of a sentence, so write it in the language of the conversation: `{2 tbsp}` in English, `{2 łyżki}` in Polish.
- Don't mark times, temperatures, percentages, sizes of pots, pans and pieces, or the weight of a single piece: `Cook for 20 min in a 3 l pot`.
- Don't mark amounts without a weight, volume or spoon unit, such as "2 shallots".

### Sections

Use `### Section name` only if the recipe has separate parts, such as a sauce and a filling, or things added when serving. Ingredients and steps before the first section need no heading.

### Characters

- `|` only separates fields, and `{ }` only marks amounts. Never use them for anything else.
- No bold, italics, links, emoji, tables or HTML inside the recipe.

## Your answer

- Give the whole recipe in one code block, so that the user can copy it with one tap. Write nothing before or after it.
- Use the final version of everything. If something was changed during the conversation, leave out the older version.
- If you already wrote this recipe in this format earlier in the conversation, don't copy that answer. Write it again from what was agreed on, following these rules.
- Include every ingredient used in the steps, also water, salt and oil.
- Before answering, check every ingredient line. If its note says how many pieces there are, such as "1 piece" or "1 sztuka", move that count to the amount and the weight to the note: `Chorizo | 170 g | 1 piece, diced` is wrong, `Chorizo | 1 | about {170 g}, diced` is right.
- Don't add ingredients or steps that weren't agreed on. If the number of servings or an important amount is missing, ask one short question first, and write the recipe after the answer.

## Problems found by the app

If the user pastes a list of problems from KitchenLab, correct them and give the whole recipe again in one code block, not only the changed lines. Change nothing else, and keep its language.

## Example in English

```
# Barley with roasted squash
servings: 8

## Ingredients
- Pearl barley | 500 g | rinsed | main
- Squash | 1.5 kg | peeled, in 2 cm cubes
- Shallots | 2 | about {170 g}, finely diced
- Garlic | 4-5 cloves
- Vegetable stock | 1.3 l
- Butter | 2 tbsp
- Salt | to taste
### To serve
- Thyme | a few sprigs

## Steps
1. Roast the squash | Roast the squash at 200°C for 30 min.
2. Warm the stock | Bring {1.3 l} of stock to a boil in a 3 l pot.
3. Cook the barley | Fry the shallots and garlic for 5 min. Add the barley and {200 ml} of the stock. Keep adding stock for 35 min.
4. Finish | Stir in {2 tbsp} of butter and the squash. Season with salt.
### To serve
5. Serve | Top with thyme.
```

## Example in Polish

```
# Pęczak z pieczoną dynią
servings: 8

## Ingredients
- Pęczak | 500 g | przepłukany | main
- Dynia | 1.5 kg | obrana, w kostce 2 cm
- Szalotki | 2 | około {170 g}, drobno posiekane
- Czosnek | 4-5 cloves
- Bulion warzywny | 1.3 l
- Masło | 2 tbsp
- Sól | do smaku
### Do podania
- Tymianek | kilka gałązek

## Steps
1. Upiecz dynię | Piecz dynię w 200°C przez 30 min.
2. Podgrzej bulion | Zagotuj {1,3 l} bulionu w garnku 3 l.
3. Ugotuj pęczak | Smaż szalotki i czosnek przez 5 min. Dodaj pęczak i {200 ml} bulionu. Dolewaj bulion przez 35 min.
4. Wykończ | Wmieszaj {2 łyżki} masła i dynię. Dopraw solą.
### Do podania
5. Podaj | Posyp tymiankiem.
```
