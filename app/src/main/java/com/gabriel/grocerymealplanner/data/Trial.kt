package com.gabriel.grocerymealplanner.data

import android.content.Context
import com.gabriel.grocerymealplanner.model.Settings
import java.io.File
import kotlin.math.ceil

/**
 * Trial gratuit de 7 zile cu toate functiile Premium, de la prima deschidere.
 * Dupa expirare, functiile Premium se blocheaza fara abonament; listele si
 * frigiderul de baza raman utilizabile (datele utilizatorului nu se blocheaza).
 *
 * Anti-resetare fara server, cat mai solid practic:
 *  - data primei instalari din PackageManager (firstInstallTime): stergerea
 *    datelor aplicatiei NU reseteaza trialul unei instalari noi;
 *  - marcaj persistent in DataStore (Settings.trialStartMillis) + fisier in
 *    spatiul aplicatiei (filesDir), se foloseste cel mai vechi marcaj valid;
 *  - verificare monotona: se retine cea mai mare data vazuta
 *    (trialLastSeenMillis); daca ceasul e dat inapoi, trialul nu se prelungeste.
 *
 * Limita onesta: dezinstalarea + reinstalarea reseteaza firstInstallTime si
 * marcajele locale, deci fara server nu poate fi impiedicata complet. La
 * publicare, trialul oficial Google Play (offer cu free trial pe abonamentul
 * premium_monthly) este mecanismul corect; codul de aici e pregatit pentru
 * acel pas: daca abonamentul Play e activ (inclusiv in perioada lui de trial),
 * BillingManager.isPremium deblocheaza totul indiferent de trialul local.
 */
data class TrialInfo(
    val active: Boolean,
    val daysLeft: Int,
    val expired: Boolean,
    val startMillis: Long,
    val lastSeenMillis: Long
)

object TrialManager {

    const val TRIAL_DAYS = 7
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    private const val MARKER_FILE = "trial_marker.txt"

    /**
     * Evalueaza trialul si scrie marcajele. Intoarce starea + marcajele de
     * salvat in Settings (daca difera de cele curente).
     */
    fun evaluate(context: Context, settings: Settings, now: Long = System.currentTimeMillis()): TrialInfo {
        val fileMarker = readMarkerFile(context)
        val firstInstall = firstInstallTime(context)

        val candidates = listOf(settings.trialStartMillis, fileMarker.first)
            .filter { it > 0L }
        val start = when {
            candidates.isNotEmpty() -> candidates.min()
            // Instalare noua: trialul porneste de la instalare, deci stergerea
            // datelor nu il reseteaza. Utilizator vechi (instalat cu mult inainte
            // de versiunea cu trial): trialul porneste la prima deschidere a
            // acestei versiuni, ca sa apuce sa il foloseasca.
            firstInstall > 0L && now - firstInstall < TRIAL_DAYS * DAY_MILLIS -> firstInstall
            else -> now
        }

        val lastSeenBefore = maxOf(settings.trialLastSeenMillis, fileMarker.second, start)
        val effectiveNow = maxOf(now, lastSeenBefore)
        val lastSeen = effectiveNow

        writeMarkerFile(context, start, lastSeen)

        val end = start + TRIAL_DAYS * DAY_MILLIS
        val active = effectiveNow < end
        val daysLeft = if (active) {
            ceil((end - effectiveNow).toDouble() / DAY_MILLIS.toDouble()).toInt()
                .coerceIn(1, TRIAL_DAYS)
        } else {
            0
        }
        return TrialInfo(
            active = active,
            daysLeft = daysLeft,
            expired = !active,
            startMillis = start,
            lastSeenMillis = lastSeen
        )
    }

    private fun firstInstallTime(context: Context): Long = try {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime
    } catch (e: Exception) {
        0L
    }

    private fun readMarkerFile(context: Context): Pair<Long, Long> = try {
        val f = File(context.filesDir, MARKER_FILE)
        if (!f.exists()) {
            0L to 0L
        } else {
            val parts = f.readText().trim().split(";")
            val start = parts.getOrNull(0)?.toLongOrNull() ?: 0L
            val lastSeen = parts.getOrNull(1)?.toLongOrNull() ?: 0L
            start to lastSeen
        }
    } catch (e: Exception) {
        0L to 0L
    }

    private fun writeMarkerFile(context: Context, start: Long, lastSeen: Long) {
        try {
            File(context.filesDir, MARKER_FILE).writeText("$start;$lastSeen")
        } catch (e: Exception) {
            // Marcajul din DataStore ramane oricum; fisierul e doar o copie.
        }
    }
}
