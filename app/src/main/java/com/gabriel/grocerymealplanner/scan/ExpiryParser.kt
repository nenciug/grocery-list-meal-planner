package com.gabriel.grocerymealplanner.scan

import com.gabriel.grocerymealplanner.model.normalizeName
import java.util.Calendar

/**
 * Parser pentru data de expirare citita din poza ambalajului (OCR ML Kit, local).
 * Formate acoperite:
 *  - 23.12.2026 / 23/12/2026 / 23-12-26 / 23.12.26
 *  - 23.12 (fara an: anul curent, sau urmatorul daca data a trecut demult)
 *  - 12.2026 / 12/2026 (luna/an: ultima zi a lunii)
 *  - 23 DEC 2026 / 23 decembrie 2026 / DEC 2026 (luni RO + EN)
 *  - contexte: EXP, "a se consuma pana la", "best before", "use by", "valabil pana"
 * Intoarce candidatii sortati: intai cei cu context de expirare si date viitoare.
 */
object ExpiryParser {

    data class Candidate(val millis: Long, val raw: String, val score: Int)

    private val monthNames: Map<String, Int> = mapOf(
        "ian" to 1, "ianuarie" to 1, "jan" to 1, "january" to 1,
        "feb" to 2, "februarie" to 2, "february" to 2,
        "mar" to 3, "martie" to 3, "march" to 3,
        "apr" to 4, "aprilie" to 4, "april" to 4,
        "mai" to 5, "may" to 5,
        "iun" to 6, "iunie" to 6, "jun" to 6, "june" to 6,
        "iul" to 7, "iulie" to 7, "jul" to 7, "july" to 7,
        "aug" to 8, "august" to 8,
        "sep" to 9, "sept" to 9, "septembrie" to 9, "september" to 9,
        "oct" to 10, "octombrie" to 10, "october" to 10,
        "nov" to 11, "noi" to 11, "noiembrie" to 11, "november" to 11,
        "dec" to 12, "decembrie" to 12, "december" to 12
    )

    private val contextKeywords = listOf(
        "exp", "expira", "expiry", "a se consuma", "consuma pana", "best before",
        "use by", "valabil", "pana la", "bbd", "e:" , "termen"
    )

    private val fullDate = Regex("""(?<!\d)(\d{1,2})[./\-](\d{1,2})[./\-](\d{2,4})(?!\d)""")
    private val dayMonth = Regex("""(?<!\d)(\d{1,2})[./\-](\d{1,2})(?![./\-]?\d)""")
    private val monthYear = Regex("""(?<!\d)(0?[1-9]|1[0-2])[./\-](20\d{2})(?!\d)""")
    private val namedDate = Regex(
        """(?<!\d)(\d{1,2})[\s.\-]*(ianuarie|februarie|martie|aprilie|iunie|iulie|august|septembrie|octombrie|noiembrie|decembrie|january|february|march|april|june|july|september|october|november|december|ian|feb|mar|apr|mai|may|iun|jun|iul|jul|aug|sept|sep|oct|nov|noi|dec)[\s.\-]*(20\d{2})?""",
        RegexOption.IGNORE_CASE
    )
    private val namedMonthYear = Regex(
        """(ianuarie|februarie|martie|aprilie|iunie|iulie|august|septembrie|octombrie|noiembrie|decembrie|january|february|march|april|june|july|september|october|november|december|ian|feb|mar|apr|mai|may|iun|jun|iul|jul|aug|sept|sep|oct|nov|noi|dec)[\s.\-]*(20\d{2})""",
        RegexOption.IGNORE_CASE
    )

    fun parse(lines: List<String>): List<Candidate> {
        val found = mutableMapOf<Long, Candidate>()
        val now = System.currentTimeMillis()

        fun add(day: Int, month: Int, year: Int, raw: String, contextBoost: Int) {
            val millis = toMillis(day, month, year) ?: return
            // Ignoram date absurde (prea vechi sau prea departe in viitor)
            val yearMs = 365L * 24 * 60 * 60 * 1000
            if (millis < now - 2 * yearMs || millis > now + 10 * yearMs) return
            var score = contextBoost
            if (millis >= now - 24L * 60 * 60 * 1000) score += 2 // viitor/azi
            if (millis < now) score -= 2 // deja expirat: posibil, dar mai putin probabil
            val existing = found[millis]
            if (existing == null || score > existing.score) {
                found[millis] = Candidate(millis, raw.trim(), score)
            }
        }

        for (line in lines) {
            val norm = normalizeName(line)
            val boost = if (contextKeywords.any { norm.contains(it) }) 5 else 0

            for (m in fullDate.findAll(line)) {
                val d = m.groupValues[1].toInt()
                val mo = m.groupValues[2].toInt()
                var y = m.groupValues[3].toInt()
                if (y < 100) y += 2000
                // Daca ziua > 12 e clar dd.mm; daca luna > 12, probabil mm.dd (etichete US)
                if (mo in 1..12 && d in 1..31) add(d, mo, y, m.value, boost)
                else if (d in 1..12 && mo in 1..31) add(mo, d, y, m.value, boost)
            }
            for (m in namedDate.findAll(line)) {
                val d = m.groupValues[1].toInt()
                val mo = monthNames[normalizeName(m.groupValues[2])] ?: continue
                val y = m.groupValues[3].toIntOrNull() ?: currentYear()
                if (d in 1..31) add(d, mo, y, m.value, boost)
            }
            for (m in namedMonthYear.findAll(line)) {
                val mo = monthNames[normalizeName(m.groupValues[1])] ?: continue
                val y = m.groupValues[2].toInt()
                add(lastDayOfMonth(mo, y), mo, y, m.value, boost)
            }
            // Luna/an numeric doar daca nu am gasit deja o data completa pe linie
            if (fullDate.containsMatchIn(line)) continue
            for (m in monthYear.findAll(line)) {
                val mo = m.groupValues[1].toInt()
                val y = m.groupValues[2].toInt()
                add(lastDayOfMonth(mo, y), mo, y, m.value, boost)
            }
            if (monthYear.containsMatchIn(line)) continue
            for (m in dayMonth.findAll(line)) {
                val d = m.groupValues[1].toInt()
                val mo = m.groupValues[2].toInt()
                if (d !in 1..31 || mo !in 1..12) continue
                // Fara an si fara context de expirare, e prea ambiguu (preturi, cantitati)
                if (boost == 0) continue
                var y = currentYear()
                val millis = toMillis(d, mo, y)
                if (millis != null && millis < now - 180L * 24 * 60 * 60 * 1000) y += 1
                add(d, mo, y, m.value, boost)
            }
        }

        return found.values.sortedWith(
            compareByDescending<Candidate> { it.score }.thenBy { it.millis }
        )
    }

    private fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    private fun lastDayOfMonth(month: Int, year: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    private fun toMillis(day: Int, month: Int, year: Int): Long? {
        if (month !in 1..12 || day !in 1..31 || year !in 2000..2100) return null
        val cal = Calendar.getInstance()
        cal.isLenient = false
        return try {
            cal.set(year, month - 1, day, 12, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        } catch (e: Exception) {
            null
        }
    }
}
