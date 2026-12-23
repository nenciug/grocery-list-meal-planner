package com.gabriel.grocerymealplanner.model

import com.gabriel.grocerymealplanner.data.CatalogProduct
import com.gabriel.grocerymealplanner.data.Nutrition
import com.gabriel.grocerymealplanner.data.catalogByName

/**
 * Calcul nutritiv estimativ, 100% local.
 * Valorile per 100 g/ml vin din catalogul inclus (estimari standard) sau din
 * produsele proprii ale utilizatorului. In UI sunt marcate ca estimari.
 */
data class NutritionTotals(
    val kcal: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val salt: Double = 0.0,
    val knownIngredients: Int = 0,
    val totalIngredients: Int = 0
) {
    val isComplete: Boolean get() = totalIngredients > 0 && knownIngredients == totalIngredients
    fun perServing(servings: Int): NutritionTotals {
        val n = if (servings > 0) servings.toDouble() else 1.0
        return copy(
            kcal = kcal / n, protein = protein / n, carbs = carbs / n, fat = fat / n,
            fiber = fiber / n, sugar = sugar / n, salt = salt / n
        )
    }

    operator fun plus(other: NutritionTotals): NutritionTotals = NutritionTotals(
        kcal = kcal + other.kcal, protein = protein + other.protein,
        carbs = carbs + other.carbs, fat = fat + other.fat,
        fiber = fiber + other.fiber, sugar = sugar + other.sugar, salt = salt + other.salt,
        knownIngredients = knownIngredients + other.knownIngredients,
        totalIngredients = totalIngredients + other.totalIngredients
    )
}

/** Greutatea in grame a unei cantitati, dupa unitate si greutatea unitatii produsului. */
fun gramsFor(qty: Double, unit: String, gramsPerUnit: Double): Double = when (unit) {
    "kg", "l" -> qty * 1000.0
    "g", "ml" -> qty
    else -> qty * if (gramsPerUnit > 0) gramsPerUnit else 100.0 // buc/pachet/cutie
}

private fun userNutrition(u: UserProduct): Nutrition? {
    if (u.kcal100 == null && u.protein100 == null && u.carbs100 == null && u.fat100 == null) return null
    return Nutrition(
        kcal = u.kcal100 ?: 0.0, protein = u.protein100 ?: 0.0,
        carbs = u.carbs100 ?: 0.0, fat = u.fat100 ?: 0.0,
        fiber = 0.0, sugar = 0.0, salt = 0.0
    )
}

/** Nutritia + greutatea unitatii pentru un ingredient (produs propriu intai, apoi catalog). */
fun ingredientNutrition(
    name: String,
    userProducts: List<UserProduct>
): Pair<Nutrition, Double>? {
    val target = normalizeName(name)
    val own = userProducts.firstOrNull { normalizeName(it.name) == target }
    if (own != null) {
        val n = userNutrition(own)
        if (n != null) return n to own.gramsPerUnit
    }
    val cat: CatalogProduct = catalogByName(name) ?: return null
    val n = cat.nutrition ?: return null
    return n to cat.gramsPerUnit
}

/**
 * Total nutritiv pentru o reteta la numarul de portii cerut.
 * Daca reteta are valori manuale per portie, acelea au prioritate.
 */
fun recipeNutrition(
    recipe: Recipe,
    servings: Int,
    userProducts: List<UserProduct> = emptyList()
): NutritionTotals {
    val scale = if (recipe.servings > 0) servings.toDouble() / recipe.servings else 1.0
    if (recipe.manualKcalPerServing != null || recipe.manualProteinPerServing != null) {
        return NutritionTotals(
            kcal = (recipe.manualKcalPerServing ?: 0.0) * servings,
            protein = (recipe.manualProteinPerServing ?: 0.0) * servings,
            knownIngredients = recipe.ingredients.size,
            totalIngredients = recipe.ingredients.size
        )
    }
    var total = NutritionTotals(totalIngredients = recipe.ingredients.size)
    var known = 0
    for (ing in recipe.ingredients) {
        val found = ingredientNutrition(ing.name, userProducts) ?: continue
        val (n, gramsPerUnit) = found
        val grams = gramsFor(ing.qty * scale, ing.unit, gramsPerUnit)
        val f = grams / 100.0
        total = total.copy(
            kcal = total.kcal + n.kcal * f,
            protein = total.protein + n.protein * f,
            carbs = total.carbs + n.carbs * f,
            fat = total.fat + n.fat * f,
            fiber = total.fiber + n.fiber * f,
            sugar = total.sugar + n.sugar * f,
            salt = total.salt + n.salt * f
        )
        known++
    }
    return total.copy(knownIngredients = known)
}

/** Total pe zi pentru meniul saptamanal (o portie din fiecare reteta planificata). */
fun dayNutrition(
    recipes: List<Recipe>,
    userProducts: List<UserProduct> = emptyList()
): NutritionTotals {
    var total = NutritionTotals()
    for (recipe in recipes) {
        total += recipeNutrition(recipe, recipe.servings, userProducts).perServing(recipe.servings)
    }
    return total
}
