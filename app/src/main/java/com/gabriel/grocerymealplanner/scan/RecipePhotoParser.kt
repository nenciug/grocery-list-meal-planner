package com.gabriel.grocerymealplanner.scan

import com.gabriel.grocerymealplanner.data.CatalogProduct
import com.gabriel.grocerymealplanner.model.RecipeIngredient
import com.gabriel.grocerymealplanner.model.normalizeName

/**
 * Parser pentru o reteta fotografiata (carte, foaie, ecran), din textul OCR local.
 * Separa titlul, ingredientele (cantitate + unitate, potrivite cu catalogul)
 * si pasii de preparare. Rezultatul trece obligatoriu prin revizuire editabila:
 * OCR-ul poate gresi, mai ales pe scris de mana sau poze strambe.
 */
object RecipePhotoParser {

    data class ParsedRecipe(
        val title: String,
        val ingredients: List<RecipeIngredient>,
        val steps: List<String>,
        val servings: Int = 2,
        val minutes: Int = 30
    )

    private val ingredientHeaders = listOf(
        "ingrediente", "ingredients", "necesar", "ai nevoie de", "you will need"
    )
    private val stepHeaders = listOf(
        "preparare", "mod de preparare", "instructiuni", "instructions",
        "method", "directions", "pasi", "steps", "cum se face"
    )
    private val qtyFirst = Regex(
        """^(\d+(?:[.,]\d+)?)\s*(kg|g|gr|gram|grame|l|litri|litru|ml|cl|buc|bucati|bucata|pachet|pachete|cutie|cutii|linguri|lingura|lingurite|lingurita|cana|cani|pcs|pieces?|cups?|tbsp|tsp|oz|lb)?\s+(?:de\s+|of\s+)?(.+)$""",
        RegexOption.IGNORE_CASE
    )
    private val qtyLast = Regex(
        """^(.+?)\s*[-–—:]\s*(\d+(?:[.,]\d+)?)\s*(kg|g|gr|grame|l|litri|litru|ml|cl|buc|bucati|pachet|cutie|linguri|lingura|cana|cani|pcs|cups?|tbsp|tsp|oz|lb)?$""",
        RegexOption.IGNORE_CASE
    )
    private val fractionFirst = Regex(
        """^(\d+)\s*/\s*(\d+)\s*(kg|g|gr|l|ml|buc|cana|cani|cups?|linguri|lingura|tbsp|tsp)?\s+(?:de\s+|of\s+)?(.+)$""",
        RegexOption.IGNORE_CASE
    )
    private val numberedStep = Regex("""^\d{1,2}[.)]\s*(.+)$""")
    private val bulletPrefix = Regex("""^[-•*·▪◦]\s*""")
    private val servingsRegex = Regex(
        """(\d{1,2})\s*(portii|portie|servings?|persoane)""", RegexOption.IGNORE_CASE
    )
    private val minutesRegex = Regex(
        """(\d{1,3})\s*(minute|min\.?|minutes)""", RegexOption.IGNORE_CASE
    )

    fun parse(lines: List<String>, extraProducts: List<CatalogProduct> = emptyList()): ParsedRecipe {
        val cleaned = lines.map { it.trim() }.filter { it.length >= 2 }
        if (cleaned.isEmpty()) return ParsedRecipe("", emptyList(), emptyList())

        var title = ""
        var servings = 2
        var minutes = 30
        val ingredients = mutableListOf<RecipeIngredient>()
        val steps = mutableListOf<String>()
        var section = "start" // start | ingredients | steps

        for ((index, rawLine) in cleaned.withIndex()) {
            val line = rawLine.replace(bulletPrefix, "").trim()
            val norm = normalizeName(line).trimEnd(':', '.')

            servingsRegex.find(line)?.let {
                servings = it.groupValues[1].toIntOrNull()?.coerceIn(1, 20) ?: servings
            }
            minutesRegex.find(line)?.let {
                minutes = it.groupValues[1].toIntOrNull()?.coerceIn(1, 600) ?: minutes
            }

            if (ingredientHeaders.any { norm == it || norm.startsWith("$it ") }) {
                section = "ingredients"
                continue
            }
            if (stepHeaders.any { norm == it || norm.startsWith("$it ") }) {
                section = "steps"
                continue
            }

            val ingredient = parseIngredientLine(line, extraProducts)
            val numbered = numberedStep.find(line)

            when {
                // Prima linie scurta, fara cantitate: titlul
                index == 0 && ingredient == null && line.length <= 70 -> title = line
                section == "steps" || (numbered != null && line.length > 25) -> {
                    val stepText = numbered?.groupValues?.get(1)?.trim() ?: line
                    if (stepText.length >= 8) steps.add(stepText)
                }
                ingredient != null && section != "steps" -> ingredients.add(ingredient)
                section == "ingredients" && line.length <= 60 && ingredient == null -> {
                    // Ingredient fara cantitate citita: il pastram cu 1 buc, editabil.
                    val match = ReceiptParser.matchCatalog(line, extraProducts)
                    ingredients.add(
                        RecipeIngredient(
                            name = match?.name ?: prettyName(line),
                            qty = 1.0,
                            unit = match?.unit ?: "buc"
                        )
                    )
                }
                title.isBlank() && line.length <= 70 && ingredient == null -> title = line
                line.length > 30 -> steps.add(line)
            }
        }

        // Daca nu am gasit titlu, folosim primul pas scurt sau un nume generic.
        if (title.isBlank()) title = "Rețetă din poză"

        // Deduplicare ingrediente dupa nume normalizat (pastram prima aparitie).
        val seen = mutableSetOf<String>()
        val uniqueIngredients = ingredients.filter { seen.add(normalizeName(it.name)) }

        return ParsedRecipe(
            title = title,
            ingredients = uniqueIngredients,
            steps = steps,
            servings = servings,
            minutes = minutes
        )
    }

    private fun parseIngredientLine(
        line: String,
        extraProducts: List<CatalogProduct>
    ): RecipeIngredient? {
        // Fractie: "1/2 cana lapte"
        fractionFirst.find(line)?.let { m ->
            val num = m.groupValues[1].toDoubleOrNull() ?: return@let
            val den = m.groupValues[2].toDoubleOrNull() ?: return@let
            if (den == 0.0) return@let
            val name = m.groupValues[4].trim()
            return makeIngredient(name, num / den, m.groupValues[3], extraProducts)
        }
        // Cantitate intai: "200 g faina", "3 oua", "1 l lapte"
        qtyFirst.find(line)?.let { m ->
            val qty = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return@let
            val name = m.groupValues[3].trim()
            // O linie lunga cu numar la inceput e mai probabil un pas, nu ingredient.
            if (line.length > 70 || name.split(" ").size > 6) return@let
            return makeIngredient(name, qty, m.groupValues[2], extraProducts)
        }
        // Cantitate la final: "Faina - 200 g"
        qtyLast.find(line)?.let { m ->
            val qty = m.groupValues[2].replace(',', '.').toDoubleOrNull() ?: return@let
            val name = m.groupValues[1].trim()
            if (name.split(" ").size > 6) return@let
            return makeIngredient(name, qty, m.groupValues[3], extraProducts)
        }
        return null
    }

    private fun makeIngredient(
        rawName: String,
        qty: Double,
        rawUnit: String,
        extraProducts: List<CatalogProduct>
    ): RecipeIngredient {
        val match = ReceiptParser.matchCatalog(rawName, extraProducts)
        val unit = normalizeUnit(rawUnit, match)
        // Conversii simple de volum/masa din retete (lingura/cana -> ml/g aproximativ)
        val (convertedQty, convertedUnit) = when (normalizeName(rawUnit)) {
            "lingura", "linguri", "tbsp" -> qty * 15.0 to "ml"
            "lingurita", "lingurite", "tsp" -> qty * 5.0 to "ml"
            "cana", "cani", "cup", "cups" -> qty * 240.0 to "ml"
            "cl" -> qty * 10.0 to "ml"
            "oz" -> qty * 28.35 to "g"
            "lb" -> qty * 0.4536 to "kg"
            else -> qty to unit
        }
        return RecipeIngredient(
            name = match?.name ?: prettyName(rawName),
            qty = round2(convertedQty),
            unit = convertedUnit
        )
    }

    private fun normalizeUnit(rawUnit: String, match: CatalogProduct?): String {
        return when (normalizeName(rawUnit)) {
            "kg" -> "kg"
            "g", "gr", "gram", "grame" -> "g"
            "l", "litri", "litru" -> "l"
            "ml" -> "ml"
            "buc", "bucati", "bucata", "pcs", "piece", "pieces" -> "buc"
            "pachet", "pachete" -> "pachet"
            "cutie", "cutii" -> "cutie"
            else -> match?.unit ?: "buc"
        }
    }

    private fun prettyName(raw: String): String {
        val cleaned = raw.trim().trimEnd('.', ',', ';', ':')
        if (cleaned.any { it.isLowerCase() }) {
            return cleaned.replaceFirstChar { it.uppercase() }
        }
        return cleaned.lowercase().replaceFirstChar { it.uppercase() }
    }

    private fun round2(v: Double): Double = kotlin.math.round(v * 100) / 100.0
}
