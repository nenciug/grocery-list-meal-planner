package com.gabriel.grocerymealplanner.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.gabriel.grocerymealplanner.data.CATEGORIES
import com.gabriel.grocerymealplanner.data.categoryEmoji
import com.gabriel.grocerymealplanner.data.searchCatalog
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.BarcodeProduct
import com.gabriel.grocerymealplanner.model.FridgeItem
import com.gabriel.grocerymealplanner.model.ShopItem
import com.gabriel.grocerymealplanner.model.ShopList
import com.gabriel.grocerymealplanner.model.UNITS
import com.gabriel.grocerymealplanner.model.addToFridge
import com.gabriel.grocerymealplanner.model.formatMoney
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.normalizeName
import com.gabriel.grocerymealplanner.scan.ReceiptItem
import com.gabriel.grocerymealplanner.scan.ScanEngine
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private enum class ScanMode { RECEIPT, BARCODE }
private enum class ReceiptDest { FRIDGE, LIST, BOTH }
private enum class BarcodeDest { FRIDGE, LIST }

private data class DraftItem(
    val id: String = newId(),
    val name: String,
    val emoji: String,
    val category: String,
    val qtyText: String,
    val unit: String,
    val priceText: String,
    val included: Boolean = true,
    val matched: Boolean = false
) {
    val qty: Double get() = parseDecimal(qtyText) ?: 0.0
    val price: Double get() = parseDecimal(priceText) ?: 0.0
    val lineTotal: Double get() = qty * price
}

private fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()

private fun ReceiptItem.toDraft(): DraftItem = DraftItem(
    name = name,
    emoji = emoji,
    category = category,
    qtyText = formatQty(qty),
    unit = unit,
    priceText = formatQty(price),
    included = true,
    matched = matchedCatalog
)

/**
 * Butoane + flux complet de scanare pe dispozitiv (bon + cod de bare).
 * Totul e gratuit si offline (ML Kit bundled): poza nu paraseste telefonul,
 * nimic nu se salveaza fara confirmarea utilizatorului.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanActions(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currency = state.settings.currency

    var mode by remember { mutableStateOf(ScanMode.RECEIPT) }
    var showSource by remember { mutableStateOf(false) }
    var showPermissionExplain by remember { mutableStateOf(false) }
    var processing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    var receiptDrafts by remember { mutableStateOf<List<DraftItem>>(emptyList()) }
    var receiptTotal by remember { mutableStateOf<Double?>(null) }
    var showReceiptReview by remember { mutableStateOf(false) }
    var barcodeCode by remember { mutableStateOf<String?>(null) }

    val processImage: (Uri) -> Unit = { uri ->
        processing = true
        scope.launch {
            try {
                when (mode) {
                    ScanMode.RECEIPT -> {
                        val result = ScanEngine.scanReceipt(context, uri)
                        if (result.items.isEmpty()) {
                            message = "Nu am găsit produse pe bon. Încearcă o poză mai clară, " +
                                "cu tot bonul în cadru și lumină bună."
                        } else {
                            receiptDrafts = result.items.map { it.toDraft() }
                            receiptTotal = result.receiptTotal
                            showReceiptReview = true
                        }
                    }
                    ScanMode.BARCODE -> {
                        val code = ScanEngine.scanBarcode(context, uri)
                        if (code.isNullOrBlank()) {
                            message = "Nu am găsit niciun cod de bare în poză. " +
                                "Apropie camera de cod și încearcă din nou."
                        } else {
                            barcodeCode = code
                        }
                    }
                }
            } catch (e: Exception) {
                message = "Scanarea nu a reușit pe telefonul acesta. " +
                    "Poți adăuga produsele manual, ca până acum."
            } finally {
                processing = false
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) processImage(uri) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = cameraUri
        if (success && uri != null) processImage(uri)
    }

    val launchCamera: () -> Unit = {
        try {
            val dir = File(context.cacheDir, "scan").apply { mkdirs() }
            val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context, context.packageName + ".fileprovider", file
            )
            cameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            message = "Camera nu a putut fi deschisă. Poți alege o poză din galerie."
            showSource = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else {
            message = "Fără permisiunea de cameră nu pot fotografia, " +
                "dar poți alege o poză din galerie."
            showSource = true
        }
    }

    fun chooseCamera() {
        showSource = false
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) launchCamera() else showPermissionExplain = true
    }

    Column(Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { mode = ScanMode.RECEIPT; showSource = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Scanează bonul")
            }
            OutlinedButton(
                onClick = { mode = ScanMode.BARCODE; showSource = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Cod de bare")
            }
        }
        Text(
            "Scanare gratuită, pe telefonul tău — poza nu pleacă nicăieri.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
        )
    }

    if (showSource) {
        AlertDialog(
            onDismissRequest = { showSource = false },
            title = {
                Text(if (mode == ScanMode.RECEIPT) "🧾 Scanează bonul" else "🏷️ Scanează codul de bare")
            },
            text = {
                Text(
                    if (mode == ScanMode.RECEIPT)
                        "Fotografiază bonul de cumpărături sau alege o poză din galerie. " +
                            "Citesc produsele și prețurile direct pe telefon, apoi le verifici tu înainte de salvare."
                    else
                        "Fotografiază codul de bare de pe produs sau alege o poză din galerie. " +
                            "Codurile se învață pe telefonul tău, fără internet."
                )
            },
            confirmButton = {
                Button(onClick = { chooseCamera() }) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cameră")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showSource = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Galerie")
                    }
                    TextButton(onClick = { showSource = false }) { Text("Renunță") }
                }
            }
        )
    }

    if (showPermissionExplain) {
        AlertDialog(
            onDismissRequest = { showPermissionExplain = false },
            title = { Text("📷 Permisiune cameră") },
            text = {
                Text(
                    "Camera e folosită doar ca să fotografiezi bonul sau codul de bare. " +
                        "Poza rămâne pe telefonul tău și e citită local, fără internet."
                )
            },
            confirmButton = {
                Button(onClick = {
                    showPermissionExplain = false
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }) { Text("Permite camera") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showPermissionExplain = false
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) { Text("Folosesc galeria") }
                    TextButton(onClick = { showPermissionExplain = false }) { Text("Renunță") }
                }
            }
        )
    }

    if (processing) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text(if (mode == ScanMode.RECEIPT) "Citesc bonul…" else "Caut codul de bare…") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Se întâmplă pe telefonul tău, durează câteva secunde.")
                }
            },
            confirmButton = { }
        )
    }

    message?.let { msg ->
        AlertDialog(
            onDismissRequest = { message = null },
            title = { Text("Scanare") },
            text = { Text(msg) },
            confirmButton = { Button(onClick = { message = null }) { Text("Am înțeles") } }
        )
    }

    if (showReceiptReview) {
        ReceiptReviewDialog(
            drafts = receiptDrafts,
            receiptTotal = receiptTotal,
            currency = currency,
            onDraftsChange = { receiptDrafts = it },
            onDismiss = { showReceiptReview = false },
            onSave = { dest ->
                val included = receiptDrafts.filter {
                    it.included && it.name.isNotBlank() && it.qty > 0
                }
                onUpdate { st -> saveReceipt(st, included, dest) }
                showReceiptReview = false
                message = "Am salvat ${included.size} produs(e) de pe bon. 🎉"
            }
        )
    }

    barcodeCode?.let { code ->
        BarcodeDialog(
            code = code,
            state = state,
            currency = currency,
            onDismiss = { barcodeCode = null },
            onSave = { product, qty, dest, listId, learn ->
                onUpdate { st -> saveBarcode(st, product, qty, dest, listId, learn) }
                barcodeCode = null
                message = "Am adăugat „${product.name}”. 🎉"
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReceiptReviewDialog(
    drafts: List<DraftItem>,
    receiptTotal: Double?,
    currency: String,
    onDraftsChange: (List<DraftItem>) -> Unit,
    onDismiss: () -> Unit,
    onSave: (ReceiptDest) -> Unit
) {
    var dest by remember { mutableStateOf(ReceiptDest.BOTH) }
    val included = drafts.filter { it.included && it.name.isNotBlank() && it.qty > 0 }
    val total = included.sumOf { it.lineTotal }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🧾 Verifică bonul") },
        text = {
            Column {
                Text(
                    "Am găsit ${drafts.size} produs(e). Corectează ce e nevoie — " +
                        "citirea bonului poate greși pe bonuri șifonate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(drafts, key = { it.id }) { draft ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = draft.included,
                                        onCheckedChange = { checked ->
                                            onDraftsChange(drafts.map {
                                                if (it.id == draft.id) it.copy(included = checked) else it
                                            })
                                        }
                                    )
                                    Text(draft.emoji)
                                    Spacer(Modifier.width(6.dp))
                                    OutlinedTextField(
                                        value = draft.name,
                                        onValueChange = { value ->
                                            onDraftsChange(drafts.map {
                                                if (it.id == draft.id) it.copy(name = value) else it
                                            })
                                        },
                                        singleLine = true,
                                        label = { Text("Produs") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = draft.qtyText,
                                        onValueChange = { value ->
                                            onDraftsChange(drafts.map {
                                                if (it.id == draft.id) it.copy(qtyText = value) else it
                                            })
                                        },
                                        singleLine = true,
                                        label = { Text("Cant. (${draft.unit})") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = draft.priceText,
                                        onValueChange = { value ->
                                            onDraftsChange(drafts.map {
                                                if (it.id == draft.id) it.copy(priceText = value) else it
                                            })
                                        },
                                        singleLine = true,
                                        label = { Text("Preț ($currency)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        formatMoney(draft.lineTotal, currency),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (!draft.matched) {
                                    Text(
                                        "Nerecunoscut în catalog — rămâne cu numele de pe bon (${draft.category}).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Total selectat: ${formatMoney(total, currency)}",
                    fontWeight = FontWeight.Bold
                )
                if (receiptTotal != null) {
                    val diff = total - receiptTotal
                    Text(
                        "Total pe bon: ${formatMoney(receiptTotal, currency)}" +
                            if (kotlin.math.abs(diff) < 0.01) " ✓ se potrivește"
                            else " (diferență ${formatMoney(diff, currency)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Unde salvez?", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = dest == ReceiptDest.BOTH,
                            onClick = { dest = ReceiptDest.BOTH },
                            label = { Text("Frigider + istoric") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = dest == ReceiptDest.FRIDGE,
                            onClick = { dest = ReceiptDest.FRIDGE },
                            label = { Text("Doar frigider") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = dest == ReceiptDest.LIST,
                            onClick = { dest = ReceiptDest.LIST },
                            label = { Text("Doar istoric") }
                        )
                    }
                }
                Text(
                    "„Istoric” = listă bifată arhivată, intră la cheltuieli/statistici.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(dest) }, enabled = included.isNotEmpty()) {
                Text("Salvează (${included.size})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Renunță") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarcodeDialog(
    code: String,
    state: AppState,
    currency: String,
    onDismiss: () -> Unit,
    onSave: (BarcodeProduct, Double, BarcodeDest, String?, Boolean) -> Unit
) {
    val known = state.barcodes.firstOrNull { it.code == code }
    var name by remember(code) { mutableStateOf(known?.name ?: "") }
    var category by remember(code) { mutableStateOf(known?.category ?: "Altele") }
    var emoji by remember(code) { mutableStateOf(known?.emoji ?: "🛒") }
    var unit by remember(code) { mutableStateOf(known?.unit ?: "buc") }
    var priceText by remember(code) {
        mutableStateOf(
            when {
                known != null && known.price > 0 -> formatQty(known.price)
                else -> ""
            }
        )
    }
    var qty by remember(code) { mutableStateOf(1.0) }
    var dest by remember(code) { mutableStateOf(BarcodeDest.FRIDGE) }
    var listId by remember(code) { mutableStateOf(state.activeLists.firstOrNull()?.id) }

    val suggestions = if (known == null && name.isNotBlank()) {
        searchCatalog(name).take(5)
    } else emptyList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (known != null) "🏷️ Produs recunoscut" else "🏷️ Cod nou") },
        text = {
            Column {
                Text(
                    "Cod: $code",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (known != null)
                        "Îl știu deja de pe telefonul tău. Verifică și adaugă-l unde vrei."
                    else
                        "Spune-mi o singură dată ce produs e. Codul se învață pe telefonul tău, fără internet — data viitoare îl recunosc instant.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EmojiTile(emoji = emoji, seed = name.ifBlank { code }, size = 48)
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        label = { Text("Nume produs") },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (suggestions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(suggestions, key = { it.name }) { product ->
                            FilterChip(
                                selected = normalizeName(name) == normalizeName(product.name),
                                onClick = {
                                    name = product.name
                                    category = product.category
                                    emoji = product.emoji
                                    unit = product.unit
                                    if (priceText.isBlank()) priceText = formatQty(product.priceRon)
                                },
                                label = { Text("${product.emoji} ${product.name}") }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CATEGORIES, key = { it }) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (known == null) emoji = categoryEmoji(cat)
                            },
                            label = { Text("${categoryEmoji(cat)} $cat") }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QtyStepper(qty = qty, unit = unit, onChange = { qty = it.coerceAtLeast(0.0) })
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        singleLine = true,
                        label = { Text("Preț ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(UNITS, key = { it }) { u ->
                        FilterChip(
                            selected = unit == u,
                            onClick = { unit = u },
                            label = { Text(u) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Adaug în:", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = dest == BarcodeDest.FRIDGE,
                        onClick = { dest = BarcodeDest.FRIDGE },
                        label = { Text("🧊 Frigider") }
                    )
                    FilterChip(
                        selected = dest == BarcodeDest.LIST,
                        onClick = { dest = BarcodeDest.LIST },
                        label = { Text("🛒 Listă cumpărături") }
                    )
                }
                if (dest == BarcodeDest.LIST) {
                    Spacer(Modifier.height(6.dp))
                    if (state.activeLists.isEmpty()) {
                        Text(
                            "Nu ai listă activă — creez una nouă, „Cumpărături”.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.activeLists, key = { it.id }) { list ->
                                FilterChip(
                                    selected = listId == list.id,
                                    onClick = { listId = list.id },
                                    label = { Text(list.name) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val product = BarcodeProduct(
                        code = code,
                        name = name.trim(),
                        emoji = emoji,
                        category = category,
                        unit = unit,
                        price = parseDecimal(priceText) ?: 0.0
                    )
                    onSave(product, qty, dest, listId, true)
                },
                enabled = name.isNotBlank() && qty > 0
            ) { Text("Adaugă") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Renunță") }
        }
    )
}

private fun saveReceipt(state: AppState, included: List<DraftItem>, dest: ReceiptDest): AppState {
    var fridge = state.fridge
    var lists = state.lists
    var priceMemory = state.priceMemory

    for (draft in included) {
        if (draft.price > 0) {
            priceMemory = priceMemory + (normalizeName(draft.name.trim()) to draft.price)
        }
        if (dest == ReceiptDest.FRIDGE || dest == ReceiptDest.BOTH) {
            fridge = addToFridge(
                fridge,
                FridgeItem(
                    name = draft.name.trim(),
                    emoji = draft.emoji,
                    category = draft.category,
                    qty = draft.qty,
                    unit = draft.unit
                )
            )
        }
    }

    if (dest == ReceiptDest.LIST || dest == ReceiptDest.BOTH) {
        val dateLabel = SimpleDateFormat("dd.MM.yyyy", Locale("ro", "RO")).format(Date())
        val now = System.currentTimeMillis()
        val receiptList = ShopList(
            name = "Bon cumpărături $dateLabel",
            items = included.map { draft ->
                ShopItem(
                    name = draft.name.trim(),
                    emoji = draft.emoji,
                    category = draft.category,
                    qty = draft.qty,
                    unit = draft.unit,
                    price = draft.price,
                    checked = true
                )
            },
            createdAt = now,
            archivedAt = now
        )
        lists = lists + receiptList
    }

    return state.copy(lists = lists, fridge = fridge, priceMemory = priceMemory)
}

private fun saveBarcode(
    state: AppState,
    product: BarcodeProduct,
    qty: Double,
    dest: BarcodeDest,
    listId: String?,
    learn: Boolean
): AppState {
    var fridge = state.fridge
    var lists = state.lists
    var priceMemory = state.priceMemory
    val barcodes = if (learn) {
        state.barcodes.filter { it.code != product.code } + product
    } else state.barcodes

    if (product.price > 0) {
        priceMemory = priceMemory + (normalizeName(product.name) to product.price)
    }

    when (dest) {
        BarcodeDest.FRIDGE -> {
            fridge = addToFridge(
                fridge,
                FridgeItem(
                    name = product.name,
                    emoji = product.emoji,
                    category = product.category,
                    qty = qty,
                    unit = product.unit
                )
            )
        }
        BarcodeDest.LIST -> {
            val item = ShopItem(
                name = product.name,
                emoji = product.emoji,
                category = product.category,
                qty = qty,
                unit = product.unit,
                price = product.price,
                checked = false
            )
            val target = lists.firstOrNull { it.id == listId && it.archivedAt == null }
                ?: lists.firstOrNull { it.archivedAt == null }
            lists = if (target != null) {
                lists.map { if (it.id == target.id) it.copy(items = it.items + item) else it }
            } else {
                lists + ShopList(name = "Cumpărături", items = listOf(item))
            }
        }
    }

    return state.copy(
        lists = lists,
        fridge = fridge,
        priceMemory = priceMemory,
        barcodes = barcodes
    )
}
