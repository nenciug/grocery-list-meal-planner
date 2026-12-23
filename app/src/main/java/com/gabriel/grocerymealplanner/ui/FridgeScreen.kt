package com.gabriel.grocerymealplanner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.CATEGORIES
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.data.findProduct
import com.gabriel.grocerymealplanner.data.searchAllProducts
import com.gabriel.grocerymealplanner.data.upsertUserProduct
import com.gabriel.grocerymealplanner.data.userProductPhoto
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.FridgeItem
import com.gabriel.grocerymealplanner.model.UNITS
import com.gabriel.grocerymealplanner.model.UserProduct
import com.gabriel.grocerymealplanner.model.addToFridge
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.normalizeName
import com.gabriel.grocerymealplanner.model.unitLabel
import com.gabriel.grocerymealplanner.scan.ExpiryParser
import com.gabriel.grocerymealplanner.scan.ScanEngine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onShowMenus: () -> Unit = {}
) {
    val lang = state.settings.lang
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<FridgeItem?>(null) }

    val sorted = state.fridge.sortedWith(
        compareBy<FridgeItem> { it.expiryMillis ?: Long.MAX_VALUE }.thenBy { it.name }
    )
    val expiringSoon = sorted.count { expiryLabel(it.expiryMillis, lang) != null }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = tr(lang, "Adaugă în frigider", "Add to fridge")
                )
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                "🧊 " + tr(lang, "Frigider & cămară", "Fridge & pantry"),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                tr(
                    lang,
                    "Ce ai acasă — pe baza asta îți propunem meniuri.",
                    "What you have at home — meal ideas are based on this."
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (expiringSoon > 0) {
                Spacer(Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(
                                lang,
                                "$expiringSoon produs(e) expiră azi sau mâine. Folosește-le întâi!",
                                "$expiringSoon product(s) expire today or tomorrow. Use them first!"
                            ),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            FridgePhotoButton(
                state = state,
                onUpdate = onUpdate,
                onShowMenus = onShowMenus,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            )
            Spacer(Modifier.height(10.dp))
            ScanActions(state = state, onUpdate = onUpdate)
            Spacer(Modifier.height(12.dp))

            if (sorted.isEmpty()) {
                EmptyHint(
                    "🥦",
                    tr(
                        lang,
                        "Frigiderul e gol în aplicație.\nFă o poză frigiderului, adaugă manual sau bifează produse în lista de cumpărături.",
                        "Your fridge is empty in the app.\nTake a fridge photo, add manually, or tick products in your shopping list."
                    )
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    val grouped = sorted.groupBy { it.category }
                    for (category in CATEGORIES) {
                        val catItems = grouped[category] ?: continue
                        item(key = "fcat-$category") {
                            Text(
                                "${categoryEmoji(category)} ${categoryLabel(category, lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            )
                        }
                        items(catItems, key = { it.id }) { item ->
                            FridgeRow(
                                item = item,
                                lang = lang,
                                imperial = state.settings.imperial,
                                photoUri = item.photoUri
                                    ?: userProductPhoto(item.name, state.userProducts),
                                displayName = findProduct(item.name, state.userProducts)
                                    ?.displayName(lang) ?: item.name,
                                onQtyChange = { newQty ->
                                    onUpdate { st ->
                                        st.copy(fridge = st.fridge.mapNotNull {
                                            when {
                                                it.id != item.id -> it
                                                newQty <= 0.0 -> null
                                                else -> it.copy(qty = newQty)
                                            }
                                        })
                                    }
                                },
                                onEdit = { editing = item },
                                onDelete = {
                                    onUpdate { st ->
                                        st.copy(fridge = st.fridge.filter { it.id != item.id })
                                    }
                                }
                            )
                        }
                    }
                    // Produse cu categorii necunoscute (date vechi) raman vizibile
                    val known = CATEGORIES.toSet()
                    val otherItems = sorted.filter { it.category !in known }
                    if (otherItems.isNotEmpty()) {
                        item(key = "fcat-other") {
                            Text(
                                "🛒 " + tr(lang, "Altele", "Other"),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            )
                        }
                        items(otherItems, key = { it.id }) { item ->
                            FridgeRow(
                                item = item,
                                lang = lang,
                                imperial = state.settings.imperial,
                                photoUri = item.photoUri
                                    ?: userProductPhoto(item.name, state.userProducts),
                                displayName = item.name,
                                onQtyChange = { newQty ->
                                    onUpdate { st ->
                                        st.copy(fridge = st.fridge.mapNotNull {
                                            when {
                                                it.id != item.id -> it
                                                newQty <= 0.0 -> null
                                                else -> it.copy(qty = newQty)
                                            }
                                        })
                                    }
                                },
                                onEdit = { editing = item },
                                onDelete = {
                                    onUpdate { st ->
                                        st.copy(fridge = st.fridge.filter { it.id != item.id })
                                    }
                                }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(84.dp)) }
                }
            }
        }
    }

    if (showAdd) {
        AddFridgeSheet(
            state = state,
            onDismiss = { showAdd = false },
            onAdd = { newItem, saveAsOwn ->
                onUpdate { st ->
                    var next = st.copy(fridge = addToFridge(st.fridge, newItem))
                    if (saveAsOwn) {
                        next = next.copy(
                            userProducts = upsertUserProduct(
                                next.userProducts,
                                UserProduct(
                                    id = newId(),
                                    name = newItem.name,
                                    emoji = newItem.emoji,
                                    category = newItem.category,
                                    unit = newItem.unit,
                                    price = 0.0,
                                    photoUri = newItem.photoUri
                                )
                            )
                        )
                    }
                    next
                }
            }
        )
    }

    editing?.let { item ->
        EditFridgeDialog(
            item = item,
            lang = lang,
            onDismiss = { editing = null },
            onSave = { updated ->
                onUpdate { st ->
                    st.copy(fridge = st.fridge.map { if (it.id == updated.id) updated else it })
                }
                editing = null
            }
        )
    }
}

@Composable
private fun FridgeRow(
    item: FridgeItem,
    lang: String,
    imperial: Boolean,
    photoUri: String?,
    displayName: String,
    onQtyChange: (Double) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val expiry = expiryLabel(item.expiryMillis, lang)
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            ProductTile(item.emoji, item.name, photoUri, size = 48)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(displayName, style = MaterialTheme.typography.titleMedium)
                if (expiry != null) {
                    Text(
                        "⚠ $expiry",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else if (item.expiryMillis != null) {
                    Text(
                        tr(lang, "Expiră ", "Expires ") + formatExpiryDate(item.expiryMillis, lang),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                TextButton(onClick = onEdit, modifier = Modifier.height(32.dp)) {
                    Text(tr(lang, "Editează / dată expirare", "Edit / expiry date"))
                }
            }
            QtyStepper(
                qty = item.qty, unit = item.unit, onChange = onQtyChange,
                lang = lang, imperial = imperial
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = tr(lang, "Șterge", "Delete"),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

fun formatExpiryDate(millis: Long, lang: String): String {
    val locale = if (lang == "EN") Locale.ENGLISH else Locale("ro", "RO")
    return SimpleDateFormat("d MMM yyyy", locale).format(Date(millis))
}

/** Eticheta de alerta daca expira azi/maine sau a expirat; altfel null. */
fun expiryLabel(expiryMillis: Long?, lang: String = "RO"): String? {
    if (expiryMillis == null) return null
    val now = Calendar.getInstance()
    val exp = Calendar.getInstance().apply { timeInMillis = expiryMillis }
    fun dayStart(c: Calendar): Long {
        val copy = c.clone() as Calendar
        copy.set(Calendar.HOUR_OF_DAY, 0); copy.set(Calendar.MINUTE, 0)
        copy.set(Calendar.SECOND, 0); copy.set(Calendar.MILLISECOND, 0)
        return copy.timeInMillis
    }
    val diffDays = ((dayStart(exp) - dayStart(now)) / (24L * 60 * 60 * 1000)).toInt()
    return when {
        diffDays < 0 -> tr(lang, "Expirat!", "Expired!")
        diffDays == 0 -> tr(lang, "Expiră azi!", "Expires today!")
        diffDays == 1 -> tr(lang, "Expiră mâine!", "Expires tomorrow!")
        else -> null
    }
}

/**
 * Buton + flux "Scaneaza data de expirare": poza ambalajului -> OCR local ->
 * candidati de data -> alegere -> completare automata (editabila manual oricand).
 */
@Composable
fun ExpiryScanButton(
    lang: String,
    onPickDate: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var scanning by remember { mutableStateOf(false) }
    var candidates by remember { mutableStateOf<List<ExpiryParser.Candidate>?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val pickPhoto = rememberImagePicker(
        lang = lang,
        title = tr(lang, "📷 Data de expirare", "📷 Expiry date"),
        explanation = tr(
            lang,
            "Fotografiază data de pe ambalaj (EXP, „a se consuma până la”, „best before”) sau alege o poză din galerie.",
            "Photograph the date on the packaging (EXP, “use by”, “best before”) or pick a photo from the gallery."
        )
    ) { uri ->
        scanning = true
        scope.launch {
            try {
                val found = withContext(Dispatchers.IO) {
                    ScanEngine.scanExpiry(context, uri)
                }
                if (found.isEmpty()) {
                    errorMessage = tr(
                        lang,
                        "Nu am găsit nicio dată în poză. Apropie camera de data de pe ambalaj sau alege data manual.",
                        "I found no date in the photo. Move closer to the date on the packaging or pick the date manually."
                    )
                } else {
                    candidates = found
                }
            } catch (e: Exception) {
                errorMessage = tr(
                    lang,
                    "Nu am putut citi poza. Încearcă din nou sau alege data manual.",
                    "I could not read the photo. Try again or pick the date manually."
                )
            } finally {
                scanning = false
            }
        }
    }

    OutlinedButton(
        onClick = { pickPhoto() },
        enabled = !scanning,
        modifier = modifier
    ) {
        if (scanning) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(6.dp))
            Text(tr(lang, "Citesc data…", "Reading date…"))
        } else {
            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr(lang, "Scanează data de expirare", "Scan expiry date"))
        }
    }

    candidates?.let { list ->
        AlertDialog(
            onDismissRequest = { candidates = null },
            title = { Text(tr(lang, "📅 Data de expirare găsită", "📅 Expiry date found")) },
            text = {
                Column {
                    Text(
                        tr(
                            lang,
                            "Verifică data citită din poză și alege-o pe cea corectă. O poți schimba oricând manual.",
                            "Check the date read from the photo and pick the right one. You can change it manually anytime."
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    for (candidate in list) {
                        OutlinedButton(
                            onClick = {
                                candidates = null
                                onPickDate(candidate.millis)
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Icon(Icons.Filled.DateRange, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                formatExpiryDate(candidate.millis, lang) +
                                    if (candidate.raw.isNotBlank()) "  („${candidate.raw}”)" else ""
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { candidates = null }) {
                    Text(tr(lang, "Anulează", "Cancel"))
                }
            }
        )
    }

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text(tr(lang, "📷 Data de expirare", "📷 Expiry date")) },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { errorMessage = null }) {
                    Text(tr(lang, "Am înțeles", "Got it"))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFridgeSheet(
    state: AppState,
    onDismiss: () -> Unit,
    onAdd: (FridgeItem, Boolean) -> Unit
) {
    val lang = state.settings.lang
    var query by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🥦") }
    var category by remember { mutableStateOf("Altele") }
    var qtyText by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("buc") }
    var expiry by remember { mutableStateOf<Long?>(null) }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var fromCatalog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val suggestions = remember(query, state.userProducts) {
        if (query.isBlank()) searchAllProducts("", state.userProducts).take(30)
        else searchAllProducts(query, state.userProducts).take(12)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                tr(lang, "Adaugă în frigider", "Add to fridge"),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(12.dp))
            ProductSearchField(
                query = query,
                onQueryChange = { query = it },
                suggestions = suggestions,
                lang = lang,
                currency = state.settings.currency,
                userProducts = state.userProducts,
                onPick = { product ->
                    name = product.name
                    emoji = product.emoji
                    category = product.category
                    unit = product.unit
                    photoUri = userProductPhoto(product.name, state.userProducts)
                    fromCatalog = true
                    query = ""
                },
                onCreateOwn = { newName ->
                    name = newName
                    emoji = categoryEmoji(category)
                    fromCatalog = false
                    query = ""
                }
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProductTile(emoji, name.ifBlank { category }, photoUri, size = 48)
                Spacer(Modifier.width(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; fromCatalog = false },
                    label = { Text(tr(lang, "Nume produs", "Product name")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            if (name.isNotBlank() && !fromCatalog &&
                state.userProducts.none { normalizeName(it.name) == normalizeName(name) }
            ) {
                Text(
                    tr(
                        lang,
                        "Produs nou: îl salvăm și în „Produsele mele”, cu pictograma categoriei, ca să-l găsești ușor data viitoare.",
                        "New product: we also save it in “My products”, with the category icon, so you find it easily next time."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = qtyText, onValueChange = { qtyText = it },
                label = { Text(tr(lang, "Cantitate", "Quantity")) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(UNITS, key = { it }) { u ->
                    FilterChip(
                        selected = unit == u, onClick = { unit = u },
                        label = { Text(unitLabel(u, lang, false)) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CATEGORIES, key = { it }) { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = {
                            category = c
                            if (!fromCatalog) emoji = categoryEmoji(c)
                        },
                        label = { Text("${categoryEmoji(c)} ${categoryLabel(c, lang)}") }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (expiry == null) tr(lang, "Dată expirare: nesetată", "Expiry date: not set")
                    else tr(lang, "Expiră: ", "Expires: ") + formatExpiryDate(expiry!!, lang)
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { showDatePicker = true }) {
                    Text(tr(lang, "Alege data", "Pick date"))
                }
                if (expiry != null) TextButton(onClick = { expiry = null }) {
                    Text(tr(lang, "Șterge", "Clear"))
                }
            }
            ExpiryScanButton(
                lang = lang,
                onPickDate = { expiry = it },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val saveAsOwn = !fromCatalog &&
                            state.userProducts.none {
                                normalizeName(it.name) == normalizeName(name)
                            }
                        onAdd(
                            FridgeItem(
                                name = name.trim(), emoji = emoji, category = category,
                                qty = parseDecimal(qtyText) ?: 1.0, unit = unit,
                                expiryMillis = expiry, photoUri = photoUri
                            ),
                            saveAsOwn
                        )
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text(tr(lang, "Adaugă în frigider", "Add to fridge")) }
        }
    }

    if (showDatePicker) {
        ExpiryDatePicker(
            initial = expiry,
            lang = lang,
            onDismiss = { showDatePicker = false },
            onPick = { expiry = it; showDatePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpiryDatePicker(
    initial: Long?,
    onDismiss: () -> Unit,
    onPick: (Long?) -> Unit,
    lang: String = "RO"
) {
    val dateState = rememberDatePickerState(initialSelectedDateMillis = initial)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { onPick(dateState.selectedDateMillis) }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "Anulează", "Cancel"))
            }
        }
    ) {
        DatePicker(state = dateState)
    }
}

@Composable
private fun EditFridgeDialog(
    item: FridgeItem,
    lang: String,
    onDismiss: () -> Unit,
    onSave: (FridgeItem) -> Unit
) {
    var qtyText by remember { mutableStateOf(formatQty(item.qty)) }
    var expiry by remember { mutableStateOf(item.expiryMillis) }
    var showDatePicker by remember { mutableStateOf(false) }
    var scannedNote by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${item.emoji} ${item.name}") },
        text = {
            Column {
                OutlinedTextField(
                    value = qtyText, onValueChange = { qtyText = it },
                    label = {
                        Text(
                            tr(lang, "Cantitate", "Quantity") +
                                " (${unitLabel(item.unit, lang, false)})"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (expiry == null) tr(lang, "Dată expirare: nesetată", "Expiry date: not set")
                        else tr(lang, "Expiră: ", "Expires: ") + formatExpiryDate(expiry!!, lang)
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showDatePicker = true }) {
                        Text(tr(lang, "Alege", "Pick"))
                    }
                    if (expiry != null) TextButton(onClick = { expiry = null }) {
                        Text(tr(lang, "Șterge", "Clear"))
                    }
                }
                ExpiryScanButton(
                    lang = lang,
                    onPickDate = { expiry = it; scannedNote = true },
                    modifier = Modifier.fillMaxWidth()
                )
                if (scannedNote) {
                    Text(
                        tr(
                            lang,
                            "✓ Dată completată din poză. Verific-o și apasă Salvează.",
                            "✓ Date filled from the photo. Check it and tap Save."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(item.copy(qty = parseDecimal(qtyText) ?: item.qty, expiryMillis = expiry))
            }) { Text(tr(lang, "Salvează", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "Anulează", "Cancel")) }
        }
    )

    if (showDatePicker) {
        ExpiryDatePicker(
            initial = expiry,
            lang = lang,
            onDismiss = { showDatePicker = false },
            onPick = { expiry = it; showDatePicker = false }
        )
    }
}

@Composable
fun FridgeEmptyBox() {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text("—")
    }
}
