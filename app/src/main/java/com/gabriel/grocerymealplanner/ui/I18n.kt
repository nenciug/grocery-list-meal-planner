package com.gabriel.grocerymealplanner.ui

import com.gabriel.grocerymealplanner.data.RECIPES_EN
import com.gabriel.grocerymealplanner.data.RECIPES_EN_EXTRA
import com.gabriel.grocerymealplanner.data.categoryDisplayName
import com.gabriel.grocerymealplanner.model.Recipe

/**
 * Traduceri RO/EN pentru interfata. [tr] alege textul dupa limba setata;
 * textele sunt scrise pereche la locul folosirii, ca sa nu se piarda contextul.
 */
fun tr(lang: String, ro: String, en: String): String = if (lang == "EN") en else ro

fun categoryLabel(category: String, lang: String): String =
    categoryDisplayName(category, lang)

/** Numele retetei in limba aleasa (retetele incluse au traducere EN completa). */
fun recipeDisplayName(recipe: Recipe, lang: String): String =
    if (lang == "EN") (RECIPES_EN[recipe.id] ?: RECIPES_EN_EXTRA[recipe.id])?.name ?: recipe.name else recipe.name

fun recipeDisplayDifficulty(recipe: Recipe, lang: String): String =
    if (lang == "EN") (RECIPES_EN[recipe.id] ?: RECIPES_EN_EXTRA[recipe.id])?.difficulty ?: recipe.difficulty else recipe.difficulty

fun recipeDisplayTags(recipe: Recipe, lang: String): List<String> =
    if (lang == "EN") (RECIPES_EN[recipe.id] ?: RECIPES_EN_EXTRA[recipe.id])?.tags ?: recipe.tags else recipe.tags

fun ingredientDisplayName(recipe: Recipe, ingredientName: String, lang: String): String =
    if (lang == "EN") (RECIPES_EN[recipe.id] ?: RECIPES_EN_EXTRA[recipe.id])?.ingredientNames?.get(ingredientName) ?: ingredientName
    else ingredientName

fun recipeDisplaySteps(recipe: Recipe, lang: String): List<String> =
    if (lang == "EN") (RECIPES_EN[recipe.id] ?: RECIPES_EN_EXTRA[recipe.id])?.steps ?: recipe.steps else recipe.steps

/** Eticheta de filtru pentru tag-uri de retete (valorile interne raman RO). */
fun tagLabel(tag: String, lang: String): String = when (tag) {
    "rapid" -> tr(lang, "rapid", "quick")
    "ieftin" -> tr(lang, "ieftin", "budget")
    "vegetarian" -> "vegetarian"
    "fără gluten" -> tr(lang, "fără gluten", "gluten-free")
    else -> tag
}
