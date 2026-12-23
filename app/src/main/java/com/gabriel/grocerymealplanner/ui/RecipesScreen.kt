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
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gabriel.grocerymealplanner.data.BUILTIN_RECIPES
import com.gabriel.grocerymealplanner.data.BUILTIN_RECIPES_EXTRA
import com.gabriel.grocerymealplanner.data.RECIPE_TAGS
import com.gabriel.grocerymealplanner.data.findProduct
import com.gabriel.grocerymealplanner.data.searchAllProducts
import com.gabriel.grocerymealplanner.data.toCatalogProduct
import com.gabriel.grocerymealplanner.data.userProductPhoto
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
import com.gabriel.grocerymealplanner.model.NutritionTotals
import com.gabriel.grocerymealplanner.model.dayNutrition
import com.gabriel.grocerymealplanner.model.generateDayMenu
import com.gabriel.grocerymealplanner.model.recipeNutrition
import com.gabriel.grocerymealplanner.model.recipeStatus
import com.gabriel.grocerymealplanner.model.unitLabel
import com.gabriel.grocerymealplanner.scan.ScanEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val FREE_MAX_OWN_RECIPES = 10

fun allRecipes(state: AppState): List<Recipe> =
    state.ownRecipes + BUILTIN_RECIPES + BUILTIN_RECIPES_EXTRA

// ---------------- Meniuri din ce ai ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenusScreen(
    state: AppState,
    onUpdate: ((AppState) -> AppState) -> Unit
) {
    val s = strings(state.settings.lang)
    val lang = state.settings.lang
    var selected by remember { mutableStateOf<Recipe?>(null) }
    var tagFilter by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var nutritionFilter by remember { mutableStateOf(NutritionFilter()) }
    var generatedToday by remember { mutableStateOf<List<Recipe>?>(null) }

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
        .filter {
            !nutritionFilter.isActive || nutritionFilter.matches(
                recipeNutrition(it, it.servings, state.userProducts).perServing(it.servings)
            )
        }
        .filter {
            query.isBlank() ||
                normalizeName(it.name).contains(normalizeName(query)) ||
                normalizeName(recipeDisplayName(it, lang)).contains(normalizeName(query))
        }
        .sortedWith(
            compareBy<Recipe> { missingCount(it, state.fridge) }
                .thenBy { it.minutes }
        )
    val canCook = recipes.count { missingCount(it, state.fridge) == 0 }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("🍽️ ${s.menus} " + tr(lang, "din ce ai", "from what you have"), style = MaterialTheme.typography.headlineMedium)
        Text(
            if (state.fridge.isEmpty())
                tr(lang, "Adaugă ingrediente în Frigider ca să-ți propunem meniuri.", "Add ingredients in Fridge so we can suggest meals.")
            else tr(lang, "Poți găti acum $canCook rețete cu ce ai acasă.", "You can cook $canCook recipes now with what you have at home."),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text(tr(lang, "Caută rețetă", "Search recipe")) },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = tagFilter == null,
                    onClick = { tagFilter = null },
                    label = { Text(tr(lang, "Toate", "All")) }
                )
            }
            items(RECIPE_TAGS, key = { it }) { tag ->
                FilterChip(
                    selected = tagFilter == tag,
                    onClick = { tagFilter = if (tagFilter == tag) null else tag },
                    label = { Text(tagLabel(tag, lang)) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        NutritionFilterRow(
            filter = nutritionFilter, lang = lang,
            onChange = { nutritionFilter = it }
        )
        Spacer(Modifier.height(10.dp))
        TargetsCard(state = state, onUpdate = onUpdate)
        if (state.settings.targets.isSet) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    generatedToday = generateDayMenu(
                        recipes = allRecipes(state),
                        fridge = state.fridge,
                        targets = state.settings.targets,
                        userProducts = state.userProducts,
                        meals = 3
                    )
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(tr(lang, "🎯 Generează meniul de azi după ținte", "🎯 Generate today's menu by targets"))
            }
            generatedToday?.let { today ->
                Spacer(Modifier.height(8.dp))
                if (today.isEmpty()) {
                    Text(
                        tr(lang, "Nu am găsit rețete potrivite pentru țintele tale.", "I found no suitable recipes for your targets."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                tr(lang, "Meniul de azi (estimare)", "Today's menu (estimate)"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            for (recipe in today) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().clickable { selected = recipe }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        "${recipe.emoji} ${recipeDisplayName(recipe, lang)}",
                                        modifier = Modifier.weight(1f)
                                    )
                                    val per = recipeNutrition(recipe, recipe.servings, state.userProducts)
                                        .perServing(recipe.servings)
                                    Text(
                                        "${per.kcal.toInt()} kcal · ${formatQty(kotlin.math.round(per.protein * 10) / 10)} g " +
                                            tr(lang, "proteine", "protein"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            DayTargetsProgress(
                                total = dayNutrition(today, state.userProducts),
                                targets = state.settings.targets,
                                lang = lang
                            )
                            TextButton(onClick = { generatedToday = null }) {
                                Text(tr(lang, "Ascunde meniul", "Hide menu"))
                            }
                        }
                    }
                }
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
                    lang = lang,
                    nutrition = recipeNutrition(recipe, recipe.servings, state.userProducts)
                        .perServing(recipe.servings),
                    onClick = { selected = recipe }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ---------------- Retete (toate + proprii) ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    state: AppState,
    isPremium: Boolean,
    onUpdate: ((AppState) -> AppState) -> Unit,
    onPremiumNeeded: () -> Unit
) {
    val s = strings(state.settings.lang)
    val lang = state.settings.lang
    var selected by remember { mutableStateOf<Recipe?>(null) }
    var editing by remember { mutableStateOf<Recipe?>(null) }
    var creating by remember { mutableStateOf(false) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var ownOnly by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var nutritionFilter by remember { mutableStateOf(NutritionFilter()) }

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
            state = state,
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
        .filter {
            !nutritionFilter.isActive || nutritionFilter.matches(
                recipeNutrition(it, it.servings, state.userProducts).perServing(it.servings)
            )
        }
        .filter {
            query.isBlank() ||
                normalizeName(it.name).contains(normalizeName(query)) ||
                normalizeName(recipeDisplayName(it, lang)).contains(normalizeName(query))
        }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (!isPremium && state.ownRecipes.size >= FREE_MAX_OWN_RECIPES) onPremiumNeeded()
                else creating = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = tr(lang, "Adaugă rețeta ta", "Add your recipe"))
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            Text("📖 ${s.recipes}", style = MaterialTheme.typography.headlineMedium)
            Text(
                tr(lang, "${BUILTIN_RECIPES.size + BUILTIN_RECIPES_EXTRA.size} rețete incluse + ${state.ownRecipes.size} ale tale. Apasă + ca să adaugi rețeta ta sau fotografiază una.", "${BUILTIN_RECIPES.size + BUILTIN_RECIPES_EXTRA.size} included recipes + ${state.ownRecipes.size} of yours. Tap + to add your recipe or photograph one."),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text(tr(lang, "Caută rețetă", "Search recipe")) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text(tr(lang, "❤ Favorite", "❤ Favourites")) }
                    )
                }
                item {
                    FilterChip(
                        selected = ownOnly,
                        onClick = { ownOnly = !ownOnly },
                        label = { Text(tr(lang, "👩‍🍳 Ale mele", "👩‍🍳 Mine")) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            NutritionFilterRow(
                filter = nutritionFilter, lang = lang,
                onChange = { nutritionFilter = it }
            )
            Spacer(Modifier.height(8.dp))
            RecipePhotoButton(
                state = state,
                onSaveRecipe = { recipe ->
                    if (!isPremium && state.ownRecipes.size >= FREE_MAX_OWN_RECIPES) {
                        onPremiumNeeded()
                    } else {
                        onUpdate { st ->
                            st.copy(ownRecipes = listOf(recipe) + st.ownRecipes)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            )
            Spacer(Modifier.height(10.dp))
            if (recipes.isEmpty()) {
                EmptyHint("📖", tr(lang, "Nicio rețetă aici încă.", "No recipe here yet."))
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
                            lang = lang,
                            nutrition = recipeNutrition(recipe, recipe.servings, state.userProducts)
                                .perServing(recipe.servings),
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
fun RecipeCard(
    recipe: Recipe,
    missing: Int,
    isFavorite: Boolean,
    lang: String = "RO",
    nutrition: NutritionTotals? = null,
    onClick: () -> Unit
) {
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
                        Icons.Filled.Favorite, contentDescription = tr(lang, "Favorită", "Favourite"),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    )
                }
            }
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        recipeDisplayName(recipe, lang),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (recipe.own) ChipLabel(
                        tr(lang, "A mea", "Mine"),
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "⏱ ${recipe.minutes} min · ${recipe.servings} " +
                        tr(lang, "porții", "servings") +
                        " · ${recipeDisplayDifficulty(recipe, lang)}" +
                        if (recipe.tags.isNotEmpty())
                            " · " + recipe.tags.joinToString(", ") { tagLabel(it, lang) }
                        else "",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (nutrition != null && nutrition.kcal > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "🔥 ${nutrition.kcal.toInt()} kcal · " +
                            tr(lang, "proteine", "protein") +
                            " ${formatQty(kotlin.math.round(nutrition.protein * 10) / 10)} g " +
                            tr(lang, "/ porție (estimare)", "/ serving (estimate)"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(8.dp))
                when {
                    missing == 0 -> ChipLabel(
                        tr(lang, "✓ Poți găti acum — ai tot!", "✓ You can cook now — you have everything!"),
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    missing == 1 -> ChipLabel(
                        tr(lang, "Îți lipsește 1 ingredient", "You are missing 1 ingredient"),
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    else -> ChipLabel(
                        tr(lang, "Îți lipsesc $missing ingrediente", "You are missing $missing ingredients"),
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
    val lang = state.settings.lang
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
                Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "Înapoi", "Back"), tint = Color.White)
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
                        contentDescription = tr(lang, "Favorită", "Favourite"),
                        tint = Color.White
                    )
                }
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, recipeDisplayName(recipe, lang))
                        putExtra(Intent.EXTRA_TEXT, recipeShareText(recipe, lang))
                    }
                    context.startActivity(Intent.createChooser(intent, tr(lang, "Partajează rețeta", "Share recipe")))
                }) {
                    Icon(Icons.Filled.Share, contentDescription = tr(lang, "Partajează", "Share"), tint = Color.White)
                }
                if (onEditOwn != null) {
                    IconButton(onClick = onEditOwn) {
                        Icon(Icons.Filled.Edit, contentDescription = tr(lang, "Editează", "Edit"), tint = Color.White)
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
            Text(recipeDisplayName(recipe, lang), style = MaterialTheme.typography.headlineMedium)
            Text(
                "⏱ ${recipe.minutes} min · ${recipeDisplayDifficulty(recipe, lang)}" +
                    if (recipe.tags.isNotEmpty())
                        " · " + recipe.tags.joinToString(", ") { tagLabel(it, lang) }
                    else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr(lang, "Porții:", "Servings:"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
                QtyStepper(
                    qty = servings.toDouble(), unit = "porții", lang = lang,
                    onChange = { newValue -> servings = newValue.toInt().coerceIn(1, 20) }
                )
            }
            Spacer(Modifier.height(14.dp))

            Text(tr(lang, "Ingrediente", "Ingredients"), style = MaterialTheme.typography.titleLarge)
            Text(
                tr(lang, "Comparat cu frigiderul tău:", "Compared with your fridge:"),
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
                        val ingProduct = findProduct(st.ingredient.name, state.userProducts)
                        ProductTile(
                            emoji = ingProduct?.emoji ?: "🥦",
                            seed = st.ingredient.name,
                            photoUri = userProductPhoto(st.ingredient.name, state.userProducts),
                            size = 40
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                ingredientDisplayName(recipe, st.ingredient.name, lang),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (st.isMissing)
                                    tr(
                                        lang,
                                        "Ai ${formatQty(st.haveQty)} ${unitLabel(st.ingredient.unit, lang, false)}, îți mai trebuie ${formatQty(st.missingQty)} ${unitLabel(st.ingredient.unit, lang, false)}",
                                        "You have ${formatQty(st.haveQty)} ${unitLabel(st.ingredient.unit, lang, false)}, you still need ${formatQty(st.missingQty)} ${unitLabel(st.ingredient.unit, lang, false)}"
                                    )
                                else tr(
                                    lang,
                                    "Ai suficient (${formatQty(st.haveQty)} ${unitLabel(st.ingredient.unit, lang, false)})",
                                    "You have enough (${formatQty(st.haveQty)} ${unitLabel(st.ingredient.unit, lang, false)})"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${formatQty(st.neededQty)} ${unitLabel(st.ingredient.unit, lang, false)}",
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
                        tr(lang, "🎉 Ai tot ce îți trebuie. Poftă bună!", "🎉 You have everything you need. Enjoy!"),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Button(
                    onClick = {
                        verifyMessage =
                            tr(
                                lang,
                                "Îți lipsesc ${missing.size} ingrediente: ",
                                "You are missing ${missing.size} ingredients: "
                            ) + missing.joinToString(", ") {
                                "${ingredientDisplayName(recipe, it.ingredient.name, lang)} " +
                                    "(${formatQty(it.missingQty)} ${unitLabel(it.ingredient.unit, lang, false)})"
                            }
                        showListPicker = true
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.ShoppingCart, null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "Verifică ce am și adaugă lipsurile în listă", "Check what I have and add missing items to a list"))
                }
            }

            Spacer(Modifier.height(18.dp))
            NutritionSection(
                recipe = recipe,
                servings = servings,
                state = state,
                lang = lang
            )

            Spacer(Modifier.height(18.dp))
            Text(
                tr(lang, "Pași de preparare", "Preparation steps"),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(8.dp))
            recipeDisplaySteps(recipe, lang).forEachIndexed { index, step ->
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
            title = { Text(tr(lang, "Adaugă lipsurile în lista:", "Add missing items to list:")) },
            text = {
                Column {
                    if (verifyMessage != null) {
                        Text(verifyMessage!!)
                        Spacer(Modifier.height(12.dp))
                    }
                    if (state.activeLists.isEmpty()) {
                        Text(tr(lang, "Nu ai nicio listă activă. Creează una din tabul Liste.", "You have no active list. Create one in the Lists tab."))
                    }
                    for (list in state.activeLists) {
                        OutlinedButton(
                            onClick = {
                                onUpdate { st -> addMissingToList(st, list.id, missing) }
                                showListPicker = false
                                verifyMessage = tr(lang, "Adăugat în „${list.name}” ✓", "Added to “${list.name}” ✓")
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) { Text("🛒 ${list.name}") }
                    }
                    OutlinedButton(
                        onClick = {
                            val newList = ShopList(name = tr(lang, "Pentru ${recipe.name}", "For ${recipeDisplayName(recipe, lang)}"))
                            onUpdate { st ->
                                addMissingToList(
                                    st.copy(lists = st.lists + newList),
                                    newList.id, missing
                                )
                            }
                            showListPicker = false
                            verifyMessage = tr(lang, "Listă nouă creată cu lipsurile ✓", "New list created with the missing items ✓")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tr(lang, "+ Listă nouă pentru rețetă", "+ New list for this recipe")) }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showListPicker = false }) { Text(tr(lang, "Închide", "Close")) }
            }
        )
    }

    if (verifyMessage != null && !showListPicker) {
        AlertDialog(
            onDismissRequest = { verifyMessage = null },
            title = { Text(tr(lang, "Verificare frigider", "Fridge check")) },
            text = { Text(verifyMessage!!) },
            confirmButton = {
                Button(onClick = { verifyMessage = null }) { Text("OK") }
            }
        )
    }
}


/** Nutritie estimata: per portie + total reteta, tabel si bara proteine/carbo/grasimi. */
@Composable
fun NutritionSection(recipe: Recipe, servings: Int, state: AppState, lang: String) {
    val total = recipeNutrition(recipe, servings, state.userProducts)
    val perServing = total.perServing(servings)
    Text(
        tr(lang, "Nutriție (estimare)", "Nutrition (estimate)"),
        style = MaterialTheme.typography.titleLarge
    )
    Spacer(Modifier.height(4.dp))
    if (total.kcal <= 0) {
        Text(
            tr(
                lang,
                "Nu avem valori nutriționale pentru ingredientele acestei rețete. Poți adăuga kcal/proteine manual la rețetele tale.",
                "We have no nutrition values for this recipe's ingredients. You can add kcal/protein manually to your own recipes."
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    Text(
        tr(
            lang,
            "Valori aproximative, calculate din ingrediente. Nu înlocuiesc eticheta produsului.",
            "Approximate values, calculated from the ingredients. They do not replace the product label."
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
    if (!total.isComplete && total.totalIngredients > 0) {
        Text(
            tr(
                lang,
                "Calculat pentru ${total.knownIngredients}/${total.totalIngredients} ingrediente cu valori cunoscute.",
                "Calculated for ${total.knownIngredients}/${total.totalIngredients} ingredients with known values."
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
    Spacer(Modifier.height(8.dp))
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row {
                Column(Modifier.weight(1f)) {
                    Text(
                        "🔥 ${perServing.kcal.toInt()} kcal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        tr(lang, "per porție", "per serving"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${total.kcal.toInt()} kcal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        tr(lang, "total rețetă ($servings porții)", "whole recipe ($servings servings)"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            val macroKcal = perServing.protein * 4 + perServing.carbs * 4 + perServing.fat * 9
            if (macroKcal > 0) {
                MacroBar(
                    label = tr(lang, "Proteine", "Protein"),
                    grams = perServing.protein,
                    fraction = (perServing.protein * 4 / macroKcal).toFloat(),
                    color = MaterialTheme.colorScheme.primary
                )
                MacroBar(
                    label = tr(lang, "Carbohidrați", "Carbs"),
                    grams = perServing.carbs,
                    fraction = (perServing.carbs * 4 / macroKcal).toFloat(),
                    color = MaterialTheme.colorScheme.secondary
                )
                MacroBar(
                    label = tr(lang, "Grăsimi", "Fat"),
                    grams = perServing.fat,
                    fraction = (perServing.fat * 9 / macroKcal).toFloat(),
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(8.dp))
            }
            NutritionRow(tr(lang, "Proteine", "Protein"), perServing.protein, total.protein)
            NutritionRow(tr(lang, "Carbohidrați", "Carbs"), perServing.carbs, total.carbs)
            NutritionRow(tr(lang, "Grăsimi", "Fat"), perServing.fat, total.fat)
            if (total.fiber > 0) NutritionRow(tr(lang, "Fibre", "Fiber"), perServing.fiber, total.fiber)
            if (total.sugar > 0) NutritionRow(tr(lang, "Zahăr", "Sugar"), perServing.sugar, total.sugar)
            if (total.salt > 0) NutritionRow(tr(lang, "Sare", "Salt"), perServing.salt, total.salt)
        }
    }
}

@Composable
private fun MacroBar(label: String, grams: Double, fraction: Float, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.width(110.dp), style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(50)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "${formatQty(kotlin.math.round(grams * 10) / 10)} g",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun NutritionRow(label: String, perServing: Double, total: Double) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, modifier = Modifier.weight(1f))
        Text(
            "${formatQty(kotlin.math.round(perServing * 10) / 10)} g",
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(16.dp))
        Text(
            "${formatQty(kotlin.math.round(total * 10) / 10)} g",
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
    state: AppState,
    onBack: () -> Unit,
    onSave: (Recipe) -> Unit,
    onDelete: (() -> Unit)?
) {
    val context = LocalContext.current
    val lang = state.settings.lang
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
    var manualKcalText by remember {
        mutableStateOf(initial?.manualKcalPerServing?.let { formatQty(it) } ?: "")
    }
    var manualProteinText by remember {
        mutableStateOf(initial?.manualProteinPerServing?.let { formatQty(it) } ?: "")
    }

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

    // Extragere reteta din poza, direct din editor: OCR local -> completeaza
    // numele, ingredientele si pasii. Poza de ilustratie de mai sus NU extrage
    // nimic singura; butonul acesta face extragerea, cu eroare vizibila la esec.
    val scope = rememberCoroutineScope()
    var extracting by remember { mutableStateOf(false) }
    var extractError by remember { mutableStateOf<String?>(null) }
    var extractInfo by remember { mutableStateOf<String?>(null) }
    val extractPicker = rememberImagePicker(
        lang = lang,
        title = tr(lang, "📷 Extrage rețeta din poză", "📷 Extract recipe from photo"),
        explanation = tr(
            lang,
            "Fotografiază o rețetă scrisă (carte, foaie, ecran) sau alege o poză din galerie. Citesc titlul, ingredientele și pașii și completez formularul; tu verifici și salvezi.",
            "Photograph a written recipe (book, sheet, screen) or pick a photo from the gallery. I read the title, ingredients and steps and fill in the form; you check and save."
        )
    ) { uri ->
        photoUri = uri.toString()
        extracting = true
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    ScanEngine.scanRecipePhoto(
                        context, uri,
                        state.userProducts.map { it.toCatalogProduct() }
                    )
                }
                if (result.ingredients.isEmpty() && result.steps.isEmpty()) {
                    extractError = tr(
                        lang,
                        "Nu am găsit text de rețetă în poză. Încearcă o poză mai clară, dreaptă, cu lumină bună și tot textul în cadru — sau completează manual.",
                        "I found no recipe text in the photo. Try a clearer, straight photo with good light and all the text in frame — or fill it in manually."
                    )
                } else {
                    if (result.title.isNotBlank()) name = result.title
                    minutesText = result.minutes.toString()
                    servingsText = result.servings.toString()
                    if (result.ingredients.isNotEmpty()) {
                        ingredients = result.ingredients.map {
                            IngredientDraft(name = it.name, qtyText = formatQty(it.qty), unit = it.unit)
                        }
                    }
                    if (result.steps.isNotEmpty()) {
                        stepsText = result.steps.joinToString("\n")
                    }
                    extractInfo = tr(
                        lang,
                        "Am extras ${result.ingredients.size} ingrediente și ${result.steps.size} pași din poză. Verifică-le mai jos, corectează ce e greșit, apoi apasă Salvează. După salvare, deschide rețeta ca să adaugi lipsurile pe lista de cumpărături.",
                        "I extracted ${result.ingredients.size} ingredients and ${result.steps.size} steps from the photo. Check them below, fix anything wrong, then tap Save. After saving, open the recipe to add missing items to your shopping list."
                    )
                }
            } catch (e: Exception) {
                extractError = tr(
                    lang,
                    "Citirea pozei nu a reușit (${e.message ?: "eroare necunoscută"}). Încearcă din nou sau completează rețeta manual.",
                    "Reading the photo failed (${e.message ?: "unknown error"}). Try again or fill in the recipe manually."
                )
            } finally {
                extracting = false
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = tr(lang, "Înapoi", "Back"))
            }
            Text(
                if (initial == null) tr(lang, "Rețeta mea nouă", "My new recipe") else tr(lang, "Editează rețeta", "Edit recipe"),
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
                Text(if (photoUri == null) tr(lang, "Adaugă poză din galerie", "Add photo from gallery") else tr(lang, "Schimbă poza", "Change photo"))
            }
            if (photoUri != null) {
                TextButton(onClick = { photoUri = null }) { Text(tr(lang, "Elimină poza", "Remove photo")) }
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = { extractPicker() },
                enabled = !extracting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (extracting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "Citesc rețeta din poză…", "Reading recipe from photo…"))
                } else {
                    Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "Extrage rețeta din poză", "Extract recipe from photo"))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                tr(
                    lang,
                    "Poza de ilustrație nu completează singură rețeta. Butonul verde fotografiază/alege rețeta scrisă și completează automat numele, ingredientele și pașii.",
                    "The illustration photo does not fill in the recipe by itself. The green button photographs/picks the written recipe and fills in the name, ingredients and steps automatically."
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Text(tr(lang, "Emoji rețetă", "Recipe emoji"), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("🍽️", "🍲", "🍝", "🍗", "🥗", "🍰", "🥞", "🍕", "🍔", "🌯", "🍜", "🧆")) { e ->
                    FilterChip(selected = emoji == e, onClick = { emoji = e }, label = { Text(e) })
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text(tr(lang, "Numele rețetei", "Recipe name")) }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = minutesText, onValueChange = { minutesText = it },
                    label = { Text(tr(lang, "Minute", "Minutes")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = servingsText, onValueChange = { servingsText = it },
                    label = { Text(tr(lang, "Porții", "Servings")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(tr(lang, "Ingrediente", "Ingredients"), style = MaterialTheme.typography.titleLarge)
            Text(
                tr(lang, "Alege din catalog (inclusiv produsele tale) sau scrie liber. Numele din catalog se potrivesc automat cu frigiderul și au nutriție calculată automat.", "Pick from the catalog (including your products) or type freely. Catalog names match your fridge automatically and get nutrition calculated automatically."),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = ingredientQuery, onValueChange = { ingredientQuery = it },
                label = { Text(tr(lang, "Caută ingredient în catalog", "Search ingredient in catalog")) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(searchAllProducts(ingredientQuery, state.userProducts).take(20), key = { it.name }) { product ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            ingredients = ingredients + IngredientDraft(
                                name = product.name, qtyText = "1", unit = product.unit
                            )
                        },
                        label = { Text("${product.emoji} ${product.displayName(lang)}") }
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
                                label = { Text(tr(lang, "Ingredient", "Ingredient")) }, singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                ingredients = ingredients.filter { it.id != draft.id }
                            }) {
                                Icon(
                                    Icons.Filled.Delete, contentDescription = tr(lang, "Șterge ingredient", "Delete ingredient"),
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
                                label = { Text(tr(lang, "Cantitate", "Quantity")) }, singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.width(120.dp)
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(UNITS, key = { it }) { u ->
                                    FilterChip(
                                        selected = draft.unit == u,
                                        onClick = {
                                            ingredients = ingredients.map {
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
            OutlinedButton(
                onClick = { ingredients = ingredients + IngredientDraft() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Add, null)
                Spacer(Modifier.width(6.dp))
                Text(tr(lang, "Adaugă ingredient", "Add ingredient"))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                tr(lang, "Nutriție manuală (opțional)", "Manual nutrition (optional)"),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                tr(
                    lang,
                    "Dacă ingredientele sunt din catalog, kcal și proteinele se calculează automat. Completează aici doar dacă vrei valori proprii per porție.",
                    "If the ingredients are from the catalog, kcal and protein are calculated automatically. Fill these in only if you want your own per-serving values."
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = manualKcalText, onValueChange = { manualKcalText = it },
                    label = { Text(tr(lang, "kcal / porție", "kcal / serving")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = manualProteinText, onValueChange = { manualProteinText = it },
                    label = { Text(tr(lang, "Proteine g / porție", "Protein g / serving")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(tr(lang, "Pași de preparare", "Preparation steps"), style = MaterialTheme.typography.titleLarge)
            Text(
                tr(lang, "Câte un pas pe fiecare rând.", "One step per line."),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = stepsText, onValueChange = { stepsText = it },
                label = { Text(tr(lang, "Pași", "Steps")) },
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
                                photoUri = photoUri,
                                manualKcalPerServing = parseDecimal(manualKcalText),
                                manualProteinPerServing = parseDecimal(manualProteinText)
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text(tr(lang, "Salvează rețeta", "Save recipe")) }
            if (onDelete != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Șterge rețeta", "Delete recipe"), color = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    extractInfo?.let { msg ->
        AlertDialog(
            onDismissRequest = { extractInfo = null },
            title = { Text(tr(lang, "✅ Rețetă extrasă din poză", "✅ Recipe extracted from photo")) },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { extractInfo = null }) { Text("OK") }
            }
        )
    }
    extractError?.let { msg ->
        AlertDialog(
            onDismissRequest = { extractError = null },
            title = { Text(tr(lang, "📷 Extragere din poză", "📷 Extract from photo")) },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = { extractError = null }) {
                    Text(tr(lang, "Am înțeles", "Got it"))
                }
            }
        )
    }
}
