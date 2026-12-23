package com.gabriel.grocerymealplanner.data

import com.gabriel.grocerymealplanner.model.UserProduct
import com.gabriel.grocerymealplanner.model.normalizeName

/**
 * Cautare unificata: produsele proprii ale utilizatorului intai, apoi catalogul inclus.
 * Totul local, normalizare fara diacritice, cautare in RO + EN.
 */

/** Produsul propriu vazut ca produs de catalog (pentru liste/frigider/retete/scanari). */
fun UserProduct.toCatalogProduct(): CatalogProduct = CatalogProduct(
    name = name,
    emoji = emoji,
    category = category,
    unit = unit,
    priceRon = price,
    nameEn = name,
    subcategory = "Produsele mele",
    gramsPerUnit = gramsPerUnit,
    nutrition = if (kcal100 == null && protein100 == null && carbs100 == null && fat100 == null) null
    else Nutrition(
        kcal = kcal100 ?: 0.0, protein = protein100 ?: 0.0,
        carbs = carbs100 ?: 0.0, fat = fat100 ?: 0.0,
        fiber = 0.0, sugar = 0.0, salt = 0.0
    )
)

/** Poza produsului propriu, daca exista (pentru afisare in liste/frigider). */
fun userProductPhoto(name: String, userProducts: List<UserProduct>): String? {
    val target = normalizeName(name)
    return userProducts.firstOrNull { normalizeName(it.name) == target }?.photoUri
}

fun searchAllProducts(query: String, userProducts: List<UserProduct>): List<CatalogProduct> {
    val q = normalizeName(query)
    val own = userProducts
        .filter { q.isBlank() || normalizeName(it.name).contains(q) }
        .map { it.toCatalogProduct() }
    val ownNames = own.map { normalizeName(it.name) }.toSet()
    val catalog = searchCatalog(query).filter { normalizeName(it.name) !in ownNames }
    return own + catalog
}

/** Potrivire exacta dupa nume: produs propriu intai, apoi catalog (RO sau EN). */
fun findProduct(name: String, userProducts: List<UserProduct>): CatalogProduct? {
    val target = normalizeName(name)
    val own = userProducts.firstOrNull { normalizeName(it.name) == target }
    if (own != null) return own.toCatalogProduct()
    return catalogByName(name)
}

/** Salveaza/actualizeaza un produs propriu (dupa id sau dupa nume normalizat). */
fun upsertUserProduct(
    userProducts: List<UserProduct>,
    product: UserProduct
): List<UserProduct> {
    val target = normalizeName(product.name)
    val existing = userProducts.firstOrNull {
        it.id == product.id || normalizeName(it.name) == target
    }
    return if (existing != null) {
        userProducts.map { if (it.id == existing.id) product.copy(id = existing.id) else it }
    } else {
        userProducts + product
    }
}
