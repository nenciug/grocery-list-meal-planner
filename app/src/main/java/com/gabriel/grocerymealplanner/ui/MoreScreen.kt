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
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.ShopList
import com.gabriel.grocerymealplanner.model.addMissingToList
import com.gabriel.grocerymealplanner.model.formatMoney
import com.gabriel.grocerymealplanner.model.monthlyStats
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.recipeStatus

private enum class MorePage { MENU, WEEKLY, STATS, SETTINGS, PREMIUM, HISTORY }

private val DAY_NAMES = listOf("Luni", "Marți", "Miercuri", "Joi", "Vineri", "Sâmbătă", "Duminică")

@Composable
fun MoreScreen(
    state: AppState,
    isPremium: Boolean,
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
            isPremium = isPremium,
            onOpen = { page = it }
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
            state = state, isPremium = isPremium, billing = billing,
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
private fun MoreMenu(isPremium: Boolean, onOpen: (MorePage) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("✨ Mai mult", style = MaterialTheme.typography.headlineMedium)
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
                            if (isPremium) "Premium activ 🎉" else "Treci la Premium",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            if (isPremium) "Ai toate funcțiile deblocate."
                            else "Liste nelimitate, meniu săptămânal, statistici — ~3 €/lună."
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = { onOpen(MorePage.PREMIUM) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (isPremium) "Vezi Premium" else "Descoperă Premium")
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        MenuRow("📅", "Meniu săptămânal", "Planifică mesele pe zile, generează lista de cumpărături") {
            onOpen(MorePage.WEEKLY)
        }
        MenuRow("📊", "Statistici cheltuieli", "Cât cheltui pe lună și pe categorii") {
            onOpen(MorePage.STATS)
        }
        MenuRow("🗂️", "Istoric liste", "Listele finalizate și arhivate") {
            onOpen(MorePage.HISTORY)
        }
        MenuRow("⚙️", "Setări", "Monedă, mod întunecat, limbă, frigider automat") {
            onOpen(MorePage.SETTINGS)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Aplicația funcționează 100% offline, fără cont. Datele rămân doar pe telefonul tău.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MenuRow(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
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
            TextButton(onClick = onClick) { Text("Deschide") }
        }
    }
}

@Composable
private fun BackHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) { Text("← Înapoi") }
        Spacer(Modifier.width(4.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun PremiumLock(title: String, text: String, onPremium: () -> Unit) {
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
                Text("Deblochează cu Premium")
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
    var pickForDay by remember { mutableStateOf<Int?>(null) }
    var generatedMessage by remember { mutableStateOf<String?>(null) }
    val recipesById = allRecipes(state).associateBy { it.id }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader("📅 Meniu săptămânal", onBack)
        Spacer(Modifier.height(10.dp))

        if (!isPremium) {
            PremiumLock(
                title = "Meniu săptămânal Premium",
                text = "Planifică mesele pe toată săptămâna și generează automat lista de cumpărături, minus ce ai deja în frigider."
            ) { onPremium() }
            Spacer(Modifier.height(24.dp))
            return@Column
        }

        Text(
            "Alege rețete pentru fiecare zi, apoi generează lista de cumpărături.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
                        Text(DAY_NAMES[day], style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f))
                        TextButton(onClick = { pickForDay = day }) { Text("+ Rețetă") }
                    }
                    if (dayRecipeIds.isEmpty()) {
                        Text("Nimic planificat", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    for (recipeId in dayRecipeIds) {
                        val recipe = recipesById[recipeId] ?: continue
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text("${recipe.emoji} ${recipe.name}", modifier = Modifier.weight(1f))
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
                                    Icons.Filled.Delete, contentDescription = "Scoate din meniu",
                                    tint = MaterialTheme.colorScheme.error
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
                    generatedMessage = "Planifică întâi cel puțin o rețetă."
                } else {
                    val newList = ShopList(name = "Meniu săptămânal")
                    onUpdate { st ->
                        var next = st.copy(lists = st.lists + newList)
                        for (recipe in planned) {
                            val missing = recipeStatus(recipe, next.fridge, recipe.servings)
                                .filter { it.isMissing }
                            next = addMissingToList(next, newList.id, missing)
                        }
                        next
                    }
                    generatedMessage =
                        "Listă „Meniu săptămânal” creată în tabul Liste, cu ingredientele care îți lipsesc. ✓"
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.ShoppingCart, null)
            Spacer(Modifier.width(8.dp))
            Text("Generează lista de cumpărături")
        }
        Spacer(Modifier.height(28.dp))
    }

    pickForDay?.let { day ->
        AlertDialog(
            onDismissRequest = { pickForDay = null },
            title = { Text("Alege rețeta pentru ${DAY_NAMES[day]}") },
            text = {
                LazyColumn(Modifier.height(420.dp)) {
                    items(allRecipes(state), key = { it.id }) { recipe ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        ) {
                            Text("${recipe.emoji} ${recipe.name}", modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                onUpdate { st ->
                                    val newWeekly = st.weekly.toMutableMap()
                                    newWeekly[day] = (newWeekly[day] ?: emptyList()) + recipe.id
                                    st.copy(weekly = newWeekly)
                                }
                                pickForDay = null
                            }) { Text("Adaugă") }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pickForDay = null }) { Text("Închide") }
            }
        )
    }

    generatedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { generatedMessage = null },
            title = { Text("Meniu săptămânal") },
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
    val currency = state.settings.currency
    val stats = monthlyStats(state)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader("📊 Statistici cheltuieli", onBack)
        Spacer(Modifier.height(10.dp))

        if (!isPremium) {
            PremiumLock(
                title = "Statistici Premium",
                text = "Vezi cât cheltui pe lună și pe categorii, din listele finalizate."
            ) { onPremium() }
            Spacer(Modifier.height(24.dp))
            return@Column
        }

        if (stats.isEmpty()) {
            EmptyHint(
                "📊",
                "Încă nu ai liste finalizate.\nBifează produsele cumpărate, apoi „Finalizează și arhivează” lista."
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
                    Text("Cheltuieli pe lună", style = MaterialTheme.typography.titleMedium)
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
                                    "${categoryEmoji(category)} $category",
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
    val currency = state.settings.currency
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        BackHeader("🗂️ Istoric liste", onBack)
        Spacer(Modifier.height(10.dp))
        if (state.archivedLists.isEmpty()) {
            EmptyHint("🗂️", "Nicio listă arhivată încă.")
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
                                        "${list.items.count { it.checked }}/${list.items.size} produse · " +
                                            "cumpărat ${formatMoney(list.totalChecked, currency)}",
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
                                        Icons.Filled.Delete, contentDescription = "Șterge din istoric",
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
                                }) { Text("Reactivează") }
                                OutlinedButton(onClick = {
                                    val copy = list.copy(
                                        id = newId(),
                                        name = list.name + " (din nou)",
                                        items = list.items.map { it.copy(id = newId(), checked = false) },
                                        createdAt = System.currentTimeMillis(),
                                        archivedAt = null
                                    )
                                    onUpdate { st -> st.copy(lists = st.lists + copy) }
                                }) { Text("Duplică ca listă nouă") }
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

@Composable
private fun SettingsScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit
) {
    val settings = state.settings
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader("⚙️ Setări", onBack)
        Spacer(Modifier.height(14.dp))

        Text("Monedă", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("RON", "EUR")) { cur ->
                FilterChip(
                    selected = settings.currency == cur,
                    onClick = {
                        onUpdate { st -> st.copy(settings = st.settings.copy(currency = cur)) }
                    },
                    label = { Text(cur) }
                )
            }
        }
        Spacer(Modifier.height(18.dp))

        Text("Limbă interfață principală", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("RO" to "Română", "EN" to "English")) { (code, label) ->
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
            title = "🌙 Mod întunecat",
            subtitle = "Temă închisă la culoare, plăcută seara",
            checked = settings.dark,
            onChange = { value ->
                onUpdate { st -> st.copy(settings = st.settings.copy(dark = value)) }
            }
        )
        SettingSwitch(
            title = "🧊 Produsele bifate intră în frigider",
            subtitle = "Când bifezi un produs cumpărat, îl adăugăm automat în frigider/cămară",
            checked = settings.autoFridge,
            onChange = { value ->
                onUpdate { st -> st.copy(settings = st.settings.copy(autoFridge = value)) }
            }
        )
        Spacer(Modifier.height(24.dp))
        Text(
            "Datele sunt salvate doar pe acest telefon. Fără cont, fără server, fără reclame.",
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
    billing: BillingManager,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val priceText by billing.priceText.collectAsState()
    val message by billing.message.collectAsState()

    LaunchedEffect(Unit) { billing.start() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        BackHeader("👑 Premium", onBack)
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
                    if (isPremium) "Premium activ" else "Grocery List & Meal Planner Premium",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isPremium) "Mulțumim! Ai toate funcțiile deblocate."
                    else "Totul nelimitat, pentru o bucătărie fără griji."
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    priceText?.let { "$it / lună" } ?: "~3 € / lună",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Anulezi oricând din Google Play.",
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        val benefits = listOf(
            "🛒 Liste de cumpărături nelimitate (gratuit: $FREE_MAX_LISTS)",
            "👩‍🍳 Rețete proprii nelimitate (gratuit: $FREE_MAX_OWN_RECIPES)",
            "📅 Meniu săptămânal cu listă de cumpărături automată",
            "📊 Statistici de cheltuieli pe lună și categorii",
            "🧊 Frigider, meniuri din ce ai și verificarea rețetelor — incluse",
            "🚫 Fără reclame, fără cont, totul offline"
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

        if (!isPremium) {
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
                Text("Abonează-te cu Google Play")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { billing.queryPurchases() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Restaurează achiziția") }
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
                    Text("Mod test Premium (dezvoltator)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Doar pentru testare, fără plată. Dezactivează înainte de publicarea finală dacă vrei.",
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
