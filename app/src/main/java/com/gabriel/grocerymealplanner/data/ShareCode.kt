package com.gabriel.grocerymealplanner.data

import android.util.Base64
import com.gabriel.grocerymealplanner.model.AppState
import com.gabriel.grocerymealplanner.model.FridgeItem
import com.gabriel.grocerymealplanner.model.Recipe
import com.gabriel.grocerymealplanner.model.RecipeIngredient
import com.gabriel.grocerymealplanner.model.ShopItem
import com.gabriel.grocerymealplanner.model.ShopList
import com.gabriel.grocerymealplanner.model.newId
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Partajare prin cod, fara server: liste / frigider / retete proprii exportate
 * ca text compact (JSON comprimat GZIP + Base64, prefix de versiune "GLMP1:").
 * Codul se trimite prin WhatsApp / share sheet sau se arata ca QR generat local.
 * Importul se face prin lipirea codului sau scanarea QR-ului (ML Kit existent),
 * cu previzualizare si confirmare. E o copie la moment, NU sincronizare live:
 * modificarile ulterioare nu se propaga intre telefoane.
 */
data class SharePayload(
    val lists: List<ShopList> = emptyList(),
    val fridge: List<FridgeItem> = emptyList(),
    val recipes: List<Recipe> = emptyList()
) {
    val isEmpty: Boolean get() = lists.isEmpty() && fridge.isEmpty() && recipes.isEmpty()
}

enum class ShareImportMode { ADD_COPY, REPLACE }

object ShareCode {

    const val PREFIX = "GLMP1:"
    private const val MAX_CODE_CHARS = 300_000

    fun encode(
        state: AppState,
        includeLists: Boolean,
        includeFridge: Boolean,
        includeRecipes: Boolean
    ): String {
        val root = JSONObject()
        root.put("v", 1)
        if (includeLists) {
            root.put("lists", JSONArray().apply {
                state.activeLists.forEach { l ->
                    put(JSONObject().apply {
                        put("name", l.name)
                        put("budget", l.budget)
                        put("items", JSONArray().apply {
                            l.items.forEach { i ->
                                put(JSONObject().apply {
                                    put("name", i.name); put("emoji", i.emoji)
                                    put("category", i.category); put("qty", i.qty)
                                    put("unit", i.unit); put("price", i.price)
                                    put("checked", i.checked)
                                })
                            }
                        })
                    })
                }
            })
        }
        if (includeFridge) {
            root.put("fridge", JSONArray().apply {
                state.fridge.forEach { f ->
                    put(JSONObject().apply {
                        put("name", f.name); put("emoji", f.emoji)
                        put("category", f.category); put("qty", f.qty); put("unit", f.unit)
                        if (f.expiryMillis != null) put("expiry", f.expiryMillis)
                    })
                }
            })
        }
        if (includeRecipes) {
            root.put("recipes", JSONArray().apply {
                state.ownRecipes.forEach { r ->
                    put(JSONObject().apply {
                        put("name", r.name); put("emoji", r.emoji)
                        put("minutes", r.minutes); put("servings", r.servings)
                        put("difficulty", r.difficulty)
                        put("tags", JSONArray(r.tags))
                        put("ingredients", JSONArray().apply {
                            r.ingredients.forEach { ing ->
                                put(JSONObject().apply {
                                    put("name", ing.name); put("qty", ing.qty); put("unit", ing.unit)
                                })
                            }
                        })
                        put("steps", JSONArray(r.steps))
                        if (r.manualKcalPerServing != null) put("manualKcal", r.manualKcalPerServing)
                        if (r.manualProteinPerServing != null) put("manualProtein", r.manualProteinPerServing)
                    })
                }
            })
        }
        val json = root.toString()
        val compressed = ByteArrayOutputStream().use { baos ->
            GZIPOutputStream(baos).use { it.write(json.toByteArray(Charsets.UTF_8)) }
            baos.toByteArray()
        }
        return PREFIX + Base64.encodeToString(compressed, Base64.URL_SAFE or Base64.NO_WRAP)
    }

    /** Extrage codul dintr-un text partajat (poate contine text in jur) si il decodeaza. */
    fun decode(rawText: String): SharePayload? {
        val start = rawText.indexOf(PREFIX)
        if (start < 0) return null
        val token = rawText.substring(start + PREFIX.length)
            .takeWhile { it.isLetterOrDigit() || it == '-' || it == '_' || it == '=' }
        if (token.isEmpty() || token.length > MAX_CODE_CHARS) return null
        return try {
            val compressed = Base64.decode(token, Base64.URL_SAFE)
            val json = GZIPInputStream(ByteArrayInputStream(compressed))
                .readBytes().toString(Charsets.UTF_8)
            parsePayload(JSONObject(json))
        } catch (e: Exception) {
            null
        }
    }

    private fun parsePayload(root: JSONObject): SharePayload {
        val lists = mutableListOf<ShopList>()
        val listsArr = root.optJSONArray("lists") ?: JSONArray()
        for (i in 0 until listsArr.length()) {
            val l = listsArr.getJSONObject(i)
            val items = mutableListOf<ShopItem>()
            val itemsArr = l.optJSONArray("items") ?: JSONArray()
            for (j in 0 until itemsArr.length()) {
                val it = itemsArr.getJSONObject(j)
                val name = it.optString("name")
                if (name.isBlank()) continue
                items.add(
                    ShopItem(
                        name = name,
                        emoji = it.optString("emoji", "🛒"),
                        category = it.optString("category", "Altele"),
                        qty = it.optDouble("qty", 1.0),
                        unit = it.optString("unit", "buc"),
                        price = it.optDouble("price", 0.0),
                        checked = it.optBoolean("checked", false)
                    )
                )
            }
            lists.add(
                ShopList(
                    name = l.optString("name", "Listă importată"),
                    budget = l.optDouble("budget", 0.0),
                    items = items
                )
            )
        }
        val fridge = mutableListOf<FridgeItem>()
        val fridgeArr = root.optJSONArray("fridge") ?: JSONArray()
        for (i in 0 until fridgeArr.length()) {
            val f = fridgeArr.getJSONObject(i)
            val name = f.optString("name")
            if (name.isBlank()) continue
            fridge.add(
                FridgeItem(
                    name = name,
                    emoji = f.optString("emoji", "🥦"),
                    category = f.optString("category", "Altele"),
                    qty = f.optDouble("qty", 1.0),
                    unit = f.optString("unit", "buc"),
                    expiryMillis = if (f.has("expiry")) f.optLong("expiry") else null
                )
            )
        }
        val recipes = mutableListOf<Recipe>()
        val recipesArr = root.optJSONArray("recipes") ?: JSONArray()
        for (i in 0 until recipesArr.length()) {
            val r = recipesArr.getJSONObject(i)
            val name = r.optString("name")
            if (name.isBlank()) continue
            val ings = mutableListOf<RecipeIngredient>()
            val ingArr = r.optJSONArray("ingredients") ?: JSONArray()
            for (j in 0 until ingArr.length()) {
                val ing = ingArr.getJSONObject(j)
                val ingName = ing.optString("name")
                if (ingName.isBlank()) continue
                ings.add(
                    RecipeIngredient(
                        name = ingName,
                        qty = ing.optDouble("qty", 1.0),
                        unit = ing.optString("unit", "buc")
                    )
                )
            }
            val tags = mutableListOf<String>()
            val tagArr = r.optJSONArray("tags") ?: JSONArray()
            for (j in 0 until tagArr.length()) tags.add(tagArr.optString(j))
            val steps = mutableListOf<String>()
            val stepArr = r.optJSONArray("steps") ?: JSONArray()
            for (j in 0 until stepArr.length()) steps.add(stepArr.optString(j))
            recipes.add(
                Recipe(
                    id = newId(),
                    name = name,
                    emoji = r.optString("emoji", "🍽️"),
                    minutes = r.optInt("minutes", 30),
                    servings = r.optInt("servings", 2),
                    difficulty = r.optString("difficulty", "Ușor"),
                    tags = tags,
                    ingredients = ings,
                    steps = steps,
                    own = true,
                    manualKcalPerServing = if (r.has("manualKcal")) r.optDouble("manualKcal") else null,
                    manualProteinPerServing = if (r.has("manualProtein")) r.optDouble("manualProtein") else null
                )
            )
        }
        return SharePayload(lists = lists, fridge = fridge, recipes = recipes)
    }

    /**
     * Aplica importul. ADD_COPY: totul se adauga ca exemplare noi (id-uri noi),
     * nimic nu se pierde. REPLACE: sectiunile prezente in cod inlocuiesc
     * sectiunile corespunzatoare (listele arhivate raman).
     */
    fun applyImport(state: AppState, payload: SharePayload, mode: ShareImportMode): AppState {
        val importedLists = payload.lists.map { l ->
            l.copy(
                id = newId(),
                createdAt = System.currentTimeMillis(),
                archivedAt = null,
                items = l.items.map { it.copy(id = newId()) }
            )
        }
        val importedFridge = payload.fridge.map { it.copy(id = newId()) }
        val importedRecipes = payload.recipes.map { it.copy(id = newId(), own = true) }
        return when (mode) {
            ShareImportMode.ADD_COPY -> state.copy(
                lists = importedLists + state.lists,
                fridge = state.fridge + importedFridge,
                ownRecipes = state.ownRecipes + importedRecipes
            )
            ShareImportMode.REPLACE -> state.copy(
                lists = if (payload.lists.isNotEmpty()) {
                    importedLists + state.lists.filter { it.archivedAt != null }
                } else {
                    state.lists
                },
                fridge = if (payload.fridge.isNotEmpty()) importedFridge else state.fridge,
                ownRecipes = if (payload.recipes.isNotEmpty()) importedRecipes else state.ownRecipes
            )
        }
    }
}
