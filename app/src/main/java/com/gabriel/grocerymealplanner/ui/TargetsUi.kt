package com.gabriel.grocerymealplanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.NutritionTargets
import com.gabriel.grocerymealplanner.model.NutritionTotals
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.targetPreset

/**
 * Tinte nutritionale zilnice setate de utilizator + progresul zilei fata de tinte.
 * Doar cifrele cerute de utilizator, marcate ca estimari; fara sfaturi medicale.
 */

private data class TargetPresetUi(val key: String, val ro: String, val en: String)

private val TARGET_PRESETS = listOf(
    TargetPresetUi("slabire", "Slăbire", "Weight loss"),
    TargetPresetUi("mentinere", "Menținere", "Maintenance"),
    TargetPresetUi("masa", "Masă musculară", "Muscle gain"),
    TargetPresetUi("proteine", "Bogat în proteine", "High protein"),
    TargetPresetUi("grasimi", "Sărac în grăsimi", "Low fat"),
    TargetPresetUi("carbo", "Sărac în carbo", "Low carb")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetsCard(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.settings.lang
    val targets = state.settings.targets
    var showEditor by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr(lang, "🎯 Ținte zilnice", "🎯 Daily targets"),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { showEditor = true }) {
                    Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (targets.isSet) tr(lang, "Modifică", "Edit")
                        else tr(lang, "Setează", "Set")
                    )
                }
            }
            if (targets.isSet) {
                Text(
                    buildString {
                        if (targets.kcal > 0) append("${targets.kcal.toInt()} kcal")
                        if (targets.protein > 0) append(" · ${tr(lang, "proteine", "protein")} ${formatQty(targets.protein)} g")
                        if (targets.carbs > 0) append(" · ${tr(lang, "carbo", "carbs")} ${formatQty(targets.carbs)} g")
                        if (targets.fat > 0) append(" · ${tr(lang, "grăsimi", "fat")} ${formatQty(targets.fat)} g")
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    tr(
                        lang,
                        "Setează kcal/proteine/carbo/grăsimi pe zi, iar meniul se generează după țintele tale.",
                        "Set daily kcal/protein/carbs/fat and the menu is generated around your targets."
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showEditor) {
        TargetsEditorDialog(
            lang = lang,
            initial = targets,
            onDismiss = { showEditor = false },
            onSave = { newTargets ->
                onUpdate { st ->
                    st.copy(settings = st.settings.copy(targets = newTargets))
                }
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetsEditorDialog(
    lang: String,
    initial: NutritionTargets,
    onDismiss: () -> Unit,
    onSave: (NutritionTargets) -> Unit
) {
    var kcalText by remember { mutableStateOf(if (initial.kcal > 0) formatQty(initial.kcal) else "") }
    var proteinText by remember { mutableStateOf(if (initial.protein > 0) formatQty(initial.protein) else "") }
    var carbsText by remember { mutableStateOf(if (initial.carbs > 0) formatQty(initial.carbs) else "") }
    var fatText by remember { mutableStateOf(if (initial.fat > 0) formatQty(initial.fat) else "") }
    var fiberText by remember { mutableStateOf(if (initial.fiber > 0) formatQty(initial.fiber) else "") }
    var sugarText by remember { mutableStateOf(if (initial.sugar > 0) formatQty(initial.sugar) else "") }
    var saltText by remember { mutableStateOf(if (initial.salt > 0) formatQty(initial.salt) else "") }
    var selectedPreset by remember { mutableStateOf<String?>(null) }

    fun applyPreset(key: String) {
        val preset = targetPreset(key)
        selectedPreset = key
        kcalText = formatQty(preset.kcal)
        proteinText = formatQty(preset.protein)
        carbsText = formatQty(preset.carbs)
        fatText = formatQty(preset.fat)
        fiberText = if (preset.fiber > 0) formatQty(preset.fiber) else ""
        sugarText = ""
        saltText = ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "🎯 Ținte zilnice", "🎯 Daily targets")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    tr(
                        lang,
                        "Presetări rapide (valori de pornire, le poți modifica) sau valori manuale. Meniul se apropie de cifrele tale; valorile rețetelor sunt estimări.",
                        "Quick presets (starting values, you can change them) or manual values. The menu gets close to your numbers; recipe values are estimates."
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TARGET_PRESETS, key = { it.key }) { preset ->
                        FilterChip(
                            selected = selectedPreset == preset.key,
                            onClick = { applyPreset(preset.key) },
                            label = { Text(tr(lang, preset.ro, preset.en)) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kcalText, onValueChange = { kcalText = it; selectedPreset = null },
                        label = { Text("kcal / " + tr(lang, "zi", "day")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = proteinText, onValueChange = { proteinText = it; selectedPreset = null },
                        label = { Text(tr(lang, "Proteine g", "Protein g")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbsText, onValueChange = { carbsText = it; selectedPreset = null },
                        label = { Text(tr(lang, "Carbohidrați g", "Carbs g")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText, onValueChange = { fatText = it; selectedPreset = null },
                        label = { Text(tr(lang, "Grăsimi g", "Fat g")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fiberText, onValueChange = { fiberText = it },
                        label = { Text(tr(lang, "Fibre g (opțional)", "Fiber g (optional)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sugarText, onValueChange = { sugarText = it },
                        label = { Text(tr(lang, "Zahăr max g", "Sugar max g")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = saltText, onValueChange = { saltText = it },
                    label = { Text(tr(lang, "Sare max g (opțional)", "Salt max g (optional)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    NutritionTargets(
                        kcal = parseDecimal(kcalText) ?: 0.0,
                        protein = parseDecimal(proteinText) ?: 0.0,
                        carbs = parseDecimal(carbsText) ?: 0.0,
                        fat = parseDecimal(fatText) ?: 0.0,
                        fiber = parseDecimal(fiberText) ?: 0.0,
                        sugar = parseDecimal(sugarText) ?: 0.0,
                        salt = parseDecimal(saltText) ?: 0.0
                    )
                )
            }) { Text(tr(lang, "Salvează țintele", "Save targets")) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onSave(NutritionTargets()) }) {
                    Text(tr(lang, "Șterge țintele", "Clear targets"))
                }
                TextButton(onClick = onDismiss) {
                    Text(tr(lang, "Anulează", "Cancel"))
                }
            }
        }
    )
}

/** Bare de progres total zi vs tinta, cu diferenta ramasa. */
@Composable
fun DayTargetsProgress(total: NutritionTotals, targets: NutritionTargets, lang: String) {
    if (!targets.isSet) return
    Column {
        if (targets.kcal > 0) {
            TargetBar(
                label = "kcal",
                value = total.kcal, target = targets.kcal, unit = "",
                lang = lang
            )
        }
        if (targets.protein > 0) {
            TargetBar(
                label = tr(lang, "Proteine", "Protein"),
                value = total.protein, target = targets.protein, unit = " g",
                lang = lang
            )
        }
        if (targets.carbs > 0) {
            TargetBar(
                label = tr(lang, "Carbohidrați", "Carbs"),
                value = total.carbs, target = targets.carbs, unit = " g",
                lang = lang
            )
        }
        if (targets.fat > 0) {
            TargetBar(
                label = tr(lang, "Grăsimi", "Fat"),
                value = total.fat, target = targets.fat, unit = " g",
                lang = lang
            )
        }
        if (targets.fiber > 0) {
            TargetBar(
                label = tr(lang, "Fibre", "Fiber"),
                value = total.fiber, target = targets.fiber, unit = " g",
                lang = lang
            )
        }
    }
}

@Composable
private fun TargetBar(label: String, value: Double, target: Double, unit: String, lang: String) {
    val fraction = if (target > 0) (value / target).toFloat() else 0f
    val remaining = target - value
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.width(96.dp), style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(50)),
            color = if (fraction > 1f) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "${value.toInt()}/${target.toInt()}$unit",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
    Text(
        if (remaining >= 0) {
            tr(lang, "mai ai ${remaining.toInt()}$unit", "${remaining.toInt()}$unit left")
        } else {
            tr(lang, "peste țintă cu ${(-remaining).toInt()}$unit", "${(-remaining).toInt()}$unit over target")
        },
        style = MaterialTheme.typography.bodySmall,
        color = if (remaining >= 0) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(start = 96.dp, bottom = 4.dp)
    )
}

/** Filtre rapide nutritionale pentru lista de retete. */
data class NutritionFilter(
    val maxKcal: Double? = null,
    val minProtein: Double? = null,
    val maxFat: Double? = null
) {
    val isActive: Boolean get() = maxKcal != null || minProtein != null || maxFat != null

    fun matches(perServing: NutritionTotals): Boolean {
        if (perServing.kcal <= 0) return !isActive
        if (maxKcal != null && perServing.kcal > maxKcal) return false
        if (minProtein != null && perServing.protein < minProtein) return false
        if (maxFat != null && perServing.fat > maxFat) return false
        return true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionFilterRow(
    filter: NutritionFilter,
    lang: String,
    onChange: (NutritionFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            FilterChip(
                selected = filter.maxKcal == 400.0,
                onClick = {
                    onChange(filter.copy(maxKcal = if (filter.maxKcal == 400.0) null else 400.0))
                },
                label = { Text(tr(lang, "sub 400 kcal", "under 400 kcal")) }
            )
        }
        item {
            FilterChip(
                selected = filter.maxKcal == 600.0,
                onClick = {
                    onChange(filter.copy(maxKcal = if (filter.maxKcal == 600.0) null else 600.0))
                },
                label = { Text(tr(lang, "sub 600 kcal", "under 600 kcal")) }
            )
        }
        item {
            FilterChip(
                selected = filter.minProtein == 25.0,
                onClick = {
                    onChange(filter.copy(minProtein = if (filter.minProtein == 25.0) null else 25.0))
                },
                label = { Text(tr(lang, "proteine 25 g+", "protein 25 g+")) }
            )
        }
        item {
            FilterChip(
                selected = filter.minProtein == 40.0,
                onClick = {
                    onChange(filter.copy(minProtein = if (filter.minProtein == 40.0) null else 40.0))
                },
                label = { Text(tr(lang, "proteine 40 g+", "protein 40 g+")) }
            )
        }
        item {
            FilterChip(
                selected = filter.maxFat == 15.0,
                onClick = {
                    onChange(filter.copy(maxFat = if (filter.maxFat == 15.0) null else 15.0))
                },
                label = { Text(tr(lang, "grăsimi sub 15 g", "fat under 15 g")) }
            )
        }
        if (filter.isActive) {
            item {
                FilterChip(
                    selected = false,
                    onClick = { onChange(NutritionFilter()) },
                    label = { Text(tr(lang, "✕ filtre", "✕ filters")) }
                )
            }
        }
    }
}
