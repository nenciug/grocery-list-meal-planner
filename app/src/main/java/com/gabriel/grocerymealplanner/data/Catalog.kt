package com.gabriel.grocerymealplanner.data

import com.gabriel.grocerymealplanner.model.normalizeName

/**
 * Catalog inclus, offline: produse comune din Romania si internationale,
 * cu nume RO + EN, pret orientativ in RON (editabil de utilizator) si
 * valori nutritionale aproximative per 100 g / 100 ml (estimari standard,
 * pentru orientare, nu eticheta oficiala a unui producator).
 * Produsele nealimentare au nutrition = null.
 */

data class Nutrition(
    val kcal: Double, val protein: Double, val carbs: Double, val fat: Double,
    val fiber: Double, val sugar: Double, val salt: Double
) // per 100 g sau 100 ml

data class CatalogProduct(
    val name: String,          // nume RO (cheie de potrivire)
    val emoji: String,
    val category: String,      // una din CATEGORIES (RO)
    val unit: String,          // buc/kg/g/l/ml/pachet/cutie
    val priceRon: Double,
    val nameEn: String = "",
    val subcategory: String = "",
    val gramsPerUnit: Double = 0.0, // greutatea unei unitati in grame (0 = automat dupa unitate)
    val nutrition: Nutrition? = null
) {
    fun displayName(lang: String): String = if (lang == "EN" && nameEn.isNotBlank()) nameEn else name
}

val CATEGORIES = listOf("Legume & Fructe", "Lactate & Ouă", "Carne & Pește", "Panificație", "Băcănie", "Băuturi", "Dulciuri", "Congelate", "Curățenie", "Altele")

fun categoryEmoji(category: String): String = when (category) {
    "Legume & Fructe" -> "🥦"
    "Lactate & Ouă" -> "🧀"
    "Carne & Pește" -> "🥩"
    "Panificație" -> "🍞"
    "Băcănie" -> "🥫"
    "Băuturi" -> "🧃"
    "Dulciuri" -> "🍫"
    "Congelate" -> "🧊"
    "Curățenie" -> "🧽"
    else -> "🛒"
}

fun categoryNameEn(category: String): String = when (category) {
    "Legume & Fructe" -> "Vegetables & Fruit"
    "Lactate & Ouă" -> "Dairy & Eggs"
    "Carne & Pește" -> "Meat & Fish"
    "Panificație" -> "Bakery"
    "Băcănie" -> "Pantry"
    "Băuturi" -> "Drinks"
    "Dulciuri" -> "Sweets"
    "Congelate" -> "Frozen"
    "Curățenie" -> "Household"
    else -> "Other"
}

fun categoryDisplayName(category: String, lang: String): String =
    if (lang == "EN") categoryNameEn(category) else category

// Prescurtari interne pentru categoriile de mai sus (aceleasi valori ca in CATEGORIES).
private const val VEG = "Legume & Fructe"
private const val DAIRY = "Lactate & Ouă"
private const val MEAT = "Carne & Pește"
private const val BAKERY = "Panificație"
private const val PANTRY = "Băcănie"
private const val DRINKS = "Băuturi"
private const val SWEETS = "Dulciuri"
private const val FROZEN = "Congelate"
private const val HOUSE = "Curățenie"
private const val OTHER = "Altele"

/**
 * Constructor scurt pentru catalog:
 * p(nume RO, nume EN, emoji, categorie, unitate, pret RON, subcategorie, grame/unitate, nutritie)
 */
private fun p(
    name: String, nameEn: String, emoji: String, category: String, unit: String,
    priceRon: Double, subcategory: String, gramsPerUnit: Double = 0.0,
    nutrition: Nutrition? = null
) = CatalogProduct(
    name = name, emoji = emoji, category = category, unit = unit, priceRon = priceRon,
    nameEn = nameEn, subcategory = subcategory, gramsPerUnit = gramsPerUnit, nutrition = nutrition
)

// Profiluri nutritionale partajate (per 100 g / 100 ml): kcal, proteine, carbohidrati,
// grasimi, fibre, zahar, sare. Valorile cheie sunt specifice produsului; produsele
// similare impart acelasi profil aproximativ.

private val n_almond = Nutrition(579.0, 21.0, 22.0, 50.0, 12.0, 4.0, 0.0)
private val n_apple = Nutrition(52.0, 0.3, 14.0, 0.2, 2.4, 10.0, 0.0)
private val n_avocado = Nutrition(160.0, 2.0, 9.0, 15.0, 7.0, 0.7, 0.01)
private val n_ayran = Nutrition(40.0, 2.0, 3.0, 2.0, 0.0, 3.0, 0.6)
private val n_babyFood = Nutrition(70.0, 2.0, 10.0, 2.0, 1.0, 6.0, 0.05)
private val n_bacon = Nutrition(450.0, 13.0, 1.0, 44.0, 0.0, 0.0, 3.5)
private val n_bagel = Nutrition(250.0, 10.0, 48.0, 1.5, 2.0, 6.0, 1.2)
private val n_banana = Nutrition(89.0, 1.1, 23.0, 0.3, 2.6, 12.0, 0.0)
private val n_barChoc = Nutrition(480.0, 7.0, 60.0, 24.0, 3.0, 50.0, 0.2)
private val n_barley = Nutrition(354.0, 12.0, 73.0, 2.3, 17.0, 0.8, 0.01)
private val n_beansDry = Nutrition(347.0, 21.0, 63.0, 1.2, 15.0, 2.0, 0.01)
private val n_beansGreen = Nutrition(31.0, 1.8, 7.0, 0.2, 3.4, 3.3, 0.01)
private val n_beef = Nutrition(200.0, 21.0, 0.0, 13.0, 0.0, 0.0, 0.15)
private val n_beefLean = Nutrition(150.0, 23.0, 0.0, 6.0, 0.0, 0.0, 0.15)
private val n_beer = Nutrition(43.0, 0.5, 3.6, 0.0, 0.0, 0.0, 0.01)
private val n_beet = Nutrition(43.0, 1.6, 10.0, 0.2, 2.8, 6.8, 0.08)
private val n_biscuit = Nutrition(480.0, 6.0, 68.0, 20.0, 2.5, 28.0, 0.6)
private val n_bouillon = Nutrition(250.0, 12.0, 30.0, 8.0, 1.0, 8.0, 45.0)
private val n_bread = Nutrition(265.0, 9.0, 49.0, 3.2, 2.7, 5.0, 1.2)
private val n_breadWhole = Nutrition(247.0, 13.0, 41.0, 4.2, 7.0, 4.0, 1.1)
private val n_breadcrumbs = Nutrition(395.0, 13.0, 72.0, 5.0, 4.0, 4.0, 1.5)
private val n_broccoli = Nutrition(34.0, 2.8, 6.6, 0.4, 2.6, 1.7, 0.03)
private val n_buckwheat = Nutrition(343.0, 13.0, 72.0, 3.4, 10.0, 0.0, 0.01)
private val n_bulgur = Nutrition(342.0, 12.0, 76.0, 1.3, 18.0, 0.4, 0.02)
private val n_bun = Nutrition(280.0, 9.0, 52.0, 4.0, 2.5, 6.0, 1.1)
private val n_burgerPatty = Nutrition(250.0, 17.0, 2.0, 20.0, 0.0, 1.0, 0.8)
private val n_butter = Nutrition(717.0, 0.9, 0.1, 81.0, 0.0, 0.1, 0.02)
private val n_cabbage = Nutrition(25.0, 1.3, 5.8, 0.1, 2.5, 3.2, 0.02)
private val n_cakeBakery = Nutrition(350.0, 6.0, 52.0, 14.0, 1.5, 32.0, 0.6)
private val n_cakeSweet = Nutrition(380.0, 6.0, 55.0, 16.0, 1.5, 38.0, 0.5)
private val n_candy = Nutrition(400.0, 0.0, 95.0, 0.5, 0.0, 75.0, 0.05)
private val n_cannedBeans = Nutrition(110.0, 7.0, 18.0, 0.5, 6.0, 2.0, 0.5)
private val n_cannedFruit = Nutrition(70.0, 0.6, 17.0, 0.1, 1.5, 15.0, 0.01)
private val n_cannedVeg = Nutrition(35.0, 1.5, 6.0, 0.3, 2.5, 2.0, 0.6)
private val n_carrot = Nutrition(41.0, 0.9, 10.0, 0.2, 2.8, 4.7, 0.07)
private val n_cascaval = Nutrition(350.0, 25.0, 0.5, 27.0, 0.0, 0.5, 1.8)
private val n_cauliflower = Nutrition(25.0, 1.9, 5.0, 0.3, 2.0, 1.9, 0.03)
private val n_cereal = Nutrition(380.0, 8.0, 82.0, 2.0, 5.0, 25.0, 0.8)
private val n_cheeseBlue = Nutrition(353.0, 21.0, 2.3, 29.0, 0.0, 0.5, 2.3)
private val n_cheeseHard = Nutrition(400.0, 26.0, 1.0, 32.0, 0.0, 0.5, 1.6)
private val n_cheeseSoft = Nutrition(300.0, 18.0, 2.0, 24.0, 0.0, 1.5, 1.5)
private val n_cherry = Nutrition(63.0, 1.1, 16.0, 0.2, 2.1, 13.0, 0.0)
private val n_chia = Nutrition(486.0, 17.0, 42.0, 31.0, 34.0, 0.0, 0.04)
private val n_chickenBreast = Nutrition(120.0, 23.0, 0.0, 2.6, 0.0, 0.0, 0.18)
private val n_chickenThigh = Nutrition(170.0, 20.0, 0.0, 9.0, 0.0, 0.0, 0.2)
private val n_chickenWhole = Nutrition(190.0, 19.0, 0.0, 13.0, 0.0, 0.0, 0.2)
private val n_chickpeaCan = Nutrition(120.0, 7.0, 19.0, 2.5, 6.0, 4.0, 0.4)
private val n_chili = Nutrition(40.0, 1.9, 9.0, 0.4, 1.5, 5.3, 0.01)
private val n_chips = Nutrition(536.0, 7.0, 53.0, 34.0, 4.5, 0.5, 1.3)
private val n_chocolateDark = Nutrition(580.0, 7.0, 45.0, 42.0, 11.0, 24.0, 0.02)
private val n_chocolateMilk = Nutrition(535.0, 8.0, 59.0, 30.0, 3.0, 52.0, 0.2)
private val n_chocolateSpread = Nutrition(539.0, 6.0, 57.0, 31.0, 3.0, 56.0, 0.1)
private val n_chocolateWhite = Nutrition(539.0, 6.0, 59.0, 32.0, 0.2, 59.0, 0.2)
private val n_cider = Nutrition(45.0, 0.0, 6.0, 0.0, 0.0, 5.0, 0.01)
private val n_citrus = Nutrition(45.0, 0.9, 11.0, 0.2, 2.5, 8.0, 0.0)
private val n_cocoa = Nutrition(228.0, 20.0, 58.0, 14.0, 33.0, 1.8, 0.05)
private val n_coconutFlakes = Nutrition(660.0, 7.0, 24.0, 65.0, 16.0, 7.0, 0.09)
private val n_coconutFresh = Nutrition(354.0, 3.3, 15.0, 33.0, 9.0, 6.2, 0.05)
private val n_coconutMilkCan = Nutrition(197.0, 2.0, 3.0, 21.0, 0.0, 2.0, 0.03)
private val n_coffeeDrink = Nutrition(60.0, 2.0, 9.0, 1.5, 0.0, 8.0, 0.1)
private val n_coffeeDry = Nutrition(300.0, 12.0, 5.0, 15.0, 20.0, 0.0, 0.01)
private val n_cola = Nutrition(42.0, 0.0, 10.6, 0.0, 0.0, 10.6, 0.01)
private val n_condensed = Nutrition(321.0, 8.0, 55.0, 8.0, 0.0, 54.0, 0.12)
private val n_cornCan = Nutrition(90.0, 3.0, 19.0, 1.0, 2.5, 6.0, 0.5)
private val n_cornFresh = Nutrition(96.0, 3.4, 21.0, 1.5, 2.4, 4.5, 0.02)
private val n_cornStarch = Nutrition(381.0, 0.3, 91.0, 0.1, 0.9, 0.0, 0.02)
private val n_cornmeal = Nutrition(362.0, 8.0, 77.0, 3.6, 7.3, 0.6, 0.01)
private val n_cottage = Nutrition(98.0, 11.0, 3.4, 4.3, 0.0, 2.7, 0.1)
private val n_couscous = Nutrition(376.0, 13.0, 77.0, 0.6, 5.0, 0.0, 0.02)
private val n_cozonac = Nutrition(330.0, 8.0, 52.0, 10.0, 2.0, 24.0, 0.5)
private val n_cracker = Nutrition(450.0, 10.0, 65.0, 16.0, 3.0, 2.0, 1.8)
private val n_cream = Nutrition(340.0, 2.0, 3.0, 36.0, 0.0, 3.0, 0.05)
private val n_creamCheese = Nutrition(250.0, 6.0, 4.0, 23.0, 0.0, 3.0, 0.8)
private val n_croissant = Nutrition(406.0, 8.0, 46.0, 21.0, 2.6, 11.0, 1.0)
private val n_cucumber = Nutrition(15.0, 0.7, 3.6, 0.1, 0.5, 1.7, 0.01)
private val n_donut = Nutrition(420.0, 6.0, 50.0, 22.0, 2.0, 25.0, 0.8)
private val n_driedFruit = Nutrition(300.0, 3.0, 70.0, 0.5, 7.0, 55.0, 0.02)
private val n_duck = Nutrition(200.0, 19.0, 0.0, 14.0, 0.0, 0.0, 0.18)
private val n_dumplings = Nutrition(220.0, 8.0, 32.0, 6.0, 2.0, 2.0, 1.2)
private val n_edamame = Nutrition(121.0, 12.0, 9.0, 5.0, 5.0, 2.0, 0.01)
private val n_egg = Nutrition(143.0, 12.6, 0.7, 9.5, 0.0, 0.4, 0.35)
private val n_eggWhite = Nutrition(52.0, 11.0, 0.7, 0.2, 0.0, 0.7, 0.42)
private val n_eggplant = Nutrition(25.0, 1.0, 6.0, 0.2, 3.0, 3.5, 0.01)
private val n_energyDrink = Nutrition(45.0, 0.0, 11.0, 0.0, 0.0, 11.0, 0.1)
private val n_feta = Nutrition(264.0, 14.0, 4.1, 21.0, 0.0, 4.1, 2.8)
private val n_filo = Nutrition(300.0, 7.0, 55.0, 6.0, 2.0, 2.0, 1.0)
private val n_fishSticks = Nutrition(220.0, 12.0, 18.0, 10.0, 1.0, 2.0, 1.0)
private val n_fishWhite = Nutrition(90.0, 19.0, 0.0, 1.5, 0.0, 0.0, 0.2)
private val n_flax = Nutrition(534.0, 18.0, 29.0, 42.0, 27.0, 1.6, 0.08)
private val n_flour = Nutrition(364.0, 10.0, 76.0, 1.0, 2.7, 0.3, 0.01)
private val n_flourWhole = Nutrition(340.0, 13.0, 72.0, 2.5, 11.0, 0.4, 0.01)
private val n_formula = Nutrition(500.0, 11.0, 55.0, 26.0, 0.0, 30.0, 0.3)
private val n_fries = Nutrition(150.0, 2.5, 24.0, 5.0, 3.0, 0.5, 0.1)
private val n_frozenFruit = Nutrition(50.0, 0.8, 12.0, 0.3, 3.0, 8.0, 0.01)
private val n_frozenVeg = Nutrition(45.0, 2.5, 8.0, 0.3, 3.5, 3.0, 0.05)
private val n_fruitBerry = Nutrition(45.0, 0.9, 10.0, 0.4, 3.5, 6.0, 0.0)
private val n_fruitSweet = Nutrition(60.0, 0.8, 15.0, 0.3, 2.0, 12.0, 0.0)
private val n_garlic = Nutrition(149.0, 6.3, 33.0, 0.5, 2.1, 1.0, 0.02)
private val n_gelatin = Nutrition(335.0, 85.0, 0.0, 0.0, 0.0, 0.0, 0.5)
private val n_ginger = Nutrition(80.0, 1.8, 18.0, 0.8, 2.0, 1.7, 0.03)
private val n_gingerbread = Nutrition(420.0, 6.0, 72.0, 12.0, 2.5, 40.0, 0.6)
private val n_grapes = Nutrition(69.0, 0.7, 18.0, 0.2, 0.9, 16.0, 0.01)
private val n_groundMeat = Nutrition(250.0, 18.0, 0.0, 20.0, 0.0, 0.0, 0.15)
private val n_gummy = Nutrition(340.0, 6.0, 77.0, 0.0, 0.0, 55.0, 0.05)
private val n_halva = Nutrition(520.0, 12.0, 55.0, 28.0, 4.0, 45.0, 0.05)
private val n_ham = Nutrition(145.0, 18.0, 2.0, 7.0, 0.0, 1.0, 2.2)
private val n_herb = Nutrition(36.0, 3.0, 6.3, 0.8, 3.3, 0.9, 0.06)
private val n_herbDry = Nutrition(280.0, 10.0, 50.0, 6.0, 25.0, 3.0, 0.1)
private val n_honey = Nutrition(304.0, 0.3, 82.0, 0.0, 0.2, 82.0, 0.01)
private val n_hotdog = Nutrition(290.0, 11.0, 3.0, 25.0, 0.0, 2.0, 2.0)
private val n_hummus = Nutrition(166.0, 8.0, 14.0, 10.0, 6.0, 0.3, 0.9)
private val n_iceCream = Nutrition(207.0, 3.5, 24.0, 11.0, 0.7, 21.0, 0.1)
private val n_icedTea = Nutrition(30.0, 0.0, 7.5, 0.0, 0.0, 7.5, 0.01)
private val n_instantNoodles = Nutrition(450.0, 9.0, 60.0, 19.0, 3.0, 2.0, 2.5)
private val n_jam = Nutrition(250.0, 0.4, 65.0, 0.1, 1.0, 55.0, 0.02)
private val n_juice = Nutrition(46.0, 0.5, 11.0, 0.1, 0.2, 10.0, 0.01)
private val n_juiceOrange = Nutrition(45.0, 0.7, 10.4, 0.2, 0.2, 8.4, 0.01)
private val n_kefir = Nutrition(55.0, 3.2, 4.5, 2.0, 0.0, 4.5, 0.1)
private val n_ketchup = Nutrition(112.0, 1.3, 26.0, 0.1, 0.3, 23.0, 2.7)
private val n_kiwi = Nutrition(61.0, 1.1, 15.0, 0.5, 3.0, 9.0, 0.01)
private val n_kombucha = Nutrition(15.0, 0.0, 3.5, 0.0, 0.0, 3.0, 0.01)
private val n_lamb = Nutrition(260.0, 19.0, 0.0, 20.0, 0.0, 0.0, 0.18)
private val n_lard = Nutrition(902.0, 0.0, 0.0, 100.0, 0.0, 0.0, 0.01)
private val n_leafy = Nutrition(20.0, 2.0, 3.5, 0.3, 2.0, 1.0, 0.05)
private val n_lemon = Nutrition(29.0, 1.1, 9.0, 0.3, 2.8, 2.5, 0.0)
private val n_lemonade = Nutrition(40.0, 0.0, 10.0, 0.0, 0.0, 9.5, 0.01)
private val n_lentils = Nutrition(352.0, 25.0, 60.0, 1.0, 11.0, 2.0, 0.01)
private val n_lettuce = Nutrition(15.0, 1.4, 2.9, 0.2, 1.3, 0.8, 0.02)
private val n_liqueur = Nutrition(320.0, 0.0, 30.0, 0.0, 0.0, 30.0, 0.0)
private val n_liver = Nutrition(135.0, 20.0, 4.0, 3.6, 0.0, 0.0, 0.2)
private val n_mackerel = Nutrition(205.0, 19.0, 0.0, 14.0, 0.0, 0.0, 0.2)
private val n_mango = Nutrition(60.0, 0.8, 15.0, 0.4, 1.6, 14.0, 0.01)
private val n_margarine = Nutrition(717.0, 0.2, 0.5, 80.0, 0.0, 0.5, 0.4)
private val n_marshmallow = Nutrition(318.0, 1.8, 81.0, 0.2, 0.1, 57.0, 0.08)
private val n_mascarpone = Nutrition(429.0, 4.4, 4.6, 44.0, 0.0, 4.6, 0.1)
private val n_mayo = Nutrition(680.0, 1.0, 1.0, 75.0, 0.0, 1.0, 0.7)
private val n_meatProcessed = Nutrition(280.0, 15.0, 3.0, 23.0, 0.0, 1.5, 2.5)
private val n_melon = Nutrition(34.0, 0.8, 8.0, 0.2, 0.9, 7.0, 0.02)
private val n_mici = Nutrition(280.0, 16.0, 2.0, 23.0, 0.0, 1.0, 1.8)
private val n_milk = Nutrition(64.0, 3.3, 4.8, 3.6, 0.0, 4.8, 0.1)
private val n_milkLow = Nutrition(47.0, 3.4, 5.0, 1.5, 0.0, 5.0, 0.1)
private val n_milkPowder = Nutrition(496.0, 26.0, 38.0, 27.0, 0.0, 38.0, 0.4)
private val n_milkSkim = Nutrition(35.0, 3.4, 5.0, 0.1, 0.0, 5.0, 0.1)
private val n_milkshake = Nutrition(110.0, 3.0, 18.0, 2.5, 0.3, 16.0, 0.12)
private val n_millet = Nutrition(378.0, 11.0, 73.0, 4.2, 8.5, 0.0, 0.01)
private val n_mincedChicken = Nutrition(150.0, 20.0, 0.0, 7.0, 0.0, 0.0, 0.15)
private val n_mozzarella = Nutrition(280.0, 18.0, 3.0, 22.0, 0.0, 1.0, 1.5)
private val n_mushroom = Nutrition(22.0, 3.1, 3.3, 0.3, 1.0, 2.0, 0.01)
private val n_must = Nutrition(70.0, 0.5, 17.0, 0.1, 0.2, 16.0, 0.01)
private val n_mustard = Nutrition(100.0, 4.0, 6.0, 6.0, 3.0, 1.0, 3.0)
private val n_nuggets = Nutrition(260.0, 15.0, 16.0, 15.0, 1.0, 1.0, 1.2)
private val n_nuts = Nutrition(600.0, 20.0, 15.0, 52.0, 8.0, 4.0, 0.02)
private val n_oats = Nutrition(389.0, 17.0, 66.0, 7.0, 10.0, 1.0, 0.01)
private val n_offal = Nutrition(130.0, 18.0, 3.0, 5.0, 0.0, 0.5, 0.25)
private val n_oil = Nutrition(884.0, 0.0, 0.0, 100.0, 0.0, 0.0, 0.0)
private val n_olives = Nutrition(145.0, 1.0, 6.0, 15.0, 3.3, 0.0, 2.5)
private val n_onion = Nutrition(40.0, 1.1, 9.3, 0.1, 1.7, 4.2, 0.01)
private val n_orange = Nutrition(47.0, 0.9, 12.0, 0.1, 2.4, 9.0, 0.0)
private val n_parmesan = Nutrition(431.0, 38.0, 4.1, 29.0, 0.0, 0.9, 1.7)
private val n_pastaDry = Nutrition(371.0, 13.0, 75.0, 1.5, 3.0, 2.7, 0.01)
private val n_pastry = Nutrition(380.0, 7.0, 48.0, 18.0, 2.0, 14.0, 0.8)
private val n_pate = Nutrition(320.0, 12.0, 3.0, 28.0, 0.0, 1.0, 1.8)
private val n_peach = Nutrition(39.0, 0.9, 10.0, 0.3, 1.5, 8.4, 0.0)
private val n_peanut = Nutrition(567.0, 26.0, 16.0, 49.0, 8.5, 4.0, 0.02)
private val n_peanutButter = Nutrition(588.0, 25.0, 20.0, 50.0, 6.0, 9.0, 0.4)
private val n_pear = Nutrition(57.0, 0.4, 15.0, 0.1, 3.1, 10.0, 0.0)
private val n_peasFresh = Nutrition(81.0, 5.4, 14.0, 0.4, 5.7, 5.7, 0.01)
private val n_pepper = Nutrition(31.0, 1.0, 6.0, 0.3, 2.1, 4.2, 0.01)
private val n_pepperSpice = Nutrition(251.0, 10.0, 64.0, 3.3, 25.0, 0.6, 0.05)
private val n_pickles = Nutrition(15.0, 0.5, 3.0, 0.1, 1.0, 1.5, 2.0)
private val n_pineapple = Nutrition(50.0, 0.5, 13.0, 0.1, 1.4, 10.0, 0.01)
private val n_pizzaDough = Nutrition(260.0, 8.0, 50.0, 3.0, 2.0, 2.0, 1.1)
private val n_pizzaFrozen = Nutrition(260.0, 11.0, 33.0, 9.0, 2.0, 4.0, 1.3)
private val n_placinta = Nutrition(300.0, 7.0, 40.0, 12.0, 2.0, 8.0, 0.9)
private val n_plantMilk = Nutrition(45.0, 1.0, 6.0, 1.8, 0.5, 4.0, 0.1)
private val n_plum = Nutrition(46.0, 0.7, 11.0, 0.3, 1.4, 10.0, 0.0)
private val n_pomegranate = Nutrition(83.0, 1.7, 19.0, 1.2, 4.0, 14.0, 0.01)
private val n_popcorn = Nutrition(450.0, 9.0, 60.0, 18.0, 10.0, 1.0, 1.2)
private val n_pork = Nutrition(240.0, 20.0, 0.0, 17.0, 0.0, 0.0, 0.15)
private val n_porkLean = Nutrition(160.0, 22.0, 0.0, 7.5, 0.0, 0.0, 0.15)
private val n_potato = Nutrition(77.0, 2.0, 17.0, 0.1, 2.2, 0.8, 0.01)
private val n_pretzel = Nutrition(380.0, 10.0, 72.0, 6.0, 3.0, 3.0, 2.0)
private val n_prosecco = Nutrition(80.0, 0.2, 2.0, 0.0, 0.0, 1.5, 0.01)
private val n_proteinBar = Nutrition(380.0, 30.0, 35.0, 12.0, 6.0, 12.0, 0.5)
private val n_pudding = Nutrition(120.0, 3.0, 20.0, 3.0, 0.5, 17.0, 0.12)
private val n_puffPastry = Nutrition(400.0, 6.0, 38.0, 25.0, 2.0, 2.0, 1.0)
private val n_pumpkin = Nutrition(26.0, 1.0, 6.5, 0.1, 0.5, 2.8, 0.01)
private val n_pumpkinSeeds = Nutrition(559.0, 30.0, 11.0, 49.0, 6.0, 1.4, 0.02)
private val n_quinoa = Nutrition(368.0, 14.0, 64.0, 6.0, 7.0, 0.0, 0.01)
private val n_raisins = Nutrition(299.0, 3.0, 79.0, 0.5, 4.0, 59.0, 0.03)
private val n_readyMeal = Nutrition(150.0, 6.0, 18.0, 5.5, 2.0, 3.0, 1.0)
private val n_rice = Nutrition(360.0, 7.0, 80.0, 0.6, 1.3, 0.1, 0.01)
private val n_riceBrown = Nutrition(370.0, 7.5, 77.0, 2.7, 3.5, 0.4, 0.01)
private val n_ricotta = Nutrition(174.0, 11.0, 3.0, 13.0, 0.0, 2.7, 0.2)
private val n_roe = Nutrition(180.0, 24.0, 2.0, 8.0, 0.0, 1.0, 2.5)
private val n_rootveg = Nutrition(40.0, 1.0, 9.0, 0.2, 2.5, 4.0, 0.05)
private val n_salami = Nutrition(420.0, 22.0, 2.0, 36.0, 0.0, 1.0, 3.8)
private val n_salmon = Nutrition(208.0, 20.0, 0.0, 13.0, 0.0, 0.0, 0.15)
private val n_salt = Nutrition(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 97.0)
private val n_sardine = Nutrition(208.0, 25.0, 0.0, 11.0, 0.0, 0.0, 1.0)
private val n_sauce = Nutrition(150.0, 2.0, 15.0, 9.0, 1.0, 10.0, 1.8)
private val n_sausage = Nutrition(300.0, 14.0, 2.0, 26.0, 0.0, 1.0, 2.0)
private val n_seafood = Nutrition(90.0, 18.0, 2.0, 1.5, 0.0, 0.0, 0.5)
private val n_seeds = Nutrition(550.0, 20.0, 18.0, 45.0, 10.0, 2.0, 0.02)
private val n_semolina = Nutrition(360.0, 11.0, 73.0, 1.0, 4.0, 0.5, 0.01)
private val n_sesame = Nutrition(573.0, 18.0, 23.0, 50.0, 12.0, 0.3, 0.03)
private val n_shrimp = Nutrition(99.0, 24.0, 0.2, 0.3, 0.0, 0.0, 0.4)
private val n_smokedMeat = Nutrition(250.0, 20.0, 1.0, 18.0, 0.0, 0.5, 3.0)
private val n_smoothie = Nutrition(55.0, 1.0, 12.0, 0.4, 1.5, 10.0, 0.02)
private val n_snackSalty = Nutrition(480.0, 9.0, 62.0, 21.0, 3.0, 2.0, 1.8)
private val n_soda = Nutrition(40.0, 0.0, 10.0, 0.0, 0.0, 10.0, 0.02)
private val n_sodaZero = Nutrition(1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.02)
private val n_sorbet = Nutrition(130.0, 1.0, 32.0, 0.2, 1.0, 28.0, 0.03)
private val n_soupCan = Nutrition(60.0, 2.0, 9.0, 1.5, 1.0, 3.0, 1.0)
private val n_sourCream = Nutrition(198.0, 2.4, 4.6, 19.0, 0.0, 3.4, 0.08)
private val n_soySauce = Nutrition(53.0, 8.0, 5.0, 0.0, 1.0, 1.0, 14.0)
private val n_spice = Nutrition(300.0, 10.0, 55.0, 8.0, 20.0, 5.0, 0.1)
private val n_spinach = Nutrition(23.0, 2.9, 3.6, 0.4, 2.2, 0.4, 0.08)
private val n_spirits = Nutrition(250.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
private val n_sportsDrink = Nutrition(25.0, 0.0, 6.0, 0.0, 0.0, 6.0, 0.05)
private val n_springRoll = Nutrition(200.0, 6.0, 28.0, 7.0, 2.0, 4.0, 1.0)
private val n_strawberry = Nutrition(32.0, 0.7, 7.7, 0.3, 2.0, 4.9, 0.01)
private val n_sugar = Nutrition(387.0, 0.0, 100.0, 0.0, 0.0, 100.0, 0.0)
private val n_sunflowerSeeds = Nutrition(584.0, 21.0, 20.0, 51.0, 9.0, 2.6, 0.02)
private val n_sweetPotato = Nutrition(86.0, 1.6, 20.0, 0.1, 3.0, 4.2, 0.14)
private val n_sweetener = Nutrition(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.01)
private val n_syrup = Nutrition(260.0, 0.0, 65.0, 0.0, 0.0, 64.0, 0.02)
private val n_teaDry = Nutrition(250.0, 20.0, 40.0, 5.0, 10.0, 0.0, 0.05)
private val n_telemea = Nutrition(260.0, 17.0, 1.0, 21.0, 0.0, 1.0, 2.5)
private val n_tofu = Nutrition(76.0, 8.0, 1.9, 4.8, 0.3, 0.6, 0.02)
private val n_tomato = Nutrition(18.0, 0.9, 3.9, 0.2, 1.2, 2.6, 0.01)
private val n_tomatoPaste = Nutrition(82.0, 4.3, 19.0, 0.5, 4.0, 12.0, 0.1)
private val n_tomatoSauce = Nutrition(45.0, 1.5, 8.0, 0.5, 1.5, 5.0, 0.8)
private val n_tropical = Nutrition(65.0, 1.0, 16.0, 0.4, 2.5, 12.0, 0.0)
private val n_tunaCan = Nutrition(170.0, 26.0, 0.0, 7.0, 0.0, 0.0, 1.0)
private val n_tunaWater = Nutrition(116.0, 26.0, 0.0, 1.0, 0.0, 0.0, 0.8)
private val n_turkey = Nutrition(130.0, 24.0, 0.0, 3.0, 0.0, 0.0, 0.15)
private val n_turkishDelight = Nutrition(320.0, 0.5, 80.0, 0.0, 0.0, 72.0, 0.02)
private val n_vegLow = Nutrition(20.0, 1.0, 4.0, 0.2, 1.8, 2.0, 0.02)
private val n_vegMid = Nutrition(35.0, 1.5, 7.0, 0.3, 2.5, 3.5, 0.03)
private val n_vinegar = Nutrition(18.0, 0.0, 0.6, 0.0, 0.0, 0.4, 0.01)
private val n_wafer = Nutrition(500.0, 6.0, 65.0, 24.0, 2.0, 35.0, 0.3)
private val n_walnut = Nutrition(654.0, 15.0, 14.0, 65.0, 7.0, 2.6, 0.0)
private val n_water = Nutrition(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.01)
private val n_wheyCheese = Nutrition(150.0, 12.0, 3.5, 9.0, 0.0, 3.0, 0.3)
private val n_wine = Nutrition(83.0, 0.1, 2.6, 0.0, 0.0, 0.6, 0.01)
private val n_wrap = Nutrition(310.0, 9.0, 55.0, 7.0, 3.0, 2.0, 1.4)
private val n_yeastDry = Nutrition(325.0, 40.0, 41.0, 7.6, 27.0, 0.0, 0.13)
private val n_yogurt = Nutrition(63.0, 3.5, 4.7, 3.3, 0.0, 4.7, 0.1)
private val n_yogurtFruit = Nutrition(85.0, 3.2, 13.0, 2.2, 0.3, 12.0, 0.1)
private val n_yogurtGreek = Nutrition(97.0, 9.0, 3.6, 5.0, 0.0, 3.2, 0.1)
private val n_zacusca = Nutrition(120.0, 2.0, 10.0, 8.0, 3.0, 6.0, 0.8)
private val n_zucchini = Nutrition(17.0, 1.2, 3.1, 0.3, 1.0, 2.5, 0.01)

/** Catalogul complet: 813 produse, impartit in parti ca initializatorul
 *  clasei sa nu depaseasca limita JVM de 64 KB per metoda. */
val CATALOG: List<CatalogProduct> = catalogPart1() + catalogPart2() + catalogPart3() + catalogPart4() + catalogPart5()

private fun catalogPart1(): List<CatalogProduct> = listOf(
    // ---- Legume & Fructe (135) ----
    // Legume
    p("Cartofi", "Potatoes", "🥔", VEG, "kg", 3.5, "Legume", 0.0, n_potato),
    p("Ceapă", "Onions", "🧅", VEG, "kg", 4.0, "Legume", 0.0, n_onion),
    p("Usturoi", "Garlic", "🧄", VEG, "buc", 2.0, "Legume", 50.0, n_garlic),
    p("Roșii", "Tomatoes", "🍅", VEG, "kg", 9.0, "Legume", 0.0, n_tomato),
    p("Castraveți", "Cucumbers", "🥒", VEG, "kg", 7.0, "Legume", 0.0, n_cucumber),
    p("Ardei gras", "Bell peppers", "🫑", VEG, "kg", 12.0, "Legume", 0.0, n_pepper),
    p("Morcovi", "Carrots", "🥕", VEG, "kg", 4.5, "Legume", 0.0, n_carrot),
    p("Varză", "Cabbage", "🥬", VEG, "buc", 6.0, "Legume", 1000.0, n_cabbage),
    p("Salată verde", "Green lettuce", "🥗", VEG, "buc", 4.0, "Legume", 300.0, n_lettuce),
    p("Dovlecel", "Zucchini", "🥒", VEG, "kg", 7.0, "Legume", 0.0, n_zucchini),
    p("Vinete", "Eggplants", "🍆", VEG, "kg", 8.0, "Legume", 0.0, n_eggplant),
    p("Ciuperci", "Mushrooms", "🍄", VEG, "kg", 14.0, "Legume", 0.0, n_mushroom),
    p("Spanac", "Spinach", "🌿", VEG, "pachet", 6.0, "Legume", 200.0, n_spinach),
    p("Broccoli", "Broccoli", "🥦", VEG, "buc", 6.5, "Legume", 400.0, n_broccoli),
    // Fructe
    p("Mere", "Apples", "🍎", VEG, "kg", 6.0, "Fructe", 0.0, n_apple),
    p("Banane", "Bananas", "🍌", VEG, "kg", 7.0, "Fructe", 0.0, n_banana),
    p("Portocale", "Oranges", "🍊", VEG, "kg", 8.0, "Fructe", 0.0, n_orange),
    p("Lămâi", "Lemons", "🍋", VEG, "kg", 9.0, "Fructe", 0.0, n_lemon),
    p("Struguri", "Grapes", "🍇", VEG, "kg", 11.0, "Fructe", 0.0, n_grapes),
    // Verdețuri
    p("Pătrunjel", "Parsley", "🌿", VEG, "buc", 2.0, "Verdețuri", 30.0, n_herb),
    // Legume
    p("Ceapă verde", "Spring onions", "🧅", VEG, "buc", 3.0, "Legume", 80.0, n_onion),
    p("Ceapă roșie", "Red onions", "🧅", VEG, "kg", 5.5, "Legume", 0.0, n_onion),
    p("Ceapă albă", "White onions", "🧅", VEG, "kg", 4.5, "Legume", 0.0, n_onion),
    p("Usturoi verde", "Green garlic", "🧄", VEG, "buc", 3.5, "Legume", 80.0, n_garlic),
    p("Praz", "Leeks", "🌿", VEG, "kg", 9.0, "Legume", 0.0, n_vegLow),
    p("Țelină", "Celeriac", "🌿", VEG, "buc", 5.0, "Legume", 500.0, n_rootveg),
    p("Țelină apio", "Celery stalks", "🌿", VEG, "pachet", 7.0, "Legume", 300.0, n_vegLow),
    p("Păstârnac", "Parsnips", "🥕", VEG, "kg", 8.0, "Legume", 0.0, n_rootveg),
    p("Sfeclă roșie", "Beetroot", "🫜", VEG, "kg", 5.0, "Legume", 0.0, n_beet),
    p("Ridichi", "Radishes", "🫜", VEG, "buc", 3.5, "Legume", 150.0, n_vegLow),
    p("Conopidă", "Cauliflower", "🥦", VEG, "buc", 9.0, "Legume", 800.0, n_cauliflower),
    p("Varză roșie", "Red cabbage", "🥬", VEG, "buc", 7.0, "Legume", 900.0, n_cabbage),
    p("Varză chinezească", "Chinese cabbage", "🥬", VEG, "buc", 8.0, "Legume", 700.0, n_cabbage),
    p("Varză de Bruxelles", "Brussels sprouts", "🥬", VEG, "pachet", 9.0, "Legume", 400.0, n_vegMid),
    p("Fasole verde", "Green beans", "🫛", VEG, "kg", 14.0, "Legume", 0.0, n_beansGreen),
    p("Mazăre proaspătă", "Fresh peas", "🫛", VEG, "kg", 16.0, "Legume", 0.0, n_peasFresh),
    p("Porumb dulce", "Sweet corn", "🌽", VEG, "buc", 3.5, "Legume", 250.0, n_cornFresh),
    p("Dovleac", "Pumpkin", "🎃", VEG, "kg", 4.0, "Legume", 0.0, n_pumpkin),
    p("Cartofi dulci", "Sweet potatoes", "🍠", VEG, "kg", 9.0, "Legume", 0.0, n_sweetPotato),
    p("Cartofi noi", "New potatoes", "🥔", VEG, "kg", 6.0, "Legume", 0.0, n_potato),
    p("Cartofi roșii", "Red potatoes", "🥔", VEG, "kg", 4.5, "Legume", 0.0, n_potato),
    p("Ardei iute", "Chili peppers", "🌶️", VEG, "buc", 1.5, "Legume", 20.0, n_chili),
    p("Ardei capia", "Capia peppers", "🫑", VEG, "kg", 11.0, "Legume", 0.0, n_pepper),
    p("Ardei roșu", "Red bell peppers", "🫑", VEG, "kg", 14.0, "Legume", 0.0, n_pepper),
    p("Ardei galben", "Yellow bell peppers", "🫑", VEG, "kg", 14.0, "Legume", 0.0, n_pepper),
    p("Ardei verde", "Green bell peppers", "🫑", VEG, "kg", 11.0, "Legume", 0.0, n_pepper),
    p("Roșii cherry", "Cherry tomatoes", "🍅", VEG, "pachet", 8.0, "Legume", 250.0, n_tomato),
    p("Roșii prunișoare", "Plum tomatoes", "🍅", VEG, "kg", 10.0, "Legume", 0.0, n_tomato),
    p("Castraveți mici", "Small cucumbers", "🥒", VEG, "kg", 9.0, "Legume", 0.0, n_cucumber),
    p("Salată iceberg", "Iceberg lettuce", "🥗", VEG, "buc", 6.0, "Legume", 450.0, n_lettuce),
    p("Salată romaine", "Romaine lettuce", "🥗", VEG, "buc", 6.5, "Legume", 350.0, n_lettuce),
    p("Salată mixtă", "Mixed salad leaves", "🥗", VEG, "pachet", 7.0, "Legume", 150.0, n_leafy),
    p("Rucola", "Arugula", "🌿", VEG, "pachet", 6.0, "Legume", 100.0, n_leafy),
    p("Baby spanac", "Baby spinach", "🌿", VEG, "pachet", 7.0, "Legume", 150.0, n_spinach),
    p("Kale", "Kale", "🥬", VEG, "pachet", 8.0, "Legume", 200.0, n_leafy),
    p("Mangold", "Swiss chard", "🥬", VEG, "buc", 6.0, "Legume", 250.0, n_leafy),
    p("Andive", "Endives", "🥬", VEG, "pachet", 9.0, "Legume", 300.0, n_vegLow),
    p("Fenicul", "Fennel", "🌿", VEG, "buc", 7.0, "Legume", 300.0, n_vegLow),
    p("Anghinare", "Artichokes", "🌿", VEG, "buc", 8.0, "Legume", 250.0, n_vegMid),
    p("Sparanghel", "Asparagus", "🌿", VEG, "buc", 14.0, "Legume", 250.0, n_vegLow),
    p("Bame", "Okra", "🌿", VEG, "pachet", 10.0, "Legume", 300.0, n_vegMid),
    p("Ghimbir proaspăt", "Fresh ginger", "🫚", VEG, "kg", 24.0, "Legume", 0.0, n_ginger),
    p("Turmeric proaspăt", "Fresh turmeric", "🫚", VEG, "kg", 30.0, "Legume", 0.0, n_ginger),
    p("Hrean proaspăt", "Fresh horseradish", "🌿", VEG, "buc", 6.0, "Legume", 150.0, n_rootveg),
    p("Gulie", "Kohlrabi", "🥬", VEG, "buc", 4.0, "Legume", 300.0, n_vegLow),
    p("Napi", "Turnips", "🫜", VEG, "kg", 6.0, "Legume", 0.0, n_rootveg),
    p("Topinambur", "Jerusalem artichokes", "🥔", VEG, "kg", 12.0, "Legume", 0.0, n_rootveg),
    p("Ciuperci pleurotus", "Oyster mushrooms", "🍄", VEG, "pachet", 10.0, "Legume", 300.0, n_mushroom),
    p("Ciuperci shiitake", "Shiitake mushrooms", "🍄", VEG, "pachet", 16.0, "Legume", 200.0, n_mushroom),
    p("Ciuperci champignon", "Champignon mushrooms", "🍄", VEG, "pachet", 8.0, "Legume", 400.0, n_mushroom),
    p("Hribi proaspeți", "Fresh porcini mushrooms", "🍄", VEG, "kg", 60.0, "Legume", 0.0, n_mushroom),
    p("Gălbiori", "Chanterelle mushrooms", "🍄", VEG, "kg", 55.0, "Legume", 0.0, n_mushroom),
    p("Avocado", "Avocado", "🥑", VEG, "buc", 6.0, "Legume", 150.0, n_avocado),
    p("Pak choi", "Bok choy", "🥬", VEG, "buc", 6.0, "Legume", 250.0, n_leafy),
    p("Valeriană", "Lamb's lettuce", "🌿", VEG, "pachet", 7.0, "Legume", 100.0, n_leafy),
    p("Lobodă", "Orache leaves", "🌿", VEG, "buc", 4.0, "Legume", 150.0, n_leafy),
    p("Ștevie", "Dock leaves", "🌿", VEG, "buc", 4.0, "Legume", 150.0, n_leafy),
    p("Urzici", "Nettles", "🌿", VEG, "pachet", 6.0, "Legume", 200.0, n_leafy),
    p("Leurdă", "Wild garlic", "🌿", VEG, "buc", 5.0, "Legume", 80.0, n_leafy),
    p("Dovlecei rotunzi", "Round zucchini", "🥒", VEG, "kg", 9.0, "Legume", 0.0, n_zucchini),
    // Fructe
    p("Pere", "Pears", "🍐", VEG, "kg", 9.0, "Fructe", 0.0, n_pear),
    p("Piersici", "Peaches", "🍑", VEG, "kg", 11.0, "Fructe", 0.0, n_peach),
    p("Nectarine", "Nectarines", "🍑", VEG, "kg", 12.0, "Fructe", 0.0, n_peach),
    p("Caise", "Apricots", "🍑", VEG, "kg", 14.0, "Fructe", 0.0, n_fruitSweet),
    p("Prune", "Plums", "🫐", VEG, "kg", 8.0, "Fructe", 0.0, n_plum),
    p("Cireșe", "Cherries", "🍒", VEG, "kg", 28.0, "Fructe", 0.0, n_cherry),
    p("Vișine", "Sour cherries", "🍒", VEG, "kg", 18.0, "Fructe", 0.0, n_cherry),
    p("Căpșuni", "Strawberries", "🍓", VEG, "pachet", 12.0, "Fructe", 500.0, n_strawberry),
    p("Zmeură", "Raspberries", "🫐", VEG, "pachet", 14.0, "Fructe", 250.0, n_fruitBerry),
    p("Mure", "Blackberries", "🫐", VEG, "pachet", 14.0, "Fructe", 250.0, n_fruitBerry),
    p("Afine", "Blueberries", "🫐", VEG, "pachet", 15.0, "Fructe", 250.0, n_fruitBerry),
    p("Coacăze roșii", "Red currants", "🍒", VEG, "pachet", 12.0, "Fructe", 250.0, n_fruitBerry),
    p("Coacăze negre", "Black currants", "🫐", VEG, "pachet", 13.0, "Fructe", 250.0, n_fruitBerry),
    p("Agrișe", "Gooseberries", "🫐", VEG, "pachet", 11.0, "Fructe", 300.0, n_fruitBerry),
    p("Pepene verde", "Watermelon", "🍉", VEG, "kg", 3.5, "Fructe", 0.0, n_melon),
    p("Pepene galben", "Cantaloupe melon", "🍈", VEG, "kg", 7.0, "Fructe", 0.0, n_melon),
    p("Ananas", "Pineapple", "🍍", VEG, "buc", 12.0, "Fructe", 1200.0, n_pineapple),
    p("Mango", "Mango", "🥭", VEG, "buc", 9.0, "Fructe", 300.0, n_mango),
    p("Kiwi", "Kiwi", "🥝", VEG, "kg", 16.0, "Fructe", 0.0, n_kiwi),
    p("Papaya", "Papaya", "🥭", VEG, "buc", 14.0, "Fructe", 600.0, n_tropical),
    p("Fructul pasiunii", "Passion fruit", "🟣", VEG, "buc", 4.0, "Fructe", 60.0, n_tropical),
    p("Rodie", "Pomegranate", "🍎", VEG, "buc", 8.0, "Fructe", 300.0, n_pomegranate),
    p("Smochine proaspete", "Fresh figs", "🟣", VEG, "pachet", 16.0, "Fructe", 300.0, n_fruitSweet),
    p("Grapefruit", "Grapefruit", "🍊", VEG, "kg", 10.0, "Fructe", 0.0, n_citrus),
    p("Lime", "Lime", "🍋‍🟩", VEG, "kg", 18.0, "Fructe", 0.0, n_citrus),
    p("Mandarine", "Mandarins", "🍊", VEG, "kg", 9.0, "Fructe", 0.0, n_citrus),
    p("Clementine", "Clementines", "🍊", VEG, "kg", 10.0, "Fructe", 0.0, n_citrus),
    p("Pomelo", "Pomelo", "🍊", VEG, "buc", 12.0, "Fructe", 900.0, n_citrus),
    p("Mere verzi", "Green apples", "🍏", VEG, "kg", 7.0, "Fructe", 0.0, n_apple),
    p("Mere roșii", "Red apples", "🍎", VEG, "kg", 6.5, "Fructe", 0.0, n_apple),
    p("Struguri negri", "Black grapes", "🍇", VEG, "kg", 12.0, "Fructe", 0.0, n_grapes),
    p("Struguri albi", "White grapes", "🍇", VEG, "kg", 11.0, "Fructe", 0.0, n_grapes),
    p("Gutui", "Quinces", "🍐", VEG, "kg", 10.0, "Fructe", 0.0, n_fruitSweet),
    p("Kaki", "Persimmon", "🍊", VEG, "buc", 5.0, "Fructe", 180.0, n_tropical),
    p("Litchi", "Lychee", "🍒", VEG, "pachet", 16.0, "Fructe", 300.0, n_tropical),
    p("Rambutan", "Rambutan", "🍒", VEG, "pachet", 18.0, "Fructe", 300.0, n_tropical),
    p("Dragon fruit", "Dragon fruit", "🐉", VEG, "buc", 16.0, "Fructe", 350.0, n_tropical),
    p("Cocos proaspăt", "Fresh coconut", "🥥", VEG, "buc", 8.0, "Fructe", 500.0, n_coconutFresh),
    p("Cătină", "Sea buckthorn berries", "🟠", VEG, "pachet", 14.0, "Fructe", 300.0, n_fruitBerry),
    p("Măceșe", "Rose hips", "🍒", VEG, "pachet", 10.0, "Fructe", 300.0, n_fruitBerry),
    p("Dude", "Mulberries", "🫐", VEG, "pachet", 12.0, "Fructe", 300.0, n_fruitBerry),
    p("Corcodușe", "Cherry plums", "🫐", VEG, "kg", 7.0, "Fructe", 0.0, n_plum),
    p("Piersici plate", "Flat peaches", "🍑", VEG, "kg", 14.0, "Fructe", 0.0, n_peach),
    // Verdețuri
    p("Mărar", "Dill", "🌿", VEG, "buc", 2.0, "Verdețuri", 30.0, n_herb),
    p("Leuștean", "Lovage", "🌿", VEG, "buc", 2.5, "Verdețuri", 30.0, n_herb),
    p("Coriandru proaspăt", "Fresh coriander", "🌿", VEG, "buc", 3.0, "Verdețuri", 30.0, n_herb),
    p("Busuioc proaspăt", "Fresh basil", "🌿", VEG, "buc", 8.0, "Verdețuri", 50.0, n_herb),
    p("Mentă proaspătă", "Fresh mint", "🌿", VEG, "buc", 3.0, "Verdețuri", 30.0, n_herb),
    p("Rozmarin proaspăt", "Fresh rosemary", "🌿", VEG, "pachet", 5.0, "Verdețuri", 30.0, n_herb),
    p("Cimbru proaspăt", "Fresh thyme", "🌿", VEG, "pachet", 5.0, "Verdețuri", 30.0, n_herb),
    p("Oregano proaspăt", "Fresh oregano", "🌿", VEG, "pachet", 5.0, "Verdețuri", 30.0, n_herb),
    p("Tarhon proaspăt", "Fresh tarragon", "🌿", VEG, "buc", 3.5, "Verdețuri", 30.0, n_herb),
    p("Salvie proaspătă", "Fresh sage", "🌿", VEG, "pachet", 5.0, "Verdețuri", 30.0, n_herb),
    p("Arpagic", "Chives", "🌿", VEG, "pachet", 5.0, "Verdețuri", 30.0, n_herb),
    p("Frunze de țelină", "Celery leaves", "🌿", VEG, "buc", 2.5, "Verdețuri", 50.0, n_herb),
    // ---- Lactate & Ouă (64) ----
    // Lapte
    p("Lapte", "Milk", "🥛", DAIRY, "l", 7.0, "Lapte", 0.0, n_milk),
    // Ouă
    p("Ouă", "Eggs", "🥚", DAIRY, "buc", 1.2, "Ouă", 55.0, n_egg),
    // Brânzeturi
    p("Brânză telemea", "Telemea cheese", "🧀", DAIRY, "kg", 32.0, "Brânzeturi", 0.0, n_telemea),
    p("Cașcaval", "Cascaval cheese", "🧀", DAIRY, "kg", 42.0, "Brânzeturi", 0.0, n_cascaval),
    // Iaurturi
    p("Iaurt", "Yogurt", "🍶", DAIRY, "buc", 3.5, "Iaurturi", 150.0, n_yogurt),
    // Smântână & frișcă
    p("Smântână", "Sour cream", "🍶", DAIRY, "buc", 6.0, "Smântână & frișcă", 200.0, n_sourCream),
    // Unt & margarină
    p("Unt", "Butter", "🧈", DAIRY, "buc", 11.0, "Unt & margarină", 200.0, n_butter),
    // Brânzeturi
    p("Brânză de vaci", "Cottage cheese", "🧀", DAIRY, "kg", 24.0, "Brânzeturi", 0.0, n_cottage),
    p("Mozzarella", "Mozzarella", "🧀", DAIRY, "buc", 8.0, "Brânzeturi", 125.0, n_mozzarella),
    // Lapte fermentat
    p("Kefir", "Kefir", "🥛", DAIRY, "l", 8.0, "Lapte fermentat", 0.0, n_kefir),
    // Lapte
    p("Lapte integral", "Whole milk", "🥛", DAIRY, "l", 7.5, "Lapte", 0.0, n_milk),
    p("Lapte semidegresat", "Semi-skimmed milk", "🥛", DAIRY, "l", 7.0, "Lapte", 0.0, n_milkLow),
    p("Lapte degresat", "Skimmed milk", "🥛", DAIRY, "l", 6.5, "Lapte", 0.0, n_milkSkim),
    p("Lapte fără lactoză", "Lactose-free milk", "🥛", DAIRY, "l", 9.0, "Lapte", 0.0, n_milkLow),
    p("Lapte de capră", "Goat milk", "🥛", DAIRY, "l", 12.0, "Lapte", 0.0, n_milk),
    p("Lapte de oaie", "Sheep milk", "🥛", DAIRY, "l", 13.0, "Lapte", 0.0, n_milk),
    p("Lapte condensat", "Condensed milk", "🥫", DAIRY, "cutie", 9.0, "Lapte", 397.0, n_condensed),
    p("Lapte praf", "Milk powder", "🥛", DAIRY, "pachet", 18.0, "Lapte", 400.0, n_milkPowder),
    // Smântână & frișcă
    p("Frișcă lichidă", "Liquid cream", "🍶", DAIRY, "buc", 8.0, "Smântână & frișcă", 200.0, n_cream),
    p("Frișcă spray", "Whipped cream spray", "🍦", DAIRY, "buc", 12.0, "Smântână & frișcă", 250.0, n_cream),
    p("Smântână pentru gătit", "Cooking cream", "🍶", DAIRY, "buc", 7.0, "Smântână & frișcă", 200.0, n_cream),
    // Iaurturi
    p("Iaurt grecesc", "Greek yogurt", "🍶", DAIRY, "buc", 6.0, "Iaurturi", 150.0, n_yogurtGreek),
    p("Iaurt cu fructe", "Fruit yogurt", "🍓", DAIRY, "buc", 4.0, "Iaurturi", 150.0, n_yogurtFruit),
    p("Iaurt de băut", "Drinking yogurt", "🥛", DAIRY, "buc", 5.0, "Iaurturi", 330.0, n_yogurtFruit),
    // Lapte fermentat
    p("Sana", "Sana fermented milk", "🥛", DAIRY, "l", 8.0, "Lapte fermentat", 0.0, n_kefir),
    p("Lapte bătut", "Buttermilk", "🥛", DAIRY, "l", 7.0, "Lapte fermentat", 0.0, n_milkLow),
    // Brânzeturi
    p("Brânză feta", "Feta cheese", "🧀", DAIRY, "pachet", 14.0, "Brânzeturi", 200.0, n_feta),
    p("Brânză de burduf", "Burduf cheese", "🧀", DAIRY, "kg", 55.0, "Brânzeturi", 0.0, n_cheeseSoft),
    p("Brânză de capră", "Goat cheese", "🧀", DAIRY, "pachet", 16.0, "Brânzeturi", 200.0, n_cheeseSoft),
    p("Brânză de oaie", "Sheep cheese", "🧀", DAIRY, "kg", 48.0, "Brânzeturi", 0.0, n_telemea),
    p("Caș proaspăt", "Fresh curd cheese", "🧀", DAIRY, "kg", 30.0, "Brânzeturi", 0.0, n_cottage),
    p("Urdă", "Urda whey cheese", "🧀", DAIRY, "kg", 26.0, "Brânzeturi", 0.0, n_wheyCheese),
    p("Ricotta", "Ricotta", "🧀", DAIRY, "buc", 9.0, "Brânzeturi", 250.0, n_ricotta),
    p("Mascarpone", "Mascarpone", "🧀", DAIRY, "buc", 13.0, "Brânzeturi", 250.0, n_mascarpone),
    p("Cremă de brânză", "Cream cheese", "🧀", DAIRY, "buc", 8.0, "Brânzeturi", 200.0, n_creamCheese),
)

private fun catalogPart2(): List<CatalogProduct> = listOf(
    p("Brânză topită", "Processed cheese", "🧀", DAIRY, "pachet", 9.0, "Brânzeturi", 200.0, n_creamCheese),
    p("Brânză cu mucegai albastru", "Blue cheese", "🧀", DAIRY, "pachet", 18.0, "Brânzeturi", 150.0, n_cheeseBlue),
    p("Brie", "Brie cheese", "🧀", DAIRY, "pachet", 16.0, "Brânzeturi", 200.0, n_cheeseSoft),
    p("Camembert", "Camembert cheese", "🧀", DAIRY, "pachet", 16.0, "Brânzeturi", 250.0, n_cheeseSoft),
    p("Parmezan", "Parmesan", "🧀", DAIRY, "pachet", 22.0, "Brânzeturi", 200.0, n_parmesan),
    p("Grana Padano", "Grana Padano", "🧀", DAIRY, "pachet", 20.0, "Brânzeturi", 200.0, n_parmesan),
    p("Cheddar", "Cheddar cheese", "🧀", DAIRY, "pachet", 15.0, "Brânzeturi", 200.0, n_cheeseHard),
    p("Gouda", "Gouda cheese", "🧀", DAIRY, "pachet", 14.0, "Brânzeturi", 200.0, n_cheeseHard),
    p("Emmental", "Emmental cheese", "🧀", DAIRY, "pachet", 16.0, "Brânzeturi", 200.0, n_cheeseHard),
    p("Edam", "Edam cheese", "🧀", DAIRY, "pachet", 13.0, "Brânzeturi", 200.0, n_cheeseHard),
    p("Halloumi", "Halloumi cheese", "🧀", DAIRY, "pachet", 18.0, "Brânzeturi", 225.0, n_cheeseHard),
    p("Burrata", "Burrata", "🧀", DAIRY, "buc", 14.0, "Brânzeturi", 125.0, n_mozzarella),
    p("Mozzarella rasă", "Grated mozzarella", "🧀", DAIRY, "pachet", 12.0, "Brânzeturi", 200.0, n_mozzarella),
    p("Cașcaval ras", "Grated cascaval", "🧀", DAIRY, "pachet", 13.0, "Brânzeturi", 200.0, n_cascaval),
    p("Cașcaval afumat", "Smoked cascaval", "🧀", DAIRY, "kg", 48.0, "Brânzeturi", 0.0, n_cascaval),
    p("Telemea de oaie", "Sheep telemea", "🧀", DAIRY, "kg", 42.0, "Brânzeturi", 0.0, n_telemea),
    p("Telemea de capră", "Goat telemea", "🧀", DAIRY, "kg", 45.0, "Brânzeturi", 0.0, n_telemea),
    // Unt & margarină
    p("Unt sărat", "Salted butter", "🧈", DAIRY, "buc", 11.5, "Unt & margarină", 200.0, n_butter),
    p("Unt clarificat (ghee)", "Ghee clarified butter", "🧈", DAIRY, "buc", 28.0, "Unt & margarină", 250.0, n_butter),
    p("Margarină", "Margarine", "🧈", DAIRY, "buc", 6.0, "Unt & margarină", 250.0, n_margarine),
    // Ouă
    p("Ouă de prepeliță", "Quail eggs", "🥚", DAIRY, "pachet", 9.0, "Ouă", 120.0, n_egg),
    p("Ouă bio", "Organic eggs", "🥚", DAIRY, "pachet", 14.0, "Ouă", 550.0, n_egg),
    p("Albuș de ou", "Egg whites", "🥚", DAIRY, "buc", 10.0, "Ouă", 500.0, n_eggWhite),
    // Alternative vegetale
    p("Tofu", "Tofu", "⬜", DAIRY, "pachet", 9.0, "Alternative vegetale", 200.0, n_tofu),
    p("Lapte de soia", "Soy milk", "🥛", DAIRY, "l", 9.0, "Alternative vegetale", 0.0, n_plantMilk),
    p("Lapte de ovăz", "Oat milk", "🥛", DAIRY, "l", 10.0, "Alternative vegetale", 0.0, n_plantMilk),
    p("Lapte de migdale", "Almond milk", "🥛", DAIRY, "l", 11.0, "Alternative vegetale", 0.0, n_plantMilk),
    p("Iaurt vegetal", "Plant-based yogurt", "🍶", DAIRY, "buc", 6.0, "Alternative vegetale", 150.0, n_plantMilk),
    p("Brânză vegetală", "Vegan cheese", "🧀", DAIRY, "pachet", 14.0, "Alternative vegetale", 200.0, n_cheeseSoft),
    // ---- Carne & Pește (104) ----
    // Pui
    p("Piept de pui", "Chicken breast", "🍗", MEAT, "kg", 26.0, "Pui", 0.0, n_chickenBreast),
    p("Pulpe de pui", "Chicken legs", "🍗", MEAT, "kg", 18.0, "Pui", 0.0, n_chickenThigh),
    // Carne tocată
    p("Carne tocată", "Minced meat", "🥩", MEAT, "kg", 30.0, "Carne tocată", 0.0, n_groundMeat),
    // Porc
    p("Carne de porc", "Pork meat", "🥩", MEAT, "kg", 28.0, "Porc", 0.0, n_pork),
    // Mezeluri
    p("Cârnați", "Sausages", "🌭", MEAT, "kg", 34.0, "Mezeluri", 0.0, n_sausage),
    p("Bacon", "Bacon", "🥓", MEAT, "pachet", 12.0, "Mezeluri", 200.0, n_bacon),
    p("Șuncă", "Ham", "🥓", MEAT, "pachet", 14.0, "Mezeluri", 200.0, n_ham),
    p("Salam", "Salami", "🥓", MEAT, "buc", 16.0, "Mezeluri", 350.0, n_salami),
    // Pește
    p("Pește file", "Fish fillet", "🐟", MEAT, "kg", 38.0, "Pește", 0.0, n_fishWhite),
    // Conserve de pește
    p("Ton conservă", "Canned tuna", "🐟", MEAT, "cutie", 9.0, "Conserve de pește", 160.0, n_tunaCan),
    // Pui
    p("Aripi de pui", "Chicken wings", "🍗", MEAT, "kg", 16.0, "Pui", 0.0, n_chickenThigh),
    p("Pui întreg", "Whole chicken", "🍗", MEAT, "kg", 19.0, "Pui", 0.0, n_chickenWhole),
    p("Ficat de pui", "Chicken liver", "🍗", MEAT, "kg", 14.0, "Pui", 0.0, n_liver),
    p("Pipote de pui", "Chicken gizzards", "🍗", MEAT, "kg", 13.0, "Pui", 0.0, n_offal),
    p("Inimi de pui", "Chicken hearts", "🍗", MEAT, "kg", 15.0, "Pui", 0.0, n_offal),
    // Carne tocată
    p("Carne tocată de pui", "Minced chicken", "🍗", MEAT, "kg", 24.0, "Carne tocată", 0.0, n_mincedChicken),
    // Curcan
    p("Piept de curcan", "Turkey breast", "🦃", MEAT, "kg", 34.0, "Curcan", 0.0, n_turkey),
    p("Pulpe de curcan", "Turkey legs", "🦃", MEAT, "kg", 26.0, "Curcan", 0.0, n_turkey),
    // Carne tocată
    p("Carne tocată de curcan", "Minced turkey", "🦃", MEAT, "kg", 30.0, "Carne tocată", 0.0, n_turkey),
    // Rață & gâscă
    p("Rață întreagă", "Whole duck", "🦆", MEAT, "kg", 32.0, "Rață & gâscă", 0.0, n_duck),
    p("Piept de rață", "Duck breast", "🦆", MEAT, "kg", 55.0, "Rață & gâscă", 0.0, n_duck),
    p("Gâscă", "Goose", "🦢", MEAT, "kg", 38.0, "Rață & gâscă", 0.0, n_duck),
    // Porc
    p("Ceafă de porc", "Pork neck", "🥩", MEAT, "kg", 30.0, "Porc", 0.0, n_pork),
    p("Cotlet de porc", "Pork chops", "🥩", MEAT, "kg", 29.0, "Porc", 0.0, n_porkLean),
    p("Mușchi de porc", "Pork tenderloin", "🥩", MEAT, "kg", 38.0, "Porc", 0.0, n_porkLean),
    p("Pulpă de porc", "Pork leg", "🥩", MEAT, "kg", 27.0, "Porc", 0.0, n_porkLean),
    p("Spata de porc", "Pork shoulder", "🥩", MEAT, "kg", 26.0, "Porc", 0.0, n_pork),
    p("Coaste de porc", "Pork ribs", "🥩", MEAT, "kg", 32.0, "Porc", 0.0, n_pork),
    p("Rasol de porc", "Pork hock", "🥩", MEAT, "kg", 22.0, "Porc", 0.0, n_pork),
    p("Slănină", "Pork fatback", "🥓", MEAT, "kg", 24.0, "Porc", 0.0, n_bacon),
    p("Osânză", "Lard", "⬜", MEAT, "kg", 18.0, "Porc", 0.0, n_lard),
    // Carne tocată
    p("Carne tocată de porc", "Minced pork", "🥩", MEAT, "kg", 28.0, "Carne tocată", 0.0, n_groundMeat),
    // Porc
    p("Ficat de porc", "Pork liver", "🥩", MEAT, "kg", 16.0, "Porc", 0.0, n_liver),
    // Vită
    p("Carne de vită", "Beef meat", "🥩", MEAT, "kg", 48.0, "Vită", 0.0, n_beef),
    p("Mușchi de vită", "Beef tenderloin", "🥩", MEAT, "kg", 95.0, "Vită", 0.0, n_beefLean),
    p("Antricot de vită", "Beef ribeye", "🥩", MEAT, "kg", 85.0, "Vită", 0.0, n_beef),
    p("Pulpă de vită", "Beef leg", "🥩", MEAT, "kg", 52.0, "Vită", 0.0, n_beefLean),
    // Carne tocată
    p("Carne tocată de vită", "Minced beef", "🥩", MEAT, "kg", 46.0, "Carne tocată", 0.0, n_beef),
    // Vită
    p("Ficat de vită", "Beef liver", "🥩", MEAT, "kg", 28.0, "Vită", 0.0, n_liver),
    p("Limbă de vită", "Beef tongue", "🥩", MEAT, "kg", 42.0, "Vită", 0.0, n_offal),
    p("Oase de vită pentru supă", "Beef soup bones", "🦴", MEAT, "kg", 14.0, "Vită", 0.0, n_beef),
    // Miel
    p("Miel", "Lamb meat", "🍖", MEAT, "kg", 55.0, "Miel", 0.0, n_lamb),
    p("Pulpă de miel", "Lamb leg", "🍖", MEAT, "kg", 62.0, "Miel", 0.0, n_lamb),
    p("Cotlet de miel", "Lamb chops", "🍖", MEAT, "kg", 75.0, "Miel", 0.0, n_lamb),
    // Carne tocată
    p("Carne tocată de miel", "Minced lamb", "🍖", MEAT, "kg", 52.0, "Carne tocată", 0.0, n_lamb),
    // Miel
    p("Organe de miel", "Lamb offal", "🍖", MEAT, "kg", 30.0, "Miel", 0.0, n_offal),
    // Alte cărnuri
    p("Iepure", "Rabbit meat", "🐇", MEAT, "kg", 45.0, "Alte cărnuri", 0.0, n_turkey),
    // Mezeluri
    p("Cârnați afumați", "Smoked sausages", "🌭", MEAT, "kg", 42.0, "Mezeluri", 0.0, n_sausage),
    p("Cârnați proaspeți", "Fresh sausages", "🌭", MEAT, "kg", 36.0, "Mezeluri", 0.0, n_sausage),
    p("Cârnați de Pleșcoi", "Plescoi sausages", "🌭", MEAT, "kg", 58.0, "Mezeluri", 0.0, n_sausage),
    p("Mici", "Mici grilled meat rolls", "🌭", MEAT, "kg", 40.0, "Mezeluri", 0.0, n_mici),
    p("Crenvurști", "Hot dog sausages", "🌭", MEAT, "pachet", 14.0, "Mezeluri", 300.0, n_hotdog),
    p("Parizer", "Parizer sausage", "🥓", MEAT, "kg", 26.0, "Mezeluri", 0.0, n_meatProcessed),
    p("Mortadella", "Mortadella", "🥓", MEAT, "pachet", 16.0, "Mezeluri", 200.0, n_meatProcessed),
    p("Prosciutto crudo", "Prosciutto", "🥓", MEAT, "pachet", 24.0, "Mezeluri", 100.0, n_ham),
    p("Pastramă de porc", "Pork pastrami", "🥓", MEAT, "kg", 52.0, "Mezeluri", 0.0, n_smokedMeat),
    p("Pastramă de vită", "Beef pastrami", "🥓", MEAT, "kg", 68.0, "Mezeluri", 0.0, n_smokedMeat),
    p("Kaizer", "Smoked pork loin", "🥓", MEAT, "kg", 44.0, "Mezeluri", 0.0, n_smokedMeat),
    p("Mușchi file afumat", "Smoked pork fillet", "🥓", MEAT, "kg", 48.0, "Mezeluri", 0.0, n_smokedMeat),
    p("Șuncă de pui", "Chicken ham", "🥓", MEAT, "pachet", 13.0, "Mezeluri", 200.0, n_ham),
    p("Șuncă de curcan", "Turkey ham", "🥓", MEAT, "pachet", 15.0, "Mezeluri", 200.0, n_ham),
    p("Salam de Sibiu", "Sibiu salami", "🥓", MEAT, "buc", 34.0, "Mezeluri", 350.0, n_salami),
    p("Salam uscat", "Dry salami", "🥓", MEAT, "buc", 22.0, "Mezeluri", 300.0, n_salami),
    p("Chorizo", "Chorizo", "🌭", MEAT, "buc", 20.0, "Mezeluri", 250.0, n_salami),
    p("Pate de ficat", "Liver pate", "🥫", MEAT, "cutie", 6.0, "Mezeluri", 100.0, n_pate),
    p("Tobă", "Toba head cheese", "🥓", MEAT, "kg", 36.0, "Mezeluri", 0.0, n_meatProcessed),
    p("Lebăr", "Lebar liver sausage", "🌭", MEAT, "kg", 30.0, "Mezeluri", 0.0, n_pate),
    p("Sângerete", "Blood sausage", "🌭", MEAT, "kg", 32.0, "Mezeluri", 0.0, n_sausage),
    p("Caltaboș", "Caltabos sausage", "🌭", MEAT, "kg", 34.0, "Mezeluri", 0.0, n_sausage),
    p("Jumări", "Pork cracklings", "🥓", MEAT, "pachet", 12.0, "Mezeluri", 200.0, n_bacon),
    p("Șorici", "Pork rind", "🥓", MEAT, "kg", 20.0, "Mezeluri", 0.0, n_bacon),
    // Pește
    p("Somon proaspăt", "Fresh salmon", "🐟", MEAT, "kg", 75.0, "Pește", 0.0, n_salmon),
    p("File de somon", "Salmon fillet", "🐟", MEAT, "kg", 95.0, "Pește", 0.0, n_salmon),
    p("Păstrăv", "Trout", "🐟", MEAT, "kg", 42.0, "Pește", 0.0, n_fishWhite),
    p("Doradă", "Sea bream", "🐟", MEAT, "kg", 55.0, "Pește", 0.0, n_fishWhite),
    p("Biban de mare", "Sea bass", "🐟", MEAT, "kg", 58.0, "Pește", 0.0, n_fishWhite),
    p("Macrou", "Mackerel", "🐟", MEAT, "kg", 28.0, "Pește", 0.0, n_mackerel),
    p("Hering", "Herring", "🐟", MEAT, "kg", 24.0, "Pește", 0.0, n_mackerel),
    p("Sardine proaspete", "Fresh sardines", "🐟", MEAT, "kg", 26.0, "Pește", 0.0, n_sardine),
    p("Ton proaspăt", "Fresh tuna", "🐟", MEAT, "kg", 110.0, "Pește", 0.0, n_tunaWater),
    p("Cod", "Cod", "🐟", MEAT, "kg", 52.0, "Pește", 0.0, n_fishWhite),
    p("Merluciu", "Hake", "🐟", MEAT, "kg", 36.0, "Pește", 0.0, n_fishWhite),
    p("Șalău", "Pike-perch", "🐟", MEAT, "kg", 58.0, "Pește", 0.0, n_fishWhite),
    p("Știucă", "Pike", "🐟", MEAT, "kg", 44.0, "Pește", 0.0, n_fishWhite),
    p("Crap", "Carp", "🐟", MEAT, "kg", 30.0, "Pește", 0.0, n_fishWhite),
    p("Somn", "Catfish", "🐟", MEAT, "kg", 40.0, "Pește", 0.0, n_fishWhite),
    p("Scrumbie", "Black Sea shad", "🐟", MEAT, "kg", 48.0, "Pește", 0.0, n_mackerel),
    p("Anșoa", "Anchovies", "🐟", MEAT, "pachet", 14.0, "Pește", 100.0, n_sardine),
    // Fructe de mare
    p("Creveți", "Shrimp", "🦐", MEAT, "kg", 65.0, "Fructe de mare", 0.0, n_shrimp),
    p("Midii", "Mussels", "🦪", MEAT, "kg", 28.0, "Fructe de mare", 0.0, n_seafood),
    p("Calamar", "Squid", "🦑", MEAT, "kg", 48.0, "Fructe de mare", 0.0, n_seafood),
    p("Caracatiță", "Octopus", "🐙", MEAT, "kg", 72.0, "Fructe de mare", 0.0, n_seafood),
    p("Scoici", "Clams", "🦪", MEAT, "kg", 38.0, "Fructe de mare", 0.0, n_seafood),
    p("Homar", "Lobster", "🦞", MEAT, "kg", 180.0, "Fructe de mare", 0.0, n_seafood),
    p("Crab", "Crab", "🦀", MEAT, "kg", 120.0, "Fructe de mare", 0.0, n_seafood),
    // Pește
    p("Icre de crap", "Carp roe", "🐟", MEAT, "buc", 18.0, "Pește", 100.0, n_roe),
    p("Icre de somon", "Salmon roe", "🐟", MEAT, "buc", 45.0, "Pește", 100.0, n_roe),
    p("Salată de icre", "Roe salad", "🐟", MEAT, "buc", 12.0, "Pește", 150.0, n_roe),
    // Conserve de pește
    p("Sardine conservă", "Canned sardines", "🥫", MEAT, "cutie", 8.0, "Conserve de pește", 125.0, n_sardine),
    p("Macrou conservă", "Canned mackerel", "🥫", MEAT, "cutie", 10.0, "Conserve de pește", 170.0, n_mackerel),
    // Pește
    p("Hering marinat", "Pickled herring", "🐟", MEAT, "pachet", 16.0, "Pește", 300.0, n_mackerel),
    p("Somon afumat", "Smoked salmon", "🐟", MEAT, "pachet", 26.0, "Pește", 100.0, n_salmon),
    // Conserve de pește
    p("Ton în ulei", "Tuna in oil", "🥫", MEAT, "cutie", 10.0, "Conserve de pește", 160.0, n_tunaCan),
    p("Ton în suc propriu", "Tuna in brine", "🥫", MEAT, "cutie", 10.0, "Conserve de pește", 160.0, n_tunaWater),
    // ---- Panificație (49) ----
    // Pâine
    p("Pâine", "Bread", "🍞", BAKERY, "buc", 5.0, "Pâine", 500.0, n_bread),
    // Chifle & cornuri
    p("Chifle", "Bread rolls", "🥖", BAKERY, "pachet", 6.0, "Chifle & cornuri", 300.0, n_bun),
    // Lipii & tortilla
    p("Lipii", "Flatbreads", "🫓", BAKERY, "pachet", 7.0, "Lipii & tortilla", 300.0, n_wrap),
    // Patiserie
    p("Croissant", "Croissant", "🥐", BAKERY, "buc", 4.5, "Patiserie", 70.0, n_croissant),
    // Pâine
    p("Pâine integrală", "Wholemeal bread", "🍞", BAKERY, "buc", 7.0, "Pâine", 500.0, n_breadWhole),
    p("Pâine albă", "White bread", "🍞", BAKERY, "buc", 5.0, "Pâine", 500.0, n_bread),
    p("Pâine de secară", "Rye bread", "🍞", BAKERY, "buc", 8.0, "Pâine", 500.0, n_breadWhole),
    p("Pâine cu semințe", "Seeded bread", "🍞", BAKERY, "buc", 8.5, "Pâine", 500.0, n_breadWhole),
    p("Pâine fără gluten", "Gluten-free bread", "🍞", BAKERY, "buc", 14.0, "Pâine", 400.0, n_bread),
    p("Pâine toast", "Toast bread", "🍞", BAKERY, "pachet", 7.0, "Pâine", 500.0, n_bread),
    p("Pâine țărănească", "Country bread", "🍞", BAKERY, "buc", 9.0, "Pâine", 800.0, n_bread),
    p("Baguette", "Baguette", "🥖", BAKERY, "buc", 4.0, "Pâine", 250.0, n_bread),
    p("Franzelă", "French loaf", "🥖", BAKERY, "buc", 4.5, "Pâine", 400.0, n_bread),
    // Chifle & cornuri
    p("Cornuri simple", "Plain bread horns", "🥐", BAKERY, "pachet", 6.0, "Chifle & cornuri", 300.0, n_bun),
    // Patiserie
    p("Corn cu ciocolată", "Chocolate roll", "🥐", BAKERY, "buc", 5.0, "Patiserie", 80.0, n_pastry),
    // Covrigi
    p("Covrigi", "Pretzels", "🥨", BAKERY, "buc", 2.5, "Covrigi", 80.0, n_pretzel),
    p("Covrigi cu susan", "Sesame pretzels", "🥨", BAKERY, "buc", 3.0, "Covrigi", 80.0, n_pretzel),
    // Chifle & cornuri
    p("Bagels", "Bagels", "🥯", BAKERY, "pachet", 10.0, "Chifle & cornuri", 300.0, n_bagel),
    // Patiserie
    p("Brioche", "Brioche", "🍞", BAKERY, "buc", 10.0, "Patiserie", 400.0, n_pastry),
    // Cozonac & pască
    p("Cozonac", "Cozonac sweet bread", "🍞", BAKERY, "buc", 28.0, "Cozonac & pască", 800.0, n_cozonac),
    p("Cozonac cu nucă", "Walnut cozonac", "🍞", BAKERY, "buc", 34.0, "Cozonac & pască", 800.0, n_cozonac),
    p("Panettone", "Panettone", "🍞", BAKERY, "buc", 38.0, "Cozonac & pască", 750.0, n_cozonac),
    // Plăcinte
    p("Plăcintă cu brânză", "Cheese pie", "🥧", BAKERY, "buc", 8.0, "Plăcinte", 150.0, n_placinta),
    p("Plăcintă cu mere", "Apple pie", "🥧", BAKERY, "buc", 8.0, "Plăcinte", 150.0, n_placinta),
    p("Ștrudel cu mere", "Apple strudel", "🥧", BAKERY, "buc", 7.5, "Plăcinte", 120.0, n_pastry),
    p("Merdenea", "Cheese pastry", "🥧", BAKERY, "buc", 6.0, "Plăcinte", 120.0, n_placinta),
    p("Dobrogeană", "Dobrogeana cheese pie", "🥧", BAKERY, "buc", 9.0, "Plăcinte", 200.0, n_placinta),
    // Pizza & aluaturi
    p("Pizza proaspătă", "Fresh pizza", "🍕", BAKERY, "buc", 24.0, "Pizza & aluaturi", 450.0, n_pizzaFrozen),
    p("Blat de pizza", "Pizza base", "🍕", BAKERY, "pachet", 10.0, "Pizza & aluaturi", 400.0, n_pizzaDough),
    p("Aluat de pizza", "Pizza dough", "🍕", BAKERY, "pachet", 8.0, "Pizza & aluaturi", 400.0, n_pizzaDough),
    p("Aluat foietaj", "Puff pastry dough", "🥧", BAKERY, "pachet", 9.0, "Pizza & aluaturi", 400.0, n_puffPastry),
    p("Aluat de plăcintă", "Pie dough", "🥧", BAKERY, "pachet", 8.0, "Pizza & aluaturi", 400.0, n_pizzaDough),
    p("Foi de plăcintă", "Filo pastry sheets", "🥧", BAKERY, "pachet", 7.0, "Pizza & aluaturi", 400.0, n_filo),
    // Lipii & tortilla
    p("Tortilla", "Tortilla wraps", "🌯", BAKERY, "pachet", 9.0, "Lipii & tortilla", 320.0, n_wrap),
    p("Pita", "Pita bread", "🫓", BAKERY, "pachet", 8.0, "Lipii & tortilla", 300.0, n_wrap),
    p("Naan", "Naan bread", "🫓", BAKERY, "pachet", 10.0, "Lipii & tortilla", 280.0, n_wrap),
    // Gustări de panificație
    p("Grisine", "Breadsticks", "🥖", BAKERY, "pachet", 6.0, "Gustări de panificație", 150.0, n_cracker),
)

private fun catalogPart3(): List<CatalogProduct> = listOf(
    p("Pesmet", "Breadcrumbs", "🍞", BAKERY, "pachet", 5.0, "Gustări de panificație", 400.0, n_breadcrumbs),
    p("Crutoane", "Croutons", "🍞", BAKERY, "pachet", 6.0, "Gustări de panificație", 150.0, n_cracker),
    // Pâine
    p("Pâine prăjită feliată", "Rusks", "🍞", BAKERY, "pachet", 7.0, "Pâine", 300.0, n_bread),
    // Lipii & tortilla
    p("Turte", "Flatbread turte", "🫓", BAKERY, "pachet", 6.0, "Lipii & tortilla", 300.0, n_wrap),
    // Cozonac & pască
    p("Colaci", "Colaci bread rings", "🥨", BAKERY, "buc", 6.0, "Cozonac & pască", 200.0, n_bun),
    p("Pască", "Pasca Easter bread", "🍞", BAKERY, "buc", 32.0, "Cozonac & pască", 800.0, n_cozonac),
    // Prăjituri
    p("Prăjitură de casă", "Homemade cake", "🍰", BAKERY, "buc", 10.0, "Prăjituri", 120.0, n_cakeBakery),
    p("Tort", "Cake", "🎂", BAKERY, "buc", 85.0, "Prăjituri", 1200.0, n_cakeBakery),
    p("Eclere", "Eclairs", "🍰", BAKERY, "pachet", 16.0, "Prăjituri", 300.0, n_cakeBakery),
    p("Amandine", "Amandina cake", "🍰", BAKERY, "pachet", 18.0, "Prăjituri", 300.0, n_cakeBakery),
    p("Savarine", "Savarina cakes", "🍰", BAKERY, "pachet", 16.0, "Prăjituri", 300.0, n_cakeBakery),
    p("Papanași", "Papanasi doughnuts", "🍩", BAKERY, "pachet", 18.0, "Prăjituri", 400.0, n_pastry),
    // ---- Băcănie (204) ----
    // Paste
    p("Paste", "Pasta", "🍝", PANTRY, "pachet", 6.0, "Paste", 500.0, n_pastaDry),
    // Orez & cereale
    p("Orez", "Rice", "🍚", PANTRY, "kg", 8.0, "Orez & cereale", 0.0, n_rice),
    // Făină & mălai
    p("Făină", "Flour", "🌾", PANTRY, "kg", 4.0, "Făină & mălai", 0.0, n_flour),
    p("Mălai", "Cornmeal", "🌽", PANTRY, "kg", 5.0, "Făină & mălai", 0.0, n_cornmeal),
    // Zahăr & îndulcitori
    p("Zahăr", "Sugar", "🍬", PANTRY, "kg", 5.5, "Zahăr & îndulcitori", 0.0, n_sugar),
    // Uleiuri
    p("Ulei", "Cooking oil", "🫒", PANTRY, "l", 9.0, "Uleiuri", 0.0, n_oil),
    // Condimente
    p("Sare", "Salt", "🧂", PANTRY, "pachet", 2.5, "Condimente", 1000.0, n_salt),
    p("Piper", "Black pepper", "🧂", PANTRY, "pachet", 4.0, "Condimente", 50.0, n_pepperSpice),
    // Leguminoase
    p("Fasole uscată", "Dried beans", "🫘", PANTRY, "kg", 10.0, "Leguminoase", 0.0, n_beansDry),
    p("Linte", "Lentils", "🫘", PANTRY, "pachet", 7.0, "Leguminoase", 500.0, n_lentils),
    // Conserve
    p("Năut conservă", "Canned chickpeas", "🫘", PANTRY, "cutie", 6.0, "Conserve", 400.0, n_chickpeaCan),
    p("Porumb conservă", "Canned corn", "🌽", PANTRY, "cutie", 5.5, "Conserve", 340.0, n_cornCan),
    p("Măsline", "Olives", "🫒", PANTRY, "cutie", 10.0, "Conserve", 350.0, n_olives),
    // Sosuri
    p("Sos de roșii", "Tomato sauce", "🍅", PANTRY, "cutie", 5.0, "Sosuri", 400.0, n_tomatoSauce),
    p("Ketchup", "Ketchup", "🍅", PANTRY, "buc", 8.0, "Sosuri", 500.0, n_ketchup),
    p("Maioneză", "Mayonnaise", "🥫", PANTRY, "buc", 10.0, "Sosuri", 400.0, n_mayo),
    p("Muștar", "Mustard", "🥫", PANTRY, "buc", 6.0, "Sosuri", 300.0, n_mustard),
    // Cafea & ceai
    p("Cafea", "Coffee", "☕", PANTRY, "pachet", 28.0, "Cafea & ceai", 500.0, n_coffeeDry),
    p("Ceai", "Tea", "🍵", PANTRY, "cutie", 9.0, "Cafea & ceai", 40.0, n_teaDry),
    // Dulcețuri & miere
    p("Miere", "Honey", "🍯", PANTRY, "buc", 24.0, "Dulcețuri & miere", 500.0, n_honey),
    p("Gem", "Jam", "🍓", PANTRY, "buc", 12.0, "Dulcețuri & miere", 370.0, n_jam),
    // Mic dejun
    p("Cereale", "Breakfast cereals", "🥣", PANTRY, "cutie", 14.0, "Mic dejun", 500.0, n_cereal),
    p("Ovăz", "Oats", "🥣", PANTRY, "pachet", 8.0, "Mic dejun", 500.0, n_oats),
    // Paste
    p("Spaghete", "Spaghetti", "🍝", PANTRY, "pachet", 6.0, "Paste", 500.0, n_pastaDry),
    p("Penne", "Penne pasta", "🍝", PANTRY, "pachet", 6.0, "Paste", 500.0, n_pastaDry),
    p("Fusilli", "Fusilli pasta", "🍝", PANTRY, "pachet", 6.0, "Paste", 500.0, n_pastaDry),
    p("Tagliatelle", "Tagliatelle", "🍝", PANTRY, "pachet", 9.0, "Paste", 500.0, n_pastaDry),
    p("Foi de lasagna", "Lasagna sheets", "🍝", PANTRY, "pachet", 10.0, "Paste", 500.0, n_pastaDry),
    p("Macaroane", "Macaroni", "🍝", PANTRY, "pachet", 6.0, "Paste", 500.0, n_pastaDry),
    p("Tăiței de casă", "Homemade noodles", "🍜", PANTRY, "pachet", 8.0, "Paste", 400.0, n_pastaDry),
    p("Fidea", "Vermicelli noodles", "🍜", PANTRY, "pachet", 5.0, "Paste", 200.0, n_pastaDry),
    p("Paste integrale", "Wholemeal pasta", "🍝", PANTRY, "pachet", 8.0, "Paste", 500.0, n_pastaDry),
    p("Paste fără gluten", "Gluten-free pasta", "🍝", PANTRY, "pachet", 12.0, "Paste", 400.0, n_pastaDry),
    p("Noodles asiatici", "Asian noodles", "🍜", PANTRY, "pachet", 7.0, "Paste", 250.0, n_pastaDry),
    p("Ramen instant", "Instant ramen", "🍜", PANTRY, "pachet", 5.0, "Paste", 85.0, n_instantNoodles),
    // Orez & cereale
    p("Orez basmati", "Basmati rice", "🍚", PANTRY, "pachet", 14.0, "Orez & cereale", 1000.0, n_rice),
    p("Orez brun", "Brown rice", "🍚", PANTRY, "pachet", 11.0, "Orez & cereale", 1000.0, n_riceBrown),
    p("Orez pentru sushi", "Sushi rice", "🍚", PANTRY, "pachet", 16.0, "Orez & cereale", 1000.0, n_rice),
    p("Orez arborio", "Arborio rice", "🍚", PANTRY, "pachet", 15.0, "Orez & cereale", 1000.0, n_rice),
    p("Quinoa", "Quinoa", "🌾", PANTRY, "pachet", 18.0, "Orez & cereale", 500.0, n_quinoa),
    p("Couscous", "Couscous", "🌾", PANTRY, "pachet", 9.0, "Orez & cereale", 500.0, n_couscous),
    p("Bulgur", "Bulgur", "🌾", PANTRY, "pachet", 8.0, "Orez & cereale", 500.0, n_bulgur),
    p("Hrișcă", "Buckwheat", "🌾", PANTRY, "pachet", 10.0, "Orez & cereale", 500.0, n_buckwheat),
    p("Mei", "Millet", "🌾", PANTRY, "pachet", 8.0, "Orez & cereale", 500.0, n_millet),
    p("Arpacaș", "Pearl barley", "🌾", PANTRY, "pachet", 6.0, "Orez & cereale", 500.0, n_barley),
    // Făină & mălai
    p("Griș", "Semolina", "🌾", PANTRY, "pachet", 5.0, "Făină & mălai", 500.0, n_semolina),
    p("Făină integrală", "Wholemeal flour", "🌾", PANTRY, "kg", 6.0, "Făină & mălai", 0.0, n_flourWhole),
    p("Făină de migdale", "Almond flour", "🌾", PANTRY, "pachet", 24.0, "Făină & mălai", 250.0, n_almond),
    p("Făină fără gluten", "Gluten-free flour", "🌾", PANTRY, "pachet", 14.0, "Făină & mălai", 1000.0, n_flour),
    p("Amidon de porumb", "Corn starch", "🌽", PANTRY, "pachet", 6.0, "Făină & mălai", 400.0, n_cornStarch),
    // Uleiuri
    p("Ulei de măsline", "Olive oil", "🫒", PANTRY, "l", 38.0, "Uleiuri", 0.0, n_oil),
    p("Ulei de floarea-soarelui", "Sunflower oil", "🌻", PANTRY, "l", 9.0, "Uleiuri", 0.0, n_oil),
    p("Ulei de rapiță", "Rapeseed oil", "🫒", PANTRY, "l", 11.0, "Uleiuri", 0.0, n_oil),
    p("Ulei de cocos", "Coconut oil", "🥥", PANTRY, "buc", 18.0, "Uleiuri", 400.0, n_oil),
    p("Ulei de susan", "Sesame oil", "🫒", PANTRY, "buc", 16.0, "Uleiuri", 250.0, n_oil),
    // Oțet & sosuri asiatice
    p("Oțet de mere", "Apple cider vinegar", "🍎", PANTRY, "buc", 8.0, "Oțet & sosuri asiatice", 500.0, n_vinegar),
    p("Oțet balsamic", "Balsamic vinegar", "🍇", PANTRY, "buc", 14.0, "Oțet & sosuri asiatice", 250.0, n_vinegar),
    p("Oțet de vin", "Wine vinegar", "🍇", PANTRY, "buc", 7.0, "Oțet & sosuri asiatice", 500.0, n_vinegar),
    p("Sos de soia", "Soy sauce", "🥢", PANTRY, "buc", 10.0, "Oțet & sosuri asiatice", 250.0, n_soySauce),
    p("Sos teriyaki", "Teriyaki sauce", "🥢", PANTRY, "buc", 12.0, "Oțet & sosuri asiatice", 250.0, n_sauce),
    // Sosuri
    p("Sos picant", "Hot sauce", "🌶️", PANTRY, "buc", 9.0, "Sosuri", 150.0, n_sauce),
    p("Sos barbecue", "Barbecue sauce", "🍖", PANTRY, "buc", 10.0, "Sosuri", 350.0, n_sauce),
    p("Sos pesto", "Pesto sauce", "🌿", PANTRY, "buc", 12.0, "Sosuri", 190.0, n_sauce),
    p("Sos alb pentru paste", "White pasta sauce", "🍝", PANTRY, "buc", 9.0, "Sosuri", 350.0, n_sauce),
    p("Sos de usturoi", "Garlic sauce", "🧄", PANTRY, "buc", 8.0, "Sosuri", 250.0, n_sauce),
    p("Hrean la borcan", "Jarred horseradish", "🌿", PANTRY, "buc", 7.0, "Sosuri", 200.0, n_sauce),
    // Conserve
    p("Zacuscă", "Zacusca vegetable spread", "🍆", PANTRY, "buc", 13.0, "Conserve", 350.0, n_zacusca),
    p("Salată de vinete la borcan", "Jarred eggplant salad", "🍆", PANTRY, "buc", 12.0, "Conserve", 300.0, n_zacusca),
    p("Humus", "Hummus", "🫘", PANTRY, "buc", 10.0, "Conserve", 200.0, n_hummus),
    p("Guacamole", "Guacamole", "🥑", PANTRY, "buc", 14.0, "Conserve", 200.0, n_avocado),
    p("Fasole conservă", "Canned beans", "🥫", PANTRY, "cutie", 6.0, "Conserve", 400.0, n_cannedBeans),
    p("Fasole roșie conservă", "Canned kidney beans", "🥫", PANTRY, "cutie", 6.5, "Conserve", 400.0, n_cannedBeans),
    p("Linte conservă", "Canned lentils", "🥫", PANTRY, "cutie", 6.0, "Conserve", 400.0, n_cannedBeans),
    p("Mazăre conservă", "Canned peas", "🥫", PANTRY, "cutie", 5.5, "Conserve", 400.0, n_cannedVeg),
    p("Roșii decojite conservă", "Canned peeled tomatoes", "🍅", PANTRY, "cutie", 6.0, "Conserve", 400.0, n_tomatoSauce),
    p("Bulion", "Tomato paste", "🍅", PANTRY, "buc", 6.0, "Conserve", 360.0, n_tomatoPaste),
    p("Suc de roșii pentru gătit", "Tomato juice for cooking", "🍅", PANTRY, "l", 7.0, "Conserve", 0.0, n_tomatoSauce),
    // Murături
    p("Castraveți murați", "Pickled cucumbers", "🥒", PANTRY, "buc", 10.0, "Murături", 700.0, n_pickles),
    p("Gogoșari murați", "Pickled gogosari peppers", "🫑", PANTRY, "buc", 12.0, "Murături", 700.0, n_pickles),
    p("Varză murată", "Sauerkraut", "🥬", PANTRY, "kg", 9.0, "Murături", 0.0, n_pickles),
    p("Sfeclă murată", "Pickled beetroot", "🫜", PANTRY, "buc", 9.0, "Murături", 500.0, n_pickles),
    // Conserve
    p("Ardei copți la borcan", "Roasted peppers in jar", "🫑", PANTRY, "buc", 12.0, "Conserve", 500.0, n_cannedVeg),
    p("Ciuperci conservă", "Canned mushrooms", "🍄", PANTRY, "cutie", 7.0, "Conserve", 400.0, n_cannedVeg),
    p("Măsline negre", "Black olives", "🫒", PANTRY, "cutie", 11.0, "Conserve", 350.0, n_olives),
    p("Măsline verzi", "Green olives", "🫒", PANTRY, "cutie", 11.0, "Conserve", 350.0, n_olives),
    p("Măsline kalamata", "Kalamata olives", "🫒", PANTRY, "cutie", 16.0, "Conserve", 350.0, n_olives),
    p("Capere", "Capers", "🫒", PANTRY, "buc", 9.0, "Conserve", 100.0, n_pickles),
    p("Anghinare conservă", "Canned artichokes", "🥫", PANTRY, "cutie", 12.0, "Conserve", 400.0, n_cannedVeg),
    p("Lapte de cocos conservă", "Canned coconut milk", "🥥", PANTRY, "cutie", 10.0, "Conserve", 400.0, n_coconutMilkCan),
    p("Compot de piersici", "Peach compote", "🍑", PANTRY, "cutie", 9.0, "Conserve", 820.0, n_cannedFruit),
    p("Compot de vișine", "Sour cherry compote", "🍒", PANTRY, "buc", 11.0, "Conserve", 720.0, n_cannedFruit),
    p("Ananas conservă", "Canned pineapple", "🍍", PANTRY, "cutie", 9.0, "Conserve", 565.0, n_cannedFruit),
    // Supe
    p("Supă instant", "Instant soup", "🍲", PANTRY, "pachet", 3.5, "Supe", 60.0, n_soupCan),
    p("Cuburi de supă", "Stock cubes", "🍲", PANTRY, "pachet", 7.0, "Supe", 120.0, n_bouillon),
    p("Borș", "Bors fermented bran drink", "🍲", PANTRY, "l", 5.0, "Supe", 0.0, n_soupCan),
    // Leguminoase
    p("Fasole albă uscată", "Dried white beans", "🫘", PANTRY, "kg", 11.0, "Leguminoase", 0.0, n_beansDry),
    p("Fasole roșie uscată", "Dried kidney beans", "🫘", PANTRY, "kg", 13.0, "Leguminoase", 0.0, n_beansDry),
    p("Năut uscat", "Dried chickpeas", "🫘", PANTRY, "pachet", 8.0, "Leguminoase", 500.0, n_beansDry),
    p("Linte roșie", "Red lentils", "🫘", PANTRY, "pachet", 8.0, "Leguminoase", 500.0, n_lentils),
    p("Linte verde", "Green lentils", "🫘", PANTRY, "pachet", 8.0, "Leguminoase", 500.0, n_lentils),
    p("Mazăre uscată", "Dried split peas", "🫛", PANTRY, "pachet", 6.0, "Leguminoase", 500.0, n_beansDry),
    p("Soia uscată", "Dried soybeans", "🫘", PANTRY, "pachet", 9.0, "Leguminoase", 500.0, n_beansDry),
    p("Fasole mung", "Mung beans", "🫘", PANTRY, "pachet", 10.0, "Leguminoase", 500.0, n_beansDry),
    // Condimente
    p("Boia dulce", "Sweet paprika", "🌶️", PANTRY, "pachet", 4.0, "Condimente", 50.0, n_spice),
    p("Boia iute", "Hot paprika", "🌶️", PANTRY, "pachet", 4.0, "Condimente", 50.0, n_spice),
    p("Curry", "Curry powder", "🍛", PANTRY, "pachet", 6.0, "Condimente", 50.0, n_spice),
    p("Turmeric pudră", "Turmeric powder", "🟡", PANTRY, "pachet", 6.0, "Condimente", 50.0, n_spice),
    p("Scorțișoară", "Cinnamon", "🟤", PANTRY, "pachet", 5.0, "Condimente", 30.0, n_spice),
    p("Nucșoară", "Nutmeg", "🟤", PANTRY, "pachet", 7.0, "Condimente", 30.0, n_spice),
    p("Cuișoare", "Cloves", "🟤", PANTRY, "pachet", 7.0, "Condimente", 30.0, n_spice),
    p("Cardamom", "Cardamom", "🌿", PANTRY, "pachet", 12.0, "Condimente", 30.0, n_spice),
    p("Chimen", "Caraway seeds", "🌿", PANTRY, "pachet", 4.0, "Condimente", 50.0, n_spice),
    p("Chimion", "Cumin", "🌿", PANTRY, "pachet", 5.0, "Condimente", 50.0, n_spice),
    p("Coriandru pudră", "Ground coriander", "🌿", PANTRY, "pachet", 5.0, "Condimente", 50.0, n_spice),
    p("Busuioc uscat", "Dried basil", "🌿", PANTRY, "pachet", 4.0, "Condimente", 30.0, n_herbDry),
    p("Oregano uscat", "Dried oregano", "🌿", PANTRY, "pachet", 4.0, "Condimente", 30.0, n_herbDry),
    p("Cimbru uscat", "Dried thyme", "🌿", PANTRY, "pachet", 4.0, "Condimente", 30.0, n_herbDry),
    p("Rozmarin uscat", "Dried rosemary", "🌿", PANTRY, "pachet", 4.5, "Condimente", 30.0, n_herbDry),
    p("Foi de dafin", "Bay leaves", "🌿", PANTRY, "pachet", 3.5, "Condimente", 20.0, n_herbDry),
    p("Pătrunjel uscat", "Dried parsley", "🌿", PANTRY, "pachet", 3.5, "Condimente", 30.0, n_herbDry),
    p("Mărar uscat", "Dried dill", "🌿", PANTRY, "pachet", 3.5, "Condimente", 30.0, n_herbDry),
    p("Usturoi pudră", "Garlic powder", "🧄", PANTRY, "pachet", 5.0, "Condimente", 50.0, n_spice),
    p("Ceapă pudră", "Onion powder", "🧅", PANTRY, "pachet", 5.0, "Condimente", 50.0, n_spice),
    p("Ghimbir pudră", "Ground ginger", "🫚", PANTRY, "pachet", 5.0, "Condimente", 50.0, n_spice),
    p("Fulgi de chili", "Chili flakes", "🌶️", PANTRY, "pachet", 5.0, "Condimente", 50.0, n_spice),
    p("Piper alb", "White pepper", "🧂", PANTRY, "pachet", 5.0, "Condimente", 50.0, n_pepperSpice),
    p("Sare de mare", "Sea salt", "🧂", PANTRY, "pachet", 4.0, "Condimente", 500.0, n_salt),
    p("Sare iodată", "Iodized salt", "🧂", PANTRY, "pachet", 2.5, "Condimente", 1000.0, n_salt),
    p("Condiment pentru grătar", "Barbecue seasoning", "🍖", PANTRY, "pachet", 6.0, "Condimente", 80.0, n_spice),
    p("Condiment pentru pui", "Chicken seasoning", "🍗", PANTRY, "pachet", 6.0, "Condimente", 80.0, n_spice),
    p("Amestec de condimente pentru supă", "Soup seasoning mix", "🍲", PANTRY, "pachet", 5.0, "Condimente", 200.0, n_bouillon),
    p("Șofran", "Saffron", "🟡", PANTRY, "pachet", 25.0, "Condimente", 1.0, n_spice),
    // Arome & prafuri
    p("Esență de vanilie", "Vanilla extract", "🌿", PANTRY, "buc", 10.0, "Arome & prafuri", 30.0, n_syrup),
    p("Esență de rom", "Rum essence", "🌿", PANTRY, "buc", 4.0, "Arome & prafuri", 25.0, n_syrup),
    p("Praf de copt", "Baking powder", "🧁", PANTRY, "pachet", 2.0, "Arome & prafuri", 50.0, null),
    p("Bicarbonat de sodiu", "Baking soda", "🧁", PANTRY, "pachet", 3.0, "Arome & prafuri", 200.0, null),
    p("Drojdie uscată", "Dry yeast", "🍞", PANTRY, "pachet", 3.0, "Arome & prafuri", 25.0, n_yeastDry),
    p("Drojdie proaspătă", "Fresh yeast", "🍞", PANTRY, "buc", 2.5, "Arome & prafuri", 25.0, n_yeastDry),
    p("Gelatină", "Gelatin", "🍮", PANTRY, "pachet", 5.0, "Arome & prafuri", 50.0, n_gelatin),
    p("Agar-agar", "Agar agar", "🍮", PANTRY, "pachet", 14.0, "Arome & prafuri", 50.0, n_gelatin),
    p("Cacao", "Cocoa powder", "🍫", PANTRY, "pachet", 12.0, "Arome & prafuri", 250.0, n_cocoa),
    // Zahăr & îndulcitori
    p("Zahăr brun", "Brown sugar", "🟤", PANTRY, "pachet", 7.0, "Zahăr & îndulcitori", 500.0, n_sugar),
    p("Zahăr pudră", "Icing sugar", "🍬", PANTRY, "pachet", 5.0, "Zahăr & îndulcitori", 500.0, n_sugar),
    p("Zahăr vanilat", "Vanilla sugar", "🍬", PANTRY, "pachet", 2.0, "Zahăr & îndulcitori", 40.0, n_sugar),
    p("Îndulcitor", "Sweetener", "🍬", PANTRY, "cutie", 12.0, "Zahăr & îndulcitori", 100.0, n_sweetener),
    p("Stevia", "Stevia sweetener", "🌿", PANTRY, "cutie", 14.0, "Zahăr & îndulcitori", 100.0, n_sweetener),
    p("Sirop de arțar", "Maple syrup", "🍁", PANTRY, "buc", 28.0, "Zahăr & îndulcitori", 250.0, n_syrup),
    p("Sirop de agave", "Agave syrup", "🌵", PANTRY, "buc", 18.0, "Zahăr & îndulcitori", 350.0, n_syrup),
    // Dulcețuri & miere
    p("Dulceață de vișine", "Sour cherry jam", "🍒", PANTRY, "buc", 15.0, "Dulcețuri & miere", 370.0, n_jam),
    p("Dulceață de nuci verzi", "Green walnut jam", "🌰", PANTRY, "buc", 20.0, "Dulcețuri & miere", 370.0, n_jam),
    p("Marmeladă", "Marmalade", "🍊", PANTRY, "buc", 12.0, "Dulcețuri & miere", 370.0, n_jam),
    p("Cremă de ciocolată", "Chocolate spread", "🍫", PANTRY, "buc", 18.0, "Dulcețuri & miere", 400.0, n_chocolateSpread),
    p("Unt de arahide", "Peanut butter", "🥜", PANTRY, "buc", 16.0, "Dulcețuri & miere", 350.0, n_peanutButter),
    p("Unt de migdale", "Almond butter", "🌰", PANTRY, "buc", 28.0, "Dulcețuri & miere", 250.0, n_peanutButter),
    p("Tahini", "Tahini", "🌿", PANTRY, "buc", 18.0, "Dulcețuri & miere", 300.0, n_sesame),
    // Nuci & semințe
    p("Nuci", "Walnuts", "🌰", PANTRY, "pachet", 18.0, "Nuci & semințe", 200.0, n_walnut),
    p("Migdale", "Almonds", "🌰", PANTRY, "pachet", 20.0, "Nuci & semințe", 200.0, n_almond),
    p("Alune de pădure", "Hazelnuts", "🌰", PANTRY, "pachet", 18.0, "Nuci & semințe", 200.0, n_nuts),
)

private fun catalogPart4(): List<CatalogProduct> = listOf(
    p("Arahide", "Peanuts", "🥜", PANTRY, "pachet", 9.0, "Nuci & semințe", 300.0, n_peanut),
    p("Caju", "Cashews", "🌰", PANTRY, "pachet", 20.0, "Nuci & semințe", 200.0, n_nuts),
    p("Fistic", "Pistachios", "🌰", PANTRY, "pachet", 24.0, "Nuci & semințe", 200.0, n_nuts),
    p("Nuci pecan", "Pecan nuts", "🌰", PANTRY, "pachet", 24.0, "Nuci & semințe", 200.0, n_walnut),
    p("Semințe de floarea-soarelui", "Sunflower seeds", "🌻", PANTRY, "pachet", 6.0, "Nuci & semințe", 200.0, n_sunflowerSeeds),
    p("Semințe de dovleac", "Pumpkin seeds", "🎃", PANTRY, "pachet", 12.0, "Nuci & semințe", 200.0, n_pumpkinSeeds),
    p("Semințe de susan", "Sesame seeds", "🌿", PANTRY, "pachet", 7.0, "Nuci & semințe", 200.0, n_sesame),
    p("Semințe de in", "Flax seeds", "🌿", PANTRY, "pachet", 7.0, "Nuci & semințe", 250.0, n_flax),
    p("Semințe de chia", "Chia seeds", "🌿", PANTRY, "pachet", 14.0, "Nuci & semințe", 250.0, n_chia),
    p("Semințe de cânepă", "Hemp seeds", "🌿", PANTRY, "pachet", 16.0, "Nuci & semințe", 250.0, n_seeds),
    // Fructe uscate
    p("Stafide", "Raisins", "🍇", PANTRY, "pachet", 7.0, "Fructe uscate", 200.0, n_raisins),
    p("Curmale uscate", "Dried dates", "🌴", PANTRY, "pachet", 12.0, "Fructe uscate", 250.0, n_driedFruit),
    p("Smochine uscate", "Dried figs", "🟣", PANTRY, "pachet", 14.0, "Fructe uscate", 250.0, n_driedFruit),
    p("Caise uscate", "Dried apricots", "🍑", PANTRY, "pachet", 13.0, "Fructe uscate", 250.0, n_driedFruit),
    p("Prune uscate", "Dried prunes", "🫐", PANTRY, "pachet", 11.0, "Fructe uscate", 250.0, n_driedFruit),
    p("Merișoare uscate", "Dried cranberries", "🍒", PANTRY, "pachet", 13.0, "Fructe uscate", 200.0, n_driedFruit),
    p("Fulgi de cocos", "Desiccated coconut", "🥥", PANTRY, "pachet", 8.0, "Fructe uscate", 200.0, n_coconutFlakes),
    // Nuci & semințe
    p("Mix de nuci", "Mixed nuts", "🌰", PANTRY, "pachet", 18.0, "Nuci & semințe", 250.0, n_nuts),
    // Fructe uscate
    p("Mix de fructe uscate", "Trail mix", "🌰", PANTRY, "pachet", 14.0, "Fructe uscate", 250.0, n_driedFruit),
    // Mic dejun
    p("Cereale cu ciocolată", "Chocolate cereals", "🥣", PANTRY, "cutie", 15.0, "Mic dejun", 500.0, n_cereal),
    p("Musli", "Muesli", "🥣", PANTRY, "pachet", 14.0, "Mic dejun", 500.0, n_oats),
    p("Granola", "Granola", "🥣", PANTRY, "pachet", 16.0, "Mic dejun", 400.0, n_cereal),
    p("Fulgi de porumb", "Cornflakes", "🥣", PANTRY, "cutie", 12.0, "Mic dejun", 500.0, n_cereal),
    p("Fulgi de ovăz fini", "Fine oat flakes", "🥣", PANTRY, "pachet", 7.0, "Mic dejun", 500.0, n_oats),
    // Cafea & ceai
    p("Cafea boabe", "Coffee beans", "☕", PANTRY, "pachet", 42.0, "Cafea & ceai", 1000.0, n_coffeeDry),
    p("Cafea măcinată", "Ground coffee", "☕", PANTRY, "pachet", 24.0, "Cafea & ceai", 500.0, n_coffeeDry),
    p("Cafea instant", "Instant coffee", "☕", PANTRY, "buc", 22.0, "Cafea & ceai", 200.0, n_coffeeDry),
    p("Cafea decofeinizată", "Decaffeinated coffee", "☕", PANTRY, "pachet", 26.0, "Cafea & ceai", 250.0, n_coffeeDry),
    p("Capsule de cafea", "Coffee capsules", "☕", PANTRY, "cutie", 28.0, "Cafea & ceai", 100.0, n_coffeeDry),
    p("Ceai negru", "Black tea", "🍵", PANTRY, "cutie", 10.0, "Cafea & ceai", 50.0, n_teaDry),
    p("Ceai verde", "Green tea", "🍵", PANTRY, "cutie", 11.0, "Cafea & ceai", 50.0, n_teaDry),
    p("Ceai de mușețel", "Chamomile tea", "🍵", PANTRY, "cutie", 8.0, "Cafea & ceai", 40.0, n_teaDry),
    p("Ceai de mentă", "Mint tea", "🍵", PANTRY, "cutie", 8.0, "Cafea & ceai", 40.0, n_teaDry),
    p("Ceai de fructe", "Fruit tea", "🍵", PANTRY, "cutie", 9.0, "Cafea & ceai", 60.0, n_teaDry),
    p("Ciocolată caldă instant", "Instant hot chocolate", "🍫", PANTRY, "pachet", 14.0, "Cafea & ceai", 400.0, n_cocoa),
    p("Matcha", "Matcha tea", "🍵", PANTRY, "pachet", 32.0, "Cafea & ceai", 100.0, n_teaDry),
    // Gustări sărate
    p("Chipsuri de cartofi", "Potato chips", "🥔", PANTRY, "pachet", 8.0, "Gustări sărate", 150.0, n_chips),
    p("Chipsuri tortilla", "Tortilla chips", "🌮", PANTRY, "pachet", 9.0, "Gustări sărate", 200.0, n_chips),
    p("Covrigei sărați", "Salty pretzel sticks", "🥨", PANTRY, "pachet", 5.0, "Gustări sărate", 200.0, n_snackSalty),
    p("Alune sărate", "Salted peanuts", "🥜", PANTRY, "pachet", 8.0, "Gustări sărate", 200.0, n_peanut),
    p("Popcorn pentru microunde", "Microwave popcorn", "🍿", PANTRY, "pachet", 5.0, "Gustări sărate", 100.0, n_popcorn),
    p("Popcorn gata preparat", "Ready popcorn", "🍿", PANTRY, "pachet", 6.0, "Gustări sărate", 100.0, n_popcorn),
    p("Crackers", "Crackers", "🍘", PANTRY, "pachet", 7.0, "Gustări sărate", 200.0, n_cracker),
    p("Biscuiți sărați", "Salty crackers", "🍘", PANTRY, "pachet", 7.0, "Gustări sărate", 200.0, n_cracker),
    p("Sticksuri", "Stick snacks", "🥖", PANTRY, "pachet", 4.0, "Gustări sărate", 150.0, n_snackSalty),
    p("Pufuleți", "Corn puffs", "🌽", PANTRY, "pachet", 4.0, "Gustări sărate", 80.0, n_snackSalty),
    // ---- Băuturi (54) ----
    // Apă
    p("Apă minerală", "Mineral water", "💧", DRINKS, "l", 2.5, "Apă", 0.0, n_water),
    // Sucuri
    p("Suc de portocale", "Orange juice", "🧃", DRINKS, "l", 9.0, "Sucuri", 0.0, n_juiceOrange),
    // Băuturi carbogazoase
    p("Cola", "Cola", "🥤", DRINKS, "l", 6.0, "Băuturi carbogazoase", 0.0, n_cola),
    // Bere
    p("Bere", "Beer", "🍺", DRINKS, "buc", 5.0, "Bere", 500.0, n_beer),
    // Vin
    p("Vin", "Wine", "🍷", DRINKS, "buc", 28.0, "Vin", 750.0, n_wine),
    // Apă
    p("Apă plată", "Still water", "💧", DRINKS, "l", 2.0, "Apă", 0.0, n_water),
    p("Apă carbogazoasă", "Sparkling water", "💧", DRINKS, "l", 2.5, "Apă", 0.0, n_water),
    p("Apă cu aromă", "Flavoured water", "💧", DRINKS, "l", 4.5, "Apă", 0.0, n_sodaZero),
    // Sucuri
    p("Suc de mere", "Apple juice", "🧃", DRINKS, "l", 8.0, "Sucuri", 0.0, n_juice),
    p("Suc de ananas", "Pineapple juice", "🍍", DRINKS, "l", 10.0, "Sucuri", 0.0, n_juice),
    p("Suc de struguri", "Grape juice", "🍇", DRINKS, "l", 9.0, "Sucuri", 0.0, n_juice),
    p("Suc de roșii", "Tomato juice", "🍅", DRINKS, "l", 8.0, "Sucuri", 0.0, n_tomatoSauce),
    p("Nectar de piersici", "Peach nectar", "🍑", DRINKS, "l", 9.0, "Sucuri", 0.0, n_juice),
    p("Limonadă", "Lemonade", "🍋", DRINKS, "l", 8.0, "Sucuri", 0.0, n_lemonade),
    // Ceai rece & kombucha
    p("Ceai rece", "Iced tea", "🧊", DRINKS, "l", 6.0, "Ceai rece & kombucha", 0.0, n_icedTea),
    // Energizante
    p("Băutură energizantă", "Energy drink", "⚡", DRINKS, "buc", 7.0, "Energizante", 250.0, n_energyDrink),
    p("Băutură izotonică", "Sports drink", "🏃", DRINKS, "buc", 7.0, "Energizante", 500.0, n_sportsDrink),
    // Băuturi carbogazoase
    p("Cola zero", "Zero cola", "🥤", DRINKS, "l", 6.0, "Băuturi carbogazoase", 0.0, n_sodaZero),
    p("Băutură carbogazoasă cu lămâie", "Lemon soda", "🍋", DRINKS, "l", 5.5, "Băuturi carbogazoase", 0.0, n_soda),
    p("Băutură carbogazoasă cu portocale", "Orange soda", "🍊", DRINKS, "l", 5.5, "Băuturi carbogazoase", 0.0, n_soda),
    p("Apă tonică", "Tonic water", "🥤", DRINKS, "l", 6.5, "Băuturi carbogazoase", 0.0, n_soda),
    p("Ginger beer", "Ginger beer", "🫚", DRINKS, "buc", 8.0, "Băuturi carbogazoase", 330.0, n_soda),
    // Ceai rece & kombucha
    p("Kombucha", "Kombucha", "🍵", DRINKS, "buc", 12.0, "Ceai rece & kombucha", 330.0, n_kombucha),
    // Sucuri
    p("Smoothie de fructe", "Fruit smoothie", "🥤", DRINKS, "buc", 10.0, "Sucuri", 250.0, n_smoothie),
    // Băuturi cu lapte
    p("Milkshake", "Milkshake", "🥤", DRINKS, "buc", 9.0, "Băuturi cu lapte", 300.0, n_milkshake),
    p("Ayran", "Ayran", "🥛", DRINKS, "buc", 5.0, "Băuturi cu lapte", 330.0, n_ayran),
    // Cafea rece
    p("Cafea la cutie", "Canned coffee", "☕", DRINKS, "cutie", 7.0, "Cafea rece", 250.0, n_coffeeDrink),
    p("Frappe îmbuteliat", "Bottled frappe", "☕", DRINKS, "buc", 8.0, "Cafea rece", 250.0, n_coffeeDrink),
    // Bere
    p("Bere blondă", "Lager beer", "🍺", DRINKS, "buc", 5.0, "Bere", 500.0, n_beer),
    p("Bere brună", "Dark beer", "🍺", DRINKS, "buc", 6.0, "Bere", 500.0, n_beer),
    p("Bere fără alcool", "Alcohol-free beer", "🍺", DRINKS, "buc", 5.0, "Bere", 500.0, n_beer),
    p("Bere artizanală", "Craft beer", "🍺", DRINKS, "buc", 11.0, "Bere", 330.0, n_beer),
    // Vin
    p("Vin alb", "White wine", "🍷", DRINKS, "buc", 26.0, "Vin", 750.0, n_wine),
    p("Vin roșu", "Red wine", "🍷", DRINKS, "buc", 28.0, "Vin", 750.0, n_wine),
    p("Vin rosé", "Rosé wine", "🍷", DRINKS, "buc", 27.0, "Vin", 750.0, n_wine),
    p("Vin spumant", "Sparkling wine", "🍾", DRINKS, "buc", 32.0, "Vin", 750.0, n_prosecco),
    p("Prosecco", "Prosecco", "🍾", DRINKS, "buc", 38.0, "Vin", 750.0, n_prosecco),
    p("Șampanie", "Champagne", "🍾", DRINKS, "buc", 160.0, "Vin", 750.0, n_prosecco),
    // Bere
    p("Cidru", "Cider", "🍎", DRINKS, "buc", 8.0, "Bere", 330.0, n_cider),
    // Băuturi spirtoase
    p("Țuică", "Tuica plum brandy", "🥃", DRINKS, "buc", 45.0, "Băuturi spirtoase", 700.0, n_spirits),
    p("Pălincă", "Palinca fruit brandy", "🥃", DRINKS, "buc", 55.0, "Băuturi spirtoase", 700.0, n_spirits),
    p("Votcă", "Vodka", "🥃", DRINKS, "buc", 48.0, "Băuturi spirtoase", 700.0, n_spirits),
    p("Whisky", "Whisky", "🥃", DRINKS, "buc", 95.0, "Băuturi spirtoase", 700.0, n_spirits),
    p("Gin", "Gin", "🥃", DRINKS, "buc", 70.0, "Băuturi spirtoase", 700.0, n_spirits),
    p("Rom", "Rum", "🥃", DRINKS, "buc", 75.0, "Băuturi spirtoase", 700.0, n_spirits),
    p("Tequila", "Tequila", "🥃", DRINKS, "buc", 95.0, "Băuturi spirtoase", 700.0, n_spirits),
    p("Lichior", "Liqueur", "🍸", DRINKS, "buc", 55.0, "Băuturi spirtoase", 500.0, n_liqueur),
    p("Bitter aperitiv", "Aperitif bitter", "🍸", DRINKS, "buc", 60.0, "Băuturi spirtoase", 700.0, n_liqueur),
    p("Vermut", "Vermouth", "🍸", DRINKS, "buc", 42.0, "Băuturi spirtoase", 750.0, n_wine),
    // Siropuri
    p("Sirop de soc", "Elderflower syrup", "🌼", DRINKS, "buc", 16.0, "Siropuri", 500.0, n_syrup),
    p("Sirop de zmeură", "Raspberry syrup", "🫐", DRINKS, "buc", 14.0, "Siropuri", 500.0, n_syrup),
    p("Sirop de mentă", "Mint syrup", "🌿", DRINKS, "buc", 13.0, "Siropuri", 500.0, n_syrup),
    // Sucuri
    p("Must", "Grape must", "🍇", DRINKS, "l", 10.0, "Sucuri", 0.0, n_must),
    p("Socată", "Elderflower drink", "🌼", DRINKS, "l", 8.0, "Sucuri", 0.0, n_lemonade),
    // ---- Dulciuri (49) ----
    // Ciocolată
    p("Ciocolată", "Chocolate", "🍫", SWEETS, "buc", 7.0, "Ciocolată", 100.0, n_chocolateMilk),
    // Biscuiți
    p("Biscuiți", "Biscuits", "🍪", SWEETS, "pachet", 8.0, "Biscuiți", 300.0, n_biscuit),
    // Înghețată
    p("Înghețată", "Ice cream", "🍦", SWEETS, "cutie", 16.0, "Înghețată", 500.0, n_iceCream),
    // Ciocolată
    p("Ciocolată cu lapte", "Milk chocolate", "🍫", SWEETS, "buc", 7.0, "Ciocolată", 100.0, n_chocolateMilk),
    p("Ciocolată neagră", "Dark chocolate", "🍫", SWEETS, "buc", 9.0, "Ciocolată", 100.0, n_chocolateDark),
    p("Ciocolată albă", "White chocolate", "🍫", SWEETS, "buc", 7.5, "Ciocolată", 100.0, n_chocolateWhite),
    p("Ciocolată cu alune", "Hazelnut chocolate", "🍫", SWEETS, "buc", 9.0, "Ciocolată", 100.0, n_chocolateMilk),
    p("Baton de ciocolată", "Chocolate bar", "🍫", SWEETS, "buc", 4.0, "Ciocolată", 50.0, n_barChoc),
    // Batoane
    p("Baton proteic", "Protein bar", "💪", SWEETS, "buc", 9.0, "Batoane", 60.0, n_proteinBar),
    // Bomboane
    p("Bomboane", "Candies", "🍬", SWEETS, "pachet", 8.0, "Bomboane", 200.0, n_candy),
    p("Bomboane mentolate", "Mint candies", "🍬", SWEETS, "pachet", 6.0, "Bomboane", 100.0, n_candy),
    p("Jeleuri", "Gummy candies", "🍬", SWEETS, "pachet", 7.0, "Bomboane", 200.0, n_gummy),
    p("Bezele", "Marshmallows", "🍬", SWEETS, "pachet", 8.0, "Bomboane", 200.0, n_marshmallow),
    p("Acadele", "Lollipops", "🍭", SWEETS, "buc", 2.5, "Bomboane", 15.0, n_candy),
    p("Gumă de mestecat", "Chewing gum", "🍬", SWEETS, "pachet", 4.0, "Bomboane", 30.0, n_candy),
    // Biscuiți
    p("Napolitane", "Wafers", "🧇", SWEETS, "pachet", 7.0, "Biscuiți", 200.0, n_wafer),
    p("Biscuiți cu ciocolată", "Chocolate biscuits", "🍪", SWEETS, "pachet", 9.0, "Biscuiți", 300.0, n_biscuit),
    p("Biscuiți digestivi", "Digestive biscuits", "🍪", SWEETS, "pachet", 8.0, "Biscuiți", 400.0, n_biscuit),
    p("Fursecuri", "Cookies", "🍪", SWEETS, "pachet", 10.0, "Biscuiți", 300.0, n_biscuit),
    p("Turtă dulce", "Gingerbread", "🍪", SWEETS, "pachet", 9.0, "Biscuiți", 300.0, n_gingerbread),
    // Prăjituri
    p("Prăjituri asortate", "Assorted cakes", "🍰", SWEETS, "pachet", 24.0, "Prăjituri", 500.0, n_cakeSweet),
    p("Tort de ciocolată", "Chocolate cake", "🎂", SWEETS, "buc", 95.0, "Prăjituri", 1200.0, n_cakeSweet),
    p("Cheesecake", "Cheesecake", "🍰", SWEETS, "buc", 70.0, "Prăjituri", 1000.0, n_cakeSweet),
    p("Tiramisu", "Tiramisu", "🍰", SWEETS, "buc", 55.0, "Prăjituri", 500.0, n_cakeSweet),
    // Deserturi la pahar
    p("Budincă de vanilie", "Vanilla pudding", "🍮", SWEETS, "buc", 5.0, "Deserturi la pahar", 150.0, n_pudding),
    p("Budincă de ciocolată", "Chocolate pudding", "🍮", SWEETS, "buc", 5.0, "Deserturi la pahar", 150.0, n_pudding),
    p("Cremă de zahăr ars", "Crème caramel", "🍮", SWEETS, "buc", 6.0, "Deserturi la pahar", 150.0, n_pudding),
    p("Panna cotta", "Panna cotta", "🍮", SWEETS, "buc", 8.0, "Deserturi la pahar", 150.0, n_pudding),
    // Înghețată
    p("Înghețată de vanilie", "Vanilla ice cream", "🍦", SWEETS, "cutie", 16.0, "Înghețată", 500.0, n_iceCream),
    p("Înghețată de ciocolată", "Chocolate ice cream", "🍦", SWEETS, "cutie", 17.0, "Înghețată", 500.0, n_iceCream),
    p("Sorbet de lămâie", "Lemon sorbet", "🍋", SWEETS, "cutie", 15.0, "Înghețată", 500.0, n_sorbet),
    p("Înghețată pe băț", "Ice cream bar", "🍦", SWEETS, "buc", 6.0, "Înghețată", 80.0, n_iceCream),
    p("Cornet de înghețată", "Ice cream cone", "🍦", SWEETS, "buc", 7.0, "Înghețată", 100.0, n_iceCream),
    // Dulciuri tradiționale
    p("Halva", "Halva", "🍬", SWEETS, "pachet", 12.0, "Dulciuri tradiționale", 300.0, n_halva),
    p("Rahat", "Turkish delight", "🍬", SWEETS, "pachet", 11.0, "Dulciuri tradiționale", 300.0, n_turkishDelight),
    p("Nuga", "Nougat", "🍬", SWEETS, "pachet", 14.0, "Dulciuri tradiționale", 200.0, n_candy),
    p("Marțipan", "Marzipan", "🍬", SWEETS, "pachet", 16.0, "Dulciuri tradiționale", 200.0, n_almond),
    // Ciocolată
    p("Praline", "Pralines", "🍫", SWEETS, "cutie", 28.0, "Ciocolată", 200.0, n_barChoc),
    p("Trufe de ciocolată", "Chocolate truffles", "🍫", SWEETS, "cutie", 30.0, "Ciocolată", 200.0, n_barChoc),
    // Bomboane
    p("Caramele", "Caramels", "🍬", SWEETS, "pachet", 7.0, "Bomboane", 200.0, n_candy),
    p("Dropsuri", "Hard candies", "🍬", SWEETS, "pachet", 6.0, "Bomboane", 150.0, n_candy),
    p("Vată de zahăr", "Cotton candy", "🍭", SWEETS, "pachet", 6.0, "Bomboane", 50.0, n_candy),
    p("Popcorn dulce", "Sweet popcorn", "🍿", SWEETS, "pachet", 7.0, "Bomboane", 100.0, n_popcorn),
    // Prăjituri
    p("Gogoși", "Doughnuts", "🍩", SWEETS, "pachet", 12.0, "Prăjituri", 300.0, n_donut),
    p("Gogoși glazurate", "Glazed doughnuts", "🍩", SWEETS, "pachet", 14.0, "Prăjituri", 300.0, n_donut),
    p("Muffins", "Muffins", "🧁", SWEETS, "pachet", 12.0, "Prăjituri", 300.0, n_cakeSweet),
    p("Brownie", "Brownie", "🍫", SWEETS, "pachet", 14.0, "Prăjituri", 300.0, n_cakeSweet),
    p("Clătite gata preparate", "Ready pancakes", "🥞", SWEETS, "pachet", 12.0, "Prăjituri", 400.0, n_pastry),
    p("Waffe", "Waffles", "🧇", SWEETS, "pachet", 11.0, "Prăjituri", 300.0, n_wafer),
    // ---- Congelate (49) ----
    // Legume congelate
    p("Mazăre congelată", "Frozen peas", "🫛", FROZEN, "pachet", 8.0, "Legume congelate", 450.0, n_peasFresh),
    p("Legume congelate", "Frozen vegetables", "🥕", FROZEN, "pachet", 9.0, "Legume congelate", 450.0, n_frozenVeg),
    // Cartofi congelați
    p("Cartofi congelați", "Frozen potatoes", "🍟", FROZEN, "pachet", 11.0, "Cartofi congelați", 750.0, n_fries),
    // Pizza & semipreparate
    p("Pizza congelată", "Frozen pizza", "🍕", FROZEN, "buc", 18.0, "Pizza & semipreparate", 400.0, n_pizzaFrozen),
    // Legume congelate
    p("Fasole verde congelată", "Frozen green beans", "🫛", FROZEN, "pachet", 9.0, "Legume congelate", 450.0, n_beansGreen),
    p("Broccoli congelat", "Frozen broccoli", "🥦", FROZEN, "pachet", 9.0, "Legume congelate", 450.0, n_broccoli),
    p("Conopidă congelată", "Frozen cauliflower", "🥦", FROZEN, "pachet", 9.0, "Legume congelate", 450.0, n_cauliflower),
    p("Spanac congelat", "Frozen spinach", "🌿", FROZEN, "pachet", 8.0, "Legume congelate", 450.0, n_spinach),
    p("Porumb congelat", "Frozen corn", "🌽", FROZEN, "pachet", 8.0, "Legume congelate", 450.0, n_cornFresh),
    p("Morcovi congelați", "Frozen carrots", "🥕", FROZEN, "pachet", 7.0, "Legume congelate", 450.0, n_carrot),
    p("Amestec de legume pentru supă", "Frozen soup vegetables", "🍲", FROZEN, "pachet", 9.0, "Legume congelate", 450.0, n_frozenVeg),
    p("Ciuperci congelate", "Frozen mushrooms", "🍄", FROZEN, "pachet", 10.0, "Legume congelate", 450.0, n_mushroom),
    // Cartofi congelați
    p("Cartofi wedges congelați", "Frozen potato wedges", "🍟", FROZEN, "pachet", 12.0, "Cartofi congelați", 750.0, n_fries),
    // Fructe congelate
    p("Fructe de pădure congelate", "Frozen berries", "🫐", FROZEN, "pachet", 14.0, "Fructe congelate", 450.0, n_frozenFruit),
    p("Căpșuni congelate", "Frozen strawberries", "🍓", FROZEN, "pachet", 12.0, "Fructe congelate", 450.0, n_strawberry),
    p("Afine congelate", "Frozen blueberries", "🫐", FROZEN, "pachet", 16.0, "Fructe congelate", 450.0, n_fruitBerry),
    p("Zmeură congelată", "Frozen raspberries", "🫐", FROZEN, "pachet", 15.0, "Fructe congelate", 450.0, n_fruitBerry),
    p("Mango congelat", "Frozen mango", "🥭", FROZEN, "pachet", 14.0, "Fructe congelate", 450.0, n_mango),
    // Pește congelat
    p("Pește congelat", "Frozen fish", "🐟", FROZEN, "kg", 34.0, "Pește congelat", 0.0, n_fishWhite),
    p("File de cod congelat", "Frozen cod fillet", "🐟", FROZEN, "pachet", 28.0, "Pește congelat", 500.0, n_fishWhite),
    p("Somon congelat", "Frozen salmon", "🐟", FROZEN, "pachet", 42.0, "Pește congelat", 500.0, n_salmon),
)

private fun catalogPart5(): List<CatalogProduct> = listOf(
    // Fructe de mare congelate
    p("Creveți congelați", "Frozen shrimp", "🦐", FROZEN, "pachet", 32.0, "Fructe de mare congelate", 400.0, n_shrimp),
    p("Fructe de mare congelate", "Frozen seafood mix", "🦑", FROZEN, "pachet", 28.0, "Fructe de mare congelate", 450.0, n_seafood),
    // Carne congelată
    p("Piept de pui congelat", "Frozen chicken breast", "🍗", FROZEN, "kg", 25.0, "Carne congelată", 0.0, n_chickenBreast),
    p("Pulpe de pui congelate", "Frozen chicken legs", "🍗", FROZEN, "kg", 17.0, "Carne congelată", 0.0, n_chickenThigh),
    p("Carne tocată congelată", "Frozen minced meat", "🥩", FROZEN, "pachet", 22.0, "Carne congelată", 500.0, n_groundMeat),
    p("Mici congelați", "Frozen mici", "🌭", FROZEN, "pachet", 24.0, "Carne congelată", 600.0, n_mici),
    p("Cârnați congelați", "Frozen sausages", "🌭", FROZEN, "pachet", 20.0, "Carne congelată", 500.0, n_sausage),
    // Pizza & semipreparate
    p("Nuggets de pui", "Chicken nuggets", "🍗", FROZEN, "pachet", 18.0, "Pizza & semipreparate", 500.0, n_nuggets),
    p("Șnițel congelat", "Frozen schnitzel", "🍗", FROZEN, "pachet", 20.0, "Pizza & semipreparate", 500.0, n_nuggets),
    p("Chiftele congelate", "Frozen meatballs", "🧆", FROZEN, "pachet", 20.0, "Pizza & semipreparate", 500.0, n_meatProcessed),
    p("Burgeri congelați", "Frozen burger patties", "🍔", FROZEN, "pachet", 26.0, "Pizza & semipreparate", 600.0, n_burgerPatty),
    // Pește congelat
    p("Pește pane congelat", "Breaded frozen fish", "🐟", FROZEN, "pachet", 20.0, "Pește congelat", 500.0, n_fishSticks),
    p("Bastonașe de pește", "Fish sticks", "🐟", FROZEN, "pachet", 17.0, "Pește congelat", 450.0, n_fishSticks),
    // Pizza & semipreparate
    p("Colțunași", "Dumplings", "🥟", FROZEN, "pachet", 16.0, "Pizza & semipreparate", 500.0, n_dumplings),
    p("Găluște congelate", "Frozen dumplings", "🥟", FROZEN, "pachet", 15.0, "Pizza & semipreparate", 500.0, n_dumplings),
    p("Pachețele de primăvară", "Spring rolls", "🥟", FROZEN, "pachet", 16.0, "Pizza & semipreparate", 400.0, n_springRoll),
    p("Plăcintă congelată", "Frozen pie", "🥧", FROZEN, "buc", 16.0, "Pizza & semipreparate", 500.0, n_placinta),
    p("Croissante congelate", "Frozen croissants", "🥐", FROZEN, "pachet", 14.0, "Pizza & semipreparate", 400.0, n_croissant),
    p("Aluat foietaj congelat", "Frozen puff pastry", "🥧", FROZEN, "pachet", 10.0, "Pizza & semipreparate", 400.0, n_puffPastry),
    // Altele congelate
    p("Gheață", "Ice cubes", "🧊", FROZEN, "pachet", 6.0, "Altele congelate", 1000.0, n_water),
    // Legume congelate
    p("Edamame congelat", "Frozen edamame", "🫛", FROZEN, "pachet", 13.0, "Legume congelate", 400.0, n_edamame),
    p("Dovlecel congelat", "Frozen zucchini", "🥒", FROZEN, "pachet", 8.0, "Legume congelate", 450.0, n_zucchini),
    p("Vinete coapte congelate", "Frozen roasted eggplant", "🍆", FROZEN, "pachet", 12.0, "Legume congelate", 450.0, n_eggplant),
    p("Ardei congelați", "Frozen peppers", "🫑", FROZEN, "pachet", 10.0, "Legume congelate", 450.0, n_pepper),
    p("Ceapă congelată", "Frozen onions", "🧅", FROZEN, "pachet", 7.0, "Legume congelate", 450.0, n_onion),
    p("Verdețuri congelate", "Frozen herbs", "🌿", FROZEN, "pachet", 6.0, "Legume congelate", 100.0, n_herb),
    // Pizza & semipreparate
    p("Lasagna congelată", "Frozen lasagna", "🍝", FROZEN, "buc", 22.0, "Pizza & semipreparate", 600.0, n_readyMeal),
    p("Paste congelate gata preparate", "Frozen ready pasta meal", "🍝", FROZEN, "pachet", 18.0, "Pizza & semipreparate", 500.0, n_readyMeal),
    // ---- Curățenie (62) ----
    // Spălat vase
    p("Detergent vase", "Dish detergent", "🧽", HOUSE, "buc", 10.0, "Spălat vase", 500.0, null),
    // Spălat rufe
    p("Detergent rufe", "Laundry detergent", "🧺", HOUSE, "buc", 32.0, "Spălat rufe", 3000.0, null),
    // Hârtie & șervețele
    p("Hârtie igienică", "Toilet paper", "🧻", HOUSE, "pachet", 16.0, "Hârtie & șervețele", 800.0, null),
    p("Șervețele", "Tissues", "🧻", HOUSE, "pachet", 6.0, "Hârtie & șervețele", 200.0, null),
    // Igienă personală
    p("Săpun", "Soap", "🧼", HOUSE, "buc", 5.0, "Igienă personală", 100.0, null),
    p("Șampon", "Shampoo", "🧴", HOUSE, "buc", 18.0, "Igienă personală", 400.0, null),
    p("Pastă de dinți", "Toothpaste", "🪥", HOUSE, "buc", 11.0, "Igienă personală", 75.0, null),
    // Menaj
    p("Saci de gunoi", "Trash bags", "🗑️", HOUSE, "pachet", 9.0, "Menaj", 300.0, null),
    // Spălat vase
    p("Bureți de vase", "Dish sponges", "🧽", HOUSE, "pachet", 6.0, "Spălat vase", 50.0, null),
    // Menaj
    p("Lavete", "Microfibre cloths", "🧽", HOUSE, "pachet", 10.0, "Menaj", 100.0, null),
    p("Mănuși de menaj", "Household gloves", "🧤", HOUSE, "pachet", 8.0, "Menaj", 50.0, null),
    p("Folie alimentară", "Cling film", "🎞️", HOUSE, "buc", 9.0, "Menaj", 200.0, null),
    p("Folie de aluminiu", "Aluminium foil", "🎞️", HOUSE, "buc", 11.0, "Menaj", 300.0, null),
    p("Hârtie de copt", "Baking paper", "📄", HOUSE, "buc", 9.0, "Menaj", 200.0, null),
    p("Pungi zip", "Zip bags", "🛍️", HOUSE, "pachet", 9.0, "Menaj", 150.0, null),
    // Curățenie casă
    p("Detergent pentru pardoseli", "Floor cleaner", "🧹", HOUSE, "buc", 16.0, "Curățenie casă", 1000.0, null),
    p("Soluție pentru geamuri", "Window cleaner", "🪟", HOUSE, "buc", 12.0, "Curățenie casă", 500.0, null),
    p("Soluție pentru baie", "Bathroom cleaner", "🛁", HOUSE, "buc", 14.0, "Curățenie casă", 500.0, null),
    p("Soluție pentru bucătărie", "Kitchen degreaser", "🍳", HOUSE, "buc", 14.0, "Curățenie casă", 500.0, null),
    p("Dezinfectant", "Disinfectant", "🧴", HOUSE, "buc", 15.0, "Curățenie casă", 750.0, null),
    p("Înălbitor", "Bleach", "🧴", HOUSE, "buc", 9.0, "Curățenie casă", 1000.0, null),
    p("Anticalcar", "Limescale remover", "🧴", HOUSE, "buc", 13.0, "Curățenie casă", 500.0, null),
    // Spălat vase
    p("Tablete pentru mașina de spălat vase", "Dishwasher tablets", "🍽️", HOUSE, "pachet", 38.0, "Spălat vase", 600.0, null),
    p("Sare pentru mașina de spălat vase", "Dishwasher salt", "🧂", HOUSE, "pachet", 12.0, "Spălat vase", 1500.0, null),
    // Spălat rufe
    p("Balsam de rufe", "Fabric softener", "🧺", HOUSE, "buc", 18.0, "Spălat rufe", 1500.0, null),
    p("Detergent capsule", "Laundry capsules", "🧺", HOUSE, "pachet", 42.0, "Spălat rufe", 800.0, null),
    p("Îndepărtător de pete", "Stain remover", "🧺", HOUSE, "buc", 16.0, "Spălat rufe", 500.0, null),
    // Curățenie casă
    p("Odorizant de cameră", "Air freshener", "🌸", HOUSE, "buc", 14.0, "Curățenie casă", 300.0, null),
    p("Odorizant WC", "Toilet freshener", "🚽", HOUSE, "buc", 10.0, "Curățenie casă", 50.0, null),
    // Menaj
    p("Mop", "Mop", "🧹", HOUSE, "buc", 28.0, "Menaj", 500.0, null),
    p("Mătură", "Broom", "🧹", HOUSE, "buc", 18.0, "Menaj", 600.0, null),
    p("Făraș", "Dustpan", "🧹", HOUSE, "buc", 10.0, "Menaj", 200.0, null),
    p("Găleată", "Bucket", "🪣", HOUSE, "buc", 16.0, "Menaj", 400.0, null),
    p("Perie de WC", "Toilet brush", "🚽", HOUSE, "buc", 14.0, "Menaj", 200.0, null),
    // Hârtie & șervețele
    p("Prosoape de hârtie", "Paper towels", "🧻", HOUSE, "pachet", 12.0, "Hârtie & șervețele", 500.0, null),
    p("Șervețele umede", "Wet wipes", "🧻", HOUSE, "pachet", 8.0, "Hârtie & șervețele", 300.0, null),
    // Igienă personală
    p("Șervețele demachiante", "Makeup remover wipes", "🧻", HOUSE, "pachet", 11.0, "Igienă personală", 200.0, null),
    p("Gel de duș", "Shower gel", "🧴", HOUSE, "buc", 16.0, "Igienă personală", 400.0, null),
    p("Săpun lichid", "Liquid soap", "🧼", HOUSE, "buc", 10.0, "Igienă personală", 300.0, null),
    p("Balsam de păr", "Hair conditioner", "🧴", HOUSE, "buc", 17.0, "Igienă personală", 300.0, null),
    p("Mască de păr", "Hair mask", "🧴", HOUSE, "buc", 22.0, "Igienă personală", 200.0, null),
    p("Deodorant", "Deodorant", "🧴", HOUSE, "buc", 16.0, "Igienă personală", 150.0, null),
    p("Antiperspirant", "Antiperspirant", "🧴", HOUSE, "buc", 17.0, "Igienă personală", 150.0, null),
    p("Cremă de corp", "Body lotion", "🧴", HOUSE, "buc", 20.0, "Igienă personală", 400.0, null),
    p("Cremă de față", "Face cream", "🧴", HOUSE, "buc", 32.0, "Igienă personală", 50.0, null),
    p("Cremă de mâini", "Hand cream", "🧴", HOUSE, "buc", 14.0, "Igienă personală", 75.0, null),
    p("Cremă de protecție solară", "Sunscreen", "☀️", HOUSE, "buc", 38.0, "Igienă personală", 200.0, null),
    p("Ață dentară", "Dental floss", "🦷", HOUSE, "buc", 11.0, "Igienă personală", 50.0, null),
    p("Apă de gură", "Mouthwash", "🦷", HOUSE, "buc", 17.0, "Igienă personală", 500.0, null),
    p("Periuță de dinți", "Toothbrush", "🪥", HOUSE, "buc", 9.0, "Igienă personală", 20.0, null),
    p("Lame de ras", "Razor blades", "🪒", HOUSE, "pachet", 32.0, "Igienă personală", 50.0, null),
    p("Aparat de ras", "Razor", "🪒", HOUSE, "buc", 24.0, "Igienă personală", 80.0, null),
    p("Spumă de ras", "Shaving foam", "🪒", HOUSE, "buc", 15.0, "Igienă personală", 200.0, null),
    p("Absorbante", "Sanitary pads", "🌸", HOUSE, "pachet", 14.0, "Igienă personală", 200.0, null),
    p("Tampoane", "Tampons", "🌸", HOUSE, "pachet", 16.0, "Igienă personală", 100.0, null),
    // Bebeluși
    p("Scutece", "Diapers", "👶", HOUSE, "pachet", 48.0, "Bebeluși", 1500.0, null),
    p("Șervețele umede pentru bebeluși", "Baby wipes", "👶", HOUSE, "pachet", 11.0, "Bebeluși", 400.0, null),
    // Igienă personală
    p("Vată", "Cotton wool", "☁️", HOUSE, "pachet", 7.0, "Igienă personală", 100.0, null),
    p("Discuri demachiante", "Cotton pads", "☁️", HOUSE, "pachet", 8.0, "Igienă personală", 80.0, null),
    p("Bețișoare de urechi", "Cotton swabs", "☁️", HOUSE, "pachet", 6.0, "Igienă personală", 60.0, null),
    p("Plasturi", "Adhesive bandages", "🩹", HOUSE, "pachet", 9.0, "Igienă personală", 40.0, null),
    p("Dezinfectant pentru mâini", "Hand sanitizer", "🧴", HOUSE, "buc", 12.0, "Igienă personală", 100.0, null),
    // ---- Altele (43) ----
    // Electrice
    p("Baterii AA", "AA batteries", "🔋", OTHER, "pachet", 18.0, "Electrice", 100.0, null),
    p("Baterii AAA", "AAA batteries", "🔋", OTHER, "pachet", 18.0, "Electrice", 60.0, null),
    p("Bec LED", "LED light bulb", "💡", OTHER, "buc", 14.0, "Electrice", 50.0, null),
    // Casă
    p("Lumânări", "Candles", "🕯️", OTHER, "pachet", 16.0, "Casă", 300.0, null),
    p("Chibrituri", "Matches", "🔥", OTHER, "pachet", 3.0, "Casă", 50.0, null),
    p("Brichetă", "Lighter", "🔥", OTHER, "buc", 4.0, "Casă", 20.0, null),
    // Papetărie
    p("Bandă adezivă", "Adhesive tape", "📦", OTHER, "buc", 7.0, "Papetărie", 80.0, null),
    p("Lipici", "Glue", "🧴", OTHER, "buc", 6.0, "Papetărie", 40.0, null),
    p("Foarfecă", "Scissors", "✂️", OTHER, "buc", 14.0, "Papetărie", 80.0, null),
    p("Pix", "Pen", "🖊️", OTHER, "buc", 4.0, "Papetărie", 10.0, null),
    p("Caiet", "Notebook", "📓", OTHER, "buc", 8.0, "Papetărie", 200.0, null),
    p("Hârtie A4", "A4 paper", "📄", OTHER, "pachet", 24.0, "Papetărie", 2500.0, null),
    p("Plicuri", "Envelopes", "✉️", OTHER, "pachet", 9.0, "Papetărie", 100.0, null),
    // Casă
    p("Pungi de cumpărături", "Shopping bags", "🛍️", OTHER, "buc", 3.0, "Casă", 30.0, null),
    // Animale
    p("Hrană pentru câini", "Dog food", "🐶", OTHER, "pachet", 65.0, "Animale", 3000.0, null),
    p("Hrană pentru pisici", "Cat food", "🐱", OTHER, "pachet", 42.0, "Animale", 2000.0, null),
    p("Nisip pentru pisici", "Cat litter", "🐱", OTHER, "pachet", 32.0, "Animale", 5000.0, null),
    p("Recompense pentru câini", "Dog treats", "🐶", OTHER, "pachet", 16.0, "Animale", 200.0, null),
    p("Recompense pentru pisici", "Cat treats", "🐱", OTHER, "pachet", 13.0, "Animale", 100.0, null),
    // Bebeluși
    p("Mâncare pentru bebeluși", "Baby food", "👶", OTHER, "buc", 7.0, "Bebeluși", 190.0, n_babyFood),
    p("Lapte praf pentru bebeluși", "Infant formula", "👶", OTHER, "cutie", 72.0, "Bebeluși", 800.0, n_formula),
    p("Biberoane", "Baby bottles", "🍼", OTHER, "pachet", 32.0, "Bebeluși", 150.0, null),
    p("Suzete", "Pacifiers", "👶", OTHER, "pachet", 18.0, "Bebeluși", 30.0, null),
    // Sănătate
    p("Vitamine", "Vitamins", "💊", OTHER, "cutie", 38.0, "Sănătate", 80.0, null),
    p("Suplimente alimentare", "Food supplements", "💊", OTHER, "cutie", 45.0, "Sănătate", 120.0, null),
    p("Medicamente fără rețetă", "Over-the-counter medicine", "💊", OTHER, "cutie", 22.0, "Sănătate", 50.0, null),
    p("Termometru", "Thermometer", "🌡️", OTHER, "buc", 28.0, "Sănătate", 30.0, null),
    p("Măști de protecție", "Face masks", "😷", OTHER, "pachet", 14.0, "Sănătate", 100.0, null),
    p("Mănuși de unică folosință", "Disposable gloves", "🧤", OTHER, "pachet", 18.0, "Sănătate", 200.0, null),
    // Grădină
    p("Semințe pentru grădină", "Garden seeds", "🌱", OTHER, "pachet", 6.0, "Grădină", 20.0, null),
    p("Pământ pentru flori", "Potting soil", "🪴", OTHER, "pachet", 18.0, "Grădină", 5000.0, null),
    p("Îngrășământ pentru plante", "Plant fertilizer", "🪴", OTHER, "buc", 16.0, "Grădină", 500.0, null),
    // Animale
    p("Hrană pentru pești", "Fish food", "🐠", OTHER, "cutie", 18.0, "Animale", 100.0, null),
    p("Jucărie pentru câini", "Dog toy", "🐶", OTHER, "buc", 18.0, "Animale", 150.0, null),
    p("Lesă pentru câini", "Dog leash", "🐶", OTHER, "buc", 28.0, "Animale", 120.0, null),
    p("Zgardă pentru câini", "Dog collar", "🐶", OTHER, "buc", 24.0, "Animale", 80.0, null),
    // Grătar
    p("Cărbuni pentru grătar", "Charcoal", "🔥", OTHER, "pachet", 24.0, "Grătar", 2500.0, null),
    p("Aprinzător pentru grătar", "Firelighters", "🔥", OTHER, "pachet", 10.0, "Grătar", 200.0, null),
    p("Bețișoare pentru frigărui", "Skewers", "🍢", OTHER, "pachet", 7.0, "Grătar", 100.0, null),
    // Petrecere
    p("Farfurii de unică folosință", "Disposable plates", "🍽️", OTHER, "pachet", 12.0, "Petrecere", 300.0, null),
    p("Pahare de unică folosință", "Disposable cups", "🥤", OTHER, "pachet", 10.0, "Petrecere", 200.0, null),
    p("Tacâmuri de unică folosință", "Disposable cutlery", "🍴", OTHER, "pachet", 10.0, "Petrecere", 150.0, null),
    p("Șervețele de masă", "Table napkins", "🧻", OTHER, "pachet", 7.0, "Petrecere", 150.0, null),
)


/** Nume normalizate precalculate o singura data, pentru cautare rapida. */
private class SearchEntry(
    val product: CatalogProduct,
    val haystack: String // nume RO + nume EN + subcategorie, normalizate
)

private val searchIndex: List<SearchEntry> by lazy {
    CATALOG.map { product ->
        SearchEntry(
            product,
            normalizeName(product.name) + " " +
                normalizeName(product.nameEn) + " " +
                normalizeName(product.subcategory)
        )
    }
}

private val byNormalizedName: Map<String, CatalogProduct> by lazy {
    buildMap {
        for (product in CATALOG) {
            val nameKey = normalizeName(product.name)
            if (!containsKey(nameKey)) put(nameKey, product)
            if (product.nameEn.isNotBlank()) {
                val nameEnKey = normalizeName(product.nameEn)
                if (!containsKey(nameEnKey)) put(nameEnKey, product)
            }
        }
    }
}

/** Potrivire exacta pe nume RO sau EN, normalizat fara diacritice. */
fun catalogByName(name: String): CatalogProduct? = byNormalizedName[normalizeName(name)]

/**
 * Cauta in numele RO, numele EN si subcategorie (normalizat fara diacritice).
 * Query gol -> tot catalogul. Mai multe cuvinte: toate trebuie sa apara.
 */
fun searchCatalog(query: String): List<CatalogProduct> {
    val q = normalizeName(query)
    if (q.isBlank()) return CATALOG
    val tokens = q.split(' ').filter { it.isNotBlank() }
    if (tokens.isEmpty()) return CATALOG
    return searchIndex
        .filter { entry -> tokens.all { token -> entry.haystack.contains(token) } }
        .map { it.product }
}
