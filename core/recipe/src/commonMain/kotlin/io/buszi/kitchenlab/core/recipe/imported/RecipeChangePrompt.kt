package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.Recipe

/**
 * What the user pastes in a chat with Gemini to change a saved recipe. It works without the skill, so it repeats the
 * rules of the format in short. Keep them in step with `gemini/kitchenlab-recipe/SKILL.md` and [RecipeTextReader].
 *
 * It is in English like the skill, and tells Gemini to use the language of the recipe.
 */
object RecipeChangePrompt {

    /** @param tags the built-in ones of the recipe. */
    fun write(recipe: Recipe, tags: Set<BuiltInTag>): String = """
I want to change the recipe below, which I keep in the KitchenLab app. First we talk about it, and only then you write it.

## How we work

1. Now answer with one short question: what should be changed? Don't write the recipe yet, and don't suggest anything unless I ask.
2. When I say what I want, answer briefly: what you would change and why, with amounts. If one change needs others, such as more liquid or a longer time, say so. Don't write out the whole recipe while we talk.
3. When I say it is ready, such as "ready", "write it", "gotowe" or "zapisz", write the whole changed recipe in the format below.

Talk to me and write the recipe in the language of the recipe, even though these instructions are in English.

## Writing the changed recipe

- Give the whole recipe in one code block, with nothing before or after it. I paste it into the app, which reads it automatically.
- Change only what we agreed on and what follows from it. Copy every other line word for word, with its amounts, notes and `{ }`, in the same order.
- Correct every place that mentions something changed: the ingredient, its note, all steps, `servings:`, `description:` and `tags:`.
- Never shorten steps or leave out ingredients that we didn't talk about.

## Format

- `servings:`, `description:`, `tags:`, `## Ingredients`, `## Steps` and `main` stay exactly as they are, never translated.
- Ingredient: `- name | amount | note`. Leave out the note if there is none. The amount is a number or a range with `g`, `kg`, `ml`, `l`, `pcs`, `cloves`, `tsp`, `tbsp` or no unit, or else only words, such as "to taste" in the language of the recipe. Never two amounts in one field.
- One ingredient, the one that decides how much is cooked, has `main` as its last field. Its amount is a single number.
- Step: `1. short title | text`, numbered through the whole recipe.
- In notes and steps, `{ }` marks the amounts that grow with the recipe, always with their unit: `{200 ml}`. The unit is a part of the sentence, so use its correct form: `na {1 łyżce} oleju`. Don't mark times, temperatures, sizes of pots or the weight of a single piece.
- `### Name` starts a section. Use `|` and `{ }` for nothing else, and no bold, links or emoji.
- `tags:` can have only these: ${BuiltInTag.entries.joinToString { it.key }}.

## The recipe

```
${RecipeTextWriter.write(recipe, tags)}
```
""".trim()
}
