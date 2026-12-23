package com.gabriel.grocerymealplanner.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.BUILTIN_RECIPES
import com.gabriel.grocerymealplanner.data.RECIPE_TAGS
import com.gabriel.grocerymealplanner.data.searchCatalog
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.Recipe
import com.gabriel.grocerymealplanner.model.RecipeIngredient
import com.gabriel.grocerymealplanner.model.ShopList
import com.gabriel.grocerymealplanner.model.UNITS
import com.gabriel.grocerymealplanner.model.addMissingToList
import com.gabriel.grocerymealplanner.model.formatQty
import com.gabriel.grocerymealplanner.model.missingCount
import com.gabriel.grocerymealplanner.model.newId
import com.gabriel.grocerymealplanner.model.normalizeName
import com.gabriel.grocerymealplanner.model.recipeShareText
import com.gabriel.grocerymealplanner.model.recipeStatus

const val FREE_MAX_OWN_RECIPES = 10

fun allRecipes(state: AppState): List<Recipe> = state.ownRecipes + BUILTIN_RECIPES

// ---------------- Meniuri din ce ai ----------------

@Composable
fun MenusScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit
) {
    val s = strings(state.settings.lang)
    var selected by remember { mutableStateOf<Recipe?>(null) }
    var tagFilter by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }

    val current = selected?.let { sel -> allRecipes(state).firstOrNull { it.id == sel.id } }
    if (current != null) {
        RecipeDetail(
            recipe = current, state = state, onUpdate = onUpdate,
            onBack = { selected = null }
        )
        return
    }

    val recipes = allRecipes(state)
        .filter { tagFilter == null || it.tags.contains(tagFilter) }
        .filter { query.isBlank() || normalizeName(it.name).contains(normalizeName(query)) }
        .sortedWith(
            compareBy<Recipe> { missingCount(it, state.fridge) }
                .thenBy { it.minutes }
        )
    val canCook = recipes.count { missingCount(it, state.fridge) == 0 }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("🍽️ ${s.menus} din ce ai", style = MaterialTheme.typography.headlineMedium)
        Text(
            if (state.fridge.isEmpty())
                "Adaugă ingrediente în Frigider ca să-ți propunem meniuri."
            else "Poți găti acum $canCook rețete cu ce ai acasă.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Caută rețetă") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = tagFilter == null,
                    onClick = { tagFilter = null },
                    label = { Text("Toate") }
                )
            }
            items(RECIPE_TAGS) { tag ->
                FilterChip(
                    selected = tagFilter == tag,
                    onClick = { tagFilter = if (tagFilter == tag) null else tag },
                    label = { Text(tag) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    missing = missingCount(recipe, state.fridge),
                    isFavorite = state.favorites.contains(recipe.id),
                    onClick = { selected = recipe }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ---------------- Retete (toate + proprii) ----------------

@Composable
fun RecipesScreen(
    state: AppState,
    isPremium: Boolean,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onPremiumNeeded: () -> Unit
) {
    val s = strings(state.settings.lang)
    var selected by remember { mutableStateOf<Recipe?>(null) }
    var editing by remember { mutableStateOf<Recipe?>(null) }
    var creating by remember { mutableStateOf(false) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var ownOnly by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val current = selected?.let { sel -> allRecipes(state).firstOrNull { it.id == sel.id } }
    if (current != null) {
        RecipeDetail(
            recipe = current, state = state, onUpdate = onUpdate,
            onBack = { selected = null },
            onEditOwn = if (current.own) {
                { editing = current; selected = null }
            } else null
        )
        return
    }

    if (creating || editing != null) {
        OwnRecipeEditor(
            initial = editing,
            onBack = { creating = false; editing = null },
            onSave = { recipe ->
                onUpdate { st ->
                    if (st.ownRecipes.any { it.id == recipe.id })
                        st.copy(ownRecipes = st.ownRecipes.map { if (it.id == recipe.id) recipe else it })
                    else st.copy(ownRecipes = listOf(recipe) + st.ownRecipes)
                }
                creating = false
                editing = null
            },
            onDelete = editing?.let { toDelete ->
                {
                    onUpdate { st ->
                        st.copy(
                            ownRecipes = st.ownRecipes.filter { it.id != toDelete.id },
                            favorites = st.favorites - toDelete.id
                        )
                    }
                    editing = null
                }
            }
        )
        return
    }

    val recipes = allRecipes(state)
        .filter { !favoritesOnly || state.favorites.contains(it.id) }
        .filter { !ownOnly || it.own }
        .filter { query.isBlank() || normalizeName(it.name).contains(normalizeName(query)) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (!isPremium && state.ownRecipes.size >= FREE_MAX_OWN_RECIPES) onPremiumNeeded()
                else creating = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Adaugă rețeta ta")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            Text("📖 ${s.recipes}", style = MaterialTheme.typography.headlineMedium)
            Text(
                "${BUILTIN_RECIPES.size} rețete incluse + ${state.ownRecipes.size} ale tale. Apasă + ca să adaugi rețeta ta.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Caută rețetă") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text("❤ Favorite") }
                    )
                }
                item {
                    FilterChip(
                        selected = ownOnly,
                        onClick = { ownOnly = !ownOnly },
                        label = { Text("👩‍🍳 Ale mele") }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            if (recipes.isEmpty()) {
                EmptyHint("📖", "Nicio rețetă aici încă.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(recipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            missing = missingCount(recipe, state.fridge),
                            isFavorite = state.favorites.contains(recipe.id),
                            onClick = { selected = recipe }
                        )
                    }
                    item { Spacer(Modifier.height(84.dp)) }
                }
            }
        }
    }
}

@Composable
fun RecipeCard(recipe: Recipe, missing: Int, isFavorite: Boolean, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.animateContentSize()
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(140.dp)) {
                RecipeHeader(
                    emoji = recipe.emoji, seed = recipe.name,
                    photoUri = recipe.photoUri, height = 140
                )
                if (isFavorite) {
                    Icon(
                        Icons.Filled.Favorite, contentDescription = "Favorită",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    )
                }
            }
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        recipe.name, style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (recipe.own) ChipLabel(
                        "A mea",
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "⏱ ${recipe.minutes} min · ${recipe.servings} porții · ${recipe.difficulty}" +
                        if (recipe.tags.isNotEmpty()) " · " + recipe.tags.joinToString(", ") else "",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                when {
                    missing == 0 -> ChipLabel(
                        "✓ Poți găti acum — ai tot!",
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    missing == 1 -> ChipLabel(
                        "Îți lipsește 1 ingredient",
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    else -> ChipLabel(
                        "Îți lipsesc $missing ingrediente",
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ---------------- Detaliu reteta ----------------

@Composable
fun RecipeDetail(
    recipe: Recipe,
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onBack: () -> Unit,
    onEditOwn: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var servings by remember(recipe.id) { mutableStateOf(recipe.servings) }
    var showListPicker by remember { mutableStateOf(false) }
    var verifyMessage by remember { mutableStateOf<String?>(null) }
    val status = recipeStatus(recipe, state.fridge, servings)
    val missing = status.filter { it.isMissing }
    val isFavorite = state.favorites.contains(recipe.id)

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(210.dp)) {
            RecipeHeader(
                emoji = recipe.emoji, seed = recipe.name,
                photoUri = recipe.photoUri, height = 210
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Înapoi", tint = androidx.compose.ui.graphics.Color.White)
            }
            Row(Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                IconButton(onClick = {
                    onUpdate { st ->
                        st.copy(
                            favorites = if (isFavorite) st.favorites - recipe.id
                            else st.favorites + recipe.id
                        )
                    }
                }) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorită",
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, recipe.name)
                        putExtra(Intent.EXTRA_TEXT, recipeShareText(recipe))
                    }
                    context.startActivity(Intent.createChooser(intent, "Partajează rețeta"))
                }) {
                    Icon(Icons.Filled.Share, contentDescription = "Partajează", tint = androidx.compose.ui.graphics.Color.White)
                }
                if (onEditOwn != null) {
                    IconButton(onClick = onEditOwn) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editează", tint = androidx.compose.ui.graphics.Color.White)
                    }
                }
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Text(recipe.name, style = MaterialTheme.typography.headlineMedium)
            Text(
                "⏱ ${recipe.minutes} min · ${recipe.difficulty}" +
                    if (recipe.tags.isNotEmpty()) " · " + recipe.tags.joinToString(", ") else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Porții:", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
                QtyStepper(qty = servings.toDouble(), unit = "porții") { newValue ->
                    servings = newValue.toInt().coerceIn(1, 20)
                }
            }
            Spacer(Modifier.height(14.dp))

            Text("Ingrediente", style = MaterialTheme.typography.titleLarge)
            Text(
                "Comparat cu frigiderul tău:",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            for (st in status) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (st.isMissing) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (st.isMissing) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(st.ingredient.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (st.isMissing)
                                    "Ai ${formatQty(st.haveQty)} ${st.ingredient.unit}, îți mai trebuie ${formatQty(st.missingQty)} ${st.ingredient.unit}"
                                else "Ai suficient (${formatQty(st.haveQty)} ${st.ingredient.unit})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${formatQty(st.neededQty)} ${st.ingredient.unit}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            if (missing.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "🎉 Ai tot ce îți trebuie. Poftă bună!",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Button(
                    onClick = {
                        verifyMessage =
                            "Îți lipsesc ${missing.size} ingrediente: " +
                                missing.joinToString(", ") {
                                    "${it.ingredient.name} (${formatQty(it.missingQty)} ${it.ingredient.unit})"
                                }
                        showListPicker = true
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.ShoppingCart, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Verifică ce am și adaugă lipsurile în listă")
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Pași de preparare", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            recipe.steps.forEachIndexed { index, step ->
                Row(Modifier.padding(bottom = 10.dp)) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${index + 1}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(step, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }

    if (showListPicker) {
        AlertDialog(
            onDismissRequest = { showListPicker = false },
            title = { Text("Adaugă lipsurile în lista:") },
            text = {
                Column {
                    if (verifyMessage != null) {
                        Text(verifyMessage!!)
                        Spacer(Modifier.height(12.dp))
                    }
                    if (state.activeLists.isEmpty()) {
                        Text("Nu ai nicio listă activă. Creează una din tabul Liste.")
                    }
                    for (list in state.activeLists) {
                        OutlinedButton(
                            onClick = {
                                onUpdate { st -> addMissingToList(st, list.id, missing) }
                                showListPicker = false
                                verifyMessage = "Adăugat în „${list.name}” ✓"
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) { Text("🛒 ${list.name}") }
                    }
                    OutlinedButton(
                        onClick = {
                            val newList = ShopList(name = "Pentru ${recipe.name}")
                            onUpdate { st ->
                                addMissingToList(
                                    st.copy(lists = st.lists + newList),
                                    newList.id, missing
                                )
                            }
                            showListPicker = false
                            verifyMessage = "Listă nouă creată cu lipsurile ✓"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("+ Listă nouă pentru rețetă") }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showListPicker = false }) { Text("Închide") }
            }
        )
    }

    if (verifyMessage != null && !showListPicker) {
        AlertDialog(
            onDismissRequest = { verifyMessage = null },
            title = { Text("Verificare frigider") },
            text = { Text(verifyMessage!!) },
            confirmButton = {
                Button(onClick = { verifyMessage = null }) { Text("OK") }
            }
        )
    }
}

// ---------------- Editor reteta proprie ----------------

private data class IngredientDraft(
    val id: String = newId(),
    var name: String = "",
    var qtyText: String = "1",
    var unit: String = "buc"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnRecipeEditor(
    initial: Recipe?,
    onBack: () -> Unit,
    onSave: (Recipe) -> Unit,
    onDelete: (() -> Unit)?
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var emoji by remember { mutableStateOf(initial?.emoji ?: "🍽️") }
    var minutesText by remember { mutableStateOf((initial?.minutes ?: 30).toString()) }
    var servingsText by remember { mutableStateOf((initial?.servings ?: 2).toString()) }
    var stepsText by remember { mutableStateOf(initial?.steps?.joinToString("\n") ?: "") }
    var photoUri by remember { mutableStateOf(initial?.photoUri) }
    var ingredients by remember {
        mutableStateOf(
            initial?.ingredients?.map {
                IngredientDraft(name = it.name, qtyText = formatQty(it.qty), unit = it.unit)
            } ?: listOf(IngredientDraft())
        )
    }
    var ingredientQuery by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Unele surse nu permit permisiune persistenta; poza ramane vizibila in sesiune.
            }
            photoUri = uri.toString()
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Înapoi")
            }
            Text(
                if (initial == null) "Rețeta mea nouă" else "Editează rețeta",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(24.dp))
            ) {
                RecipeHeader(emoji = emoji, seed = name.ifEmpty { "reteta" }, photoUri = photoUri, height = 150)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.PhotoLibrary, null)
                Spacer(Modifier.width(8.dp))
                Text(if (photoUri == null) "Adaugă poză din galerie" else "Schimbă poza")
            }
            if (photoUri != null) {
                TextButton(onClick = { photoUri = null }) { Text("Elimină poza") }
            }
            Spacer(Modifier.height(8.dp))
            Text("Emoji rețetă", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("🍽️", "🍲", "🍝", "🍗", "🥗", "🍰", "🥞", "🍕", "🍔", "🌯", "🍜", "🧆")) { e ->
                    FilterChip(selected = emoji == e, onClick = { emoji = e }, label = { Text(e) })
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Numele rețetei") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = minutesText, onValueChange = { minutesText = it },
                    label = { Text("Minute") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = servingsText, onValueChange = { servingsText = it },
                    label = { Text("Porții") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text("Ingrediente", style = MaterialTheme.typography.titleLarge)
            Text(
                "Alege din catalog sau scrie liber. Numele din catalog se potrivesc automat cu frigiderul.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = ingredientQuery, onValueChange = { ingredientQuery = it },
                label = { Text("Caută ingredient în catalog") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(searchCatalog(ingredientQuery).take(20), key = { it.name }) { product ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            ingredients = ingredients + IngredientDraft(
                                name = product.name, qtyText = "1", unit = product.unit
                            )
                        },
                        label = { Text("${product.emoji} ${product.name}") }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            for (draft in ingredients) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = draft.name,
                                onValueChange = { newName ->
                                    ingredients = ingredients.map {
                                        if (it.id == draft.id) it.copy(name = newName) else it
                                    }
                                },
                                label = { Text("Ingredient") }, singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                ingredients = ingredients.filter { it.id != draft.id }
                            }) {
                                Icon(
                                    Icons.Filled.Delete, contentDescription = "Șterge ingredient",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draft.qtyText,
                                onValueChange = { newQty ->
                                    ingredients = ingredients.map {
                                        if (it.id == draft.id) it.copy(qtyText = newQty) else it
                                    }
                                },
                                label = { Text("Cantitate") }, singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.width(120.dp)
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(UNITS) { u ->
                                    FilterChip(
                                        selected = draft.unit == u,
                                        onClick = {
                                            ingredients = ingredients.map {
                                                if (it.id == draft.id) it.copy(unit = u) else it
                                            }
                                        },
                                        label = { Text(u) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { ingredients = ingredients + IngredientDraft() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, null)
                Spacer(Modifier.width(6.dp))
                Text("Adaugă ingredient")
            }
            Spacer(Modifier.height(16.dp))
            Text("Pași de preparare", style = MaterialTheme.typography.titleLarge)
            Text(
                "Câte un pas pe fiecare rând.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = stepsText, onValueChange = { stepsText = it },
                label = { Text("Pași") },
                modifier = Modifier.fillMaxWidth().height(150.dp)
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            Recipe(
                                id = initial?.id ?: newId(),
                                name = name.trim(),
                                emoji = emoji,
                                minutes = minutesText.toIntOrNull() ?: 30,
                                servings = servingsText.toIntOrNull()?.coerceIn(1, 20) ?: 2,
                                difficulty = initial?.difficulty ?: "Ușor",
                                tags = initial?.tags ?: emptyList(),
                                ingredients = ingredients
                                    .filter { it.name.isNotBlank() }
                                    .map {
                                        RecipeIngredient(
                                            name = it.name.trim(),
                                            qty = parseDecimal(it.qtyText) ?: 1.0,
                                            unit = it.unit
                                        )
                                    },
                                steps = stepsText.lines().map { it.trim() }.filter { it.isNotEmpty() },
                                own = true,
                                photoUri = photoUri
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Salvează rețeta") }
            if (onDelete != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text("Șterge rețeta", color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
