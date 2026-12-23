package com.gabriel.grocerymealplanner.scan

import com.gabriel.grocerymealplanner.model.normalizeName

/**
 * Mapare etichete ML Kit (engleza) -> nume produs din catalog (romana).
 * Recunoasterea din poza e imperfecta: propunerile trec mereu prin ecranul
 * de revizuire, unde utilizatorul bifeaza/corecteaza inainte de salvare.
 */
object FridgeLabels {

    /** O propunere din poza frigiderului, inainte de revizuire. */
    data class Proposal(
        val productName: String,
        val confidence: Float,
        val sourceLabel: String
    )

    private val labelToProduct: Map<String, String> = mapOf(
        // Lactate & oua
        "milk" to "Lapte",
        "dairy" to "Lapte",
        "egg" to "Ouă",
        "eggs" to "Ouă",
        "cheese" to "Cașcaval",
        "yogurt" to "Iaurt",
        "yoghurt" to "Iaurt",
        "butter" to "Unt",
        "cream" to "Smântână",
        "ice cream" to "Înghețată",
        // Carne & peste
        "meat" to "Carne de porc",
        "beef" to "Carne tocată",
        "pork" to "Carne de porc",
        "chicken" to "Piept de pui",
        "poultry" to "Piept de pui",
        "ham" to "Șuncă",
        "bacon" to "Bacon",
        "sausage" to "Cârnați",
        "fish" to "Pește file",
        "seafood" to "Pește file",
        "salmon" to "Somon proaspăt",
        "tuna" to "Ton conservă",
        "shrimp" to "Creveți",
        // Legume
        "tomato" to "Roșii",
        "potato" to "Cartofi",
        "onion" to "Ceapă",
        "garlic" to "Usturoi",
        "cucumber" to "Castraveți",
        "carrot" to "Morcovi",
        "pepper" to "Ardei gras",
        "bell pepper" to "Ardei gras",
        "cabbage" to "Varză",
        "lettuce" to "Salată verde",
        "zucchini" to "Dovlecel",
        "eggplant" to "Vinete",
        "aubergine" to "Vinete",
        "mushroom" to "Ciuperci",
        "spinach" to "Spanac",
        "broccoli" to "Broccoli",
        "cauliflower" to "Conopidă",
        "corn" to "Porumb dulce",
        "peas" to "Mazăre proaspătă",
        "bean" to "Fasole verde",
        "beans" to "Fasole verde",
        "vegetable" to "Legume congelate",
        "vegetables" to "Legume congelate",
        "salad" to "Salată verde",
        "pumpkin" to "Dovleac",
        "squash" to "Dovleac",
        "radish" to "Ridichi",
        "beet" to "Sfeclă roșie",
        "beetroot" to "Sfeclă roșie",
        "celery" to "Țelină",
        "leek" to "Praz",
        "herb" to "Pătrunjel",
        "parsley" to "Pătrunjel",
        // Fructe
        "apple" to "Mere",
        "banana" to "Banane",
        "orange" to "Portocale",
        "lemon" to "Lămâi",
        "lime" to "Lămâi",
        "grape" to "Struguri",
        "grapes" to "Struguri",
        "strawberry" to "Căpșuni",
        "strawberries" to "Căpșuni",
        "pear" to "Pere",
        "peach" to "Piersici",
        "plum" to "Prune",
        "watermelon" to "Pepene verde",
        "melon" to "Pepene galben",
        "pineapple" to "Ananas",
        "mango" to "Mango",
        "avocado" to "Avocado",
        "kiwi" to "Kiwi",
        "cherry" to "Cireșe",
        "cherries" to "Cireșe",
        "raspberry" to "Zmeură",
        "blueberry" to "Afine",
        "fruit" to "Mere",
        "citrus" to "Portocale",
        // Panificatie & bacanie
        "bread" to "Pâine",
        "bun" to "Chifle",
        "croissant" to "Croissant",
        "cake" to "Prăjitură de casă",
        "pastry" to "Croissant",
        "pasta" to "Paste",
        "spaghetti" to "Paste",
        "noodle" to "Paste",
        "rice" to "Orez",
        "pizza" to "Pizza congelată",
        "burger" to "Burgeri congelați",
        "soup" to "Supă instant",
        "sauce" to "Sos de roșii",
        "ketchup" to "Ketchup",
        "honey" to "Miere",
        "jam" to "Gem",
        "cereal" to "Cereale",
        "oat" to "Ovăz",
        "oats" to "Ovăz",
        "coffee" to "Cafea",
        "tea" to "Ceai",
        "chocolate" to "Ciocolată",
        "cookie" to "Biscuiți",
        "cookies" to "Biscuiți",
        "biscuit" to "Biscuiți",
        "candy" to "Bomboane",
        "nut" to "Nuci",
        "nuts" to "Nuci",
        "olive" to "Măsline",
        "olives" to "Măsline",
        // Bauturi & ambalaje frecvente in frigider
        "juice" to "Suc de portocale",
        "orange juice" to "Suc de portocale",
        "soda" to "Cola",
        "cola" to "Cola",
        "beer" to "Bere",
        "wine" to "Vin",
        "water" to "Apă minerală",
        "bottle" to "Apă minerală",
        "can" to "Cola",
        "jar" to "Gem"
    )

    /** Etichete prea generice: nu propunem produse din ele. */
    private val genericLabels = setOf(
        "food", "ingredient", "ingredients", "dish", "cuisine", "meal", "snack",
        "produce", "natural foods", "whole food", "superfood", "fast food",
        "junk food", "frozen food", "convenience food", "staple food",
        "refrigerator", "kitchen", "tableware", "plate", "bowl", "cup"
    )

    /**
     * Transforma etichetele ML Kit (text, incredere 0..1) in propuneri de produse,
     * deduplicate dupa produs, cu increderea maxima, sortate descrescator.
     */
    fun proposals(labels: List<Pair<String, Float>>): List<Proposal> {
        val best = mutableMapOf<String, Proposal>()
        // Cheile lungi intai: "orange juice" inaintea lui "orange"/"juice".
        val sortedKeys = labelToProduct.keys.sortedByDescending { it.length }
        for ((rawLabel, confidence) in labels) {
            val key = normalizeName(rawLabel)
            if (key in genericLabels) continue
            // Potrivire exacta sau partiala pe cuvinte: "tomato soup" -> Roșii.
            val product = labelToProduct[key]
                ?: sortedKeys.firstOrNull { mapped ->
                    key.split(" ").containsAll(mapped.split(" "))
                }?.let { labelToProduct[it] }
                ?: continue
            val existing = best[product]
            if (existing == null || confidence > existing.confidence) {
                best[product] = Proposal(product, confidence, rawLabel)
            }
        }
        return best.values.sortedByDescending { it.confidence }
    }

    /**
     * Propuneri din textul citit pe ambalaje (OCR): fiecare linie e potrivita
     * cu catalogul (RO + EN). Prinde produsele ambalate pe care etichetele
     * vizuale le rateaza. Incredere fixa, revizuirea ramane obligatorie.
     */
    fun proposalsFromText(lines: List<String>): List<Proposal> {
        val best = mutableMapOf<String, Proposal>()
        for (line in lines) {
            if (line.trim().length < 3) continue
            val match = ReceiptParser.matchCatalog(line) ?: continue
            if (!best.containsKey(match.name)) {
                best[match.name] = Proposal(match.name, 0.85f, line.trim().take(40))
            }
        }
        return best.values.toList()
    }
}
