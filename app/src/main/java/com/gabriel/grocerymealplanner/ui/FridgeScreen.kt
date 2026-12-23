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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.CATEGORIES
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.data.searchCatalog
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.FridgeItem
import com.gabriel.grocerymealplanner.model.UNITS
import com.gabriel.grocerymealplanner.model.addToFridge
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit
) {
    val s = strings(state.settings.lang)
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<FridgeItem?>(null) }

    val sorted = state.fridge.sortedWith(
        compareBy<FridgeItem> { it.expiryMillis ?: Long.MAX_VALUE }.thenBy { it.name }
    )
    val expiringSoon = sorted.count { expiryLabel(it.expiryMillis) != null }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Adaugă în frigider")
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text("🧊 ${s.fridge} & cămară", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Ce ai acasă — pe baza asta îți propunem meniuri.",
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
                            "$expiringSoon produs(e) expiră azi sau mâine. Folosește-le întâi!",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            ScanActions(state = state, onUpdate = onUpdate)
            Spacer(Modifier.height(12.dp))

            if (sorted.isEmpty()) {
                EmptyHint("🥦", "Frigiderul e gol în aplicație.\nAdaugă ce ai acasă sau bifează produse în lista de cumpărături.")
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
                                "${categoryEmoji(category)} $category",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            )
                        }
                        items(catItems, key = { it.id }) { item ->
                            FridgeRow(
                                item = item,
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
            onDismiss = { showAdd = false },
            onAdd = { newItem ->
                onUpdate { st -> st.copy(fridge = addToFridge(st.fridge, newItem)) }
            }
        )
    }

    editing?.let { item ->
        EditFridgeDialog(
            item = item,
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
    onQtyChange: (Double) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val expiry = expiryLabel(item.expiryMillis)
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
            EmojiTile(item.emoji, item.name, size = 48)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                if (expiry != null) {
                    Text(
                        "⚠ $expiry",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else if (item.expiryMillis != null) {
                    val fmt = SimpleDateFormat("d MMM yyyy", Locale("ro", "RO"))
                    Text(
                        "Expiră ${fmt.format(Date(item.expiryMillis))}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                TextButton(onClick = onEdit, modifier = Modifier.height(32.dp)) {
                    Text("Editează / dată expirare")
                }
            }
            QtyStepper(qty = item.qty, unit = item.unit, onChange = onQtyChange)
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Șterge", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** Eticheta de alerta daca expira azi/maine sau a expirat; altfel null. */
fun expiryLabel(expiryMillis: Long?): String? {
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
        diffDays < 0 -> "Expirat!"
        diffDays == 0 -> "Expiră azi!"
        diffDays == 1 -> "Expiră mâine!"
        else -> null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFridgeSheet(onDismiss: () -> Unit, onAdd: (FridgeItem) -> Unit) {
    var query by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🥦") }
    var category by remember { mutableStateOf("Altele") }
    var qtyText by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("buc") }
    var expiry by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text("Adaugă în frigider", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Caută în catalog") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(searchCatalog(query).take(30), key = { it.name }) { product ->
                    FilterChip(
                        selected = name == product.name,
                        onClick = {
                            name = product.name; emoji = product.emoji
                            category = product.category; unit = product.unit
                        },
                        label = { Text("${product.emoji} ${product.name}") }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Nume produs") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = qtyText, onValueChange = { qtyText = it },
                label = { Text("Cantitate") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(UNITS) { u ->
                    FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u) })
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CATEGORIES) { c ->
                    FilterChip(
                        selected = category == c, onClick = { category = c },
                        label = { Text("${categoryEmoji(c)} $c") }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (expiry == null) "Dată expirare: nesetată"
                    else "Expiră: " + SimpleDateFormat("d MMM yyyy", Locale("ro", "RO"))
                        .format(Date(expiry!!))
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { showDatePicker = true }) { Text("Alege data") }
                if (expiry != null) TextButton(onClick = { expiry = null }) { Text("Șterge") }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(
                            FridgeItem(
                                name = name.trim(), emoji = emoji, category = category,
                                qty = parseDecimal(qtyText) ?: 1.0, unit = unit,
                                expiryMillis = expiry
                            )
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Adaugă în frigider") }
        }
    }

    if (showDatePicker) {
        ExpiryDatePicker(
            initial = expiry,
            onDismiss = { showDatePicker = false },
            onPick = { expiry = it; showDatePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpiryDatePicker(initial: Long?, onDismiss: () -> Unit, onPick: (Long?) -> Unit) {
    val dateState = rememberDatePickerState(initialSelectedDateMillis = initial)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { onPick(dateState.selectedDateMillis) }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    ) {
        DatePicker(state = dateState)
    }
}

@Composable
private fun EditFridgeDialog(item: FridgeItem, onDismiss: () -> Unit, onSave: (FridgeItem) -> Unit) {
    var qtyText by remember { mutableStateOf(com.gabriel.grocerymealplanner.model.formatQty(item.qty)) }
    var expiry by remember { mutableStateOf(item.expiryMillis) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${item.emoji} ${item.name}") },
        text = {
            Column {
                OutlinedTextField(
                    value = qtyText, onValueChange = { qtyText = it },
                    label = { Text("Cantitate (${item.unit})") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (expiry == null) "Dată expirare: nesetată"
                        else "Expiră: " + SimpleDateFormat("d MMM yyyy", Locale("ro", "RO"))
                            .format(Date(expiry!!))
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showDatePicker = true }) { Text("Alege") }
                    if (expiry != null) TextButton(onClick = { expiry = null }) { Text("Șterge") }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(item.copy(qty = parseDecimal(qtyText) ?: item.qty, expiryMillis = expiry))
            }) { Text("Salvează") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )

    if (showDatePicker) {
        ExpiryDatePicker(
            initial = expiry,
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
