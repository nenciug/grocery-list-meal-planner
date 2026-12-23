package com.gabriel.grocerymealplanner.ui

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.CATEGORIES
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.data.upsertUserProduct
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.UNITS
import com.gabriel.grocerymealplanner.model.UserProduct
import com.gabriel.grocerymealplanner.model.formatMoney
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.unitLabel

/**
 * Produsele proprii ale utilizatorului: adaugare/editare/stergere, cu poza proprie
 * sau automat pictograma categoriei corecte. Apar in cautare peste tot in aplicatie.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProductsScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.settings.lang
    var editing by remember { mutableStateOf<UserProduct?>(null) }
    var creating by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { creating = true }) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = tr(lang, "Adaugă produsul meu", "Add my product")
                )
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text(tr(lang, "← Înapoi", "← Back")) }
                Spacer(Modifier.width(4.dp))
                Text(
                    tr(lang, "🧺 Produsele mele", "🧺 My products"),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(
                tr(
                    lang,
                    "Produsele adăugate de tine, cu poza ta sau cu pictograma categoriei. Apar în căutare în liste, frigider, rețete și scanări.",
                    "Products you added, with your photo or the category icon. They appear in search across lists, fridge, recipes and scans."
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            if (state.userProducts.isEmpty()) {
                EmptyHint(
                    "🧺",
                    tr(
                        lang,
                        "Niciun produs propriu încă.\nApasă + ca să adaugi primul produs.",
                        "No custom products yet.\nTap + to add your first product."
                    )
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.userProducts.sortedBy { it.name }, key = { it.id }) { product ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                ProductTile(
                                    emoji = product.emoji,
                                    seed = product.name,
                                    photoUri = product.photoUri,
                                    size = 48
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${categoryLabel(product.category, lang)} · " +
                                            "${unitLabel(product.unit, lang, state.settings.imperial)}" +
                                            if (product.price > 0)
                                                " · ${formatMoney(product.price, state.settings.currency)}"
                                            else "",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                IconButton(onClick = { editing = product }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        Icons.Filled.Edit,
                                        contentDescription = tr(lang, "Editează", "Edit")
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onUpdate { st ->
                                            st.copy(userProducts = st.userProducts.filter { it.id != product.id })
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = tr(lang, "Șterge", "Delete"),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(84.dp)) }
                }
            }
        }
    }

    if (creating || editing != null) {
        UserProductEditorDialog(
            lang = lang,
            currency = state.settings.currency,
            initial = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { product ->
                onUpdate { st ->
                    st.copy(userProducts = upsertUserProduct(st.userProducts, product))
                }
                creating = false
                editing = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProductEditorDialog(
    lang: String,
    currency: String,
    initial: UserProduct?,
    onDismiss: () -> Unit,
    onSave: (UserProduct) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Altele") }
    var unit by remember { mutableStateOf(initial?.unit ?: "buc") }
    var priceText by remember {
        mutableStateOf(if (initial != null && initial.price > 0) formatQty(initial.price) else "")
    }
    var photoUri by remember { mutableStateOf(initial?.photoUri) }
    var kcalText by remember {
        mutableStateOf(initial?.kcal100?.let { formatQty(it) } ?: "")
    }
    var proteinText by remember {
        mutableStateOf(initial?.protein100?.let { formatQty(it) } ?: "")
    }
    var carbsText by remember {
        mutableStateOf(initial?.carbs100?.let { formatQty(it) } ?: "")
    }
    var fatText by remember {
        mutableStateOf(initial?.fat100?.let { formatQty(it) } ?: "")
    }

    val pickPhoto = rememberImagePicker(
        lang = lang,
        title = tr(lang, "📷 Poză produs", "📷 Product photo"),
        explanation = tr(
            lang,
            "Fotografiază produsul sau alege o poză din galerie. Fără poză, folosim automat pictograma categoriei.",
            "Take a photo of the product or pick one from the gallery. Without a photo, we automatically use the category icon."
        )
    ) { uri -> photoUri = uri.toString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) tr(lang, "Produs nou al meu", "My new product")
                else tr(lang, "Editează produsul", "Edit product")
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProductTile(
                        emoji = categoryEmoji(category),
                        seed = name.ifBlank { category },
                        photoUri = photoUri,
                        size = 56
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        OutlinedButton(onClick = { pickPhoto() }) {
                            Icon(Icons.Filled.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (photoUri == null) tr(lang, "Adaugă poză", "Add photo")
                                else tr(lang, "Schimbă poza", "Change photo")
                            )
                        }
                        if (photoUri != null) {
                            TextButton(onClick = { photoUri = null }) {
                                Text(tr(lang, "Elimină poza", "Remove photo"))
                            }
                        } else {
                            Text(
                                tr(
                                    lang,
                                    "Fără poză: pictograma categoriei, automat.",
                                    "No photo: category icon, automatically."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text(tr(lang, "Nume produs", "Product name")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(tr(lang, "Categorie", "Category"), style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CATEGORIES, key = { it }) { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text("${categoryEmoji(c)} ${categoryLabel(c, lang)}") }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(tr(lang, "Unitate", "Unit"), style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(UNITS, key = { it }) { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = { unit = u },
                            label = { Text(unitLabel(u, lang, false)) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = priceText, onValueChange = { priceText = it },
                    label = { Text(tr(lang, "Preț orientativ ($currency)", "Guide price ($currency)")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    tr(lang, "Nutriție per 100 g/ml (opțional, estimări)", "Nutrition per 100 g/ml (optional, estimates)"),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kcalText, onValueChange = { kcalText = it },
                        label = { Text("kcal") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = proteinText, onValueChange = { proteinText = it },
                        label = { Text(tr(lang, "Proteine g", "Protein g")) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbsText, onValueChange = { carbsText = it },
                        label = { Text(tr(lang, "Carbohidrați g", "Carbs g")) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText, onValueChange = { fatText = it },
                        label = { Text(tr(lang, "Grăsimi g", "Fat g")) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            UserProduct(
                                id = initial?.id ?: com.gabriel.grocerymealplanner.model.newId(),
                                name = name.trim(),
                                emoji = categoryEmoji(category),
                                category = category,
                                unit = unit,
                                price = parseDecimal(priceText) ?: 0.0,
                                photoUri = photoUri,
                                gramsPerUnit = initial?.gramsPerUnit ?: 0.0,
                                kcal100 = parseDecimal(kcalText),
                                protein100 = parseDecimal(proteinText),
                                carbs100 = parseDecimal(carbsText),
                                fat100 = parseDecimal(fatText)
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text(tr(lang, "Salvează", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "Anulează", "Cancel")) }
        }
    )
}
