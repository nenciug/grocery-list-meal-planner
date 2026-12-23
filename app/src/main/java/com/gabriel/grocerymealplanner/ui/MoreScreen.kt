package com.gabriel.grocerymealplanner.ui

import android.app.Activity
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.billing.BillingManager
import com.gabriel.grocerymealplanner.data.TrialInfo
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.ShopList
import com.gabriel.grocerymealplanner.model.addMissingToList
import com.gabriel.grocerymealplanner.model.formatMoney
import com.gabriel.grocerymealplanner.model.monthlyStats
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.dayNutrition
import com.gabriel.grocerymealplanner.model.generateDayMenu
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.recipeStatus

private enum class MorePage { MENU, WEEKLY, STATS, SETTINGS, PREMIUM, HISTORY, PRODUCTS, SHARE }

private val DAY_NAMES_RO = listOf("Luni", "Marți", "Miercuri", "Joi", "Vineri", "Sâmbătă", "Duminică")
private val DAY_NAMES_EN = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

private fun dayName(day: Int, lang: String): String =
    (if (lang == "EN") DAY_NAMES_EN else DAY_NAMES_RO)[day]

@Composable
fun MoreScreen(
    state: AppState,
    isPremium: Boolean,
    paidPremium: Boolean,
    trial: TrialInfo,
    billing: BillingManager,
    onUpdate: ((AppState) -> AppState) -> Unit,
    openPremiumSignal: Int
) {
    var page by remember { mutableStateOf(MorePage.MENU) }

    LaunchedEffect(openPremiumSignal) {
        if (openPremiumSignal > 0) page = MorePage.PREMIUM
    }

    when (page) {
        MorePage.MENU -> MoreMenu(
            state = state,
            isPremium = isPremium,
            paidPremium = paidPremium,
            trial = trial,
            onOpen = { page = it }
        )
        MorePage.SHARE -> ShareScreen(
            state = state, onUpdate = onUpdate,
            onBack = { page = MorePage.MENU }
        )
        MorePage.PRODUCTS -> UserProductsScreen(
            state = state, onUpdate = onUpdate,
            onBack = { page = MorePage.MENU }
        )
        MorePage.WEEKLY -> WeeklyScreen(
            state = state, isPremium = isPremium, onUpdate = onUpdate,
            onBack = { page = MorePage.MENU },
            onPremium = { page = MorePage.PREMIUM }
        )
        MorePage.STATS -> StatsScreen(
            state = state, isPremium = isPremium,
            onBack = { page = MorePage.MENU },
            onPremium = { page = MorePage.PREMIUM }
        )
        MorePage.SETTINGS -> SettingsScreen(
            state = state, onUpdate = onUpdate,
            onBack = { page = MorePage.MENU }
        )
        MorePage.PREMIUM -> PremiumScreen(
            state = state, isPremium = isPremium, paidPremium = paidPremium, trial = trial, billing = billing,
            onUpdate = onUpdate,
            onBack = { page = MorePage.MENU }
        )
        MorePage.HISTORY -> HistoryScreen(
            state = state, onUpdate = onUpdate,
            onBack = { page = MorePage.MENU }
        )
    }
}

@Composable
private fun MoreMenu(state: AppState, isPremium: Boolean, paidPremium: Boolean, trial: TrialInfo, onOpen: (MorePage) -> Unit) {
    val lang = state.settings.lang
    val context = LocalContext.current
    // Versiunea instalata, afisata vizibil ca sa nu se confunde APK-urile vechi cu cele noi.
    val appVersion = remember {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
        } catch (e: Exception) {
            "?"
        }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(tr(lang, "✨ Mai mult", "✨ More"), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(14.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isPremium) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WorkspacePremium, null, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            when {
                                paidPremium -> tr(lang, "Premium activ 🎉", "Premium active 🎉")
                                trial.active -> tr(lang, "🎁 Trial Premium: ${trial.daysLeft} ${if (trial.daysLeft == 1) "zi rămasă" else "zile rămase"}", "🎁 Premium trial: ${trial.daysLeft} ${if (trial.daysLeft == 1) "day" else "days"} left")
                                else -> tr(lang, "Trial încheiat — treci la Premium", "Trial ended — go Premium")
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            when {
                                paidPremium -> tr(lang, "Ai toate funcțiile deblocate.", "All features are unlocked.")
                                trial.active -> tr(lang, "Toate funcțiile sunt active în trial. După expirare, Premium e ~3 €/lună.", "All features are active during the trial. After it ends, Premium is ~€3/month.")
                                else -> tr(lang, "Listele și frigiderul rămân utilizabile. Funcțiile Premium: ~3 €/lună.", "Lists and fridge stay usable. Premium features: ~€3/month.")
                            }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = { onOpen(MorePage.PREMIUM) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (paidPremium) tr(lang, "Vezi Premium", "View Premium") else tr(lang, "Vezi Premium / abonează-te", "View Premium / subscribe"))
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        MenuRow(
            "🧺",
            tr(lang, "Produsele mele", "My products"),
            tr(
                lang,
                "${state.userProducts.size} produse adăugate de tine, cu poză sau pictograma categoriei",
                "${state.userProducts.size} products added by you, with photo or category icon"
            ),
            lang
        ) { onOpen(MorePage.PRODUCTS) }
        MenuRow(
            "📅",
            tr(lang, "Meniu săptămânal", "Weekly menu"),
            tr(lang, "Planifică mesele pe zile, generează lista de cumpărături", "Plan meals by day, generate the shopping list"),
            lang
        ) { onOpen(MorePage.WEEKLY) }
        MenuRow(
            "📊",
            tr(lang, "Statistici cheltuieli", "Spending statistics"),
            tr(lang, "Cât cheltui pe lună și pe categorii", "How much you spend per month and category"),
            lang
        ) { onOpen(MorePage.STATS) }
        MenuRow(
            "🗂️",
            tr(lang, "Istoric liste", "List history"),
            tr(lang, "Listele finalizate și arhivate", "Finished and archived lists"),
            lang
        ) { onOpen(MorePage.HISTORY) }
        MenuRow(
            "🔗",
            tr(lang, "Partajare prin cod", "Share by code"),
            tr(lang, "Trimite/primește liste, frigider, rețete ca cod sau QR, fără server", "Send/receive lists, fridge, recipes as a code or QR, no server"),
            lang
        ) { onOpen(MorePage.SHARE) }
        MenuRow(
            "⚙️",
            tr(lang, "Setări", "Settings"),
            tr(lang, "Monedă, limbă, unități, mod întunecat, frigider automat", "Currency, language, units, dark mode, auto fridge"),
            lang
        ) { onOpen(MorePage.SETTINGS) }
        Spacer(Modifier.height(20.dp))
        Text(
            tr(lang, "Aplicația funcționează 100% offline, fără cont. Datele rămân doar pe telefonul tău.", "The app works 100% offline, without an account. Your data stays only on your phone."),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            tr(lang, "Versiune $appVersion", "Version $appVersion"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MenuRow(emoji: String, title: String, subtitle: String, lang: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EmojiTile(emoji, title, size = 52)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(onClick = onClick) { Text(tr(lang, "Deschide", "Open")) }
        }
    }
}

@Composable
private fun BackHeader(title: String, onBack: () -> Unit, lang: String = "RO") {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) { Text(tr(lang, "← Înapoi", "← Back")) }
        Spacer(Modifier.width(4.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun PremiumLock(title: String, text: String, lang: String = "RO", onPremium: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Lock, null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(text)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onPremium, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.WorkspacePremium, null)
                Spacer(Modifier.width(8.dp))
                Text(tr(lang, "Deblochează cu Premium", "Unlock with Premium"))
            }
        }
    }
}

// ---------------- Meniu saptamanal ----------------

@Composable
private fun WeeklyScreen(
    state: AppState,
    isPremium: Boolean,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit,
    onPremium: () -> Unit
) {
    val lang = state.settings.lang
    var pickForDay by remember { mutableStateOf<Int?>(null) }
    var generatedMessage by remember { mutableStateOf<String?>(null) }
    val recipesById = allRecipes(state).associateBy { it.id }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader(tr(lang, "📅 Meniu săptămânal", "📅 Weekly menu"), onBack, lang)
        Spacer(Modifier.height(10.dp))

        if (!isPremium) {
            PremiumLock(
                title = tr(lang, "Meniu săptămânal Premium", "Weekly menu Premium"),
                text = tr(lang, "Planifică mesele pe toată săptămâna și generează automat lista de cumpărături, minus ce ai deja în frigider.", "Plan meals for the whole week and automatically generate the shopping list, minus what you already have in the fridge."),
                lang = lang
            ) { onPremium() }
            Spacer(Modifier.height(24.dp))
            return@Column
        }

        Text(
            tr(lang, "Alege rețete pentru fiecare zi, apoi generează lista de cumpărături.", "Pick recipes for each day, then generate the shopping list."),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        TargetsCard(state = state, onUpdate = onUpdate)
        if (state.settings.targets.isSet) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val used = mutableSetOf<String>()
                    val newWeekly = mutableMapOf<Int, List<String>>()
                    for (day in 0..6) {
                        val dayMenu = generateDayMenu(
                            recipes = allRecipes(state),
                            fridge = state.fridge,
                            targets = state.settings.targets,
                            userProducts = state.userProducts,
                            meals = 3,
                            excludeIds = used
                        )
                        newWeekly[day] = dayMenu.map { it.id }
                        used.addAll(dayMenu.map { it.id })
                    }
                    onUpdate { st -> st.copy(weekly = newWeekly) }
                    generatedMessage = tr(
                        lang,
                        "Meniu săptămânal generat după țintele tale (estimări). Îl poți ajusta pe fiecare zi.",
                        "Weekly menu generated around your targets (estimates). You can adjust it per day."
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(tr(lang, "🎯 Generează săptămâna după ținte", "🎯 Generate the week by targets"))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                tr(
                    lang,
                    "Întâi rețete din ce ai în frigider, apoi cu lipsuri pe lista de cumpărături. Valorile sunt estimări.",
                    "First recipes from what you have in the fridge, then with missing items on the shopping list. Values are estimates."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(12.dp))

        for (day in 0..6) {
            val dayRecipeIds = state.weekly[day] ?: emptyList()
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).animateContentSize()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(dayName(day, lang), style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f))
                        TextButton(onClick = { pickForDay = day }) { Text(tr(lang, "+ Rețetă", "+ Recipe")) }
                    }
                    if (dayRecipeIds.isEmpty()) {
                        Text(tr(lang, "Nimic planificat", "Nothing planned"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    for (recipeId in dayRecipeIds) {
                        val recipe = recipesById[recipeId] ?: continue
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text("${recipe.emoji} ${recipeDisplayName(recipe, lang)}", modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = {
                                    onUpdate { st ->
                                        val newWeekly = st.weekly.toMutableMap()
                                        newWeekly[day] = (newWeekly[day] ?: emptyList()) - recipeId
                                        st.copy(weekly = newWeekly)
                                    }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Delete, contentDescription = tr(lang, "Scoate din meniu", "Remove from menu"),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    if (dayRecipeIds.isNotEmpty()) {
                        val dayRecipes = dayRecipeIds.mapNotNull { recipesById[it] }
                        val dayTotal = dayNutrition(dayRecipes, state.userProducts)
                        if (dayTotal.kcal > 0) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "🔥 ${dayTotal.kcal.toInt()} kcal · " +
                                    tr(lang, "proteine", "protein") +
                                    " ${formatQty(kotlin.math.round(dayTotal.protein * 10) / 10)} g · " +
                                    tr(lang, "carbo", "carbs") +
                                    " ${formatQty(kotlin.math.round(dayTotal.carbs * 10) / 10)} g · " +
                                    tr(lang, "grăsimi", "fat") +
                                    " ${formatQty(kotlin.math.round(dayTotal.fat * 10) / 10)} g " +
                                    tr(lang, "(estimare, câte o porție din fiecare)", "(estimate, one serving of each)"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (state.settings.targets.isSet) {
                                Spacer(Modifier.height(6.dp))
                                DayTargetsProgress(
                                    total = dayTotal,
                                    targets = state.settings.targets,
                                    lang = lang
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val planned = state.weekly.values.flatten()
                    .mapNotNull { recipesById[it] }
                if (planned.isEmpty()) {
                    generatedMessage = tr(lang, "Planifică întâi cel puțin o rețetă.", "Plan at least one recipe first.")
                } else {
                    val newList = ShopList(name = tr(lang, "Meniu săptămânal", "Weekly menu"))
                    onUpdate { st ->
                        var next = st.copy(lists = st.lists + newList)
                        for (recipe in planned) {
                            val missing = recipeStatus(recipe, next.fridge, recipe.servings)
                                .filter { it.isMissing }
                            next = addMissingToList(next, newList.id, missing)
                        }
                        next
                    }
                    generatedMessage = tr(
                        lang,
                        "Listă „Meniu săptămânal” creată în tabul Liste, cu ingredientele care îți lipsesc. ✓",
                        "“Weekly menu” list created in the Lists tab, with the ingredients you are missing. ✓"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.ShoppingCart, null)
            Spacer(Modifier.width(8.dp))
            Text(tr(lang, "Generează lista de cumpărături", "Generate shopping list"))
        }
        Spacer(Modifier.height(28.dp))
    }

    pickForDay?.let { day ->
        AlertDialog(
            onDismissRequest = { pickForDay = null },
            title = { Text(tr(lang, "Alege rețeta pentru ${dayName(day, lang)}", "Pick the recipe for ${dayName(day, lang)}")) },
            text = {
                LazyColumn(Modifier.height(420.dp)) {
                    items(allRecipes(state), key = { it.id }) { recipe ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        ) {
                            Text("${recipe.emoji} ${recipeDisplayName(recipe, lang)}", modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                onUpdate { st ->
                                    val newWeekly = st.weekly.toMutableMap()
                                    newWeekly[day] = (newWeekly[day] ?: emptyList()) + recipe.id
                                    st.copy(weekly = newWeekly)
                                }
                                pickForDay = null
                            }) { Text(tr(lang, "Adaugă", "Add")) }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pickForDay = null }) { Text(tr(lang, "Închide", "Close")) }
            }
        )
    }

    generatedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { generatedMessage = null },
            title = { Text(tr(lang, "Meniu săptămânal", "Weekly menu")) },
            text = { Text(msg) },
            confirmButton = { Button(onClick = { generatedMessage = null }) { Text("OK") } }
        )
    }
}

// ---------------- Statistici ----------------

@Composable
private fun StatsScreen(
    state: AppState,
    isPremium: Boolean,
    onBack: () -> Unit,
    onPremium: () -> Unit
) {
    val lang = state.settings.lang
    val currency = state.settings.currency
    val stats = monthlyStats(state)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader(tr(lang, "📊 Statistici cheltuieli", "📊 Spending statistics"), onBack, lang)
        Spacer(Modifier.height(10.dp))

        if (!isPremium) {
            PremiumLock(
                title = tr(lang, "Statistici Premium", "Statistics Premium"),
                text = tr(lang, "Vezi cât cheltui pe lună și pe categorii, din listele finalizate.", "See how much you spend per month and category, from finished lists."),
                lang = lang
            ) { onPremium() }
            Spacer(Modifier.height(24.dp))
            return@Column
        }

        if (stats.isEmpty()) {
            EmptyHint(
                "📊",
                tr(lang, "Încă nu ai liste finalizate.\nBifează produsele cumpărate, apoi „Finalizează și arhivează” lista.", "You have no finished lists yet.\nTick the bought products, then “Finish and archive” the list.")
            )
        } else {
            val maxTotal = stats.maxOf { it.total }.coerceAtLeast(1.0)
            val barColor = MaterialTheme.colorScheme.primary
            val accentColor = MaterialTheme.colorScheme.secondary

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(tr(lang, "Cheltuieli pe lună", "Spending per month"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(14.dp))
                    Canvas(
                        Modifier.fillMaxWidth().height((stats.size * 54).dp)
                    ) {
                        val rowHeight = size.height / stats.size
                        stats.forEachIndexed { index, month ->
                            val fraction = (month.total / maxTotal).toFloat()
                            val y = index * rowHeight + rowHeight * 0.18f
                            val barHeight = rowHeight * 0.55f
                            drawRoundRect(
                                color = barColor.copy(alpha = 0.18f),
                                topLeft = Offset(0f, y),
                                size = Size(size.width, barHeight),
                                cornerRadius = CornerRadius(barHeight / 2, barHeight / 2)
                            )
                            drawRoundRect(
                                color = if (index == 0) accentColor else barColor,
                                topLeft = Offset(0f, y),
                                size = Size(size.width * fraction, barHeight),
                                cornerRadius = CornerRadius(barHeight / 2, barHeight / 2)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    for (month in stats) {
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Text(month.label, modifier = Modifier.weight(1f))
                            Text(formatMoney(month.total, currency), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            for (month in stats) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(month.label, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        val sortedCats = month.byCategory.entries.sortedByDescending { it.value }
                        for ((category, amount) in sortedCats) {
                            Row(Modifier.padding(vertical = 3.dp)) {
                                Text(
                                    "${categoryEmoji(category)} ${categoryLabel(category, lang)}",
                                    modifier = Modifier.weight(1f)
                                )
                                Text(formatMoney(amount, currency), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// ---------------- Istoric ----------------

@Composable
private fun HistoryScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.settings.lang
    val currency = state.settings.currency
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        BackHeader(tr(lang, "🗂️ Istoric liste", "🗂️ List history"), onBack, lang)
        Spacer(Modifier.height(10.dp))
        if (state.archivedLists.isEmpty()) {
            EmptyHint("🗂️", tr(lang, "Nicio listă arhivată încă.", "No archived list yet."))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.archivedLists, key = { it.id }) { list ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(list.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${list.items.count { it.checked }}/${list.items.size} " +
                                            tr(lang, "produse · cumpărat ", "products · bought ") +
                                            formatMoney(list.totalChecked, currency),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                IconButton(onClick = {
                                    onUpdate { st ->
                                        st.copy(lists = st.lists.filter { it.id != list.id })
                                    }
                                }) {
                                    Icon(
                                        Icons.Filled.Delete, contentDescription = tr(lang, "Șterge din istoric", "Delete from history"),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    onUpdate { st ->
                                        st.copy(lists = st.lists.map {
                                            if (it.id == list.id) it.copy(archivedAt = null) else it
                                        })
                                    }
                                }) { Text(tr(lang, "Reactivează", "Reactivate")) }
                                OutlinedButton(onClick = {
                                    val copy = list.copy(
                                        id = newId(),
                                        name = list.name + tr(lang, " (din nou)", " (again)"),
                                        items = list.items.map { it.copy(id = newId(), checked = false) },
                                        createdAt = System.currentTimeMillis(),
                                        archivedAt = null
                                    )
                                    onUpdate { st -> st.copy(lists = st.lists + copy) }
                                }) { Text(tr(lang, "Duplică ca listă nouă", "Duplicate as new list")) }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

// ---------------- Setari ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit
) {
    val settings = state.settings
    val lang = settings.lang
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader(tr(lang, "⚙️ Setări", "⚙️ Settings"), onBack, lang)
        Spacer(Modifier.height(14.dp))

        Text(tr(lang, "Monedă", "Currency"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("RON", "EUR", "USD", "GBP"), key = { it }) { cur ->
                FilterChip(
                    selected = settings.currency == cur,
                    onClick = {
                        onUpdate { st -> st.copy(settings = st.settings.copy(currency = cur)) }
                    },
                    label = { Text(cur) }
                )
            }
        }
        Text(
            tr(
                lang,
                "Prețurile orientative din catalog sunt în RON și se convertesc aproximativ în moneda aleasă. Prețurile scrise de tine rămân cum le-ai scris.",
                "Guide prices in the catalog are in RON and convert approximately to the chosen currency. Prices you typed stay as you typed them."
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(18.dp))

        Text(tr(lang, "Limbă", "Language"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("RO" to "Română", "EN" to "English"), key = { it.first }) { (code, label) ->
                FilterChip(
                    selected = settings.lang == code,
                    onClick = {
                        onUpdate { st -> st.copy(settings = st.settings.copy(lang = code)) }
                    },
                    label = { Text(label) }
                )
            }
        }
        Spacer(Modifier.height(18.dp))

        SettingSwitch(
            title = tr(lang, "📏 Unități imperiale (oz, lb, fl oz)", "📏 Imperial units (oz, lb, fl oz)"),
            subtitle = tr(
                lang,
                "Afișează cantitățile în uncii/livre. Datele rămân salvate metric, fără pierderi.",
                "Show quantities in ounces/pounds. Data stays stored metric, without loss."
            ),
            checked = settings.imperial,
            onChange = { value ->
                onUpdate { st -> st.copy(settings = st.settings.copy(imperial = value)) }
            }
        )
        SettingSwitch(
            title = tr(lang, "🌙 Mod întunecat", "🌙 Dark mode"),
            subtitle = tr(lang, "Temă închisă la culoare, plăcută seara", "Dark theme, easy on the eyes in the evening"),
            checked = settings.dark,
            onChange = { value ->
                onUpdate { st -> st.copy(settings = st.settings.copy(dark = value)) }
            }
        )
        SettingSwitch(
            title = tr(lang, "🧊 Produsele bifate intră în frigider", "🧊 Ticked products go to the fridge"),
            subtitle = tr(lang, "Când bifezi un produs cumpărat, îl adăugăm automat în frigider/cămară", "When you tick a bought product, we add it automatically to the fridge/pantry"),
            checked = settings.autoFridge,
            onChange = { value ->
                onUpdate { st -> st.copy(settings = st.settings.copy(autoFridge = value)) }
            }
        )
        Spacer(Modifier.height(24.dp))
        Text(
            tr(lang, "Datele sunt salvate doar pe acest telefon. Fără cont, fără server, fără reclame.", "Data is saved only on this phone. No account, no server, no ads."),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SettingSwitch(
    title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

// ---------------- Premium ----------------

@Composable
private fun PremiumScreen(
    state: AppState,
    isPremium: Boolean,
    paidPremium: Boolean,
    trial: TrialInfo,
    billing: BillingManager,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.settings.lang
    val priceText by billing.priceText.collectAsState()
    val message by billing.message.collectAsState()

    LaunchedEffect(Unit) { billing.start() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader("👑 Premium", onBack, lang)
        Spacer(Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("👑", style = MaterialTheme.typography.displayMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    when {
                        paidPremium -> tr(lang, "Premium activ", "Premium active")
                        trial.active -> tr(lang, "🎁 Trial Premium: ${trial.daysLeft} ${if (trial.daysLeft == 1) "zi rămasă" else "zile rămase"}", "🎁 Premium trial: ${trial.daysLeft} ${if (trial.daysLeft == 1) "day" else "days"} left")
                        else -> tr(lang, "Trialul s-a încheiat", "Your trial has ended")
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        paidPremium -> tr(lang, "Mulțumim! Ai toate funcțiile deblocate.", "Thank you! All features are unlocked.")
                        trial.active -> tr(lang, "Ai toate funcțiile active în trialul de 7 zile. Abonează-te ca să le păstrezi după expirare.", "All features are active in your 7-day trial. Subscribe to keep them after it ends.")
                        else -> tr(lang, "Listele și frigiderul de bază rămân utilizabile, datele tale nu sunt blocate. Abonează-te pentru funcțiile Premium.", "Basic lists and fridge stay usable, your data is not locked. Subscribe for Premium features.")
                    }
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    priceText?.let { "$it / " + tr(lang, "lună", "month") } ?: tr(lang, "~3 € / lună", "~€3 / month"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    tr(lang, "Anulezi oricând din Google Play.", "Cancel anytime in Google Play."),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        val benefits = listOf(
            tr(lang, "🛒 Liste de cumpărături nelimitate (gratuit: $FREE_MAX_LISTS)", "🛒 Unlimited shopping lists (free: $FREE_MAX_LISTS)"),
            tr(lang, "👩‍🍳 Rețete proprii nelimitate (gratuit: $FREE_MAX_OWN_RECIPES)", "👩‍🍳 Unlimited own recipes (free: $FREE_MAX_OWN_RECIPES)"),
            tr(lang, "📅 Meniu săptămânal cu listă de cumpărături automată", "📅 Weekly menu with automatic shopping list"),
            tr(lang, "📊 Statistici de cheltuieli pe lună și categorii", "📊 Spending statistics per month and category"),
            tr(lang, "🧊 Frigider, meniuri din ce ai și verificarea rețetelor — incluse", "🧊 Fridge, meals from what you have and recipe checking — included"),
            tr(lang, "🚫 Fără reclame, fără cont, totul offline", "🚫 No ads, no account, everything offline")
        )
        for (benefit in benefits) {
            Row(
                Modifier.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Check, null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(benefit, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(18.dp))

        if (!paidPremium) {
            Button(
                onClick = {
                    val activity = context as? Activity
                    if (activity != null) billing.launchPurchase(activity)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.WorkspacePremium, null)
                Spacer(Modifier.width(8.dp))
                Text(tr(lang, "Abonează-te cu Google Play", "Subscribe with Google Play"))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { billing.queryPurchases() },
                modifier = Modifier.fillMaxWidth()
            ) { Text(tr(lang, "Restaurează achiziția", "Restore purchase")) }
        }

        if (message != null) {
            Spacer(Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(message!!, modifier = Modifier.weight(1f))
                    TextButton(onClick = { billing.clearMessage() }) { Text("OK") }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr(lang, "Mod test Premium (dezvoltator)", "Premium test mode (developer)"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        tr(lang, "Doar pentru testare, fără plată. Dezactivează înainte de publicarea finală dacă vrei.", "For testing only, without payment. Turn it off before final publishing if you want."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Switch(
                    checked = state.settings.premiumTest,
                    onCheckedChange = { value ->
                        onUpdate { st ->
                            st.copy(settings = st.settings.copy(premiumTest = value))
                        }
                    }
                )
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}
