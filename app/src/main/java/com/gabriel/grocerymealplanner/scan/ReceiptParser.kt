package com.gabriel.grocerymealplanner.scan

import com.gabriel.grocerymealplanner.data.CATALOG
import com.gabriel.grocerymealplanner.data.CatalogProduct
import com.gabriel.grocerymealplanner.model.normalizeName
import com.gabriel.grocerymealplanner.model.roundQty

/** Un produs extras dintr-un bon, inainte de revizuirea utilizatorului. */
data class ReceiptItem(
    val name: String,
    val emoji: String = "🛒",
    val category: String = "Altele",
    val qty: Double = 1.0,
    val unit: String = "buc",
    val price: Double = 0.0, // pret unitar
    val matchedCatalog: Boolean = false
) {
    val lineTotal: Double get() = qty * price
}

data class ReceiptResult(
    val items: List<ReceiptItem>,
    val receiptTotal: Double? = null,
    val rawLines: List<String> = emptyList()
)

/**
 * Parser pentru bonuri fiscale romanesti (text OCR de la ML Kit, pe dispozitiv).
 *
 * Formate acoperite:
 *  - "LAPTE 1L            7,49 A"
 *  - "PAINE ALBA 500G" urmat de "2 x 4,50    9,00 A"
 *  - "BANANE 0,512 kg x 7,99    4,09 A" / "0,512kg x 7,99"
 *  - totalul bonului: "TOTAL 123,45" / "TOTAL DE PLATA 123,45 RON"
 *
 * Liniile administrative (TVA, subtotal, numerar, rest, CIF, casa de marcat etc.)
 * sunt ignorate. Nimic nu se salveaza fara revizuirea utilizatorului (vezi ScanUi).
 */
object ReceiptParser {

    private val amountRegex = Regex("""(?<![\d.,])(\d{1,5})[.,](\d{2})(?!\d)""")
    private val qtyPriceRegex =
        Regex("""(\d+(?:[.,]\d+)?)\s*(kg|g|l|ml|buc)?\s*[xX*]\s*(\d{1,5}[.,]\d{2})""")
    private val leadingCodeRegex = Regex("""^\s*\d{5,}\s+""") // coduri de produs la inceput
    private val trailingTaxRegex = Regex("""\s+[A-E]\s*$""")

    private val ignoreKeywords = listOf(
        "tva", "subtotal", "numerar", "rest", "card", "cif", "cui", "casa de marcat",
        "bon fiscal", "factura", "chitanta", "operator", "casier", "magazin",
        "multumim", "va multumim", "zi buna", "total tva", "baza tva", "taxa",
        "reducere", "discount", "voucher", "puncte", "loialitate", "economisit",
        "plata", "achitat", "moneda", "curs", "serie", "numar bon", "nr bon",
        "data", "ora", "adresa", "telefon", "www", "http", "client", "fidelitate"
    )

    fun parse(rawText: String, extraProducts: List<CatalogProduct> = emptyList()): ReceiptResult {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        return parseLines(lines, extraProducts)
    }

    fun parseLines(
        lines: List<String>,
        extraProducts: List<CatalogProduct> = emptyList()
    ): ReceiptResult {
        val items = mutableListOf<ReceiptItem>()
        var receiptTotal: Double? = null
        var pendingName: String? = null

        for (rawLine in lines) {
            val line = rawLine.replace(Regex("\\s+"), " ").trim()
            if (line.isEmpty()) continue
            val norm = normalizeName(line)

            // Totalul bonului (dar nu SUBTOTAL / TOTAL TVA)
            if ((norm.startsWith("total") || norm.contains("total de plata") ||
                    norm.contains("total plata")) &&
                !norm.contains("subtotal") && !norm.contains("tva")
            ) {
                val amounts = amountsIn(line)
                if (amounts.isNotEmpty()) receiptTotal = amounts.last()
                pendingName = null
                continue
            }

            if (isIgnored(norm)) {
                // O linie administrativa rupe asocierea nume -> cantitate/pret.
                if (!norm.contains("reducere") && !norm.contains("discount")) pendingName = null
                continue
            }

            val qtyMatch = qtyPriceRegex.find(line)
            val amounts = amountsIn(line)

            if (qtyMatch != null) {
                val qty = parseNumber(qtyMatch.groupValues[1]) ?: 1.0
                val unitFromQty = qtyMatch.groupValues[2].lowercase().ifEmpty { null }
                val unitPrice = parseNumber(qtyMatch.groupValues[3]) ?: 0.0
                val namePart = cleanName(line.substring(0, qtyMatch.range.first))
                val name = when {
                    namePart.length >= 3 -> namePart
                    pendingName != null -> pendingName!!
                    else -> namePart
                }
                if (name.length >= 2 && unitPrice > 0 && qty > 0) {
                    items.add(makeItem(name, qty, unitFromQty, unitPrice, extraProducts))
                }
                pendingName = null
                continue
            }

            if (amounts.isNotEmpty()) {
                // Ultima suma de pe linie e de obicei totalul liniei; daca exista
                // doua sume si prima pare pret unitar, o folosim pe prima doar
                // cand cantitatea e 1 (altfel linia "nume  pret  total" ar dubla).
                val lineTotal = amounts.last()
                val namePart = cleanName(line.substring(0, firstAmountIndex(line)))
                val name = when {
                    namePart.length >= 3 -> namePart
                    pendingName != null -> pendingName!!
                    else -> namePart
                }
                if (name.length >= 2 && lineTotal > 0) {
                    items.add(makeItem(name, 1.0, null, lineTotal, extraProducts))
                }
                pendingName = null
                continue
            }

            // Linie fara pret: poate fi numele produsului, pretul vine pe linia urmatoare.
            val candidate = cleanName(line)
            if (candidate.length >= 3 && candidate.any { it.isLetter() } &&
                candidate.count { it.isDigit() } <= candidate.length / 2
            ) {
                pendingName = candidate
            }
        }

        return ReceiptResult(
            items = mergeDuplicates(items),
            receiptTotal = receiptTotal,
            rawLines = lines
        )
    }

    private fun isIgnored(normLine: String): Boolean {
        // Linii doar cu cifre/simboluri (coduri, date, ore)
        if (normLine.none { it.isLetter() }) return true
        return ignoreKeywords.any { kw -> normLine == kw || normLine.startsWith("$kw ") || normLine.contains(" $kw ") || normLine.endsWith(" $kw") }
    }

    private fun amountsIn(line: String): List<Double> =
        amountRegex.findAll(line).mapNotNull { m ->
            val whole = m.groupValues[1].toDoubleOrNull() ?: return@mapNotNull null
            val cents = m.groupValues[2].toDoubleOrNull() ?: return@mapNotNull null
            whole + cents / 100.0
        }.toList()

    private fun firstAmountIndex(line: String): Int =
        amountRegex.find(line)?.range?.first ?: line.length

    private fun parseNumber(s: String): Double? = s.replace(',', '.').toDoubleOrNull()

    private fun cleanName(s: String): String {
        var name = s.trim()
        name = name.replace(leadingCodeRegex, "")
        name = name.replace(Regex("""[\s.\-_*=:#]+$"""), "")
        name = name.replace(Regex("""^[\s.\-_*=:#]+"""), "")
        name = name.replace(trailingTaxRegex, "")
        // Scoate gramaje de la final: "LAPTE 1L", "PAINE 500G", "BRANZA 400 GR"
        name = name.replace(Regex("""(?i)\s+\d+(?:[.,]\d+)?\s*(kg|g|gr|l|ml|cl)\s*$"""), "")
        return name.trim()
    }

    private fun makeItem(
        rawName: String, qty: Double, unitHint: String?, unitPrice: Double,
        extraProducts: List<CatalogProduct> = emptyList()
    ): ReceiptItem {
        val match = matchCatalog(rawName, extraProducts)
        val unit = unitHint ?: match?.unit ?: "buc"
        return if (match != null) {
            ReceiptItem(
                name = match.name,
                emoji = match.emoji,
                category = match.category,
                qty = roundQty(qty),
                unit = unit,
                price = roundQty(unitPrice),
                matchedCatalog = true
            )
        } else {
            ReceiptItem(
                name = prettyName(rawName),
                emoji = "🛒",
                category = "Altele",
                qty = roundQty(qty),
                unit = unit,
                price = roundQty(unitPrice),
                matchedCatalog = false
            )
        }
    }

    /** "LAPTE UHT" -> "Lapte UHT" (pastreaza abrevierile scurte cu majuscule). */
    private fun prettyName(raw: String): String {
        val cleaned = cleanName(raw)
        if (cleaned.any { it.isLowerCase() }) return cleaned
        return cleaned.split(" ").joinToString(" ") { word ->
            if (word.length <= 3 && word.all { it.isLetter() }) word
            else word.lowercase().replaceFirstChar { it.uppercase() }
        }
    }

    /**
     * Potrivire cu catalogul: normalizare (fara diacritice), apoi scor pe cuvinte.
     * Cere cel putin un cuvant semnificativ comun sau includere directa.
     */
    fun matchCatalog(
        rawName: String,
        extraProducts: List<CatalogProduct> = emptyList()
    ): CatalogProduct? {
        val norm = normalizeName(cleanName(rawName))
        if (norm.length < 3) return null
        val tokens = norm.split(" ").filter { it.length >= 3 }
        var best: CatalogProduct? = null
        var bestScore = 0.0
        // Produsele proprii ale utilizatorului au prioritate, apoi catalogul inclus.
        for (product in extraProducts + CATALOG) {
            val names = listOf(product.name, product.nameEn).filter { it.isNotBlank() }
            var score = 0.0
            for (candidateName in names) {
                val pNorm = normalizeName(candidateName)
                val candidateScore = scoreMatch(norm, tokens, pNorm)
                if (candidateScore > score) score = candidateScore
            }
            if (score > bestScore) {
                bestScore = score
                best = product
            }
        }
        return if (bestScore >= 45.0) best else null
    }

    private fun scoreMatch(norm: String, tokens: List<String>, pNorm: String): Double {
        return when {
            norm == pNorm -> 100.0
            norm.contains(pNorm) -> 80.0 + pNorm.length
            pNorm.contains(norm) -> 70.0 + norm.length
            else -> {
                val pTokens = pNorm.split(" ").filter { it.length >= 3 }
                if (pTokens.isEmpty() || tokens.isEmpty()) 0.0
                else {
                    val common = pTokens.count { pt ->
                        tokens.any { t -> t == pt || t.startsWith(pt) || pt.startsWith(t) }
                    }
                    if (common == 0) 0.0
                    else common.toDouble() / pTokens.size * 60.0
                }
            }
        }
    }

    private fun mergeDuplicates(items: List<ReceiptItem>): List<ReceiptItem> {
        val merged = linkedMapOf<String, ReceiptItem>()
        for (item in items) {
            val key = normalizeName(item.name) + "|" + item.unit + "|" + item.price
            val existing = merged[key]
            merged[key] = if (existing == null) item
            else existing.copy(qty = roundQty(existing.qty + item.qty))
        }
        return merged.values.toList()
    }
}
