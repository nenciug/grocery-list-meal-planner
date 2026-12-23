package com.gabriel.grocerymealplanner.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import com.gabriel.grocerymealplanner.billing.BillingManager
import com.gabriel.grocerymealplanner.data.AppStore
import com.gabriel.grocerymealplanner.data.TrialManager

private enum class Tab(val icon: ImageVector) {
    LISTS(Icons.Filled.ShoppingCart),
    FRIDGE(Icons.Filled.Kitchen),
    MENUS(Icons.Filled.RestaurantMenu),
    RECIPES(Icons.Filled.MenuBook),
    MORE(Icons.Filled.MoreHoriz)
}

@Composable
fun App(store: AppStore, billing: BillingManager) {
    val state by store.state.collectAsState()
    val billingPremium by billing.isPremium.collectAsState()
    val context = LocalContext.current
    // Trial 7 zile cu toate functiile Premium; marcajele se salveaza in Settings.
    val trial = remember(state.seeded) {
        TrialManager.evaluate(context, state.settings)
    }
    LaunchedEffect(trial.startMillis, trial.lastSeenMillis) {
        if (state.settings.trialStartMillis != trial.startMillis ||
            state.settings.trialLastSeenMillis != trial.lastSeenMillis
        ) {
            store.update { current ->
                current.copy(
                    settings = current.settings.copy(
                        trialStartMillis = trial.startMillis,
                        trialLastSeenMillis = trial.lastSeenMillis
                    )
                )
            }
        }
    }
    val paidPremium = billingPremium || state.settings.premiumTest
    val isPremium = paidPremium || trial.active
    val s = strings(state.settings.lang)

    var tab by remember { mutableStateOf(Tab.LISTS) }
    var premiumSignal by remember { mutableStateOf(0) }

    fun goPremium() {
        tab = Tab.MORE
        premiumSignal += 1
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val labels = listOf(s.lists, s.fridge, s.menus, s.recipes, s.more)
                Tab.entries.forEachIndexed { index, t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = labels[index]) },
                        label = { Text(labels[index]) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Bannerul trial se arata mereu, mai putin la abonament Play platit.
            // (Inainte era ascuns si de premiumTest, deci cu date vechi restaurate
            // in care modul test era activ, trialul nu se mai vedea deloc.)
            if (!billingPremium) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (trial.active) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                        .clickable { goPremium() }
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (state.settings.premiumTest) {
                                tr(
                                    state.settings.lang,
                                    "🧪 Mod test Premium activ (dezvoltator) — trial: ${trial.daysLeft} zile rămase",
                                    "🧪 Premium test mode on (developer) — trial: ${trial.daysLeft} days left"
                                )
                            } else if (trial.active) {
                                tr(
                                    state.settings.lang,
                                    "🎁 Trial Premium: ${trial.daysLeft} ${if (trial.daysLeft == 1) "zi rămasă" else "zile rămase"} — toate funcțiile active",
                                    "🎁 Premium trial: ${trial.daysLeft} ${if (trial.daysLeft == 1) "day" else "days"} left — all features active"
                                )
                            } else {
                                tr(
                                    state.settings.lang,
                                    "⏰ Trialul Premium s-a încheiat. Listele și frigiderul rămân utilizabile — atinge pentru abonare (~3 €/lună).",
                                    "⏰ Your Premium trial ended. Lists and fridge stay usable — tap to subscribe (~€3/month)."
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tab",
            modifier = Modifier.weight(1f)
        ) { currentTab ->
            when (currentTab) {
                Tab.LISTS -> ListsScreen(
                    state = state,
                    isPremium = isPremium,
                    onUpdate = store::update,
                    onPremiumNeeded = { goPremium() }
                )
                Tab.FRIDGE -> FridgeScreen(
                    state = state,
                    onUpdate = store::update,
                    onShowMenus = { tab = Tab.MENUS }
                )
                Tab.MENUS -> MenusScreen(
                    state = state,
                    onUpdate = store::update
                )
                Tab.RECIPES -> RecipesScreen(
                    state = state,
                    isPremium = isPremium,
                    onUpdate = store::update,
                    onPremiumNeeded = { goPremium() }
                )
                Tab.MORE -> MoreScreen(
                    state = state,
                    isPremium = isPremium,
                    paidPremium = paidPremium,
                    trial = trial,
                    billing = billing,
                    onUpdate = store::update,
                    openPremiumSignal = premiumSignal
                )
            }
        }
        }
    }
}