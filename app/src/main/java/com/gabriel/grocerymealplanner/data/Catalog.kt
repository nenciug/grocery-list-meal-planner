package com.gabriel.grocerymealplanner.data

import com.gabriel.grocerymealplanner.model.normalizeName

data class CatalogProduct(
    val name: String,
    val emoji: String,
    val category: String,
    val unit: String,
    val priceRon: Double // pret orientativ, editabil de utilizator
)

val CATEGORIES = listOf(
    "Legume & Fructe", "Lactate & Ouă", "Carne & Pește", "Panificație",
    "Băcănie", "Băuturi", "Dulciuri", "Congelate", "Curățenie", "Altele"
)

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

/** Catalog inclus, offline. Preturile sunt orientative (RON) si se pot edita. */
val CATALOG: List<CatalogProduct> = listOf(
    // Legume & Fructe
    CatalogProduct("Cartofi", "🥔", "Legume & Fructe", "kg", 3.5),
    CatalogProduct("Ceapă", "🧅", "Legume & Fructe", "kg", 4.0),
    CatalogProduct("Usturoi", "🧄", "Legume & Fructe", "buc", 2.0),
    CatalogProduct("Roșii", "🍅", "Legume & Fructe", "kg", 9.0),
    CatalogProduct("Castraveți", "🥒", "Legume & Fructe", "kg", 7.0),
    CatalogProduct("Ardei gras", "🫑", "Legume & Fructe", "kg", 12.0),
    CatalogProduct("Morcovi", "🥕", "Legume & Fructe", "kg", 4.5),
    CatalogProduct("Varză", "🥬", "Legume & Fructe", "buc", 6.0),
    CatalogProduct("Salată verde", "🥗", "Legume & Fructe", "buc", 4.0),
    CatalogProduct("Dovlecel", "🥒", "Legume & Fructe", "kg", 7.0),
    CatalogProduct("Vinete", "🍆", "Legume & Fructe", "kg", 8.0),
    CatalogProduct("Ciuperci", "🍄", "Legume & Fructe", "kg", 14.0),
    CatalogProduct("Spanac", "🌿", "Legume & Fructe", "pachet", 6.0),
    CatalogProduct("Broccoli", "🥦", "Legume & Fructe", "buc", 6.5),
    CatalogProduct("Mere", "🍎", "Legume & Fructe", "kg", 6.0),
    CatalogProduct("Banane", "🍌", "Legume & Fructe", "kg", 7.0),
    CatalogProduct("Portocale", "🍊", "Legume & Fructe", "kg", 8.0),
    CatalogProduct("Lămâi", "🍋", "Legume & Fructe", "kg", 9.0),
    CatalogProduct("Struguri", "🍇", "Legume & Fructe", "kg", 11.0),
    CatalogProduct("Pătrunjel", "🌿", "Legume & Fructe", "buc", 2.0),
    // Lactate & Oua
    CatalogProduct("Lapte", "🥛", "Lactate & Ouă", "l", 7.0),
    CatalogProduct("Ouă", "🥚", "Lactate & Ouă", "buc", 1.2),
    CatalogProduct("Brânză telemea", "🧀", "Lactate & Ouă", "kg", 32.0),
    CatalogProduct("Cașcaval", "🧀", "Lactate & Ouă", "kg", 42.0),
    CatalogProduct("Iaurt", "🍶", "Lactate & Ouă", "buc", 3.5),
    CatalogProduct("Smântână", "🍶", "Lactate & Ouă", "buc", 6.0),
    CatalogProduct("Unt", "🧈", "Lactate & Ouă", "buc", 11.0),
    CatalogProduct("Brânză de vaci", "🧀", "Lactate & Ouă", "kg", 24.0),
    CatalogProduct("Mozzarella", "🧀", "Lactate & Ouă", "buc", 8.0),
    CatalogProduct("Kefir", "🥛", "Lactate & Ouă", "l", 8.0),
    // Carne & Peste
    CatalogProduct("Piept de pui", "🍗", "Carne & Pește", "kg", 26.0),
    CatalogProduct("Pulpe de pui", "🍗", "Carne & Pește", "kg", 18.0),
    CatalogProduct("Carne tocată", "🥩", "Carne & Pește", "kg", 30.0),
    CatalogProduct("Carne de porc", "🥩", "Carne & Pește", "kg", 28.0),
    CatalogProduct("Cârnați", "🌭", "Carne & Pește", "kg", 34.0),
    CatalogProduct("Bacon", "🥓", "Carne & Pește", "pachet", 12.0),
    CatalogProduct("Șuncă", "🥓", "Carne & Pește", "pachet", 14.0),
    CatalogProduct("Salam", "🥓", "Carne & Pește", "buc", 16.0),
    CatalogProduct("Pește file", "🐟", "Carne & Pește", "kg", 38.0),
    CatalogProduct("Ton conservă", "🐟", "Carne & Pește", "cutie", 9.0),
    // Panificatie
    CatalogProduct("Pâine", "🍞", "Panificație", "buc", 5.0),
    CatalogProduct("Chifle", "🥖", "Panificație", "pachet", 6.0),
    CatalogProduct("Lipii", "🫓", "Panificație", "pachet", 7.0),
    CatalogProduct("Croissant", "🥐", "Panificație", "buc", 4.5),
    // Bacanie
    CatalogProduct("Paste", "🍝", "Băcănie", "pachet", 6.0),
    CatalogProduct("Orez", "🍚", "Băcănie", "kg", 8.0),
    CatalogProduct("Făină", "🌾", "Băcănie", "kg", 4.0),
    CatalogProduct("Mălai", "🌽", "Băcănie", "kg", 5.0),
    CatalogProduct("Zahăr", "🍬", "Băcănie", "kg", 5.5),
    CatalogProduct("Ulei", "🫒", "Băcănie", "l", 9.0),
    CatalogProduct("Sare", "🧂", "Băcănie", "pachet", 2.5),
    CatalogProduct("Piper", "🧂", "Băcănie", "pachet", 4.0),
    CatalogProduct("Fasole uscată", "🫘", "Băcănie", "kg", 10.0),
    CatalogProduct("Linte", "🫘", "Băcănie", "pachet", 7.0),
    CatalogProduct("Năut conservă", "🫘", "Băcănie", "cutie", 6.0),
    CatalogProduct("Porumb conservă", "🌽", "Băcănie", "cutie", 5.5),
    CatalogProduct("Măsline", "🫒", "Băcănie", "cutie", 10.0),
    CatalogProduct("Sos de roșii", "🍅", "Băcănie", "cutie", 5.0),
    CatalogProduct("Ketchup", "🍅", "Băcănie", "buc", 8.0),
    CatalogProduct("Maioneză", "🥫", "Băcănie", "buc", 10.0),
    CatalogProduct("Muștar", "🥫", "Băcănie", "buc", 6.0),
    CatalogProduct("Cafea", "☕", "Băcănie", "pachet", 28.0),
    CatalogProduct("Ceai", "🍵", "Băcănie", "cutie", 9.0),
    CatalogProduct("Miere", "🍯", "Băcănie", "buc", 24.0),
    CatalogProduct("Gem", "🍓", "Băcănie", "buc", 12.0),
    CatalogProduct("Cereale", "🥣", "Băcănie", "cutie", 14.0),
    CatalogProduct("Ovăz", "🥣", "Băcănie", "pachet", 8.0),
    // Bauturi
    CatalogProduct("Apă minerală", "💧", "Băuturi", "l", 2.5),
    CatalogProduct("Suc de portocale", "🧃", "Băuturi", "l", 9.0),
    CatalogProduct("Cola", "🥤", "Băuturi", "l", 6.0),
    CatalogProduct("Bere", "🍺", "Băuturi", "buc", 5.0),
    CatalogProduct("Vin", "🍷", "Băuturi", "buc", 28.0),
    // Dulciuri
    CatalogProduct("Ciocolată", "🍫", "Dulciuri", "buc", 7.0),
    CatalogProduct("Biscuiți", "🍪", "Dulciuri", "pachet", 8.0),
    CatalogProduct("Înghețată", "🍦", "Dulciuri", "cutie", 16.0),
    // Congelate
    CatalogProduct("Mazăre congelată", "🫛", "Congelate", "pachet", 8.0),
    CatalogProduct("Legume congelate", "🥕", "Congelate", "pachet", 9.0),
    CatalogProduct("Cartofi congelați", "🍟", "Congelate", "pachet", 11.0),
    CatalogProduct("Pizza congelată", "🍕", "Congelate", "buc", 18.0),
    // Curatenie
    CatalogProduct("Detergent vase", "🧽", "Curățenie", "buc", 10.0),
    CatalogProduct("Detergent rufe", "🧺", "Curățenie", "buc", 32.0),
    CatalogProduct("Hârtie igienică", "🧻", "Curățenie", "pachet", 16.0),
    CatalogProduct("Șervețele", "🧻", "Curățenie", "pachet", 6.0),
    CatalogProduct("Săpun", "🧼", "Curățenie", "buc", 5.0),
    CatalogProduct("Șampon", "🧴", "Curățenie", "buc", 18.0),
    CatalogProduct("Pastă de dinți", "🪥", "Curățenie", "buc", 11.0),
    CatalogProduct("Saci de gunoi", "🗑️", "Curățenie", "pachet", 9.0)
)

fun catalogByName(name: String): CatalogProduct? {
    val n = normalizeName(name)
    return CATALOG.firstOrNull { normalizeName(it.name) == n }
}

fun searchCatalog(query: String): List<CatalogProduct> {
    val q = normalizeName(query)
    if (q.isBlank()) return CATALOG
    return CATALOG.filter { normalizeName(it.name).contains(q) }
}
