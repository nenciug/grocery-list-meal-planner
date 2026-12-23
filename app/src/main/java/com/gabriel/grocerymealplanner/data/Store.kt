package com.gabriel.grocerymealplanner.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.ShopItem
import com.gabriel.grocerymealplanner.model.ShopList
import com.gabriel.grocerymealplanner.model.StateJson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_state")

/**
 * Stare unica a aplicatiei, salvata local in DataStore (JSON).
 * Totul ramane pe telefon: fara cont, fara server, fara internet.
 */
class AppStore(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val key = stringPreferencesKey("state_json")

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state

    private var saveJob: Job? = null
    @Volatile private var loaded = false

    init {
        scope.launch {
            val prefs = context.dataStore.data.first()
            val json = prefs[key] ?: ""
            var loadedState = StateJson.decode(json)
            if (!loadedState.seeded) {
                loadedState = seed(loadedState)
            }
            _state.value = loadedState
            loaded = true
            persist(loadedState)
        }
    }

    private fun seed(state: AppState): AppState {
        // Prima pornire: limba dispozitivului decide interfata (romana -> RO, altfel EN).
        // Utilizatorii existenti (seeded=true) isi pastreaza alegerea; nu se suprascrie nimic.
        val deviceLang = java.util.Locale.getDefault().language
        val lang = if (deviceLang == "ro") "RO" else "EN"
        val currency = when (lang) {
            "RO" -> "RON"
            else -> when (java.util.Locale.getDefault().country) {
                "US" -> "USD"
                "GB" -> "GBP"
                else -> "EUR"
            }
        }
        val demo = ShopList(
            name = if (lang == "RO") "Cumpărături săptămână" else "Weekly shopping",
            budget = 250.0,
            items = listOf(
                ShopItem(name = "Lapte", emoji = "🥛", category = "Lactate & Ouă", qty = 2.0, unit = "l", price = 7.0),
                ShopItem(name = "Ouă", emoji = "🥚", category = "Lactate & Ouă", qty = 10.0, unit = "buc", price = 1.2),
                ShopItem(name = "Pâine", emoji = "🍞", category = "Panificație", qty = 1.0, unit = "buc", price = 5.0),
                ShopItem(name = "Roșii", emoji = "🍅", category = "Legume & Fructe", qty = 1.0, unit = "kg", price = 9.0),
                ShopItem(name = "Piept de pui", emoji = "🍗", category = "Carne & Pește", qty = 1.0, unit = "kg", price = 26.0)
            )
        )
        return state.copy(
            lists = listOf(demo) + state.lists,
            seeded = true,
            settings = state.settings.copy(lang = lang, currency = currency)
        )
    }

    fun update(transform: (AppState) -> AppState) {
        val newState = transform(_state.value)
        _state.value = newState
        if (loaded) {
            saveJob?.cancel()
            saveJob = scope.launch {
                delay(250)
                persist(newState)
            }
        }
    }

    private suspend fun persist(state: AppState) {
        try {
            context.dataStore.edit { prefs -> prefs[key] = StateJson.encode(state) }
        } catch (e: Exception) {
            // Salvarea esuata nu trebuie sa blocheze aplicatia.
        }
    }
}
