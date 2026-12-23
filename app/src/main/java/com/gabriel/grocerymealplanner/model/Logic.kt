package com.gabriel.grocerymealplanner.model

import com.gabriel.grocerymealplanner.data.findProduct
import java.util.Locale

// ---------- Formatari ----------

fun formatMoney(amount: Double, currency: String): String {
    val symbol = when (currency) {
        "EUR" -> "€"
        "USD" -> "$"
        "GBP" -> "£"
        else -> "RON"
    }
    val locale = if (currency == "RON") Locale("ro", "RO") else Locale.US
    return String.format(locale, "%.2f %s", amount, symbol)
}

/** Pret orientativ din catalog (RON) convertit aproximativ in moneda aleasa. */
fun catalogPriceIn(priceRon: Double, currency: String): Double = when (currency) {
    "EUR" -> priceRon / 5.0
    "USD" -> priceRon / 4.6
    "GBP" -> priceRon / 5.9
    else -> priceRon
}

/** Eticheta unitatii pentru afisare (RO/EN, metric/imperial). Stocarea ramane metrica. */
fun unitLabel(unit: String, lang: String, imperial: Boolean): String {
    if (imperial) {
        return when (unit) {
            "kg" -> "lb"
            "g" -> "oz"
            "l" -> "fl oz"
            "ml" -> "fl oz"
            "buc" -> "pcs"
            "pachet" -> "pack"
            "cutie" -> "box"
            else -> unit
        }
    }
    if (lang == "EN") {
        return when (unit) {
            "buc" -> "pcs"
            "pachet" -> "pack"
            "cutie" -> "box"
            else -> unit
        }
    }
    return unit
}

/** Cantitate convertita pentru afisare imperiala (valoare, unitate afisata). */
fun displayQty(qty: Double, unit: String, imperial: Boolean): Pair<Double, String> {
    if (!imperial) return qty to unit
    return when (unit) {
        "kg" -> qty * 2.20462 to "lb"
        "g" -> qty / 28.3495 to "oz"
        "l" -> qty * 33.814 to "fl oz"
        "ml" -> qty / 29.5735 to "fl oz"
        else -> qty to unit
    }
}

/** Pas de +/- in unitatea metrica stocata, potrivit pentru afisarea aleasa. */
fun qtyStep(unit: String, imperial: Boolean): Double = when (unit) {
    "kg", "l" -> if (imperial) 0.4536 else 0.5
    "g" -> if (imperial) 28.35 else 100.0
    "ml" -> if (imperial) 29.57 else 100.0
    else -> 1.0
}

fun formatQty(qty: Double): String {
    return if (qty == qty.toLong().toDouble()) qty.toLong().toString()
    else String.format(Locale.US, "%.2f", qty).trimEnd('0').trimEnd('.')
}

// ---------- Potrivire ingrediente cu frigiderul ----------

/** Cantitatea disponibila in frigider pentru un ingredient (aceeasi unitate sau conversie g/kg, ml/l). */
fun fridgeQtyFor(ingredient: RecipeIngredient, fridge: List<FridgeItem>): Double {
    val target = normalizeName(ingredient.name)
    var total = 0.0
    for (item in fridge) {
        if (normalizeName(item.name) != target) continue
        total += convertQty(item.qty, item.unit, ingredient.unit)
    }
    return total
}

fun convertQty(qty: Double, fromUnit: String, toUnit: String): Double {
    if (fromUnit == toUnit) return qty
    return when {
        fromUnit == "g" && toUnit == "kg" -> qty / 1000.0
        fromUnit == "kg" && toUnit == "g" -> qty * 1000.0
        fromUnit == "ml" && toUnit == "l" -> qty / 1000.0
        fromUnit == "l" && toUnit == "ml" -> qty * 1000.0
        else -> qty // unitati diferite neconvertibile: comparam direct (aproximativ)
    }
}

data class IngredientStatus(
    val ingredient: RecipeIngredient,
    val neededQty: Double,
    val haveQty: Double
) {
    val missingQty: Double get() = (neededQty - haveQty).coerceAtLeast(0.0)
    val isMissing: Boolean get() = missingQty > 0.001
}

fun recipeStatus(recipe: Recipe, fridge: List<FridgeItem>, servings: Int): List<IngredientStatus> {
    val scale = if (recipe.servings > 0) servings.toDouble() / recipe.servings else 1.0
    return recipe.ingredients.map { ing ->
        IngredientStatus(
            ingredient = ing,
            neededQty = ing.qty * scale,
            haveQty = fridgeQtyFor(ing, fridge)
        )
    }
}

fun missingCount(recipe: Recipe, fridge: List<FridgeItem>, servings: Int = recipe.servings): Int =
    recipeStatus(recipe, fridge, servings).count { it.isMissing }

// ---------- Adaugare lipsuri in lista de cumparaturi ----------

fun addMissingToList(state: AppState, listId: String, missing: List<IngredientStatus>): AppState {
    if (missing.isEmpty()) return state
    val lists = state.lists.map { list ->
        if (list.id != listId) list else {
            var items = list.items
            for (m in missing) {
                val name = m.ingredient.name
                val existing = items.firstOrNull {
                    normalizeName(it.name) == normalizeName(name) && !it.checked &&
                        it.unit == m.ingredient.unit
                }
                items = if (existing != null) {
                    items.map {
                        if (it.id == existing.id) it.copy(qty = it.qty + m.missingQty) else it
                    }
                } else {
                    val cat = findProduct(name, state.userProducts)
                    val price = state.priceMemory[normalizeName(name)] ?: cat?.priceRon ?: 0.0
                    items + ShopItem(
                        name = name,
                        emoji = cat?.emoji ?: "🛒",
                        category = cat?.category ?: "Altele",
                        qty = roundQty(m.missingQty),
                        unit = m.ingredient.unit,
                        price = price
                    )
                }
            }
            list.copy(items = items)
        }
    }
    return state.copy(lists = lists)
}

fun roundQty(q: Double): Double = Math.round(q * 100.0) / 100.0

// ---------- Bifare produs -> intrare in frigider ----------

fun toggleItemChecked(state: AppState, listId: String, itemId: String): AppState {
    var fridge = state.fridge
    var priceMemory = state.priceMemory
    val lists = state.lists.map { list ->
        if (list.id != listId) list else list.copy(items = list.items.map { item ->
            if (item.id != itemId) item else {
                val nowChecked = !item.checked
                if (item.price > 0) {
                    priceMemory = priceMemory + (normalizeName(item.name) to item.price)
                }
                if (nowChecked && state.settings.autoFridge) {
                    fridge = addToFridge(
                        fridge,
                        FridgeItem(
                            name = item.name, emoji = item.emoji, category = item.category,
                            qty = item.qty, unit = item.unit, photoUri = item.photoUri
                        )
                    )
                }
                item.copy(checked = nowChecked)
            }
        })
    }
    return state.copy(lists = lists, fridge = fridge, priceMemory = priceMemory)
}

fun addToFridge(fridge: List<FridgeItem>, newItem: FridgeItem): List<FridgeItem> {
    val existing = fridge.firstOrNull {
        normalizeName(it.name) == normalizeName(newItem.name) && it.unit == newItem.unit &&
            it.expiryMillis == newItem.expiryMillis
    }
    return if (existing != null) {
        fridge.map { if (it.id == existing.id) it.copy(qty = it.qty + newItem.qty) else it }
    } else fridge + newItem
}

// ---------- Texte de partajare ----------

fun listShareText(list: ShopList, currency: String, lang: String = "RO"): String {
    val sb = StringBuilder()
    sb.append("🛒 ").append(list.name).append("\n")
    for (item in list.items) {
        sb.append(if (item.checked) "☑ " else "☐ ")
            .append(item.emoji).append(" ").append(item.name)
            .append(" — ").append(formatQty(item.qty)).append(" ").append(unitLabel(item.unit, lang, false))
        if (item.price > 0) sb.append(" · ").append(formatMoney(item.lineTotal, currency))
        sb.append("\n")
    }
    sb.append("Total: ").append(formatMoney(list.total, currency))
    sb.append(if (lang == "EN") " (bought: " else " (cumpărat: ").append(formatMoney(list.totalChecked, currency))
    sb.append(if (lang == "EN") ", remaining: " else ", rămas: ").append(formatMoney(list.totalUnchecked, currency)).append(")")
    return sb.toString()
}

fun recipeShareText(recipe: Recipe, lang: String = "RO"): String {
    val sb = StringBuilder()
    val en = if (lang == "EN") (com.gabriel.grocerymealplanner.data.RECIPES_EN[recipe.id]
        ?: com.gabriel.grocerymealplanner.data.RECIPES_EN_EXTRA[recipe.id]) else null
    sb.append(recipe.emoji).append(" ").append(en?.name ?: recipe.name).append("\n")
    sb.append("⏱ ").append(recipe.minutes).append(" min · ").append(recipe.servings)
        .append(if (lang == "EN") " servings\n\n" else " porții\n\n")
    sb.append(if (lang == "EN") "Ingredients:\n" else "Ingrediente:\n")
    for (ing in recipe.ingredients) {
        sb.append("• ").append(en?.ingredientNames?.get(ing.name) ?: ing.name).append(" — ")
            .append(formatQty(ing.qty)).append(" ").append(unitLabel(ing.unit, lang, false)).append("\n")
    }
    sb.append(if (lang == "EN") "\nSteps:\n" else "\nPași:\n")
    (en?.steps ?: recipe.steps).forEachIndexed { i, step ->
        sb.append(i + 1).append(". ").append(step).append("\n")
    }
    return sb.toString()
}

// ---------- Statistici ----------

data class MonthStats(val label: String, val total: Double, val byCategory: Map<String, Double>)

fun monthlyStats(state: AppState): List<MonthStats> {
    val fmt = java.text.SimpleDateFormat("MMMM yyyy", Locale("ro", "RO"))
    val grouped = state.archivedLists
        .filter { it.archivedAt != null }
        .groupBy { fmt.format(java.util.Date(it.archivedAt!!)) }
    return grouped.entries.map { (label, lists) ->
        val byCat = mutableMapOf<String, Double>()
        var total = 0.0
        for (list in lists) for (item in list.items.filter { it.checked }) {
            byCat[item.category] = (byCat[item.category] ?: 0.0) + item.lineTotal
            total += item.lineTotal
        }
        MonthStats(label.replaceFirstChar { it.uppercase() }, total, byCat)
    }
}
