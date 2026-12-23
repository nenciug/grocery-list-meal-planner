package com.gabriel.grocerymealplanner.model

import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.UUID

fun newId(): String = UUID.randomUUID().toString()

/** Normalizare pentru compararea numelor de ingrediente (fara diacritice, litere mici). */
fun normalizeName(s: String): String {
    val n = Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD)
    return n.replace(Regex("\\p{Mn}+"), "").replace(Regex("\\s+"), " ")
}

val UNITS = listOf("buc", "kg", "g", "l", "ml", "pachet", "cutie")

data class ShopItem(
    val id: String = newId(),
    val name: String,
    val emoji: String = "🛒",
    val category: String = "Altele",
    val qty: Double = 1.0,
    val unit: String = "buc",
    val price: Double = 0.0,
    val checked: Boolean = false,
    val photoUri: String? = null
) {
    val lineTotal: Double get() = qty * price
}

data class ShopList(
    val id: String = newId(),
    val name: String,
    val budget: Double = 0.0,
    val items: List<ShopItem> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val archivedAt: Long? = null
) {
    val total: Double get() = items.sumOf { it.lineTotal }
    val totalChecked: Double get() = items.filter { it.checked }.sumOf { it.lineTotal }
    val totalUnchecked: Double get() = items.filter { !it.checked }.sumOf { it.lineTotal }
}

data class FridgeItem(
    val id: String = newId(),
    val name: String,
    val emoji: String = "🥦",
    val category: String = "Altele",
    val qty: Double = 1.0,
    val unit: String = "buc",
    val expiryMillis: Long? = null,
    val photoUri: String? = null
)

data class RecipeIngredient(
    val name: String,
    val qty: Double,
    val unit: String = "buc"
)

data class Recipe(
    val id: String,
    val name: String,
    val emoji: String = "🍽️",
    val minutes: Int = 30,
    val servings: Int = 2,
    val difficulty: String = "Ușor",
    val tags: List<String> = emptyList(),
    val ingredients: List<RecipeIngredient> = emptyList(),
    val steps: List<String> = emptyList(),
    val own: Boolean = false,
    val photoUri: String? = null,
    // Nutritie manuala optionala (per portie), pentru retete proprii fara ingrediente din catalog
    val manualKcalPerServing: Double? = null,
    val manualProteinPerServing: Double? = null
)

/** Produs invatat local pentru un cod de bare scanat (fara baza online). */
data class BarcodeProduct(
    val code: String,
    val name: String,
    val emoji: String = "🛒",
    val category: String = "Altele",
    val unit: String = "buc",
    val price: Double = 0.0
)

/** Produs propriu al utilizatorului: persista local, apare in cautare peste tot. */
data class UserProduct(
    val id: String = newId(),
    val name: String,
    val emoji: String = "🛒",
    val category: String = "Altele",
    val unit: String = "buc",
    val price: Double = 0.0,
    val photoUri: String? = null, // poza utilizatorului; fara poza se foloseste pictograma categoriei
    val gramsPerUnit: Double = 0.0,
    // Nutritie optionala per 100 g/ml (estimari introduse de utilizator)
    val kcal100: Double? = null,
    val protein100: Double? = null,
    val carbs100: Double? = null,
    val fat100: Double? = null
)

/** Tinte nutritionale zilnice setate de utilizator (0 = nesetat). Doar cifre, fara sfaturi medicale. */
data class NutritionTargets(
    val kcal: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
    val sugar: Double = 0.0,
    val salt: Double = 0.0
) {
    val isSet: Boolean get() = kcal > 0 || protein > 0 || carbs > 0 || fat > 0
}

data class Settings(
    val currency: String = "RON", // RON, EUR, USD sau GBP
    val dark: Boolean = false,
    val autoFridge: Boolean = true,
    val lang: String = "RO", // RO sau EN (interfata completa)
    val premiumTest: Boolean = false,
    val trialStartMillis: Long = 0L, // inceputul trialului de 7 zile (0 = neinregistrat)
    val trialLastSeenMillis: Long = 0L, // cea mai mare data vazuta (anti ceas dat inapoi)
    val imperial: Boolean = false, // afisare unitati imperiale (lb/oz/fl oz), stocare metrica
    val targets: NutritionTargets = NutritionTargets()
)

data class AppState(
    val lists: List<ShopList> = emptyList(),
    val fridge: List<FridgeItem> = emptyList(),
    val ownRecipes: List<Recipe> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val weekly: Map<Int, List<String>> = emptyMap(), // 0=Luni .. 6=Duminica -> id-uri retete
    val settings: Settings = Settings(),
    val priceMemory: Map<String, Double> = emptyMap(), // nume normalizat -> ultimul pret
    val barcodes: List<BarcodeProduct> = emptyList(), // coduri de bare invatate pe telefon
    val userProducts: List<UserProduct> = emptyList(), // produse proprii ale utilizatorului
    val seeded: Boolean = false
) {
    val activeLists: List<ShopList> get() = lists.filter { it.archivedAt == null }
    val archivedLists: List<ShopList> get() = lists.filter { it.archivedAt != null }
}

// ---------- Serializare JSON (org.json, inclus in Android; fara dependinte extra) ----------

object StateJson {

    fun encode(state: AppState): String {
        val root = JSONObject()
        root.put("seeded", state.seeded)
        root.put("lists", JSONArray().apply {
            state.lists.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("name", l.name); put("budget", l.budget)
                    put("createdAt", l.createdAt)
                    if (l.archivedAt != null) put("archivedAt", l.archivedAt)
                    put("items", JSONArray().apply {
                        l.items.forEach { i ->
                            put(JSONObject().apply {
                                put("id", i.id); put("name", i.name); put("emoji", i.emoji)
                                put("category", i.category); put("qty", i.qty); put("unit", i.unit)
                                put("price", i.price); put("checked", i.checked)
                                if (i.photoUri != null) put("photoUri", i.photoUri)
                            })
                        }
                    })
                })
            }
        })
        root.put("fridge", JSONArray().apply {
            state.fridge.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id); put("name", f.name); put("emoji", f.emoji)
                    put("category", f.category); put("qty", f.qty); put("unit", f.unit)
                    if (f.expiryMillis != null) put("expiry", f.expiryMillis)
                    if (f.photoUri != null) put("photoUri", f.photoUri)
                })
            }
        })
        root.put("ownRecipes", JSONArray().apply {
            state.ownRecipes.forEach { r -> put(encodeRecipe(r)) }
        })
        root.put("favorites", JSONArray(state.favorites.toList()))
        root.put("weekly", JSONObject().apply {
            state.weekly.forEach { (day, ids) -> put(day.toString(), JSONArray(ids)) }
        })
        root.put("settings", JSONObject().apply {
            put("currency", state.settings.currency); put("dark", state.settings.dark)
            put("autoFridge", state.settings.autoFridge); put("lang", state.settings.lang)
            put("premiumTest", state.settings.premiumTest)
            put("trialStartMillis", state.settings.trialStartMillis)
            put("trialLastSeenMillis", state.settings.trialLastSeenMillis)
            put("imperial", state.settings.imperial)
            put("targets", JSONObject().apply {
                put("kcal", state.settings.targets.kcal)
                put("protein", state.settings.targets.protein)
                put("carbs", state.settings.targets.carbs)
                put("fat", state.settings.targets.fat)
                put("fiber", state.settings.targets.fiber)
                put("sugar", state.settings.targets.sugar)
                put("salt", state.settings.targets.salt)
            })
        })
        root.put("priceMemory", JSONObject().apply {
            state.priceMemory.forEach { (k, v) -> put(k, v) }
        })
        root.put("barcodes", JSONArray().apply {
            state.barcodes.forEach { b ->
                put(JSONObject().apply {
                    put("code", b.code); put("name", b.name); put("emoji", b.emoji)
                    put("category", b.category); put("unit", b.unit); put("price", b.price)
                })
            }
        })
        root.put("userProducts", JSONArray().apply {
            state.userProducts.forEach { u ->
                put(JSONObject().apply {
                    put("id", u.id); put("name", u.name); put("emoji", u.emoji)
                    put("category", u.category); put("unit", u.unit); put("price", u.price)
                    if (u.photoUri != null) put("photoUri", u.photoUri)
                    put("gramsPerUnit", u.gramsPerUnit)
                    if (u.kcal100 != null) put("kcal100", u.kcal100)
                    if (u.protein100 != null) put("protein100", u.protein100)
                    if (u.carbs100 != null) put("carbs100", u.carbs100)
                    if (u.fat100 != null) put("fat100", u.fat100)
                })
            }
        })
        return root.toString()
    }

    private fun encodeRecipe(r: Recipe): JSONObject = JSONObject().apply {
        put("id", r.id); put("name", r.name); put("emoji", r.emoji)
        put("minutes", r.minutes); put("servings", r.servings); put("difficulty", r.difficulty)
        put("tags", JSONArray(r.tags))
        put("ingredients", JSONArray().apply {
            r.ingredients.forEach { ing ->
                put(JSONObject().apply {
                    put("name", ing.name); put("qty", ing.qty); put("unit", ing.unit)
                })
            }
        })
        put("steps", JSONArray(r.steps))
        put("own", r.own)
        if (r.photoUri != null) put("photoUri", r.photoUri)
        if (r.manualKcalPerServing != null) put("manualKcal", r.manualKcalPerServing)
        if (r.manualProteinPerServing != null) put("manualProtein", r.manualProteinPerServing)
    }

    fun decode(json: String): AppState {
        if (json.isBlank()) return AppState()
        return try {
            val root = JSONObject(json)
            val lists = mutableListOf<ShopList>()
            val listsArr = root.optJSONArray("lists") ?: JSONArray()
            for (i in 0 until listsArr.length()) {
                val l = listsArr.getJSONObject(i)
                val items = mutableListOf<ShopItem>()
                val itemsArr = l.optJSONArray("items") ?: JSONArray()
                for (j in 0 until itemsArr.length()) {
                    val it = itemsArr.getJSONObject(j)
                    items.add(
                        ShopItem(
                            id = it.optString("id", newId()),
                            name = it.optString("name"),
                            emoji = it.optString("emoji", "🛒"),
                            category = it.optString("category", "Altele"),
                            qty = it.optDouble("qty", 1.0),
                            unit = it.optString("unit", "buc"),
                            price = it.optDouble("price", 0.0),
                            checked = it.optBoolean("checked", false),
                            photoUri = if (it.has("photoUri")) it.optString("photoUri") else null
                        )
                    )
                }
                lists.add(
                    ShopList(
                        id = l.optString("id", newId()),
                        name = l.optString("name", "Listă"),
                        budget = l.optDouble("budget", 0.0),
                        items = items,
                        createdAt = l.optLong("createdAt", System.currentTimeMillis()),
                        archivedAt = if (l.has("archivedAt")) l.optLong("archivedAt") else null
                    )
                )
            }
            val fridge = mutableListOf<FridgeItem>()
            val fridgeArr = root.optJSONArray("fridge") ?: JSONArray()
            for (i in 0 until fridgeArr.length()) {
                val f = fridgeArr.getJSONObject(i)
                fridge.add(
                    FridgeItem(
                        id = f.optString("id", newId()),
                        name = f.optString("name"),
                        emoji = f.optString("emoji", "🥦"),
                        category = f.optString("category", "Altele"),
                        qty = f.optDouble("qty", 1.0),
                        unit = f.optString("unit", "buc"),
                        expiryMillis = if (f.has("expiry")) f.optLong("expiry") else null,
                        photoUri = if (f.has("photoUri")) f.optString("photoUri") else null
                    )
                )
            }
            val own = mutableListOf<Recipe>()
            val ownArr = root.optJSONArray("ownRecipes") ?: JSONArray()
            for (i in 0 until ownArr.length()) own.add(decodeRecipe(ownArr.getJSONObject(i)))
            val favs = mutableSetOf<String>()
            val favArr = root.optJSONArray("favorites") ?: JSONArray()
            for (i in 0 until favArr.length()) favs.add(favArr.optString(i))
            val weekly = mutableMapOf<Int, List<String>>()
            val weeklyObj = root.optJSONObject("weekly")
            if (weeklyObj != null) {
                val keys = weeklyObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val arr = weeklyObj.optJSONArray(k) ?: JSONArray()
                    val ids = mutableListOf<String>()
                    for (i in 0 until arr.length()) ids.add(arr.optString(i))
                    k.toIntOrNull()?.let { weekly[it] = ids }
                }
            }
            val sObj = root.optJSONObject("settings")
            val tObj = sObj?.optJSONObject("targets")
            val settings = if (sObj == null) Settings() else Settings(
                currency = sObj.optString("currency", "RON"),
                dark = sObj.optBoolean("dark", false),
                autoFridge = sObj.optBoolean("autoFridge", true),
                lang = sObj.optString("lang", "RO"),
                premiumTest = sObj.optBoolean("premiumTest", false),
                trialStartMillis = sObj.optLong("trialStartMillis", 0L),
                trialLastSeenMillis = sObj.optLong("trialLastSeenMillis", 0L),
                imperial = sObj.optBoolean("imperial", false),
                targets = if (tObj == null) NutritionTargets() else NutritionTargets(
                    kcal = tObj.optDouble("kcal", 0.0),
                    protein = tObj.optDouble("protein", 0.0),
                    carbs = tObj.optDouble("carbs", 0.0),
                    fat = tObj.optDouble("fat", 0.0),
                    fiber = tObj.optDouble("fiber", 0.0),
                    sugar = tObj.optDouble("sugar", 0.0),
                    salt = tObj.optDouble("salt", 0.0)
                )
            )
            val prices = mutableMapOf<String, Double>()
            val pObj = root.optJSONObject("priceMemory")
            if (pObj != null) {
                val keys = pObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    prices[k] = pObj.optDouble(k, 0.0)
                }
            }
            val barcodes = mutableListOf<BarcodeProduct>()
            val barcodeArr = root.optJSONArray("barcodes") ?: JSONArray()
            for (i in 0 until barcodeArr.length()) {
                val b = barcodeArr.getJSONObject(i)
                val code = b.optString("code")
                if (code.isNotBlank()) barcodes.add(
                    BarcodeProduct(
                        code = code,
                        name = b.optString("name"),
                        emoji = b.optString("emoji", "🛒"),
                        category = b.optString("category", "Altele"),
                        unit = b.optString("unit", "buc"),
                        price = b.optDouble("price", 0.0)
                    )
                )
            }
            val userProducts = mutableListOf<UserProduct>()
            val userArr = root.optJSONArray("userProducts") ?: JSONArray()
            for (i in 0 until userArr.length()) {
                val u = userArr.getJSONObject(i)
                val uname = u.optString("name")
                if (uname.isNotBlank()) userProducts.add(
                    UserProduct(
                        id = u.optString("id", newId()),
                        name = uname,
                        emoji = u.optString("emoji", "🛒"),
                        category = u.optString("category", "Altele"),
                        unit = u.optString("unit", "buc"),
                        price = u.optDouble("price", 0.0),
                        photoUri = if (u.has("photoUri")) u.optString("photoUri") else null,
                        gramsPerUnit = u.optDouble("gramsPerUnit", 0.0),
                        kcal100 = if (u.has("kcal100")) u.optDouble("kcal100") else null,
                        protein100 = if (u.has("protein100")) u.optDouble("protein100") else null,
                        carbs100 = if (u.has("carbs100")) u.optDouble("carbs100") else null,
                        fat100 = if (u.has("fat100")) u.optDouble("fat100") else null
                    )
                )
            }
            AppState(
                lists = lists, fridge = fridge, ownRecipes = own, favorites = favs,
                weekly = weekly, settings = settings, priceMemory = prices,
                barcodes = barcodes, userProducts = userProducts,
                seeded = root.optBoolean("seeded", false)
            )
        } catch (e: Exception) {
            AppState()
        }
    }

    private fun decodeRecipe(r: JSONObject): Recipe {
        val ings = mutableListOf<RecipeIngredient>()
        val ingArr = r.optJSONArray("ingredients") ?: JSONArray()
        for (i in 0 until ingArr.length()) {
            val ing = ingArr.getJSONObject(i)
            ings.add(
                RecipeIngredient(
                    name = ing.optString("name"),
                    qty = ing.optDouble("qty", 1.0),
                    unit = ing.optString("unit", "buc")
                )
            )
        }
        val tags = mutableListOf<String>()
        val tagArr = r.optJSONArray("tags") ?: JSONArray()
        for (i in 0 until tagArr.length()) tags.add(tagArr.optString(i))
        val steps = mutableListOf<String>()
        val stepArr = r.optJSONArray("steps") ?: JSONArray()
        for (i in 0 until stepArr.length()) steps.add(stepArr.optString(i))
        return Recipe(
            id = r.optString("id", newId()),
            name = r.optString("name"),
            emoji = r.optString("emoji", "🍽️"),
            minutes = r.optInt("minutes", 30),
            servings = r.optInt("servings", 2),
            difficulty = r.optString("difficulty", "Ușor"),
            tags = tags, ingredients = ings, steps = steps,
            own = r.optBoolean("own", true),
            photoUri = if (r.has("photoUri")) r.optString("photoUri") else null,
            manualKcalPerServing = if (r.has("manualKcal")) r.optDouble("manualKcal") else null,
            manualProteinPerServing = if (r.has("manualProtein")) r.optDouble("manualProtein") else null
        )
    }
}
