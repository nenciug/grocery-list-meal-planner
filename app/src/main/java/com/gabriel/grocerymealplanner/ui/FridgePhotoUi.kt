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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.data.findProduct
import com.gabriel.grocerymealplanner.data.searchAllProducts
import com.gabriel.grocerymealplanner.data.userProductPhoto
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.FridgeItem
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.normalizeName
import com.gabriel.grocerymealplanner.scan.ScanEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Poza frigiderului -> produse propuse -> revizuire obligatorie -> frigider.
 * Recunoasterea ML Kit e pe dispozitiv, gratuita si imperfecta: utilizatorul
 * bifeaza, corecteaza cantitatile, sterge greselile si adauga ce lipseste.
 */
private data class FridgeFridgeProposalRow(
    val name: String,
    val confidence: Float?,
    val sourceLabel: String,
    val checked: Boolean = true,
    val qty: Double = 1.0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgePhotoButton(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onShowMenus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = state.settings.lang

    var scanning by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf<List<FridgeProposalRow>?>(null) }
    var addQuery by remember { mutableStateOf("") }
    var savedCount by remember { mutableStateOf<Int?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pickPhoto = rememberImagePicker(
        lang = lang,
        title = tr(lang, "📷 Poză frigider", "📷 Fridge photo"),
        explanation = tr(
            lang,
            "Fotografiază interiorul frigiderului sau alege o poză din galerie. Produsele recunoscute ajung într-o listă de verificare, nu direct în frigider.",
            "Photograph the inside of your fridge or pick a photo from the gallery. Recognised products go to a review list, not straight into the fridge."
        )
    ) { uri ->
        scanning = true
        scope.launch {
            try {
                val proposals = withContext(Dispatchers.IO) {
                    ScanEngine.scanFridgePhoto(context, uri)
                }
                rows = proposals.map { p ->
                    val product = findProduct(p.productName, state.userProducts)
                    FridgeProposalRow(
                        name = product?.name ?: p.productName,
                        confidence = p.confidence,
                        sourceLabel = p.sourceLabel,
                        qty = 1.0
                    )
                }
                addQuery = ""
            } catch (e: Exception) {
                errorMessage = tr(
                    lang,
                    "Nu am putut citi poza. Încearcă altă poză, mai luminată.",
                    "I could not read the photo. Try another, brighter photo."
                )
            } finally {
                scanning = false
            }
        }
    }

    Button(
        onClick = { pickPhoto() },
        enabled = !scanning,
        modifier = modifier
    ) {
        if (scanning) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text(tr(lang, "Recunosc produsele…", "Recognising products…"))
        } else {
            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr(lang, "Poză frigider → produse", "Fridge photo → products"))
        }
    }

    rows?.let { currentRows ->
        AlertDialog(
            onDismissRequest = { rows = null },
            title = { Text(tr(lang, "🧊 Produse din poză", "🧊 Products from photo")) },
            text = {
                Column {
                    Text(
                        tr(
                            lang,
                            "Verifică lista — poza poate rata produse ascunse și poate greși. Bifează doar ce ai cu adevărat, corectează cantitățile și adaugă manual ce lipsește.",
                            "Check the list — the photo can miss hidden products and can be wrong. Tick only what you really have, fix quantities and add manually what is missing."
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    if (currentRows.isEmpty()) {
                        Text(
                            tr(
                                lang,
                                "Nu am recunoscut niciun produs în poză. Adaugă manual mai jos sau încearcă o poză mai de aproape, cu lumină bună.",
                                "I did not recognise any product in the photo. Add manually below or try a closer photo with good light."
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(currentRows, key = { normalizeName(it.name) }) { row ->
                            val product = findProduct(row.name, state.userProducts)
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Checkbox(
                                        checked = row.checked,
                                        onCheckedChange = { checked ->
                                            rows = currentRows.map {
                                                if (it === row) it.copy(checked = checked) else it
                                            }
                                        }
                                    )
                                    ProductTile(
                                        emoji = product?.emoji ?: "🛒",
                                        seed = row.name,
                                        photoUri = userProductPhoto(row.name, state.userProducts),
                                        size = 40
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            product?.displayName(lang) ?: row.name,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        val conf = row.confidence
                                        if (conf != null) {
                                            Text(
                                                tr(
                                                    lang,
                                                    "încredere ${(conf * 100).toInt()}% · „${row.sourceLabel}”",
                                                    "confidence ${(conf * 100).toInt()}% · “${row.sourceLabel}”"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            Text(
                                                tr(lang, "adăugat manual", "added manually"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        QtyStepper(
                                            qty = row.qty,
                                            unit = product?.unit ?: "buc",
                                            onChange = { q ->
                                                rows = currentRows.map {
                                                    if (it === row) it.copy(qty = q) else it
                                                }
                                            },
                                            lang = lang,
                                            imperial = state.settings.imperial
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            rows = currentRows.filter { it !== row }
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = tr(lang, "Șterge propunerea", "Remove proposal")
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    ProductSearchField(
                        query = addQuery,
                        onQueryChange = { addQuery = it },
                        suggestions = if (addQuery.isBlank()) emptyList()
                        else searchAllProducts(addQuery, state.userProducts)
                            .filter { p -> currentRows.none { normalizeName(it.name) == normalizeName(p.name) } }
                            .take(6),
                        lang = lang,
                        currency = state.settings.currency,
                        userProducts = state.userProducts,
                        onPick = { product ->
                            rows = currentRows + FridgeProposalRow(
                                name = product.name,
                                confidence = null,
                                sourceLabel = tr(lang, "manual", "manual"),
                                qty = 1.0
                            )
                            addQuery = ""
                        },
                        onCreateOwn = { name ->
                            rows = currentRows + FridgeProposalRow(
                                name = name,
                                confidence = null,
                                sourceLabel = tr(lang, "manual", "manual"),
                                qty = 1.0
                            )
                            addQuery = ""
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val chosen = currentRows.filter { it.checked }
                        onUpdate { st ->
                            var fridge = st.fridge
                            for (row in chosen) {
                                val product = findProduct(row.name, st.userProducts)
                                val existing = fridge.firstOrNull {
                                    normalizeName(it.name) == normalizeName(row.name)
                                }
                                fridge = if (existing != null) {
                                    fridge.map {
                                        if (it.id == existing.id)
                                            it.copy(qty = it.qty + row.qty)
                                        else it
                                    }
                                } else {
                                    fridge + FridgeItem(
                                        id = newId(),
                                        name = product?.name ?: row.name,
                                        emoji = product?.emoji ?: categoryEmoji("Altele"),
                                        category = product?.category ?: "Altele",
                                        qty = row.qty,
                                        unit = product?.unit ?: "buc",
                                        photoUri = userProductPhoto(row.name, st.userProducts)
                                    )
                                }
                            }
                            st.copy(fridge = fridge)
                        }
                        rows = null
                        savedCount = chosen.size
                    },
                    enabled = currentRows.any { it.checked }
                ) {
                    Text(
                        tr(
                            lang,
                            "Adaugă în frigider (${currentRows.count { it.checked }})",
                            "Add to fridge (${currentRows.count { it.checked }})"
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { rows = null }) {
                    Text(tr(lang, "Anulează", "Cancel"))
                }
            }
        )
    }

    savedCount?.let { count ->
        AlertDialog(
            onDismissRequest = { savedCount = null },
            title = { Text(tr(lang, "✅ Frigider actualizat", "✅ Fridge updated")) },
            text = {
                Text(
                    tr(
                        lang,
                        "Am adăugat $count produse în frigider. Vrei să vezi ce meniuri poți face din ce ai acum?",
                        "I added $count products to the fridge. Want to see what meals you can make from what you have now?"
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    savedCount = null
                    onShowMenus()
                }) {
                    Icon(Icons.Filled.RestaurantMenu, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Vezi meniuri din ce ai acum", "See meals from what you have now"))
                }
            },
            dismissButton = {
                TextButton(onClick = { savedCount = null }) {
                    Text(tr(lang, "Mai târziu", "Later"))
                }
            }
        )
    }

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text(tr(lang, "📷 Poză frigider", "📷 Fridge photo")) },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { errorMessage = null }) {
                    Text(tr(lang, "Am înțeles", "Got it"))
                }
            }
        )
    }
}

/** Camp de cautare produs cu sugestii (produse proprii + catalog), reutilizabil. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    suggestions: List<com.gabriel.grocerymealplanner.data.CatalogProduct>,
    lang: String,
    currency: String,
    userProducts: List<com.gabriel.grocerymealplanner.model.UserProduct>,
    onPick: (com.gabriel.grocerymealplanner.data.CatalogProduct) -> Unit,
    onCreateOwn: ((String) -> Unit)? = null
) {
    Column {
        androidx.compose.material3.OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = {
                Text(tr(lang, "Caută sau adaugă un produs…", "Search or add a product…"))
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (query.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (product in suggestions) {
                    Card(
                        onClick = { onPick(product) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            ProductTile(
                                emoji = product.emoji,
                                seed = product.name,
                                photoUri = userProductPhoto(product.name, userProducts),
                                size = 36
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    product.displayName(lang),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    categoryLabel(product.category, lang) +
                                        if (product.subcategory.isNotBlank() && product.subcategory != "Produsele mele")
                                            " · ${product.subcategory}"
                                        else if (product.subcategory == "Produsele mele")
                                            " · " + tr(lang, "produsul meu", "my product")
                                        else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Filled.Add, contentDescription = null)
                        }
                    }
                }
                if (onCreateOwn != null && suggestions.none {
                        normalizeName(it.name) == normalizeName(query) ||
                            normalizeName(it.nameEn) == normalizeName(query)
                    }
                ) {
                    OutlinedButton(
                        onClick = { onCreateOwn(query.trim()) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            tr(
                                lang,
                                "Adaugă „${query.trim()}” ca produs nou",
                                "Add “${query.trim()}” as a new product"
                            )
                        )
                    }
                }
            }
        }
    }
}
