package com.gabriel.grocerymealplanner.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.CATEGORIES
import com.gabriel.grocerymealplanner.data.CatalogProduct
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.data.searchCatalog
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.ShopItem
import com.gabriel.grocerymealplanner.model.ShopList
import com.gabriel.grocerymealplanner.model.UNITS
import com.gabriel.grocerymealplanner.model.formatMoney
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.listShareText
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.normalizeName
import com.gabriel.grocerymealplanner.model.toggleItemChecked

const val FREE_MAX_LISTS = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListsScreen(
    state: AppState,
    isPremium: Boolean,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onPremiumNeeded: () -> Unit
) {
    val context = LocalContext.current
    val s = strings(state.settings.lang)
    val currency = state.settings.currency
    var selectedId by remember { mutableStateOf<String?>(null) }
    val active = state.activeLists
    val current = active.firstOrNull { it.id == selectedId } ?: active.firstOrNull()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShopItem?>(null) }
    var showNewList by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var showBudget by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    fun shareList(list: ShopList) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, list.name)
            putExtra(Intent.EXTRA_TEXT, listShareText(list, currency))
        }
        context.startActivity(Intent.createChooser(intent, "Partajează lista"))
    }

    Scaffold(
        floatingActionButton = {
            if (current != null) {
                FloatingActionButton(onClick = { showAddSheet = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Adaugă produs")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🛒 ${s.lists}", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.weight(1f))
                if (current != null) {
                    IconButton(onClick = { shareList(current) }) {
                        Icon(Icons.Filled.Share, contentDescription = "Partajează lista")
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Opțiuni listă")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Redenumește") },
                                leadingIcon = { Icon(Icons.Filled.Edit, null) },
                                onClick = { menuOpen = false; showRename = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Setează buget") },
                                leadingIcon = { Icon(Icons.Filled.Edit, null) },
                                onClick = { menuOpen = false; showBudget = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplică lista") },
                                leadingIcon = { Icon(Icons.Filled.ContentCopy, null) },
                                onClick = {
                                    menuOpen = false
                                    if (!isPremium && active.size >= FREE_MAX_LISTS) onPremiumNeeded()
                                    else onUpdate { st ->
                                        val copy = current.copy(
                                            id = newId(),
                                            name = current.name + " (copie)",
                                            items = current.items.map { it.copy(id = newId(), checked = false) },
                                            createdAt = System.currentTimeMillis(),
                                            archivedAt = null
                                        )
                                        st.copy(lists = st.lists + copy)
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Finalizează și arhivează") },
                                leadingIcon = { Icon(Icons.Filled.Archive, null) },
                                onClick = {
                                    menuOpen = false
                                    onUpdate { st ->
                                        st.copy(lists = st.lists.map {
                                            if (it.id == current.id)
                                                it.copy(archivedAt = System.currentTimeMillis())
                                            else it
                                        })
                                    }
                                    selectedId = null
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Șterge lista") },
                                leadingIcon = { Icon(Icons.Filled.Delete, null) },
                                onClick = {
                                    menuOpen = false
                                    onUpdate { st -> st.copy(lists = st.lists.filter { it.id != current.id }) }
                                    selectedId = null
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(active, key = { it.id }) { list ->
                    FilterChip(
                        selected = current?.id == list.id,
                        onClick = { selectedId = list.id },
                        label = { Text(list.name) }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = {
                            if (!isPremium && active.size >= FREE_MAX_LISTS) onPremiumNeeded()
                            else showNewList = true
                        },
                        label = { Text("+ Listă nouă") }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            ScanActions(state = state, onUpdate = onUpdate)
            Spacer(Modifier.height(12.dp))

            if (current == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧺", style = MaterialTheme.typography.displayMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("Nicio listă activă. Creează prima listă!")
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { showNewList = true }) { Text("Listă nouă") }
                    }
                }
            } else {
                TotalsCard(current, currency, s) { showBudget = true }
                Spacer(Modifier.height(12.dp))

                if (current.items.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Lista e goală. Apasă + ca să adaugi produse.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val grouped = current.items.groupBy { it.category }
                    for (category in CATEGORIES) {
                        val catItems = grouped[category] ?: continue
                        item(key = "cat-$category") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            ) {
                                Text(
                                    "${categoryEmoji(category)} $category",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    formatMoney(catItems.sumOf { it.lineTotal }, currency),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        items(catItems, key = { it.id }) { item ->
                            ShopItemRow(
                                item = item,
                                currency = currency,
                                onToggle = {
                                    onUpdate { st -> toggleItemChecked(st, current.id, item.id) }
                                },
                                onQtyChange = { newQty ->
                                    onUpdate { st ->
                                        st.copy(lists = st.lists.map { l ->
                                            if (l.id != current.id) l else l.copy(
                                                items = l.items.map {
                                                    if (it.id == item.id) it.copy(qty = newQty) else it
                                                }
                                            )
                                        })
                                    }
                                },
                                onEdit = { editingItem = item },
                                onDelete = {
                                    onUpdate { st ->
                                        st.copy(lists = st.lists.map { l ->
                                            if (l.id != current.id) l
                                            else l.copy(items = l.items.filter { it.id != item.id })
                                        })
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

    if (showAddSheet && current != null) {
        AddProductSheet(
            state = state,
            onDismiss = { showAddSheet = false },
            onAdd = { shopItem ->
                onUpdate { st ->
                    val priceMemory =
                        if (shopItem.price > 0) st.priceMemory + (normalizeName(shopItem.name) to shopItem.price)
                        else st.priceMemory
                    st.copy(
                        priceMemory = priceMemory,
                        lists = st.lists.map { l ->
                            if (l.id == current.id) l.copy(items = l.items + shopItem) else l
                        }
                    )
                }
            }
        )
    }

    editingItem?.let { item ->
        if (current != null) {
            EditItemDialog(
                item = item,
                currency = currency,
                onDismiss = { editingItem = null },
                onSave = { updated ->
                    onUpdate { st ->
                        val priceMemory =
                            if (updated.price > 0) st.priceMemory + (normalizeName(updated.name) to updated.price)
                            else st.priceMemory
                        st.copy(
                            priceMemory = priceMemory,
                            lists = st.lists.map { l ->
                                if (l.id != current.id) l else l.copy(
                                    items = l.items.map { if (it.id == updated.id) updated else it }
                                )
                            }
                        )
                    }
                    editingItem = null
                },
                onDelete = {
                    onUpdate { st ->
                        st.copy(lists = st.lists.map { l ->
                            if (l.id != current.id) l
                            else l.copy(items = l.items.filter { it.id != item.id })
                        })
                    }
                    editingItem = null
                }
            )
        }
    }

    if (showNewList) {
        TextInputDialog(
            title = "Listă nouă",
            label = "Numele listei (ex. Kaufland, Lidl, Acasă)",
            initial = "",
            onDismiss = { showNewList = false },
            onConfirm = { name ->
                if (name.isNotBlank()) {
                    val newList = ShopList(name = name.trim())
                    onUpdate { st -> st.copy(lists = st.lists + newList) }
                    selectedId = newList.id
                }
                showNewList = false
            }
        )
    }

    if (showRename && current != null) {
        TextInputDialog(
            title = "Redenumește lista",
            label = "Nume nou",
            initial = current.name,
            onDismiss = { showRename = false },
            onConfirm = { name ->
                if (name.isNotBlank()) onUpdate { st ->
                    st.copy(lists = st.lists.map {
                        if (it.id == current.id) it.copy(name = name.trim()) else it
                    })
                }
                showRename = false
            }
        )
    }

    if (showBudget && current != null) {
        NumberInputDialog(
            title = "Buget listă",
            label = "Buget (${currency}) — 0 = fără buget",
            initial = if (current.budget > 0) formatQty(current.budget) else "",
            onDismiss = { showBudget = false },
            onConfirm = { value ->
                onUpdate { st ->
                    st.copy(lists = st.lists.map {
                        if (it.id == current.id) it.copy(budget = value) else it
                    })
                }
                showBudget = false
            }
        )
    }
}

@Composable
private fun TotalsCard(list: ShopList, currency: String, s: Strings, onBudgetClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row {
                Column(Modifier.weight(1f)) {
                    Text(s.total, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        formatMoney(list.total, currency),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("✓ ${s.bought}: ${formatMoney(list.totalChecked, currency)}", fontWeight = FontWeight.SemiBold)
                    Text("◷ ${s.remaining}: ${formatMoney(list.totalUnchecked, currency)}")
                    val done = list.items.count { it.checked }
                    Text("$done / ${list.items.size} produse", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            if (list.budget > 0) {
                Spacer(Modifier.height(10.dp))
                val fraction = (list.totalChecked / list.budget).toFloat().coerceIn(0f, 1f)
                val animated by animateFloatAsState(targetValue = fraction, label = "budget")
                LinearProgressIndicator(
                    progress = { animated },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
                    color = if (list.totalChecked > list.budget) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(6.dp))
                Row {
                    Text(
                        "${s.budget}: ${formatMoney(list.budget, currency)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.weight(1f))
                    val left = list.budget - list.totalChecked
                    Text(
                        if (left >= 0) "Mai ai ${formatMoney(left, currency)}"
                        else "Depășit cu ${formatMoney(-left, currency)}",
                        fontWeight = FontWeight.SemiBold,
                        color = if (left >= 0) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.error
                    )
                }
            } else {
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = onBudgetClick) { Text("Setează un buget pentru listă") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShopItemRow(
    item: ShopItem,
    currency: String,
    onToggle: () -> Unit,
    onQtyChange: (Double) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Șterge", tint = MaterialTheme.colorScheme.error)
            }
        }
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (item.checked) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().animateContentSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Checkbox(checked = item.checked, onCheckedChange = { onToggle() })
                EmojiTile(item.emoji, item.name, size = 48)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f).clickable { onEdit() }) {
                    Text(
                        item.name,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                        color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (item.price > 0)
                            "${formatMoney(item.price, currency)} / ${item.unit} · total ${formatMoney(item.lineTotal, currency)}"
                        else "Apasă pentru preț",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                QtyStepper(qty = item.qty, unit = item.unit, onChange = onQtyChange)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddProductSheet(
    state: AppState,
    onDismiss: () -> Unit,
    onAdd: (ShopItem) -> Unit
) {
    val currency = state.settings.currency
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<CatalogProduct?>(null) }
    var customName by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var priceText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("buc") }
    var category by remember { mutableStateOf("Altele") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun pick(product: CatalogProduct) {
        selected = product
        customName = product.name
        unit = product.unit
        category = product.category
        val remembered = state.priceMemory[normalizeName(product.name)]
        priceText = formatQty(remembered ?: product.priceRon)
        qtyText = "1"
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text("Adaugă produs", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Caută în catalog") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(searchCatalog(query).take(30), key = { it.name }) { product ->
                    FilterChip(
                        selected = selected?.name == product.name,
                        onClick = { pick(product) },
                        label = { Text("${product.emoji} ${product.name}") }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = customName,
                onValueChange = { customName = it },
                label = { Text("Nume produs") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Cantitate") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Preț / unitate ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text("Unitate", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(UNITS) { u ->
                    FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u) })
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Categorie", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CATEGORIES) { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text("${categoryEmoji(c)} $c") }
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    val name = customName.trim()
                    if (name.isNotEmpty()) {
                        onAdd(
                            ShopItem(
                                name = name,
                                emoji = selected?.takeIf { normalizeName(it.name) == normalizeName(name) }?.emoji
                                    ?: categoryEmoji(category),
                                category = category,
                                qty = parseDecimal(qtyText) ?: 1.0,
                                unit = unit,
                                price = parseDecimal(priceText) ?: 0.0
                            )
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Adaugă în listă")
            }
        }
    }
}

@Composable
private fun EditItemDialog(
    item: ShopItem,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (ShopItem) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var qtyText by remember { mutableStateOf(formatQty(item.qty)) }
    var priceText by remember { mutableStateOf(if (item.price > 0) formatQty(item.price) else "") }
    var unit by remember { mutableStateOf(item.unit) }
    var category by remember { mutableStateOf(item.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editează produsul") },
        text = {
            Column {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Nume") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = qtyText, onValueChange = { qtyText = it },
                        label = { Text("Cantitate") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText, onValueChange = { priceText = it },
                        label = { Text("Preț ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                }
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
                OutlinedButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text("Șterge produsul", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    item.copy(
                        name = name.trim().ifEmpty { item.name },
                        qty = parseDecimal(qtyText) ?: item.qty,
                        price = parseDecimal(priceText) ?: 0.0,
                        unit = unit,
                        category = category
                    )
                )
            }) { Text("Salvează") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )
}

@Composable
fun TextInputDialog(
    title: String, label: String, initial: String,
    onDismiss: () -> Unit, onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                label = { Text(label) }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { Button(onClick = { onConfirm(text) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )
}

@Composable
fun NumberInputDialog(
    title: String, label: String, initial: String,
    onDismiss: () -> Unit, onConfirm: (Double) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                label = { Text(label) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { Button(onClick = { onConfirm(parseDecimal(text) ?: 0.0) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } }
    )
}

fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()

@Composable
fun EmptyHint(emoji: String, text: String) {
    AnimatedVisibility(visible = true) {
        Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emoji, style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(8.dp))
                Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
