package com.gabriel.grocerymealplanner.ui

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.ShareCode
import com.gabriel.grocerymealplanner.data.ShareImportMode
import com.gabriel.grocerymealplanner.data.SharePayload
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.scan.ScanEngine
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.launch

/** QR generat local (ZXing). Null daca codul e prea lung pentru un QR lizibil. */
private fun qrBitmap(text: String, sizePx: Int = 720): Bitmap? {
    if (text.length > 1800) return null
    return try {
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(
                    x, y,
                    if (matrix.get(x, y)) android.graphics.Color.BLACK
                    else android.graphics.Color.WHITE
                )
            }
        }
        bmp
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.settings.lang
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var includeLists by remember { mutableStateOf(true) }
    var includeFridge by remember { mutableStateOf(true) }
    var includeRecipes by remember { mutableStateOf(true) }
    var exportCode by remember { mutableStateOf<String?>(null) }
    var copied by remember { mutableStateOf(false) }

    var importText by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<SharePayload?>(null) }
    var importMode by remember { mutableStateOf(ShareImportMode.ADD_COPY) }
    var importError by remember { mutableStateOf<String?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var importDone by remember { mutableStateOf(false) }

    val pickQr = rememberImagePicker(
        lang = lang,
        title = tr(lang, "Scanează codul QR", "Scan the QR code"),
        explanation = tr(
            lang,
            "Camera e folosită doar pentru citirea codului QR, pe telefon.",
            "The camera is only used to read the QR code, on your phone."
        )
    ) { uri ->
        scanning = true
        scope.launch {
            val raw = try {
                ScanEngine.scanBarcode(context, uri)
            } catch (e: Exception) {
                null
            }
            scanning = false
            if (raw.isNullOrBlank()) {
                importError = tr(lang, "Nu am găsit un cod QR în poză.", "No QR code found in the photo.")
            } else {
                importText = raw
                val payload = ShareCode.decode(raw)
                if (payload == null || payload.isEmpty) {
                    importError = tr(lang, "Codul QR nu e un cod de partajare valid.", "This QR code is not a valid share code.")
                } else {
                    importError = null
                    preview = payload
                }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(tr(lang, "← Înapoi", "← Back")) }
            Spacer(Modifier.width(4.dp))
            Text(
                tr(lang, "🔗 Partajare prin cod", "🔗 Share by code"),
                style = MaterialTheme.typography.titleLarge
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            tr(
                lang,
                "Trimite listele, frigiderul sau rețetele tale ca un cod, fără cont și fără server. " +
                    "E o copie la moment, nu sincronizare live: modificările de după trimitere nu ajung automat la celălalt telefon.",
                "Send your lists, fridge or recipes as a code, no account and no server. " +
                    "It is a snapshot, not live sync: later changes do not reach the other phone automatically."
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        // ---------- Export ----------
        Text(
            tr(lang, "📤 Trimite", "📤 Send"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = includeLists, onCheckedChange = { includeLists = it })
            Text(
                tr(
                    lang,
                    "Liste de cumpărături (${state.activeLists.size})",
                    "Shopping lists (${state.activeLists.size})"
                )
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = includeFridge, onCheckedChange = { includeFridge = it })
            Text(
                tr(
                    lang,
                    "Frigider / cămară (${state.fridge.size} produse)",
                    "Fridge / pantry (${state.fridge.size} products)"
                )
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = includeRecipes, onCheckedChange = { includeRecipes = it })
            Text(
                tr(
                    lang,
                    "Rețetele mele (${state.ownRecipes.size})",
                    "My recipes (${state.ownRecipes.size})"
                )
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                exportCode = ShareCode.encode(state, includeLists, includeFridge, includeRecipes)
                copied = false
            },
            enabled = includeLists || includeFridge || includeRecipes,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(tr(lang, "Generează codul de partajare", "Generate share code"))
        }

        val code = exportCode
        if (code != null) {
            Spacer(Modifier.height(12.dp))
            val qr = remember(code) { qrBitmap(code) }
            if (qr != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            bitmap = qr.asImageBitmap(),
                            contentDescription = tr(lang, "Cod QR de partajare", "Share QR code"),
                            modifier = Modifier.size(240.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            tr(
                                lang,
                                "Celălalt telefon îl scanează din „Partajare prin cod” → „Scanează QR”.",
                                "The other phone scans it from “Share by code” → “Scan QR”."
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            } else {
                Text(
                    tr(
                        lang,
                        "Codul e prea lung pentru un QR lizibil — trimite-l ca text (butoanele de mai jos).",
                        "The code is too long for a readable QR — send it as text (buttons below)."
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
            }
            OutlinedTextField(
                value = code,
                onValueChange = {},
                readOnly = true,
                label = { Text(tr(lang, "Cod de partajare (${code.length} caractere)", "Share code (${code.length} characters)")) },
                modifier = Modifier.fillMaxWidth().height(110.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        if (copied) tr(lang, "✓ Copiat", "✓ Copied")
                        else tr(lang, "Copiază codul", "Copy code")
                    )
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = {
                        val shareText = tr(
                            lang,
                            "Codul meu de partajare Grocery List & Meal Planner (lipește-l în aplicație, la „Partajare prin cod”):\n$code",
                            "My Grocery List & Meal Planner share code (paste it in the app, under “Share by code”):\n$code"
                        )
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(
                            Intent.createChooser(
                                intent,
                                tr(lang, "Trimite codul prin…", "Send the code via…")
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tr(lang, "Trimite prin…", "Send via…"))
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ---------- Import ----------
        Text(
            tr(lang, "📥 Primește", "📥 Receive"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = importText,
            onValueChange = { importText = it; importError = null; importDone = false },
            label = { Text(tr(lang, "Lipește codul primit aici", "Paste the received code here")) },
            modifier = Modifier.fillMaxWidth().height(110.dp)
        )
        Spacer(Modifier.height(8.dp))
        Row {
            OutlinedButton(
                onClick = { pickQr() },
                enabled = !scanning,
                modifier = Modifier.weight(1f)
            ) {
                if (scanning) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(tr(lang, "📷 Scanează QR", "📷 Scan QR"))
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = {
                    val payload = ShareCode.decode(importText)
                    if (payload == null || payload.isEmpty) {
                        importError = tr(
                            lang,
                            "Cod invalid. Verifică să fi lipit codul complet (începe cu GLMP1:).",
                            "Invalid code. Make sure you pasted the full code (it starts with GLMP1:)."
                        )
                    } else {
                        importError = null
                        preview = payload
                    }
                },
                enabled = importText.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Text(tr(lang, "Verifică codul", "Check code"))
            }
        }
        if (importError != null) {
            Spacer(Modifier.height(8.dp))
            Text(importError!!, color = MaterialTheme.colorScheme.error)
        }
        if (importDone) {
            Spacer(Modifier.height(8.dp))
            Text(
                tr(lang, "✅ Import reușit! Datele sunt în listele/frigiderul/rețetele tale.", "✅ Import done! The data is in your lists/fridge/recipes."),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(28.dp))
    }

    // ---------- Previzualizare import ----------
    val payload = preview
    if (payload != null) {
        AlertDialog(
            onDismissRequest = { preview = null },
            title = { Text(tr(lang, "Previzualizare import", "Import preview")) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (payload.lists.isNotEmpty()) {
                        Text(
                            tr(lang, "🛒 Liste (${payload.lists.size}):", "🛒 Lists (${payload.lists.size}):"),
                            fontWeight = FontWeight.Bold
                        )
                        for (l in payload.lists) {
                            Text("• ${l.name} — ${l.items.size} " + tr(lang, "produse", "items"))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (payload.fridge.isNotEmpty()) {
                        Text(
                            tr(lang, "🧊 Frigider: ${payload.fridge.size} produse", "🧊 Fridge: ${payload.fridge.size} products"),
                            fontWeight = FontWeight.Bold
                        )
                        Text(payload.fridge.take(12).joinToString(", ") { it.name } +
                            if (payload.fridge.size > 12) "…" else "")
                        Spacer(Modifier.height(8.dp))
                    }
                    if (payload.recipes.isNotEmpty()) {
                        Text(
                            tr(lang, "👩‍🍳 Rețete (${payload.recipes.size}):", "👩‍🍳 Recipes (${payload.recipes.size}):"),
                            fontWeight = FontWeight.Bold
                        )
                        for (r in payload.recipes) {
                            Text("• ${r.emoji} ${r.name}")
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(
                        tr(lang, "Cum importăm?", "How should we import?"),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Row {
                        FilterChip(
                            selected = importMode == ShareImportMode.ADD_COPY,
                            onClick = { importMode = ShareImportMode.ADD_COPY },
                            label = { Text(tr(lang, "Adaugă copie", "Add as copy")) }
                        )
                        Spacer(Modifier.width(8.dp))
                        FilterChip(
                            selected = importMode == ShareImportMode.REPLACE,
                            onClick = { importMode = ShareImportMode.REPLACE },
                            label = { Text(tr(lang, "Suprascrie", "Replace")) }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (importMode == ShareImportMode.ADD_COPY) {
                            tr(
                                lang,
                                "Totul se adaugă pe lângă ce ai deja. Nimic nu se pierde.",
                                "Everything is added next to what you already have. Nothing is lost."
                            )
                        } else {
                            tr(
                                lang,
                                "Secțiunile din cod înlocuiesc ce ai acum (listele arhivate rămân).",
                                "Sections in the code replace what you have now (archived lists stay)."
                            )
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdate { current -> ShareCode.applyImport(current, payload, importMode) }
                    preview = null
                    importText = ""
                    importDone = true
                }) {
                    Text(tr(lang, "Importă", "Import"))
                }
            },
            dismissButton = {
                TextButton(onClick = { preview = null }) {
                    Text(tr(lang, "Anulează", "Cancel"))
                }
            }
        )
    }
}
