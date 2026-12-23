package com.gabriel.grocerymealplanner.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.searchAllProducts
import com.gabriel.grocerymealplanner.data.toCatalogProduct
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.Recipe
import com.gabriel.grocerymealplanner.model.RecipeIngredient
import com.gabriel.grocerymealplanner.model.UNITS
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.unitLabel
import com.gabriel.grocerymealplanner.scan.RecipePhotoParser
import com.gabriel.grocerymealplanner.scan.ScanEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Reteta din poza: fotografiezi o reteta scrisa (carte, foaie, ecran) ->
 * OCR local ML Kit -> titlu/ingrediente/pasi -> revizuire editabila ->
 * salvare ca reteta proprie (verificare frigider + lipsuri pe lista, ca celelalte).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipePhotoButton(
    state: AppState,
    onSaveRecipe: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = state.settings.lang
    var scanning by remember { mutableStateOf(false) }
    var parsed by remember { mutableStateOf<RecipePhotoParser.ParsedRecipe?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var savedName by remember { mutableStateOf<String?>(null) }

    val pickPhoto = rememberImagePicker(
        lang = lang,
        title = tr(lang, "📷 Rețetă din poză", "📷 Recipe from photo"),
        explanation = tr(
            lang,
            "Fotografiază o rețetă scrisă (carte, foaie, ecran) sau alege o poză din galerie. Citesc titlul, ingredientele și pașii pe telefonul tău, apoi le verifici tu înainte de salvare.",
            "Photograph a written recipe (book, sheet, screen) or pick a photo from the gallery. I read the title, ingredients and steps on your phone, then you check them before saving."
        )
    ) { uri ->
        scanning = true
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    ScanEngine.scanRecipePhoto(
                        context, uri,
                        state.userProducts.map { it.toCatalogProduct() }
                    )
                }
                if (result.ingredients.isEmpty() && result.steps.isEmpty()) {
                    errorMessage = tr(
                        lang,
                        "Nu am putut citi rețeta din poză. Încearcă o poză mai clară, dreaptă și cu lumină bună, cu tot textul în cadru.",
                        "I could not read the recipe from the photo. Try a clearer, straight photo with good light and all the text in frame."
                    )
                } else {
                    parsed = result
                }
            } catch (e: Exception) {
                errorMessage = tr(
                    lang,
                    "Citirea pozei nu a reușit. Încearcă din nou sau adaugă rețeta manual.",
                    "Reading the photo failed. Try again or add the recipe manually."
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
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text(tr(lang, "Citesc rețeta…", "Reading recipe…"))
        } else {
            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr(lang, "Rețetă din poză", "Recipe from photo"))
        }
    }

    parsed?.let { initial ->
        RecipePhotoReviewDialog(
            initial = initial,
            state = state,
            onDismiss = { parsed = null },
            onSave = { recipe ->
                onSaveRecipe(recipe)
                parsed = null
                savedName = recipe.name
            }
        )
    }

    savedName?.let { name ->
        AlertDialog(
            onDismissRequest = { savedName = null },
            title = { Text(tr(lang, "✅ Rețetă salvată", "✅ Recipe saved")) },
            text = {
                Text(
                    tr(
                        lang,
                        "„$name” e acum în rețetele tale. O poți deschide ca să verifici ingredientele cu frigiderul și să adaugi lipsurile pe lista de cumpărături.",
                        "“$name” is now in your recipes. Open it to check ingredients against your fridge and add missing items to your shopping list."
                    )
                )
            },
            confirmButton = {
                Button(onClick = { savedName = null }) { Text("OK") }
            }
        )
    }

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text(tr(lang, "📷 Rețetă din poză", "📷 Recipe from photo")) },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { errorMessage = null }) {
                    Text(tr(lang, "Am înțeles", "Got it"))
                }
            }
        )
    }
}

private data class PhotoIngredientDraft(
    val id: String = newId(),
    val name: String,
    val qtyText: String,
    val unit: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipePhotoReviewDialog(
    initial: RecipePhotoParser.ParsedRecipe,
    state: AppState,
    onDismiss: () -> Unit,
    onSave: (Recipe) -> Unit
) {
    val lang = state.settings.lang
    var title by remember { mutableStateOf(initial.title) }
    var minutesText by remember { mutableStateOf(initial.minutes.toString()) }
    var servingsText by remember { mutableStateOf(initial.servings.toString()) }
    var stepsText by remember { mutableStateOf(initial.steps.joinToString("\n")) }
    var drafts by remember {
        mutableStateOf(
            initial.ingredients.map {
                PhotoIngredientDraft(name = it.name, qtyText = formatQty(it.qty), unit = it.unit)
            }
        )
    }
    var addQuery by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "📖 Verifică rețeta din poză", "📖 Check the recipe from photo")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    tr(
                        lang,
                        "Verifică și corectează tot — citirea din poză poate greși, mai ales cantitățile. Ingredientele potrivite cu catalogul se verifică automat cu frigiderul.",
                        "Check and fix everything — reading from a photo can go wrong, especially quantities. Ingredients matched to the catalog are checked automatically against your fridge."
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text(tr(lang, "Titlul rețetei", "Recipe title")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minutesText, onValueChange = { minutesText = it },
                        label = { Text(tr(lang, "Minute", "Minutes")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = servingsText, onValueChange = { servingsText = it },
                        label = { Text(tr(lang, "Porții", "Servings")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    tr(lang, "Ingrediente (${drafts.size})", "Ingredients (${drafts.size})"),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(drafts, key = { it.id }) { draft ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = draft.name,
                                        onValueChange = { value ->
                                            drafts = drafts.map {
                                                if (it.id == draft.id) it.copy(name = value) else it
                                            }
                                        },
                                        label = { Text(tr(lang, "Ingredient", "Ingredient")) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { drafts = drafts.filter { it.id != draft.id } },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = tr(lang, "Șterge", "Delete")
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = draft.qtyText,
                                        onValueChange = { value ->
                                            drafts = drafts.map {
                                                if (it.id == draft.id) it.copy(qtyText = value) else it
                                            }
                                        },
                                        label = { Text(tr(lang, "Cantitate", "Quantity")) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal
                                        ),
                                        modifier = Modifier.width(110.dp)
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        items(UNITS, key = { it }) { u ->
                                            FilterChip(
                                                selected = draft.unit == u,
                                                onClick = {
                                                    drafts = drafts.map {
                                                        if (it.id == draft.id) it.copy(unit = u) else it
                                                    }
                                                },
                                                label = { Text(unitLabel(u, lang, false)) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                ProductSearchField(
                    query = addQuery,
                    onQueryChange = { addQuery = it },
                    suggestions = if (addQuery.isBlank()) emptyList()
                    else searchAllProducts(addQuery, state.userProducts).take(6),
                    lang = lang,
                    currency = state.settings.currency,
                    userProducts = state.userProducts,
                    onPick = { product ->
                        drafts = drafts + PhotoIngredientDraft(
                            name = product.name, qtyText = "1", unit = product.unit
                        )
                        addQuery = ""
                    },
                    onCreateOwn = { name ->
                        drafts = drafts + PhotoIngredientDraft(
                            name = name, qtyText = "1", unit = "buc"
                        )
                        addQuery = ""
                    }
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    tr(lang, "Pași de preparare", "Preparation steps"),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    tr(lang, "Câte un pas pe fiecare rând.", "One step per line."),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = stepsText, onValueChange = { stepsText = it },
                    label = { Text(tr(lang, "Pași", "Steps")) },
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            Recipe(
                                id = newId(),
                                name = title.trim(),
                                emoji = "📖",
                                minutes = minutesText.toIntOrNull()?.coerceIn(1, 600) ?: 30,
                                servings = servingsText.toIntOrNull()?.coerceIn(1, 20) ?: 2,
                                difficulty = "Ușor",
                                tags = emptyList(),
                                ingredients = drafts
                                    .filter { it.name.isNotBlank() }
                                    .map {
                                        RecipeIngredient(
                                            name = it.name.trim(),
                                            qty = parseDecimal(it.qtyText) ?: 1.0,
                                            unit = it.unit
                                        )
                                    },
                                steps = stepsText.lines()
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() },
                                own = true
                            )
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr(lang, "Salvează rețeta", "Save recipe"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "Renunță", "Cancel"))
            }
        }
    )
}
