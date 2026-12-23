package com.gabriel.grocerymealplanner.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.gabriel.grocerymealplanner.billing.BillingManager
import com.gabriel.grocerymealplanner.data.AppStore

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
    val isPremium = billingPremium || state.settings.premiumTest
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
        AnimatedContent(
            targetState = tab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "tab",
            modifier = Modifier.padding(padding)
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
                    billing = billing,
                    onUpdate = store::update,
                    openPremiumSignal = premiumSignal
                )
            }
        }
    }
}
