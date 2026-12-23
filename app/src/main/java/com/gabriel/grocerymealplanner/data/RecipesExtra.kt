package com.gabriel.grocerymealplanner.data

import com.gabriel.grocerymealplanner.model.Recipe
import com.gabriel.grocerymealplanner.model.RecipeIngredient

private fun ingX(name: String, qty: Double, unit: String) = RecipeIngredient(name, qty, unit)

/** 60 de retete incluse suplimentare (total 100 cu cele din Recipes.kt), offline. Ingredientele folosesc nume din catalog. */
val BUILTIN_RECIPES_EXTRA: List<Recipe> by lazy { listOf(
    Recipe("x-oua-posate-avocado", "Ouă poșate cu avocado pe pâine prăjită", "🥑", 15, 2, "Ușor", listOf("rapid", "vegetarian"),
        listOf(ingX("Ouă", 4.0, "buc"), ingX("Avocado", 2.0, "buc"), ingX("Pâine", 1.0, "buc"), ingX("Roșii cherry", 1.0, "pachet"), ingX("Lămâi", 0.1, "kg")),
        listOf("Prăjește feliile de pâine.", "Pasează avocado cu suc de lămâie și sare.", "Poșează ouăle 3 minute în apă fierbinte cu puțin oțet.", "Așază avocado și ouăle pe pâine, adaugă roșii cherry tăiate."), own = false),
    Recipe("x-shakshuka", "Shakshuka cu ouă și roșii", "🍳", 30, 3, "Ușor", listOf("vegetarian", "fără gluten"),
        listOf(ingX("Ouă", 6.0, "buc"), ingX("Roșii", 0.6, "kg"), ingX("Ardei gras", 0.3, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Usturoi", 2.0, "buc"), ingX("Boia dulce", 5.0, "g")),
        listOf("Călește ceapa și ardeiul 8 minute în ulei.", "Adaugă usturoiul, boiaua și roșiile tăiate, fierbe 10 minute.", "Fă adâncituri în sos și sparge ouăle în ele.", "Acoperă și gătește 6-8 minute, până se încheagă albușul."), own = false),
    Recipe("x-scramble-tofu", "Tofu scramble cu legume", "🌱", 15, 2, "Ușor", listOf("rapid", "vegetarian", "fără gluten"),
        listOf(ingX("Tofu", 1.0, "pachet"), ingX("Ardei gras", 0.2, "kg"), ingX("Ceapă verde", 2.0, "buc"), ingX("Roșii cherry", 1.0, "pachet"), ingX("Turmeric pudră", 3.0, "g")),
        listOf("Sfărâmă tofu cu furculița.", "Călește ardeiul 3 minute, adaugă tofu și turmericul.", "Gătește 5 minute, amestecând, cu sare și piper.", "Adaugă roșiile cherry și ceapa verde tocată."), own = false),
    Recipe("x-iaurt-granola", "Iaurt grecesc cu granola și căpșuni", "🍓", 5, 1, "Ușor", listOf("rapid", "vegetarian"),
        listOf(ingX("Iaurt grecesc", 2.0, "buc"), ingX("Granola", 0.2, "kg"), ingX("Căpșuni", 1.0, "pachet"), ingX("Miere", 1.0, "buc")),
        listOf("Pune iaurtul într-un bol.", "Adaugă granola deasupra.", "Taie căpșunile și așază-le peste.", "Stropește cu miere și servește imediat."), own = false),
    Recipe("x-friganele", "Frigănele cu scorțișoară", "🍞", 15, 2, "Ușor", listOf("rapid", "ieftin", "vegetarian"),
        listOf(ingX("Pâine", 1.0, "buc"), ingX("Ouă", 3.0, "buc"), ingX("Lapte", 0.2, "l"), ingX("Zahăr", 0.03, "kg"), ingX("Scorțișoară", 3.0, "g"), ingX("Unt", 1.0, "buc")),
        listOf("Bate ouăle cu laptele, zahărul și scorțișoara.", "Înmoaie feliile de pâine în amestec.", "Prăjește-le în unt, 2 minute pe parte.", "Servește calde, cu zahăr pudră sau miere."), own = false),
    Recipe("x-smoothie-verde", "Smoothie verde cu spanac și banană", "🥤", 5, 1, "Ușor", listOf("rapid", "vegetarian", "fără gluten"),
        listOf(ingX("Baby spanac", 1.0, "pachet"), ingX("Banane", 0.2, "kg"), ingX("Iaurt", 1.0, "buc"), ingX("Lapte", 0.2, "l"), ingX("Miere", 1.0, "buc")),
        listOf("Pune toate ingredientele în blender.", "Mixează 1 minut, până devine cremos.", "Servește imediat, rece."), own = false),
    Recipe("x-bruschete-rosii", "Bruschete cu roșii și busuioc", "🍅", 15, 2, "Ușor", listOf("rapid", "ieftin", "vegetarian"),
        listOf(ingX("Baguette", 1.0, "buc"), ingX("Roșii", 0.4, "kg"), ingX("Busuioc proaspăt", 1.0, "buc"), ingX("Usturoi", 1.0, "buc"), ingX("Ulei de măsline", 0.03, "l")),
        listOf("Taie bagheta felii și prăjește-le ușor.", "Freacă feliile cu usturoi.", "Amestecă roșiile cubulețe cu busuioc, ulei și sare.", "Pune amestecul pe felii și servește imediat."), own = false),
    Recipe("x-placinta-branza-foi", "Plăcintă rapidă cu brânză sărată", "🥧", 40, 6, "Mediu", listOf("ieftin", "vegetarian"),
        listOf(ingX("Foi de plăcintă", 1.0, "pachet"), ingX("Brânză telemea", 0.4, "kg"), ingX("Ouă", 3.0, "buc"), ingX("Iaurt", 1.0, "buc"), ingX("Unt", 1.0, "buc")),
        listOf("Amestecă brânza sfărâmată cu ouăle și iaurtul.", "Unge foile cu unt topit, pune umplutura și rulează-le.", "Așază rulourile în tavă unsă.", "Coace la 180°C, 25-30 de minute, până se rumenesc."), own = false),
    Recipe("x-ciorba-perisoare", "Ciorbă de perișoare", "🍲", 60, 6, "Mediu", listOf("fără gluten"),
        listOf(ingX("Carne tocată", 0.5, "kg"), ingX("Orez", 0.08, "kg"), ingX("Morcovi", 0.2, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Roșii", 0.4, "kg"), ingX("Ouă", 1.0, "buc"), ingX("Pătrunjel", 1.0, "buc")),
        listOf("Amestecă carnea cu orezul, oul, sare și piper; formează perișoare mici.", "Fierbe legumele tăiate în 2,5 l apă, 15 minute.", "Adaugă perișoarele și roșiile, fierbe 25 de minute la foc mic.", "Potrivește de sare și acrește cu borș sau lămâie, presară pătrunjel."), own = false),
    Recipe("x-ciorba-fasole-afumatura", "Ciorbă de fasole cu afumătură", "🍲", 75, 6, "Mediu", listOf("fără gluten"),
        listOf(ingX("Fasole uscată", 0.5, "kg"), ingX("Kaizer", 0.3, "kg"), ingX("Ceapă", 0.25, "kg"), ingX("Morcovi", 0.2, "kg"), ingX("Ardei gras", 0.2, "kg"), ingX("Cimbru uscat", 3.0, "g")),
        listOf("Fierbe fasolea înmuiată peste noapte, schimbând apa o dată.", "Adaugă legumele și kaizerul cuburi.", "Fierbe 45 de minute, până e fasolea moale.", "Condimentează cu cimbru, sare și piper; acrește după gust."), own = false),
    Recipe("x-supa-crema-dovleac", "Supă cremă de dovleac", "🎃", 40, 4, "Ușor", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Dovleac", 1.0, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Morcovi", 0.2, "kg"), ingX("Frișcă lichidă", 1.0, "buc"), ingX("Ghimbir proaspăt", 0.05, "kg")),
        listOf("Călește ceapa, adaugă dovleacul și morcovul cuburi.", "Acoperă cu 1 l apă, fierbe 25 de minute.", "Mixează supa cu blenderul vertical.", "Adaugă frișca și ghimbirul ras, potrivește de sare."), own = false),
    Recipe("x-supa-crema-ciuperci", "Supă cremă de ciuperci", "🍄", 35, 4, "Ușor", listOf("vegetarian", "fără gluten"),
        listOf(ingX("Ciuperci", 0.6, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Cartofi", 0.3, "kg"), ingX("Smântână pentru gătit", 1.0, "buc"), ingX("Usturoi", 2.0, "buc")),
        listOf("Călește ceapa și ciupercile feliate 8 minute.", "Adaugă cartofii cuburi și 1 l apă, fierbe 20 de minute.", "Mixează supa până devine cremoasă.", "Adaugă smântâna și usturoiul, mai fierbe 2 minute."), own = false),
    Recipe("x-supa-linte-rosie", "Supă de linte roșie", "🍲", 30, 4, "Ușor", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Linte roșie", 0.3, "kg"), ingX("Morcovi", 0.2, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Roșii", 0.3, "kg"), ingX("Chimion", 3.0, "g"), ingX("Lămâi", 0.1, "kg")),
        listOf("Călește ceapa și morcovul 5 minute.", "Adaugă lintea spălată, roșiile și 1,2 l apă.", "Fierbe 20 de minute, până se destramă lintea.", "Condimentează cu chimion și suc de lămâie."), own = false),
    Recipe("x-ciorba-peste", "Ciorbă de pește", "🐟", 50, 4, "Mediu", listOf("fără gluten"),
        listOf(ingX("Pește file", 0.6, "kg"), ingX("Cartofi", 0.4, "kg"), ingX("Ardei gras", 0.2, "kg"), ingX("Roșii", 0.4, "kg"), ingX("Ceapă", 0.15, "kg"), ingX("Leuștean", 1.0, "buc")),
        listOf("Fierbe legumele tăiate în 2 l apă, 20 de minute.", "Adaugă roșiile și fierbe încă 10 minute.", "Pune peștele bucăți, fierbe 10 minute la foc mic.", "Acrește cu borș sau lămâie, presară leuștean."), own = false),
    Recipe("x-supa-galuste", "Supă de pui cu găluște de griș", "🍜", 70, 6, "Mediu", listOf(),
        listOf(ingX("Pulpe de pui", 0.7, "kg"), ingX("Griș", 0.12, "kg"), ingX("Ouă", 2.0, "buc"), ingX("Morcovi", 0.3, "kg"), ingX("Țelină", 1.0, "buc"), ingX("Pătrunjel", 1.0, "buc")),
        listOf("Fierbe puiul cu legumele în 2,5 l apă, 40 de minute, spumând.", "Bate ouăle cu grișul și un praf de sare; lasă 10 minute.", "Formează găluște cu lingura și pune-le în supa care fierbe încet.", "Fierbe 12 minute cu capacul pus, presară pătrunjel."), own = false),
    Recipe("x-minestrone", "Minestrone italian cu fasole", "🍲", 45, 6, "Ușor", listOf("ieftin", "vegetarian"),
        listOf(ingX("Fasole conservă", 1.0, "cutie"), ingX("Cartofi", 0.3, "kg"), ingX("Morcovi", 0.2, "kg"), ingX("Dovlecel", 0.3, "kg"), ingX("Roșii", 0.4, "kg"), ingX("Paste", 0.15, "kg"), ingX("Ceapă", 0.15, "kg")),
        listOf("Călește ceapa și morcovul 5 minute.", "Adaugă cartofii, dovlecelul, roșiile și 1,8 l apă.", "Fierbe 20 de minute, apoi adaugă pastele și fasolea scursă.", "Mai fierbe 10 minute, potrivește de sare și piper."), own = false),
    Recipe("x-pui-mujdei", "Pulpe de pui cu mujdei și mămăligă", "🍗", 50, 4, "Ușor", listOf("fără gluten"),
        listOf(ingX("Pulpe de pui", 1.0, "kg"), ingX("Usturoi", 6.0, "buc"), ingX("Mălai", 0.3, "kg"), ingX("Brânză telemea", 0.15, "kg"), ingX("Ulei", 0.04, "l")),
        listOf("Condimentează pulpele și coace-le la 200°C, 40 de minute.", "Fă mămăliga din mălai și 1 l apă cu sare, 15 minute.", "Pisează usturoiul cu sare și puțin ulei, subțiază cu apă.", "Servește puiul cu mujdei, mămăligă și brânză rasă."), own = false),
    Recipe("x-snitel-pui", "Șnițel de pui crocant", "🍗", 30, 3, "Mediu", listOf(),
        listOf(ingX("Piept de pui", 0.6, "kg"), ingX("Ouă", 2.0, "buc"), ingX("Pesmet", 0.15, "kg"), ingX("Făină", 0.1, "kg"), ingX("Lămâi", 0.1, "kg")),
        listOf("Taie pieptul felii și bate-le ușor, sărează.", "Tăvălește prin făină, ou bătut, apoi pesmet.", "Prăjește în ulei încins, 3-4 minute pe parte.", "Servește cu felii de lămâie și salată sau cartofi."), own = false),
    Recipe("x-pui-curry", "Pui curry cu orez basmati", "🍛", 35, 4, "Ușor", listOf("fără gluten"),
        listOf(ingX("Piept de pui", 0.5, "kg"), ingX("Lapte de cocos conservă", 1.0, "cutie"), ingX("Curry", 10.0, "g"), ingX("Ceapă", 0.2, "kg"), ingX("Orez basmati", 0.3, "kg"), ingX("Ardei gras", 0.2, "kg")),
        listOf("Prăjește puiul cuburi, scoate-l deoparte.", "Călește ceapa și ardeiul, adaugă curry-ul 1 minut.", "Toarnă laptele de cocos, pune puiul înapoi, fierbe 12 minute.", "Servește cu orez basmati fiert."), own = false),
    Recipe("x-pui-lamaie", "Pui cu lămâie și usturoi la tigaie", "🍋", 25, 2, "Ușor", listOf("rapid", "fără gluten"),
        listOf(ingX("Piept de pui", 0.4, "kg"), ingX("Lămâi", 0.2, "kg"), ingX("Usturoi", 3.0, "buc"), ingX("Unt", 1.0, "buc"), ingX("Pătrunjel", 1.0, "buc")),
        listOf("Taie pieptul felii, condimentează cu sare și piper.", "Prăjește 5 minute pe parte în unt.", "Adaugă usturoiul și sucul de lămâie, mai gătește 2 minute.", "Presară pătrunjel și servește cu sosul din tigaie."), own = false),
    Recipe("x-aripi-bbq", "Aripi de pui BBQ la cuptor", "🍗", 50, 4, "Ușor", listOf(),
        listOf(ingX("Aripi de pui", 1.0, "kg"), ingX("Sos barbecue", 1.0, "buc"), ingX("Miere", 1.0, "buc"), ingX("Usturoi pudră", 5.0, "g"), ingX("Boia dulce", 5.0, "g")),
        listOf("Amestecă aripile cu condimentele și sare.", "Coace la 200°C, 30 de minute.", "Unge cu sos barbecue amestecat cu miere.", "Mai coace 15 minute, până se caramelizează."), own = false),
    Recipe("x-curcan-legume", "Curcan cu legume la tigaie", "🦃", 25, 3, "Ușor", listOf("rapid", "fără gluten"),
        listOf(ingX("Piept de curcan", 0.5, "kg"), ingX("Dovlecel", 0.3, "kg"), ingX("Ardei gras", 0.3, "kg"), ingX("Ciuperci", 0.3, "kg"), ingX("Ulei de măsline", 0.03, "l")),
        listOf("Taie curcanul fâșii și prăjește-l 6 minute.", "Scoate carnea, călește legumele 7 minute.", "Pune curcanul înapoi, condimentează.", "Mai gătește 3 minute și servește."), own = false),
    Recipe("x-pui-caprese", "Piept de pui caprese", "🍅", 30, 2, "Mediu", listOf("fără gluten"),
        listOf(ingX("Piept de pui", 0.4, "kg"), ingX("Mozzarella", 2.0, "buc"), ingX("Roșii", 0.3, "kg"), ingX("Busuioc proaspăt", 1.0, "buc"), ingX("Ulei de măsline", 0.02, "l")),
        listOf("Prăjește pieptul întreg 7 minute pe parte.", "Pune deasupra felii de roșii și mozzarella.", "Acoperă 3 minute, până se topește brânza.", "Stropește cu ulei de măsline, adaugă busuioc."), own = false),
    Recipe("x-ceafa-gratar", "Ceafă de porc la grătar cu cartofi copți", "🥩", 45, 4, "Ușor", listOf("fără gluten"),
        listOf(ingX("Ceafă de porc", 0.8, "kg"), ingX("Cartofi", 0.8, "kg"), ingX("Usturoi", 3.0, "buc"), ingX("Rozmarin uscat", 3.0, "g"), ingX("Ulei", 0.03, "l")),
        listOf("Coace cartofii întregi la 200°C, 40 de minute.", "Condimentează ceafa cu sare, piper și usturoi.", "Frige-o pe grătar sau în tigaie grill, 6 minute pe parte.", "Lasă carnea 5 minute, servește cu cartofii și rozmarin."), own = false),
    Recipe("x-fasole-carnati", "Iahnie de fasole cu cârnați", "🫘", 60, 4, "Mediu", listOf("fără gluten"),
        listOf(ingX("Fasole uscată", 0.5, "kg"), ingX("Cârnați", 0.4, "kg"), ingX("Ceapă", 0.3, "kg"), ingX("Sos de roșii", 1.0, "cutie"), ingX("Boia dulce", 5.0, "g")),
        listOf("Fierbe fasolea înmuiată până e aproape moale.", "Călește ceapa, adaugă cârnații felii și boiaua.", "Pune fasolea scursă și sosul de roșii.", "Fierbe împreună 20 de minute, potrivește de sare."), own = false),
    Recipe("x-vita-stroganoff", "Vită stroganoff cu ciuperci și orez", "🥘", 45, 4, "Mediu", listOf("fără gluten"),
        listOf(ingX("Carne de vită", 0.6, "kg"), ingX("Ciuperci", 0.4, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Smântână", 1.0, "buc"), ingX("Muștar", 1.0, "buc"), ingX("Orez", 0.3, "kg")),
        listOf("Taie vita fâșii subțiri și rumenește-o repede.", "Călește ceapa și ciupercile 8 minute.", "Adaugă vita, smântâna și o linguriță de muștar.", "Fierbe 10 minute la foc mic, servește cu orez fiert."), own = false),
    Recipe("x-gulas-vita", "Gulaș de vită cu cartofi", "🍲", 110, 6, "Mediu", listOf("fără gluten"),
        listOf(ingX("Carne de vită", 0.8, "kg"), ingX("Cartofi", 0.7, "kg"), ingX("Ceapă", 0.4, "kg"), ingX("Ardei gras", 0.3, "kg"), ingX("Boia dulce", 10.0, "g"), ingX("Roșii", 0.4, "kg")),
        listOf("Călește ceapa multă, adaugă carnea cuburi și rumenește-o.", "Pune boiaua, roșiile și apă cât să acopere.", "Fierbe la foc mic 75 de minute.", "Adaugă cartofii și ardeiul, mai fierbe 25 de minute."), own = false),
    Recipe("x-mici-cartofi", "Mici cu muștar și cartofi prăjiți", "🌭", 30, 4, "Ușor", listOf("fără gluten"),
        listOf(ingX("Mici", 0.8, "kg"), ingX("Muștar", 1.0, "buc"), ingX("Cartofi", 0.8, "kg"), ingX("Castraveți murați", 1.0, "cutie")),
        listOf("Taie cartofii pai și prăjește-i în ulei încins.", "Frige micii pe grătar sau în tigaie, întorcându-i des.", "Sărează cartofii și scoate-i pe hârtie absorbantă.", "Servește micii cu muștar, cartofi și castraveți murați."), own = false),
    Recipe("x-cotlet-porc-mere", "Cotlet de porc cu mere la cuptor", "🍎", 50, 4, "Mediu", listOf("fără gluten"),
        listOf(ingX("Cotlet de porc", 0.8, "kg"), ingX("Mere", 0.5, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Unt", 1.0, "buc"), ingX("Cimbru uscat", 3.0, "g")),
        listOf("Rumenește cotletele în unt, 3 minute pe parte.", "Așază-le în tavă cu merele felii și ceapa.", "Presară cimbru, sare și piper.", "Coace la 190°C, 30 de minute."), own = false),
    Recipe("x-miel-rozmarin", "Pulpă de miel cu rozmarin și cartofi", "🍖", 100, 6, "Mediu", listOf("fără gluten"),
        listOf(ingX("Pulpă de miel", 1.2, "kg"), ingX("Cartofi", 1.0, "kg"), ingX("Usturoi", 6.0, "buc"), ingX("Rozmarin proaspăt", 1.0, "pachet"), ingX("Ulei de măsline", 0.05, "l")),
        listOf("Freacă mielul cu ulei, usturoi, rozmarin, sare și piper.", "Așază-l în tavă peste cartofii tăiați bucăți.", "Coace la 180°C, 80-90 de minute, stropind cu sosul din tavă.", "Lasă 10 minute înainte de feliere."), own = false),
    Recipe("x-somon-sparanghel", "Somon la cuptor cu sparanghel", "🐟", 25, 2, "Ușor", listOf("rapid", "fără gluten"),
        listOf(ingX("File de somon", 0.5, "kg"), ingX("Sparanghel", 1.0, "buc"), ingX("Lămâi", 0.15, "kg"), ingX("Unt", 1.0, "buc"), ingX("Usturoi", 2.0, "buc")),
        listOf("Așază somonul și sparanghelul în tavă.", "Adaugă unt, usturoi, sare și felii de lămâie.", "Coace la 200°C, 15-18 minute.", "Servește imediat, cu suc de lămâie."), own = false),
    Recipe("x-pastrav-mujdei", "Păstrăv prăjit cu mujdei", "🐟", 25, 2, "Mediu", listOf("rapid", "fără gluten"),
        listOf(ingX("Păstrăv", 0.7, "kg"), ingX("Mălai", 0.1, "kg"), ingX("Usturoi", 4.0, "buc"), ingX("Lămâi", 0.15, "kg"), ingX("Ulei", 0.08, "l")),
        listOf("Sărează păstrăvul și tăvălește-l prin mălai.", "Prăjește în ulei încins, 5 minute pe parte.", "Pisează usturoiul cu sare, subțiază cu apă rece.", "Servește peștele cu mujdei și lămâie."), own = false),
    Recipe("x-creveti-usturoi", "Creveți cu usturoi și lămâie", "🦐", 15, 2, "Ușor", listOf("rapid", "fără gluten"),
        listOf(ingX("Creveți", 0.4, "kg"), ingX("Usturoi", 3.0, "buc"), ingX("Unt", 1.0, "buc"), ingX("Lămâi", 0.1, "kg"), ingX("Pătrunjel", 1.0, "buc")),
        listOf("Topește untul și călește usturoiul 1 minut.", "Adaugă creveții, gătește 2-3 minute pe parte.", "Stropește cu suc de lămâie, sărează.", "Presară pătrunjel și servește imediat."), own = false),
    Recipe("x-macrou-cuptor", "Macrou la cuptor cu legume", "🐟", 40, 3, "Ușor", listOf("ieftin", "fără gluten"),
        listOf(ingX("Macrou", 0.8, "kg"), ingX("Cartofi", 0.6, "kg"), ingX("Ceapă roșie", 0.2, "kg"), ingX("Roșii", 0.3, "kg"), ingX("Lămâi", 0.15, "kg")),
        listOf("Așază cartofii felii și ceapa în tavă cu ulei și sare.", "Coace legumele la 200°C, 15 minute.", "Pune macroul și roșiile deasupra.", "Mai coace 20 de minute, servește cu lămâie."), own = false),
    Recipe("x-cod-legume", "Cod la cuptor cu broccoli și morcovi", "🐟", 30, 2, "Ușor", listOf("fără gluten"),
        listOf(ingX("Cod", 0.5, "kg"), ingX("Broccoli", 1.0, "buc"), ingX("Morcovi", 0.3, "kg"), ingX("Lămâi", 0.1, "kg"), ingX("Ulei de măsline", 0.03, "l")),
        listOf("Așază legumele în tavă cu ulei și sare.", "Pune codul deasupra, stropește cu lămâie.", "Coace la 200°C, 20 de minute.", "Servește cald, cu piper proaspăt măcinat."), own = false),
    Recipe("x-conopida-gratinata", "Conopidă gratinată cu cașcaval", "🥦", 40, 4, "Ușor", listOf("vegetarian", "fără gluten"),
        listOf(ingX("Conopidă", 1.0, "buc"), ingX("Cașcaval", 0.15, "kg"), ingX("Smântână", 1.0, "buc"), ingX("Ouă", 2.0, "buc"), ingX("Nucșoară", 2.0, "g")),
        listOf("Fierbe buchețelele de conopidă 6 minute.", "Așază-le în vas termorezistent.", "Toarnă smântâna amestecată cu ouă și nucșoară.", "Presară cașcaval, gratinează la 200°C, 18 minute."), own = false),
    Recipe("x-fasole-verde-rosii", "Fasole verde cu usturoi și roșii", "🫛", 25, 3, "Ușor", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Fasole verde", 0.6, "kg"), ingX("Roșii", 0.4, "kg"), ingX("Usturoi", 3.0, "buc"), ingX("Ceapă", 0.15, "kg"), ingX("Ulei", 0.03, "l")),
        listOf("Călește ceapa, adaugă fasolea verde tăiată.", "Acoperă și gătește 12 minute cu puțină apă.", "Adaugă roșiile și usturoiul.", "Mai fierbe 6 minute, potrivește de sare."), own = false),
    Recipe("x-varza-calita", "Varză călită cu mămăligă", "🥬", 45, 4, "Ușor", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Varză", 1.0, "buc"), ingX("Ceapă", 0.25, "kg"), ingX("Morcovi", 0.2, "kg"), ingX("Sos de roșii", 1.0, "cutie"), ingX("Mălai", 0.3, "kg")),
        listOf("Taie varza fâșii subțiri și freac-o cu sare.", "Călește ceapa și morcovul, adaugă varza.", "Acoperă și gătește 25 de minute, amestecând.", "Adaugă sosul de roșii, mai fierbe 8 minute; servește cu mămăligă."), own = false),
    Recipe("x-dovlecei-umpluti", "Dovlecei umpluți cu orez și legume", "🥒", 60, 4, "Mediu", listOf("vegetarian", "fără gluten"),
        listOf(ingX("Dovlecel", 0.8, "kg"), ingX("Orez", 0.15, "kg"), ingX("Morcovi", 0.2, "kg"), ingX("Ceapă", 0.2, "kg"), ingX("Roșii", 0.4, "kg"), ingX("Mărar", 1.0, "buc")),
        listOf("Taie dovleceii în jumătate, scoate miezul cu lingura.", "Călește ceapa, morcovul și miezul tocat; amestecă cu orezul și mărarul.", "Umple dovleceii, așază-i în tavă cu roșiile tăiate.", "Coace la 190°C, 40 de minute, cu puțină apă în tavă."), own = false),
    Recipe("x-tofu-legume", "Tofu cu legume și orez basmati", "🌱", 20, 2, "Ușor", listOf("rapid", "vegetarian"),
        listOf(ingX("Tofu", 1.0, "pachet"), ingX("Broccoli", 1.0, "buc"), ingX("Morcovi", 0.2, "kg"), ingX("Sos de soia", 0.04, "l"), ingX("Ghimbir proaspăt", 0.03, "kg"), ingX("Orez basmati", 0.2, "kg")),
        listOf("Prăjește tofu cuburi până se rumenește.", "Adaugă broccoli și morcovul fâșii, gătește 6 minute.", "Pune ghimbirul ras și sosul de soia.", "Servește peste orez basmati fiert."), own = false),
    Recipe("x-salata-vinete", "Salată de vinete cu ceapă", "🍆", 50, 4, "Mediu", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Vinete", 1.0, "kg"), ingX("Ceapă", 0.15, "kg"), ingX("Ulei", 0.1, "l"), ingX("Roșii", 0.2, "kg")),
        listOf("Coace vinetele pe flacără sau la cuptor, până se înmoaie.", "Curăță-le de coajă și lasă-le la scurs 15 minute.", "Toacă-le mărunt și încorporează uleiul treptat.", "Adaugă ceapa tocată fin și sare; servește cu roșii."), own = false),
    Recipe("x-cartofi-ierburi", "Cartofi la cuptor cu ierburi și parmezan", "🥔", 50, 4, "Ușor", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Cartofi", 1.0, "kg"), ingX("Usturoi", 4.0, "buc"), ingX("Rozmarin uscat", 3.0, "g"), ingX("Ulei de măsline", 0.05, "l"), ingX("Parmezan", 0.05, "kg")),
        listOf("Taie cartofii felii groase, amestecă-i cu ulei și condimente.", "Întinde-i într-un singur strat în tavă.", "Coace la 200°C, 40 de minute, întorcându-i o dată.", "Presară parmezan ras și servește calzi."), own = false),
    Recipe("x-spaghete-aglio-olio", "Spaghete aglio e olio", "🍝", 15, 2, "Ușor", listOf("rapid", "ieftin", "vegetarian"),
        listOf(ingX("Spaghete", 0.4, "kg"), ingX("Usturoi", 4.0, "buc"), ingX("Ulei de măsline", 0.06, "l"), ingX("Fulgi de chili", 2.0, "g"), ingX("Pătrunjel", 1.0, "buc")),
        listOf("Fierbe spaghetele în apă cu sare, păstrează o cană din apa lor.", "Călește usturoiul feliat și chili în ulei, la foc mic.", "Adaugă pastele și puțină apă de la fiert.", "Amestecă 1 minut, presară pătrunjel."), own = false),
    Recipe("x-paste-pesto", "Paste cu pesto și roșii cherry", "🍝", 20, 2, "Ușor", listOf("rapid", "vegetarian"),
        listOf(ingX("Penne", 0.4, "kg"), ingX("Sos pesto", 1.0, "buc"), ingX("Roșii cherry", 1.0, "pachet"), ingX("Parmezan", 0.05, "kg"), ingX("Busuioc proaspăt", 1.0, "buc")),
        listOf("Fierbe pennele conform ambalajului.", "Taie roșiile cherry în jumătate.", "Amestecă pastele calde cu pesto și roșiile.", "Presară parmezan și busuioc proaspăt."), own = false),
    Recipe("x-paste-ton", "Paste cu ton și măsline negre", "🍝", 20, 2, "Ușor", listOf("rapid"),
        listOf(ingX("Paste", 0.4, "kg"), ingX("Ton conservă", 1.0, "cutie"), ingX("Măsline negre", 1.0, "cutie"), ingX("Roșii", 0.3, "kg"), ingX("Usturoi", 2.0, "buc")),
        listOf("Fierbe pastele, păstrează puțină apă de la fiert.", "Călește usturoiul, adaugă roșiile tăiate, fierbe 6 minute.", "Pune tonul scurs și măslinele.", "Amestecă cu pastele și puțină apă de la fiert."), own = false),
    Recipe("x-lasagna", "Lasagna cu carne tocată", "🍝", 75, 6, "Greu", listOf(),
        listOf(ingX("Foi de lasagna", 1.0, "pachet"), ingX("Carne tocată", 0.6, "kg"), ingX("Sos de roșii", 1.0, "cutie"), ingX("Mozzarella", 2.0, "buc"), ingX("Lapte", 0.5, "l"), ingX("Făină", 0.05, "kg"), ingX("Unt", 1.0, "buc")),
        listOf("Rumenește carnea, adaugă sosul de roșii, fierbe 15 minute.", "Fă sos alb din unt, făină și lapte, amestecând continuu.", "Așază în tavă straturi de foi, carne, sos alb și mozzarella.", "Coace la 190°C, 35 de minute; lasă 10 minute înainte de tăiere."), own = false),
    Recipe("x-risotto-ciuperci", "Risotto cu ciuperci", "🍚", 40, 4, "Mediu", listOf("vegetarian", "fără gluten"),
        listOf(ingX("Orez arborio", 0.3, "kg"), ingX("Ciuperci", 0.4, "kg"), ingX("Ceapă", 0.15, "kg"), ingX("Parmezan", 0.06, "kg"), ingX("Unt", 1.0, "buc"), ingX("Vin alb", 0.1, "l")),
        listOf("Călește ceapa și ciupercile, scoate ciupercile deoparte.", "Adaugă orezul, amestecă 2 minute, toarnă vinul.", "Adaugă apă fierbinte treptat, amestecând, 18 minute.", "Încorporează ciupercile, untul și parmezanul."), own = false),
    Recipe("x-orez-prajit", "Orez prăjit cu ouă și legume", "🍚", 20, 3, "Ușor", listOf("rapid", "ieftin", "vegetarian"),
        listOf(ingX("Orez", 0.3, "kg"), ingX("Ouă", 3.0, "buc"), ingX("Mazăre congelată", 1.0, "pachet"), ingX("Morcovi", 0.2, "kg"), ingX("Ceapă verde", 2.0, "buc"), ingX("Sos de soia", 0.03, "l")),
        listOf("Fierbe orezul și lasă-l să se răcească puțin.", "Prăjește ouăle amestecate, scoate-le deoparte.", "Călește morcovul și mazărea 5 minute, adaugă orezul.", "Pune ouăle înapoi, sosul de soia și ceapa verde."), own = false),
    Recipe("x-quinoa-legume", "Quinoa cu legume coapte", "🥗", 35, 3, "Ușor", listOf("vegetarian", "fără gluten"),
        listOf(ingX("Quinoa", 0.25, "kg"), ingX("Dovlecel", 0.3, "kg"), ingX("Ardei gras", 0.3, "kg"), ingX("Ceapă roșie", 0.15, "kg"), ingX("Lămâi", 0.1, "kg"), ingX("Ulei de măsline", 0.03, "l")),
        listOf("Coace legumele cuburi la 200°C, 25 de minute.", "Fierbe quinoa spălată 15 minute, las-o acoperită 5 minute.", "Amestecă quinoa cu legumele coapte.", "Stropește cu ulei de măsline și suc de lămâie, sărează."), own = false),
    Recipe("x-salata-caesar", "Salată Caesar cu pui", "🥗", 25, 2, "Mediu", listOf("rapid"),
        listOf(ingX("Piept de pui", 0.3, "kg"), ingX("Salată romaine", 1.0, "buc"), ingX("Parmezan", 0.05, "kg"), ingX("Crutoane", 1.0, "pachet"), ingX("Iaurt grecesc", 1.0, "buc"), ingX("Lămâi", 0.05, "kg")),
        listOf("Prăjește pieptul condimentat, taie-l fâșii.", "Amestecă iaurtul cu suc de lămâie, sare și piper pentru sos.", "Rupe salata în bol, adaugă puiul și crutoanele.", "Toarnă sosul, presară parmezan ras."), own = false),
    Recipe("x-salata-sfecla", "Salată de sfeclă cu brânză de capră", "🥗", 20, 2, "Ușor", listOf("rapid", "vegetarian", "fără gluten"),
        listOf(ingX("Sfeclă roșie", 0.5, "kg"), ingX("Brânză de capră", 1.0, "pachet"), ingX("Rucola", 1.0, "pachet"), ingX("Nuci", 0.05, "kg"), ingX("Oțet balsamic", 0.02, "l")),
        listOf("Fierbe sfecla până e moale, curăț-o și taie-o cuburi.", "Așază rucola pe platou, adaugă sfecla.", "Sfărâmă brânza de capră deasupra, presară nuci.", "Stropește cu oțet balsamic și ulei de măsline."), own = false),
    Recipe("x-salata-cartofi", "Salată de cartofi cu ouă și muștar", "🥗", 35, 4, "Ușor", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Cartofi", 0.8, "kg"), ingX("Ouă", 4.0, "buc"), ingX("Ceapă roșie", 0.15, "kg"), ingX("Castraveți murați", 1.0, "cutie"), ingX("Muștar", 1.0, "buc"), ingX("Iaurt grecesc", 1.0, "buc")),
        listOf("Fierbe cartofii în coajă, curăț-i și taie-i cuburi.", "Fierbe ouăle tari, taie-le bucăți.", "Amestecă iaurtul cu muștar, sare și piper.", "Combină totul cu ceapa și castraveții murați tocați; răcește o oră."), own = false),
    Recipe("x-tabouleh", "Tabouleh cu pătrunjel și roșii", "🌿", 25, 4, "Ușor", listOf("vegetarian"),
        listOf(ingX("Bulgur", 0.2, "kg"), ingX("Pătrunjel", 2.0, "buc"), ingX("Roșii", 0.4, "kg"), ingX("Castraveți", 0.3, "kg"), ingX("Lămâi", 0.15, "kg"), ingX("Ulei de măsline", 0.04, "l")),
        listOf("Acoperă bulgurul cu apă fierbinte, lasă-l 15 minute.", "Scurge-l și răcește-l.", "Amestecă cu pătrunjelul tocat fin, roșiile și castraveții cubulețe.", "Condimentează cu suc de lămâie, ulei și sare."), own = false),
    Recipe("x-salata-fasole-rosie", "Salată de fasole roșie cu porumb", "🥗", 15, 3, "Ușor", listOf("rapid", "ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Fasole roșie conservă", 1.0, "cutie"), ingX("Porumb conservă", 1.0, "cutie"), ingX("Ardei gras", 0.2, "kg"), ingX("Ceapă roșie", 0.1, "kg"), ingX("Lămâi", 0.1, "kg"), ingX("Coriandru proaspăt", 1.0, "buc")),
        listOf("Scurge și clătește fasolea și porumbul.", "Taie ardeiul și ceapa cubulețe mici.", "Amestecă totul cu suc de lămâie, ulei și sare.", "Presară coriandru tocat și servește rece."), own = false),
    Recipe("x-cheesecake-capsuni", "Cheesecake fără coacere cu căpșuni", "🍰", 30, 6, "Mediu", listOf("vegetarian"),
        listOf(ingX("Biscuiți digestivi", 0.25, "kg"), ingX("Unt", 1.0, "buc"), ingX("Cremă de brânză", 2.0, "buc"), ingX("Frișcă lichidă", 1.0, "buc"), ingX("Zahăr pudră", 0.08, "kg"), ingX("Căpșuni", 1.0, "pachet")),
        listOf("Amestecă biscuiții măcinați cu unt topit, presează în formă.", "Bate crema de brânză cu zahărul pudră.", "Încorporează frișca bătută, toarnă peste blat.", "Lasă la rece cel puțin 3 ore, decorează cu căpșuni."), own = false),
    Recipe("x-brownie", "Brownie cu ciocolată neagră și nuci", "🍫", 40, 6, "Ușor", listOf("vegetarian"),
        listOf(ingX("Ciocolată neagră", 0.2, "kg"), ingX("Unt", 1.0, "buc"), ingX("Ouă", 3.0, "buc"), ingX("Zahăr", 0.15, "kg"), ingX("Făină", 0.1, "kg"), ingX("Nuci", 0.08, "kg")),
        listOf("Topește ciocolata cu untul la bain-marie.", "Bate ouăle cu zahărul, adaugă ciocolata topită.", "Încorporează făina și nucile tocate.", "Coace la 180°C, 22 de minute; interiorul trebuie să rămână ușor umed."), own = false),
    Recipe("x-mere-coapte", "Mere coapte cu nuci și miere", "🍎", 35, 4, "Ușor", listOf("ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Mere", 0.8, "kg"), ingX("Nuci", 0.08, "kg"), ingX("Miere", 1.0, "buc"), ingX("Scorțișoară", 3.0, "g"), ingX("Unt", 1.0, "buc")),
        listOf("Scoate cotorul merelor fără să le străpungi baza.", "Umple-le cu nuci tocate, miere și scorțișoară.", "Pune puțin unt deasupra fiecăruia.", "Coace la 190°C, 25 de minute, până se înmoaie."), own = false),
    Recipe("x-gogosi-iaurt", "Gogoși rapide cu iaurt", "🍩", 25, 6, "Ușor", listOf("ieftin", "vegetarian"),
        listOf(ingX("Iaurt", 2.0, "buc"), ingX("Făină", 0.35, "kg"), ingX("Ouă", 2.0, "buc"), ingX("Zahăr", 0.08, "kg"), ingX("Praf de copt", 10.0, "g")),
        listOf("Amestecă iaurtul, ouăle și zahărul.", "Adaugă făina cu praful de copt, obține un aluat moale.", "Ia porții cu lingura și prăjește-le în ulei încins.", "Scoate pe hârtie absorbantă, pudrează cu zahăr."), own = false),
    Recipe("x-humus-legume", "Humus de casă cu legume crude", "🥕", 15, 4, "Ușor", listOf("rapid", "vegetarian", "fără gluten"),
        listOf(ingX("Năut conservă", 2.0, "cutie"), ingX("Tahini", 0.08, "kg"), ingX("Lămâi", 0.1, "kg"), ingX("Usturoi", 2.0, "buc"), ingX("Morcovi", 0.3, "kg"), ingX("Castraveți", 0.3, "kg")),
        listOf("Mixează năutul scurs cu tahini, suc de lămâie și usturoi.", "Adaugă apă rece treptat, până devine cremos.", "Potrivește de sare, stropește cu ulei de măsline.", "Servește cu bastonașe de morcov și castravete."), own = false),
    Recipe("x-ceai-ghimbir", "Ceai de ghimbir cu lămâie și miere", "🍵", 10, 2, "Ușor", listOf("rapid", "ieftin", "vegetarian", "fără gluten"),
        listOf(ingX("Ghimbir proaspăt", 0.05, "kg"), ingX("Lămâi", 0.15, "kg"), ingX("Miere", 1.0, "buc"), ingX("Mentă proaspătă", 1.0, "buc")),
        listOf("Taie ghimbirul felii subțiri.", "Fierbe-l în 600 ml apă, 8 minute.", "Strecoară, adaugă suc de lămâie și miere după gust.", "Servește cald, cu frunze de mentă."), own = false)
) }

/** English translations of the 60 extra built-in recipes, keyed by recipe id. */
val RECIPES_EN_EXTRA: Map<String, RecipeEn> by lazy { mapOf(
    "x-oua-posate-avocado" to RecipeEn(
        name = "Poached Eggs with Avocado on Toast",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian"),
        ingredientNames = mapOf(
            "Ouă" to "Eggs",
            "Avocado" to "Avocado",
            "Pâine" to "Bread",
            "Roșii cherry" to "Cherry tomatoes",
            "Lămâi" to "Lemons"
        ),
        steps = listOf(
            "Toast the slices of bread.",
            "Mash the avocado with lemon juice and salt.",
            "Poach the eggs for 3 minutes in hot water with a little vinegar.",
            "Top the toast with avocado and eggs, and add halved cherry tomatoes."
        )
    ),
    "x-shakshuka" to RecipeEn(
        name = "Shakshuka with Eggs and Tomatoes",
        difficulty = "Easy",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Ouă" to "Eggs",
            "Roșii" to "Tomatoes",
            "Ardei gras" to "Bell peppers",
            "Ceapă" to "Onions",
            "Usturoi" to "Garlic",
            "Boia dulce" to "Sweet paprika"
        ),
        steps = listOf(
            "Sauté the onion and pepper in oil for 8 minutes.",
            "Add the garlic, paprika and chopped tomatoes, and simmer for 10 minutes.",
            "Make wells in the sauce and crack the eggs into them.",
            "Cover and cook for 6-8 minutes, until the whites are set."
        )
    ),
    "x-scramble-tofu" to RecipeEn(
        name = "Tofu Scramble with Vegetables",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Tofu" to "Tofu",
            "Ardei gras" to "Bell peppers",
            "Ceapă verde" to "Spring onions",
            "Roșii cherry" to "Cherry tomatoes",
            "Turmeric pudră" to "Turmeric powder"
        ),
        steps = listOf(
            "Crumble the tofu with a fork.",
            "Sauté the pepper for 3 minutes, then add the tofu and turmeric.",
            "Cook for 5 minutes, stirring, with salt and pepper.",
            "Add the cherry tomatoes and chopped spring onions."
        )
    ),
    "x-iaurt-granola" to RecipeEn(
        name = "Greek Yogurt with Granola and Strawberries",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian"),
        ingredientNames = mapOf(
            "Iaurt grecesc" to "Greek yogurt",
            "Granola" to "Granola",
            "Căpșuni" to "Strawberries",
            "Miere" to "Honey"
        ),
        steps = listOf(
            "Put the yogurt in a bowl.",
            "Add the granola on top.",
            "Slice the strawberries and arrange them over it.",
            "Drizzle with honey and serve immediately."
        )
    ),
    "x-friganele" to RecipeEn(
        name = "Cinnamon French Toast",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian"),
        ingredientNames = mapOf(
            "Pâine" to "Bread",
            "Ouă" to "Eggs",
            "Lapte" to "Milk",
            "Zahăr" to "Sugar",
            "Scorțișoară" to "Cinnamon",
            "Unt" to "Butter"
        ),
        steps = listOf(
            "Beat the eggs with the milk, sugar and cinnamon.",
            "Soak the bread slices in the mixture.",
            "Fry them in butter for 2 minutes per side.",
            "Serve warm, with icing sugar or honey."
        )
    ),
    "x-smoothie-verde" to RecipeEn(
        name = "Green Smoothie with Spinach and Banana",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Baby spanac" to "Baby spinach",
            "Banane" to "Bananas",
            "Iaurt" to "Yogurt",
            "Lapte" to "Milk",
            "Miere" to "Honey"
        ),
        steps = listOf(
            "Put all the ingredients in a blender.",
            "Blend for 1 minute, until creamy.",
            "Serve immediately, cold."
        )
    ),
    "x-bruschete-rosii" to RecipeEn(
        name = "Bruschetta with Tomatoes and Basil",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian"),
        ingredientNames = mapOf(
            "Baguette" to "Baguette",
            "Roșii" to "Tomatoes",
            "Busuioc proaspăt" to "Fresh basil",
            "Usturoi" to "Garlic",
            "Ulei de măsline" to "Olive oil"
        ),
        steps = listOf(
            "Slice the baguette and toast the slices lightly.",
            "Rub the slices with garlic.",
            "Mix the diced tomatoes with basil, oil and salt.",
            "Spoon the mixture onto the slices and serve immediately."
        )
    ),
    "x-placinta-branza-foi" to RecipeEn(
        name = "Quick Savory Cheese Pie",
        difficulty = "Medium",
        tags = listOf("budget", "vegetarian"),
        ingredientNames = mapOf(
            "Foi de plăcintă" to "Filo pastry sheets",
            "Brânză telemea" to "Telemea cheese",
            "Ouă" to "Eggs",
            "Iaurt" to "Yogurt",
            "Unt" to "Butter"
        ),
        steps = listOf(
            "Mix the crumbled cheese with the eggs and yogurt.",
            "Brush the pastry sheets with melted butter, add the filling and roll them up.",
            "Arrange the rolls in a greased baking tray.",
            "Bake at 180°C (356°F) for 25-30 minutes, until golden."
        )
    ),
    "x-ciorba-perisoare" to RecipeEn(
        name = "Meatball Soup (Ciorba de Perisoare)",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Carne tocată" to "Minced meat",
            "Orez" to "Rice",
            "Morcovi" to "Carrots",
            "Ceapă" to "Onions",
            "Roșii" to "Tomatoes",
            "Ouă" to "Eggs",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Mix the meat with the rice, egg, salt and pepper; shape into small meatballs.",
            "Simmer the chopped vegetables in 2.5 l of water for 15 minutes.",
            "Add the meatballs and tomatoes, and simmer for 25 minutes over low heat.",
            "Season with salt, sour it with bors or lemon, and sprinkle with parsley."
        )
    ),
    "x-ciorba-fasole-afumatura" to RecipeEn(
        name = "Bean Soup with Smoked Pork",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Fasole uscată" to "Dried beans",
            "Kaizer" to "Smoked pork loin",
            "Ceapă" to "Onions",
            "Morcovi" to "Carrots",
            "Ardei gras" to "Bell peppers",
            "Cimbru uscat" to "Dried thyme"
        ),
        steps = listOf(
            "Cook the beans, soaked overnight, changing the water once.",
            "Add the vegetables and the cubed smoked pork loin.",
            "Simmer for 45 minutes, until the beans are tender.",
            "Season with thyme, salt and pepper; add something sour to taste."
        )
    ),
    "x-supa-crema-dovleac" to RecipeEn(
        name = "Creamy Pumpkin Soup",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Dovleac" to "Pumpkin",
            "Ceapă" to "Onions",
            "Morcovi" to "Carrots",
            "Frișcă lichidă" to "Liquid cream",
            "Ghimbir proaspăt" to "Fresh ginger"
        ),
        steps = listOf(
            "Sauté the onion, then add the cubed pumpkin and carrot.",
            "Cover with 1 l of water and simmer for 25 minutes.",
            "Blend the soup with a stick blender.",
            "Add the cream and grated ginger, and season with salt to taste."
        )
    ),
    "x-supa-crema-ciuperci" to RecipeEn(
        name = "Creamy Mushroom Soup",
        difficulty = "Easy",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Ciuperci" to "Mushrooms",
            "Ceapă" to "Onions",
            "Cartofi" to "Potatoes",
            "Smântână pentru gătit" to "Cooking cream",
            "Usturoi" to "Garlic"
        ),
        steps = listOf(
            "Sauté the onion and sliced mushrooms for 8 minutes.",
            "Add the cubed potatoes and 1 l of water, and simmer for 20 minutes.",
            "Blend the soup until creamy.",
            "Add the cooking cream and garlic, and simmer for 2 more minutes."
        )
    ),
    "x-supa-linte-rosie" to RecipeEn(
        name = "Red Lentil Soup",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Linte roșie" to "Red lentils",
            "Morcovi" to "Carrots",
            "Ceapă" to "Onions",
            "Roșii" to "Tomatoes",
            "Chimion" to "Cumin",
            "Lămâi" to "Lemons"
        ),
        steps = listOf(
            "Sauté the onion and carrot for 5 minutes.",
            "Add the rinsed lentils, tomatoes and 1.2 l of water.",
            "Simmer for 20 minutes, until the lentils fall apart.",
            "Season with cumin and lemon juice."
        )
    ),
    "x-ciorba-peste" to RecipeEn(
        name = "Fish Soup (Ciorba de Peste)",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Pește file" to "Fish fillet",
            "Cartofi" to "Potatoes",
            "Ardei gras" to "Bell peppers",
            "Roșii" to "Tomatoes",
            "Ceapă" to "Onions",
            "Leuștean" to "Lovage"
        ),
        steps = listOf(
            "Simmer the chopped vegetables in 2 l of water for 20 minutes.",
            "Add the tomatoes and simmer for another 10 minutes.",
            "Add the fish pieces and simmer over low heat for 10 minutes.",
            "Sour it with bors or lemon and sprinkle with lovage."
        )
    ),
    "x-supa-galuste" to RecipeEn(
        name = "Chicken Soup with Semolina Dumplings",
        difficulty = "Medium",
        tags = listOf(),
        ingredientNames = mapOf(
            "Pulpe de pui" to "Chicken legs",
            "Griș" to "Semolina",
            "Ouă" to "Eggs",
            "Morcovi" to "Carrots",
            "Țelină" to "Celeriac",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Simmer the chicken with the vegetables in 2.5 l of water for 40 minutes, skimming off the foam.",
            "Beat the eggs with the semolina and a pinch of salt; leave for 10 minutes.",
            "Shape dumplings with a spoon and drop them into the gently simmering soup.",
            "Cook for 12 minutes with the lid on, then sprinkle with parsley."
        )
    ),
    "x-minestrone" to RecipeEn(
        name = "Italian Minestrone with Beans",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian"),
        ingredientNames = mapOf(
            "Fasole conservă" to "Canned beans",
            "Cartofi" to "Potatoes",
            "Morcovi" to "Carrots",
            "Dovlecel" to "Zucchini",
            "Roșii" to "Tomatoes",
            "Paste" to "Pasta",
            "Ceapă" to "Onions"
        ),
        steps = listOf(
            "Sauté the onion and carrot for 5 minutes.",
            "Add the potatoes, zucchini, tomatoes and 1.8 l of water.",
            "Simmer for 20 minutes, then add the pasta and drained beans.",
            "Cook for another 10 minutes and season with salt and pepper to taste."
        )
    ),
    "x-pui-mujdei" to RecipeEn(
        name = "Chicken Legs with Garlic Sauce and Polenta",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Pulpe de pui" to "Chicken legs",
            "Usturoi" to "Garlic",
            "Mălai" to "Cornmeal",
            "Brânză telemea" to "Telemea cheese",
            "Ulei" to "Cooking oil"
        ),
        steps = listOf(
            "Season the chicken legs and roast them at 200°C (392°F) for 40 minutes.",
            "Make the polenta from the cornmeal and 1 l of salted water, 15 minutes.",
            "Crush the garlic with salt and a little oil, then thin it with water.",
            "Serve the chicken with garlic sauce, polenta and grated cheese."
        )
    ),
    "x-snitel-pui" to RecipeEn(
        name = "Crispy Chicken Schnitzel",
        difficulty = "Medium",
        tags = listOf(),
        ingredientNames = mapOf(
            "Piept de pui" to "Chicken breast",
            "Ouă" to "Eggs",
            "Pesmet" to "Breadcrumbs",
            "Făină" to "Flour",
            "Lămâi" to "Lemons"
        ),
        steps = listOf(
            "Slice the chicken breast and pound it lightly, then salt it.",
            "Coat in flour, beaten egg, then breadcrumbs.",
            "Fry in hot oil for 3-4 minutes per side.",
            "Serve with lemon wedges and salad or potatoes."
        )
    ),
    "x-pui-curry" to RecipeEn(
        name = "Chicken Curry with Basmati Rice",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Piept de pui" to "Chicken breast",
            "Lapte de cocos conservă" to "Canned coconut milk",
            "Curry" to "Curry powder",
            "Ceapă" to "Onions",
            "Orez basmati" to "Basmati rice",
            "Ardei gras" to "Bell peppers"
        ),
        steps = listOf(
            "Fry the cubed chicken, then set it aside.",
            "Sauté the onion and pepper, then add the curry powder for 1 minute.",
            "Pour in the coconut milk, return the chicken, and simmer for 12 minutes.",
            "Serve with cooked basmati rice."
        )
    ),
    "x-pui-lamaie" to RecipeEn(
        name = "Pan-Fried Lemon Garlic Chicken",
        difficulty = "Easy",
        tags = listOf("quick", "gluten-free"),
        ingredientNames = mapOf(
            "Piept de pui" to "Chicken breast",
            "Lămâi" to "Lemons",
            "Usturoi" to "Garlic",
            "Unt" to "Butter",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Slice the chicken breast and season with salt and pepper.",
            "Fry for 5 minutes per side in butter.",
            "Add the garlic and lemon juice and cook for 2 more minutes.",
            "Sprinkle with parsley and serve with the pan sauce."
        )
    ),
    "x-aripi-bbq" to RecipeEn(
        name = "BBQ Chicken Wings in the Oven",
        difficulty = "Easy",
        tags = listOf(),
        ingredientNames = mapOf(
            "Aripi de pui" to "Chicken wings",
            "Sos barbecue" to "Barbecue sauce",
            "Miere" to "Honey",
            "Usturoi pudră" to "Garlic powder",
            "Boia dulce" to "Sweet paprika"
        ),
        steps = listOf(
            "Toss the wings with the spices and salt.",
            "Roast at 200°C (392°F) for 30 minutes.",
            "Brush with barbecue sauce mixed with honey.",
            "Roast for 15 more minutes, until caramelized."
        )
    ),
    "x-curcan-legume" to RecipeEn(
        name = "Turkey Stir-Fry with Vegetables",
        difficulty = "Easy",
        tags = listOf("quick", "gluten-free"),
        ingredientNames = mapOf(
            "Piept de curcan" to "Turkey breast",
            "Dovlecel" to "Zucchini",
            "Ardei gras" to "Bell peppers",
            "Ciuperci" to "Mushrooms",
            "Ulei de măsline" to "Olive oil"
        ),
        steps = listOf(
            "Cut the turkey into strips and fry it for 6 minutes.",
            "Remove the meat and sauté the vegetables for 7 minutes.",
            "Return the turkey and season.",
            "Cook for 3 more minutes and serve."
        )
    ),
    "x-pui-caprese" to RecipeEn(
        name = "Caprese Chicken Breast",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Piept de pui" to "Chicken breast",
            "Mozzarella" to "Mozzarella",
            "Roșii" to "Tomatoes",
            "Busuioc proaspăt" to "Fresh basil",
            "Ulei de măsline" to "Olive oil"
        ),
        steps = listOf(
            "Fry the whole chicken breast for 7 minutes per side.",
            "Top it with tomato and mozzarella slices.",
            "Cover for 3 minutes, until the cheese melts.",
            "Drizzle with olive oil and add basil."
        )
    ),
    "x-ceafa-gratar" to RecipeEn(
        name = "Grilled Pork Neck with Baked Potatoes",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Ceafă de porc" to "Pork neck",
            "Cartofi" to "Potatoes",
            "Usturoi" to "Garlic",
            "Rozmarin uscat" to "Dried rosemary",
            "Ulei" to "Cooking oil"
        ),
        steps = listOf(
            "Bake the whole potatoes at 200°C (392°F) for 40 minutes.",
            "Season the pork neck with salt, pepper and garlic.",
            "Grill it on a barbecue or grill pan for 6 minutes per side.",
            "Rest the meat for 5 minutes and serve with the potatoes and rosemary."
        )
    ),
    "x-fasole-carnati" to RecipeEn(
        name = "Bean Stew with Sausages",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Fasole uscată" to "Dried beans",
            "Cârnați" to "Sausages",
            "Ceapă" to "Onions",
            "Sos de roșii" to "Tomato sauce",
            "Boia dulce" to "Sweet paprika"
        ),
        steps = listOf(
            "Cook the soaked beans until almost tender.",
            "Sauté the onion, then add the sliced sausages and paprika.",
            "Add the drained beans and tomato sauce.",
            "Simmer together for 20 minutes and season with salt to taste."
        )
    ),
    "x-vita-stroganoff" to RecipeEn(
        name = "Beef Stroganoff with Mushrooms and Rice",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Carne de vită" to "Beef meat",
            "Ciuperci" to "Mushrooms",
            "Ceapă" to "Onions",
            "Smântână" to "Sour cream",
            "Muștar" to "Mustard",
            "Orez" to "Rice"
        ),
        steps = listOf(
            "Cut the beef into thin strips and brown it quickly.",
            "Sauté the onion and mushrooms for 8 minutes.",
            "Add the beef, sour cream and a teaspoon of mustard.",
            "Simmer over low heat for 10 minutes and serve with cooked rice."
        )
    ),
    "x-gulas-vita" to RecipeEn(
        name = "Beef Goulash with Potatoes",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Carne de vită" to "Beef meat",
            "Cartofi" to "Potatoes",
            "Ceapă" to "Onions",
            "Ardei gras" to "Bell peppers",
            "Boia dulce" to "Sweet paprika",
            "Roșii" to "Tomatoes"
        ),
        steps = listOf(
            "Sauté plenty of onion, add the cubed meat and brown it.",
            "Add the paprika, tomatoes and enough water to cover.",
            "Simmer over low heat for 75 minutes.",
            "Add the potatoes and pepper and cook for 25 more minutes."
        )
    ),
    "x-mici-cartofi" to RecipeEn(
        name = "Mici with Mustard and French Fries",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Mici" to "Mici grilled meat rolls",
            "Muștar" to "Mustard",
            "Cartofi" to "Potatoes",
            "Castraveți murați" to "Pickled cucumbers"
        ),
        steps = listOf(
            "Cut the potatoes into fries and fry them in hot oil.",
            "Grill the mici on a barbecue or in a pan, turning them often.",
            "Salt the fries and drain them on paper towels.",
            "Serve the mici with mustard, fries and pickled cucumbers."
        )
    ),
    "x-cotlet-porc-mere" to RecipeEn(
        name = "Baked Pork Chops with Apples",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Cotlet de porc" to "Pork chops",
            "Mere" to "Apples",
            "Ceapă" to "Onions",
            "Unt" to "Butter",
            "Cimbru uscat" to "Dried thyme"
        ),
        steps = listOf(
            "Brown the chops in butter for 3 minutes per side.",
            "Arrange them in a baking tray with the sliced apples and onion.",
            "Sprinkle with thyme, salt and pepper.",
            "Bake at 190°C (374°F) for 30 minutes."
        )
    ),
    "x-miel-rozmarin" to RecipeEn(
        name = "Lamb Leg with Rosemary and Potatoes",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Pulpă de miel" to "Lamb leg",
            "Cartofi" to "Potatoes",
            "Usturoi" to "Garlic",
            "Rozmarin proaspăt" to "Fresh rosemary",
            "Ulei de măsline" to "Olive oil"
        ),
        steps = listOf(
            "Rub the lamb with oil, garlic, rosemary, salt and pepper.",
            "Place it in a baking tray over the chunked potatoes.",
            "Roast at 180°C (356°F) for 80-90 minutes, basting with the pan juices.",
            "Rest for 10 minutes before slicing."
        )
    ),
    "x-somon-sparanghel" to RecipeEn(
        name = "Baked Salmon with Asparagus",
        difficulty = "Easy",
        tags = listOf("quick", "gluten-free"),
        ingredientNames = mapOf(
            "File de somon" to "Salmon fillet",
            "Sparanghel" to "Asparagus",
            "Lămâi" to "Lemons",
            "Unt" to "Butter",
            "Usturoi" to "Garlic"
        ),
        steps = listOf(
            "Arrange the salmon and asparagus in a baking tray.",
            "Add butter, garlic, salt and lemon slices.",
            "Bake at 200°C (392°F) for 15-18 minutes.",
            "Serve immediately, with lemon juice."
        )
    ),
    "x-pastrav-mujdei" to RecipeEn(
        name = "Fried Trout with Garlic Sauce",
        difficulty = "Medium",
        tags = listOf("quick", "gluten-free"),
        ingredientNames = mapOf(
            "Păstrăv" to "Trout",
            "Mălai" to "Cornmeal",
            "Usturoi" to "Garlic",
            "Lămâi" to "Lemons",
            "Ulei" to "Cooking oil"
        ),
        steps = listOf(
            "Salt the trout and coat it in cornmeal.",
            "Fry in hot oil for 5 minutes per side.",
            "Crush the garlic with salt and thin it with cold water.",
            "Serve the fish with garlic sauce and lemon."
        )
    ),
    "x-creveti-usturoi" to RecipeEn(
        name = "Garlic Lemon Shrimp",
        difficulty = "Easy",
        tags = listOf("quick", "gluten-free"),
        ingredientNames = mapOf(
            "Creveți" to "Shrimp",
            "Usturoi" to "Garlic",
            "Unt" to "Butter",
            "Lămâi" to "Lemons",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Melt the butter and sauté the garlic for 1 minute.",
            "Add the shrimp and cook for 2-3 minutes per side.",
            "Drizzle with lemon juice and add salt.",
            "Sprinkle with parsley and serve immediately."
        )
    ),
    "x-macrou-cuptor" to RecipeEn(
        name = "Baked Mackerel with Vegetables",
        difficulty = "Easy",
        tags = listOf("budget", "gluten-free"),
        ingredientNames = mapOf(
            "Macrou" to "Mackerel",
            "Cartofi" to "Potatoes",
            "Ceapă roșie" to "Red onions",
            "Roșii" to "Tomatoes",
            "Lămâi" to "Lemons"
        ),
        steps = listOf(
            "Arrange the sliced potatoes and onion in a tray with oil and salt.",
            "Roast the vegetables at 200°C (392°F) for 15 minutes.",
            "Place the mackerel and tomatoes on top.",
            "Roast for 20 more minutes and serve with lemon."
        )
    ),
    "x-cod-legume" to RecipeEn(
        name = "Baked Cod with Broccoli and Carrots",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Cod" to "Cod",
            "Broccoli" to "Broccoli",
            "Morcovi" to "Carrots",
            "Lămâi" to "Lemons",
            "Ulei de măsline" to "Olive oil"
        ),
        steps = listOf(
            "Arrange the vegetables in a tray with oil and salt.",
            "Place the cod on top and drizzle with lemon.",
            "Bake at 200°C (392°F) for 20 minutes.",
            "Serve hot, with freshly ground pepper."
        )
    ),
    "x-conopida-gratinata" to RecipeEn(
        name = "Cauliflower Gratin with Cheese",
        difficulty = "Easy",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Conopidă" to "Cauliflower",
            "Cașcaval" to "Cascaval cheese",
            "Smântână" to "Sour cream",
            "Ouă" to "Eggs",
            "Nucșoară" to "Nutmeg"
        ),
        steps = listOf(
            "Boil the cauliflower florets for 6 minutes.",
            "Arrange them in an ovenproof dish.",
            "Pour over the sour cream mixed with eggs and nutmeg.",
            "Sprinkle with cheese and bake au gratin at 200°C (392°F) for 18 minutes."
        )
    ),
    "x-fasole-verde-rosii" to RecipeEn(
        name = "Green Beans with Garlic and Tomatoes",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Fasole verde" to "Green beans",
            "Roșii" to "Tomatoes",
            "Usturoi" to "Garlic",
            "Ceapă" to "Onions",
            "Ulei" to "Cooking oil"
        ),
        steps = listOf(
            "Sauté the onion, then add the trimmed green beans.",
            "Cover and cook for 12 minutes with a little water.",
            "Add the tomatoes and garlic.",
            "Simmer for 6 more minutes and season with salt to taste."
        )
    ),
    "x-varza-calita" to RecipeEn(
        name = "Braised Cabbage with Polenta",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Varză" to "Cabbage",
            "Ceapă" to "Onions",
            "Morcovi" to "Carrots",
            "Sos de roșii" to "Tomato sauce",
            "Mălai" to "Cornmeal"
        ),
        steps = listOf(
            "Shred the cabbage thinly and rub it with salt.",
            "Sauté the onion and carrot, then add the cabbage.",
            "Cover and cook for 25 minutes, stirring now and then.",
            "Add the tomato sauce, simmer for 8 more minutes, and serve with polenta."
        )
    ),
    "x-dovlecei-umpluti" to RecipeEn(
        name = "Zucchini Stuffed with Rice and Vegetables",
        difficulty = "Medium",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Dovlecel" to "Zucchini",
            "Orez" to "Rice",
            "Morcovi" to "Carrots",
            "Ceapă" to "Onions",
            "Roșii" to "Tomatoes",
            "Mărar" to "Dill"
        ),
        steps = listOf(
            "Halve the zucchini and scoop out the flesh with a spoon.",
            "Sauté the onion, carrot and chopped flesh; mix with the rice and dill.",
            "Stuff the zucchini and arrange them in a tray with the chopped tomatoes.",
            "Bake at 190°C (374°F) for 40 minutes, with a little water in the tray."
        )
    ),
    "x-tofu-legume" to RecipeEn(
        name = "Tofu with Vegetables and Basmati Rice",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian"),
        ingredientNames = mapOf(
            "Tofu" to "Tofu",
            "Broccoli" to "Broccoli",
            "Morcovi" to "Carrots",
            "Sos de soia" to "Soy sauce",
            "Ghimbir proaspăt" to "Fresh ginger",
            "Orez basmati" to "Basmati rice"
        ),
        steps = listOf(
            "Fry the cubed tofu until golden.",
            "Add the broccoli and carrot strips and cook for 6 minutes.",
            "Add the grated ginger and soy sauce.",
            "Serve over cooked basmati rice."
        )
    ),
    "x-salata-vinete" to RecipeEn(
        name = "Eggplant Salad with Onion",
        difficulty = "Medium",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Vinete" to "Eggplants",
            "Ceapă" to "Onions",
            "Ulei" to "Cooking oil",
            "Roșii" to "Tomatoes"
        ),
        steps = listOf(
            "Roast the eggplants over a flame or in the oven, until soft.",
            "Peel them and leave them to drain for 15 minutes.",
            "Chop them finely and stir in the oil gradually.",
            "Add the finely chopped onion and salt; serve with tomatoes."
        )
    ),
    "x-cartofi-ierburi" to RecipeEn(
        name = "Roast Potatoes with Herbs and Parmesan",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Cartofi" to "Potatoes",
            "Usturoi" to "Garlic",
            "Rozmarin uscat" to "Dried rosemary",
            "Ulei de măsline" to "Olive oil",
            "Parmezan" to "Parmesan"
        ),
        steps = listOf(
            "Cut the potatoes into thick slices and toss them with oil and seasonings.",
            "Spread them in a single layer in a baking tray.",
            "Roast at 200°C (392°F) for 40 minutes, turning them once.",
            "Sprinkle with grated parmesan and serve hot."
        )
    ),
    "x-spaghete-aglio-olio" to RecipeEn(
        name = "Spaghetti Aglio e Olio",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian"),
        ingredientNames = mapOf(
            "Spaghete" to "Spaghetti",
            "Usturoi" to "Garlic",
            "Ulei de măsline" to "Olive oil",
            "Fulgi de chili" to "Chili flakes",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Cook the spaghetti in salted water and save a cup of its cooking water.",
            "Sauté the sliced garlic and chili in oil over low heat.",
            "Add the pasta and a little cooking water.",
            "Toss for 1 minute and sprinkle with parsley."
        )
    ),
    "x-paste-pesto" to RecipeEn(
        name = "Pasta with Pesto and Cherry Tomatoes",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian"),
        ingredientNames = mapOf(
            "Penne" to "Penne pasta",
            "Sos pesto" to "Pesto sauce",
            "Roșii cherry" to "Cherry tomatoes",
            "Parmezan" to "Parmesan",
            "Busuioc proaspăt" to "Fresh basil"
        ),
        steps = listOf(
            "Cook the penne according to the package instructions.",
            "Halve the cherry tomatoes.",
            "Toss the warm pasta with the pesto and tomatoes.",
            "Sprinkle with parmesan and fresh basil."
        )
    ),
    "x-paste-ton" to RecipeEn(
        name = "Pasta with Tuna and Black Olives",
        difficulty = "Easy",
        tags = listOf("quick"),
        ingredientNames = mapOf(
            "Paste" to "Pasta",
            "Ton conservă" to "Canned tuna",
            "Măsline negre" to "Black olives",
            "Roșii" to "Tomatoes",
            "Usturoi" to "Garlic"
        ),
        steps = listOf(
            "Cook the pasta and save a little of its cooking water.",
            "Sauté the garlic, add the chopped tomatoes, and simmer for 6 minutes.",
            "Add the drained tuna and the olives.",
            "Toss with the pasta and a little cooking water."
        )
    ),
    "x-lasagna" to RecipeEn(
        name = "Beef Lasagna with Minced Meat",
        difficulty = "Hard",
        tags = listOf(),
        ingredientNames = mapOf(
            "Foi de lasagna" to "Lasagna sheets",
            "Carne tocată" to "Minced meat",
            "Sos de roșii" to "Tomato sauce",
            "Mozzarella" to "Mozzarella",
            "Lapte" to "Milk",
            "Făină" to "Flour",
            "Unt" to "Butter"
        ),
        steps = listOf(
            "Brown the meat, add the tomato sauce, and simmer for 15 minutes.",
            "Make a white sauce from butter, flour and milk, stirring constantly.",
            "Layer pasta sheets, meat, white sauce and mozzarella in a baking dish.",
            "Bake at 190°C (374°F) for 35 minutes; rest for 10 minutes before slicing."
        )
    ),
    "x-risotto-ciuperci" to RecipeEn(
        name = "Mushroom Risotto",
        difficulty = "Medium",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Orez arborio" to "Arborio rice",
            "Ciuperci" to "Mushrooms",
            "Ceapă" to "Onions",
            "Parmezan" to "Parmesan",
            "Unt" to "Butter",
            "Vin alb" to "White wine"
        ),
        steps = listOf(
            "Sauté the onion and mushrooms, then set the mushrooms aside.",
            "Add the rice, stir for 2 minutes, and pour in the wine.",
            "Add hot water gradually, stirring, for 18 minutes.",
            "Stir in the mushrooms, butter and parmesan."
        )
    ),
    "x-orez-prajit" to RecipeEn(
        name = "Egg Fried Rice with Vegetables",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian"),
        ingredientNames = mapOf(
            "Orez" to "Rice",
            "Ouă" to "Eggs",
            "Mazăre congelată" to "Frozen peas",
            "Morcovi" to "Carrots",
            "Ceapă verde" to "Spring onions",
            "Sos de soia" to "Soy sauce"
        ),
        steps = listOf(
            "Cook the rice and let it cool a little.",
            "Scramble the eggs, then set them aside.",
            "Sauté the carrot and peas for 5 minutes, then add the rice.",
            "Return the eggs, and add the soy sauce and spring onions."
        )
    ),
    "x-quinoa-legume" to RecipeEn(
        name = "Quinoa with Roasted Vegetables",
        difficulty = "Easy",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Quinoa" to "Quinoa",
            "Dovlecel" to "Zucchini",
            "Ardei gras" to "Bell peppers",
            "Ceapă roșie" to "Red onions",
            "Lămâi" to "Lemons",
            "Ulei de măsline" to "Olive oil"
        ),
        steps = listOf(
            "Roast the cubed vegetables at 200°C (392°F) for 25 minutes.",
            "Cook the rinsed quinoa for 15 minutes, then leave it covered for 5 minutes.",
            "Mix the quinoa with the roasted vegetables.",
            "Drizzle with olive oil and lemon juice, and add salt."
        )
    ),
    "x-salata-caesar" to RecipeEn(
        name = "Chicken Caesar Salad",
        difficulty = "Medium",
        tags = listOf("quick"),
        ingredientNames = mapOf(
            "Piept de pui" to "Chicken breast",
            "Salată romaine" to "Romaine lettuce",
            "Parmezan" to "Parmesan",
            "Crutoane" to "Croutons",
            "Iaurt grecesc" to "Greek yogurt",
            "Lămâi" to "Lemons"
        ),
        steps = listOf(
            "Fry the seasoned chicken breast and slice it into strips.",
            "Mix the yogurt with lemon juice, salt and pepper for the dressing.",
            "Tear the lettuce into a bowl and add the chicken and croutons.",
            "Pour over the dressing and sprinkle with grated parmesan."
        )
    ),
    "x-salata-sfecla" to RecipeEn(
        name = "Beetroot Salad with Goat Cheese",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Sfeclă roșie" to "Beetroot",
            "Brânză de capră" to "Goat cheese",
            "Rucola" to "Arugula",
            "Nuci" to "Walnuts",
            "Oțet balsamic" to "Balsamic vinegar"
        ),
        steps = listOf(
            "Boil the beetroot until tender, peel it and cut it into cubes.",
            "Arrange the arugula on a platter and add the beetroot.",
            "Crumble the goat cheese on top and sprinkle with walnuts.",
            "Drizzle with balsamic vinegar and olive oil."
        )
    ),
    "x-salata-cartofi" to RecipeEn(
        name = "Potato Salad with Eggs and Mustard",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Cartofi" to "Potatoes",
            "Ouă" to "Eggs",
            "Ceapă roșie" to "Red onions",
            "Castraveți murați" to "Pickled cucumbers",
            "Muștar" to "Mustard",
            "Iaurt grecesc" to "Greek yogurt"
        ),
        steps = listOf(
            "Boil the potatoes in their skins, peel them and cut them into cubes.",
            "Hard-boil the eggs and chop them.",
            "Mix the yogurt with mustard, salt and pepper.",
            "Combine everything with the onion and chopped pickled cucumbers; chill for an hour."
        )
    ),
    "x-tabouleh" to RecipeEn(
        name = "Tabbouleh with Parsley and Tomatoes",
        difficulty = "Easy",
        tags = listOf("vegetarian"),
        ingredientNames = mapOf(
            "Bulgur" to "Bulgur",
            "Pătrunjel" to "Parsley",
            "Roșii" to "Tomatoes",
            "Castraveți" to "Cucumbers",
            "Lămâi" to "Lemons",
            "Ulei de măsline" to "Olive oil"
        ),
        steps = listOf(
            "Cover the bulgur with hot water and leave it for 15 minutes.",
            "Drain it and let it cool.",
            "Mix with the finely chopped parsley and diced tomatoes and cucumbers.",
            "Season with lemon juice, oil and salt."
        )
    ),
    "x-salata-fasole-rosie" to RecipeEn(
        name = "Red Bean Salad with Corn",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Fasole roșie conservă" to "Canned kidney beans",
            "Porumb conservă" to "Canned corn",
            "Ardei gras" to "Bell peppers",
            "Ceapă roșie" to "Red onions",
            "Lămâi" to "Lemons",
            "Coriandru proaspăt" to "Fresh coriander"
        ),
        steps = listOf(
            "Drain and rinse the beans and corn.",
            "Dice the pepper and onion finely.",
            "Mix everything with lemon juice, oil and salt.",
            "Sprinkle with chopped coriander and serve cold."
        )
    ),
    "x-cheesecake-capsuni" to RecipeEn(
        name = "No-Bake Strawberry Cheesecake",
        difficulty = "Medium",
        tags = listOf("vegetarian"),
        ingredientNames = mapOf(
            "Biscuiți digestivi" to "Digestive biscuits",
            "Unt" to "Butter",
            "Cremă de brânză" to "Cream cheese",
            "Frișcă lichidă" to "Liquid cream",
            "Zahăr pudră" to "Icing sugar",
            "Căpșuni" to "Strawberries"
        ),
        steps = listOf(
            "Mix the crushed biscuits with melted butter and press into a pan.",
            "Beat the cream cheese with the icing sugar.",
            "Fold in the whipped cream and pour over the base.",
            "Chill for at least 3 hours and decorate with strawberries."
        )
    ),
    "x-brownie" to RecipeEn(
        name = "Dark Chocolate Brownie with Walnuts",
        difficulty = "Easy",
        tags = listOf("vegetarian"),
        ingredientNames = mapOf(
            "Ciocolată neagră" to "Dark chocolate",
            "Unt" to "Butter",
            "Ouă" to "Eggs",
            "Zahăr" to "Sugar",
            "Făină" to "Flour",
            "Nuci" to "Walnuts"
        ),
        steps = listOf(
            "Melt the chocolate with the butter over a water bath.",
            "Beat the eggs with the sugar, then add the melted chocolate.",
            "Fold in the flour and chopped walnuts.",
            "Bake at 180°C (356°F) for 22 minutes; the centre should stay slightly moist."
        )
    ),
    "x-mere-coapte" to RecipeEn(
        name = "Baked Apples with Walnuts and Honey",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Mere" to "Apples",
            "Nuci" to "Walnuts",
            "Miere" to "Honey",
            "Scorțișoară" to "Cinnamon",
            "Unt" to "Butter"
        ),
        steps = listOf(
            "Core the apples without piercing the base.",
            "Fill them with chopped walnuts, honey and cinnamon.",
            "Put a little butter on top of each one.",
            "Bake at 190°C (374°F) for 25 minutes, until soft."
        )
    ),
    "x-gogosi-iaurt" to RecipeEn(
        name = "Quick Yogurt Doughnuts",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian"),
        ingredientNames = mapOf(
            "Iaurt" to "Yogurt",
            "Făină" to "Flour",
            "Ouă" to "Eggs",
            "Zahăr" to "Sugar",
            "Praf de copt" to "Baking powder"
        ),
        steps = listOf(
            "Mix the yogurt, eggs and sugar.",
            "Add the flour with the baking powder to make a soft dough.",
            "Drop spoonfuls of dough into hot oil and fry them.",
            "Drain on paper towels and dust with sugar."
        )
    ),
    "x-humus-legume" to RecipeEn(
        name = "Homemade Hummus with Raw Vegetables",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Năut conservă" to "Canned chickpeas",
            "Tahini" to "Tahini",
            "Lămâi" to "Lemons",
            "Usturoi" to "Garlic",
            "Morcovi" to "Carrots",
            "Castraveți" to "Cucumbers"
        ),
        steps = listOf(
            "Blend the drained chickpeas with tahini, lemon juice and garlic.",
            "Add cold water gradually, until creamy.",
            "Season with salt to taste and drizzle with olive oil.",
            "Serve with carrot and cucumber sticks."
        )
    ),
    "x-ceai-ghimbir" to RecipeEn(
        name = "Ginger Tea with Lemon and Honey",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Ghimbir proaspăt" to "Fresh ginger",
            "Lămâi" to "Lemons",
            "Miere" to "Honey",
            "Mentă proaspătă" to "Fresh mint"
        ),
        steps = listOf(
            "Slice the ginger thinly.",
            "Simmer it in 600 ml of water for 8 minutes.",
            "Strain, then add lemon juice and honey to taste.",
            "Serve hot, with mint leaves."
        )
    )
) }
