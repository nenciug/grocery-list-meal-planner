package com.gabriel.grocerymealplanner.data

data class RecipeEn(
    val name: String,
    val difficulty: String,
    val tags: List<String>,
    val ingredientNames: Map<String, String>, // nume ingredient RO exact -> nume EN
    val steps: List<String>
)

/** English translations of the 40 built-in recipes, keyed by recipe id from Recipes.kt. */
val RECIPES_EN: Map<String, RecipeEn> = mapOf(
    "omleta" to RecipeEn(
        name = "Cheese Omelette",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Ouă" to "Eggs",
            "Brânză telemea" to "Telemea cheese",
            "Unt" to "Butter",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Beat the eggs with a pinch of salt.",
            "Melt the butter in a pan over low heat.",
            "Pour in the eggs and sprinkle over the crumbled cheese.",
            "Cook for 3-4 minutes, sprinkle with parsley and serve."
        )
    ),
    "paste-sos-rosii" to RecipeEn(
        name = "Pasta with Tomato Sauce",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian"),
        ingredientNames = mapOf(
            "Paste" to "Pasta",
            "Sos de roșii" to "Tomato sauce",
            "Usturoi" to "Garlic",
            "Cașcaval" to "Kashkaval cheese",
            "Ulei" to "Oil"
        ),
        steps = listOf(
            "Cook the pasta according to the package instructions.",
            "Sauté the garlic in oil for 1 minute.",
            "Add the tomato sauce and simmer for 5 minutes.",
            "Toss the pasta with the sauce and sprinkle with grated cheese."
        )
    ),
    "paste-carbonara" to RecipeEn(
        name = "Simple Pasta Carbonara",
        difficulty = "Medium",
        tags = listOf("quick"),
        ingredientNames = mapOf(
            "Paste" to "Pasta",
            "Bacon" to "Bacon",
            "Ouă" to "Eggs",
            "Cașcaval" to "Kashkaval cheese",
            "Smântână" to "Sour cream"
        ),
        steps = listOf(
            "Cook the pasta and save a cup of its cooking water.",
            "Fry the bacon, cut into strips.",
            "Mix the eggs with the sour cream and grated cheese.",
            "Take the pan off the heat, add the pasta and the egg sauce, and stir quickly."
        )
    ),
    "pui-cuptor" to RecipeEn(
        name = "Roast Chicken with Potatoes",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Pulpe de pui" to "Chicken thighs",
            "Cartofi" to "Potatoes",
            "Usturoi" to "Garlic",
            "Ulei" to "Oil",
            "Morcovi" to "Carrots"
        ),
        steps = listOf(
            "Preheat the oven to 200°C (392°F).",
            "Cut the potatoes and carrots into large chunks.",
            "Arrange everything in a baking tray with oil, salt, pepper and garlic.",
            "Roast for 50-55 minutes, until golden."
        )
    ),
    "ciorba-legume" to RecipeEn(
        name = "Vegetable Soup",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Cartofi" to "Potatoes",
            "Morcovi" to "Carrots",
            "Ceapă" to "Onions",
            "Ardei gras" to "Bell pepper",
            "Roșii" to "Tomatoes",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Dice the vegetables.",
            "Simmer the onion, carrot and pepper for 10 minutes in 2.5 l of water.",
            "Add the potatoes and tomatoes and cook for another 20 minutes.",
            "Season with salt to taste and sprinkle with parsley."
        )
    ),
    "salata-greceasca" to RecipeEn(
        name = "Greek Salad",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Roșii" to "Tomatoes",
            "Castraveți" to "Cucumbers",
            "Brânză telemea" to "Telemea cheese",
            "Măsline" to "Olives",
            "Ceapă" to "Onions",
            "Ulei" to "Oil"
        ),
        steps = listOf(
            "Cut the tomatoes and cucumbers into large chunks.",
            "Add the sliced onion and the olives.",
            "Place the cubed cheese on top.",
            "Drizzle with oil and add salt and oregano if you have some."
        )
    ),
    "mamaliga-branza" to RecipeEn(
        name = "Polenta with Cheese and Sour Cream",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Mălai" to "Cornmeal",
            "Brânză telemea" to "Telemea cheese",
            "Smântână" to "Sour cream",
            "Unt" to "Butter"
        ),
        steps = listOf(
            "Bring 1.2 l of salted water to a boil.",
            "Pour in the cornmeal in a thin stream, stirring constantly.",
            "Cook for 15 minutes over low heat.",
            "Serve with crumbled cheese, sour cream and butter."
        )
    ),
    "orez-pui" to RecipeEn(
        name = "Rice with Chicken and Vegetables",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Piept de pui" to "Chicken breast",
            "Orez" to "Rice",
            "Morcovi" to "Carrots",
            "Mazăre congelată" to "Frozen peas",
            "Ceapă" to "Onions"
        ),
        steps = listOf(
            "Fry the diced chicken, then set it aside.",
            "Sauté the onion and carrot.",
            "Add the rice and 700 ml of water and cook for 15 minutes.",
            "Add the chicken and peas and cook for another 5 minutes."
        )
    ),
    "tocana-porc" to RecipeEn(
        name = "Pork Stew with Potatoes",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Carne de porc" to "Pork",
            "Cartofi" to "Potatoes",
            "Ceapă" to "Onions",
            "Ardei gras" to "Bell pepper",
            "Sos de roșii" to "Tomato sauce"
        ),
        steps = listOf(
            "Brown the cubed meat in oil.",
            "Add the onion and pepper and sauté for 5 minutes.",
            "Add the sauce and enough water to cover, then simmer for 40 minutes.",
            "Add the potatoes and cook for another 20 minutes."
        )
    ),
    "chiftele" to RecipeEn(
        name = "Homemade Meatballs",
        difficulty = "Medium",
        tags = listOf("budget"),
        ingredientNames = mapOf(
            "Carne tocată" to "Ground meat",
            "Ouă" to "Eggs",
            "Ceapă" to "Onions",
            "Cartofi" to "Potatoes",
            "Usturoi" to "Garlic",
            "Făină" to "Flour"
        ),
        steps = listOf(
            "Mix the meat with the eggs, onion, grated potato and garlic.",
            "Season with salt and pepper to taste.",
            "Shape into meatballs and coat them in flour.",
            "Fry in hot oil for 4-5 minutes per side."
        )
    ),
    "sarmale-simple" to RecipeEn(
        name = "Cabbage Rolls (Sarmale)",
        difficulty = "Hard",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Carne tocată" to "Ground meat",
            "Varză" to "Cabbage",
            "Orez" to "Rice",
            "Ceapă" to "Onions",
            "Sos de roșii" to "Tomato sauce"
        ),
        steps = listOf(
            "Blanch the cabbage leaves.",
            "Mix the meat, rice and sautéed onion.",
            "Roll up the cabbage rolls and arrange them in layers in a pot.",
            "Cover with water and sauce and simmer over low heat for 90 minutes."
        )
    ),
    "pizza-casa" to RecipeEn(
        name = "Homemade Pizza",
        difficulty = "Medium",
        tags = listOf("vegetarian"),
        ingredientNames = mapOf(
            "Făină" to "Flour",
            "Mozzarella" to "Mozzarella",
            "Sos de roșii" to "Tomato sauce",
            "Șuncă" to "Ham",
            "Ciuperci" to "Mushrooms"
        ),
        steps = listOf(
            "Knead a dough from the flour, 250 ml of warm water, salt and a little oil; leave it for 30 minutes.",
            "Stretch the dough out in a baking tray.",
            "Spread with sauce and top with mozzarella, ham and mushrooms.",
            "Bake at 220°C (428°F) for 15-18 minutes."
        )
    ),
    "sandvis-cald" to RecipeEn(
        name = "Grilled Cheese Sandwich",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian"),
        ingredientNames = mapOf(
            "Pâine" to "Bread",
            "Cașcaval" to "Kashkaval cheese",
            "Șuncă" to "Ham",
            "Unt" to "Butter"
        ),
        steps = listOf(
            "Butter the slices of bread.",
            "Put ham and cheese between the slices.",
            "Toast in a pan or sandwich maker for 3 minutes per side."
        )
    ),
    "supa-pui" to RecipeEn(
        name = "Chicken Noodle Soup",
        difficulty = "Easy",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Pulpe de pui" to "Chicken thighs",
            "Morcovi" to "Carrots",
            "Ceapă" to "Onions",
            "Paste" to "Pasta",
            "Pătrunjel" to "Parsley"
        ),
        steps = listOf(
            "Simmer the chicken in 2.5 l of water, skimming off the foam.",
            "Add the vegetables and cook for 35 minutes.",
            "Add the noodles (fine pasta) and cook for 5 minutes.",
            "Sprinkle with parsley and season with salt to taste."
        )
    ),
    "fasole-batuta" to RecipeEn(
        name = "Mashed Beans with Onion",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Fasole uscată" to "Dried beans",
            "Ceapă" to "Onions",
            "Usturoi" to "Garlic",
            "Ulei" to "Oil"
        ),
        steps = listOf(
            "Cook the beans, soaked overnight, until soft.",
            "Mash them with garlic and oil.",
            "Fry the sliced onion until caramelized.",
            "Serve the beans with the onion on top."
        )
    ),
    "ghiveci" to RecipeEn(
        name = "Mixed Vegetable Stew",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Vinete" to "Eggplant",
            "Dovlecel" to "Zucchini",
            "Ardei gras" to "Bell pepper",
            "Roșii" to "Tomatoes",
            "Ceapă" to "Onions",
            "Cartofi" to "Potatoes"
        ),
        steps = listOf(
            "Cut all the vegetables into large cubes.",
            "Sauté the onion, then add the rest of the vegetables.",
            "Cover and simmer over low heat for 35 minutes.",
            "Season with salt and pepper to taste."
        )
    ),
    "peste-cuptor" to RecipeEn(
        name = "Baked Fish with Lemon",
        difficulty = "Easy",
        tags = listOf("quick", "gluten-free"),
        ingredientNames = mapOf(
            "Pește file" to "Fish fillet",
            "Lămâi" to "Lemons",
            "Usturoi" to "Garlic",
            "Cartofi" to "Potatoes"
        ),
        steps = listOf(
            "Preheat the oven to 200°C (392°F).",
            "Place the fish on potato slices in a baking tray.",
            "Drizzle with lemon juice, oil and garlic.",
            "Bake for 25 minutes."
        )
    ),
    "salata-ton" to RecipeEn(
        name = "Tuna Salad",
        difficulty = "Easy",
        tags = listOf("quick", "gluten-free"),
        ingredientNames = mapOf(
            "Ton conservă" to "Canned tuna",
            "Salată verde" to "Lettuce",
            "Roșii" to "Tomatoes",
            "Porumb conservă" to "Canned corn",
            "Ouă" to "Eggs"
        ),
        steps = listOf(
            "Hard-boil the eggs and slice them.",
            "Tear the lettuce and chop the tomatoes.",
            "Add the drained tuna and the corn.",
            "Toss with oil and lemon juice."
        )
    ),
    "clatite" to RecipeEn(
        name = "Crepes with Jam",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian"),
        ingredientNames = mapOf(
            "Făină" to "Flour",
            "Lapte" to "Milk",
            "Ouă" to "Eggs",
            "Zahăr" to "Sugar",
            "Gem" to "Jam"
        ),
        steps = listOf(
            "Mix the flour, milk, eggs and sugar.",
            "Leave the batter to rest for 10 minutes.",
            "Cook thin crepes in a greased pan.",
            "Fill with jam and roll up."
        )
    ),
    "papanasi" to RecipeEn(
        name = "Papanasi with Sour Cream and Jam",
        difficulty = "Medium",
        tags = listOf("vegetarian"),
        ingredientNames = mapOf(
            "Brânză de vaci" to "Cottage cheese",
            "Făină" to "Flour",
            "Ouă" to "Eggs",
            "Smântână" to "Sour cream",
            "Gem" to "Jam"
        ),
        steps = listOf(
            "Mix the cheese, flour, eggs and a pinch of salt.",
            "Shape into ring-shaped doughnuts and small balls.",
            "Fry in hot oil until golden.",
            "Serve with sour cream and jam."
        )
    ),
    "budinca-orez" to RecipeEn(
        name = "Rice Pudding with Milk",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Orez" to "Rice",
            "Lapte" to "Milk",
            "Zahăr" to "Sugar",
            "Unt" to "Butter"
        ),
        steps = listOf(
            "Cook the rice in the milk over low heat, stirring.",
            "After 25 minutes, add the sugar.",
            "Cook for another 5 minutes and add the butter.",
            "Serve warm or cold, with cinnamon if you have some."
        )
    ),
    "smoothie-banane" to RecipeEn(
        name = "Banana Smoothie",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Banane" to "Bananas",
            "Lapte" to "Milk",
            "Iaurt" to "Yogurt",
            "Miere" to "Honey"
        ),
        steps = listOf(
            "Put everything in a blender.",
            "Blend for 1 minute.",
            "Serve immediately, cold."
        )
    ),
    "ovaz-mic-dejun" to RecipeEn(
        name = "Oatmeal with Apples and Honey",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian"),
        ingredientNames = mapOf(
            "Ovăz" to "Oats",
            "Lapte" to "Milk",
            "Mere" to "Apples",
            "Miere" to "Honey"
        ),
        steps = listOf(
            "Cook the oats in the milk for 5 minutes.",
            "Add the grated apple.",
            "Sweeten with honey."
        )
    ),
    "cartofi-prajiti-oua" to RecipeEn(
        name = "French Fries with Eggs",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Cartofi" to "Potatoes",
            "Ouă" to "Eggs",
            "Brânză telemea" to "Telemea cheese"
        ),
        steps = listOf(
            "Cut the potatoes into fries and fry them in hot oil.",
            "Drain them on paper towels and salt them.",
            "Fry the eggs sunny-side up.",
            "Serve the fries with the eggs and grated cheese."
        )
    ),
    "musaca" to RecipeEn(
        name = "Potato Moussaka",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Carne tocată" to "Ground meat",
            "Cartofi" to "Potatoes",
            "Ceapă" to "Onions",
            "Smântână" to "Sour cream",
            "Ouă" to "Eggs"
        ),
        steps = listOf(
            "Boil the sliced potatoes and sauté the meat with the onion.",
            "Layer in a baking tray: potatoes, meat, potatoes.",
            "Pour over the sour cream mixed with the eggs.",
            "Bake at 190°C (374°F) for 40 minutes."
        )
    ),
    "ardei-umpluti" to RecipeEn(
        name = "Stuffed Peppers",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Ardei gras" to "Bell pepper",
            "Carne tocată" to "Ground meat",
            "Orez" to "Rice",
            "Ceapă" to "Onions",
            "Sos de roșii" to "Tomato sauce"
        ),
        steps = listOf(
            "Clean the peppers and remove the seeds.",
            "Stuff them with the meat, rice and sautéed onion.",
            "Arrange them in a pot and cover with sauce and water.",
            "Simmer over low heat for 60 minutes."
        )
    ),
    "drob-legume" to RecipeEn(
        name = "Vegetable Loaf",
        difficulty = "Medium",
        tags = listOf("vegetarian"),
        ingredientNames = mapOf(
            "Ciuperci" to "Mushrooms",
            "Morcovi" to "Carrots",
            "Ouă" to "Eggs",
            "Ceapă" to "Onions",
            "Pâine" to "Bread"
        ),
        steps = listOf(
            "Sauté the finely chopped vegetables.",
            "Mix with the eggs and the soaked bread.",
            "Pour into a greased loaf pan.",
            "Bake at 180°C (356°F) for 40 minutes."
        )
    ),
    "spanac-oua" to RecipeEn(
        name = "Spinach with Fried Eggs",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Spanac" to "Spinach",
            "Ouă" to "Eggs",
            "Usturoi" to "Garlic",
            "Smântână" to "Sour cream"
        ),
        steps = listOf(
            "Blanch the spinach for 2 minutes and drain it.",
            "Sauté the garlic, then add the spinach and sour cream.",
            "Simmer for 5 minutes and season with salt to taste.",
            "Serve with fried eggs on top."
        )
    ),
    "broccoli-gratinat" to RecipeEn(
        name = "Broccoli Gratin",
        difficulty = "Easy",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Broccoli" to "Broccoli",
            "Cașcaval" to "Kashkaval cheese",
            "Smântână" to "Sour cream",
            "Ouă" to "Eggs"
        ),
        steps = listOf(
            "Boil the broccoli for 4 minutes.",
            "Arrange it in an ovenproof dish.",
            "Pour over the sour cream mixed with the eggs and sprinkle with cheese.",
            "Bake au gratin at 200°C (392°F) for 15 minutes."
        )
    ),
    "linte-curry" to RecipeEn(
        name = "Simple Lentil Curry",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Linte" to "Lentils",
            "Ceapă" to "Onions",
            "Roșii" to "Tomatoes",
            "Usturoi" to "Garlic",
            "Orez" to "Rice"
        ),
        steps = listOf(
            "Sauté the onion and garlic.",
            "Add the rinsed lentils, tomatoes and 800 ml of water.",
            "Cook for 20 minutes and season.",
            "Serve with cooked rice."
        )
    ),
    "naut-salata" to RecipeEn(
        name = "Chickpea Salad",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Năut conservă" to "Canned chickpeas",
            "Castraveți" to "Cucumbers",
            "Roșii" to "Tomatoes",
            "Ceapă" to "Onions",
            "Lămâi" to "Lemons"
        ),
        steps = listOf(
            "Drain and rinse the chickpeas.",
            "Dice the vegetables.",
            "Toss with oil, lemon juice and salt."
        )
    ),
    "wrap-pui" to RecipeEn(
        name = "Chicken Wrap",
        difficulty = "Easy",
        tags = listOf("quick"),
        ingredientNames = mapOf(
            "Lipii" to "Flatbread wraps",
            "Piept de pui" to "Chicken breast",
            "Salată verde" to "Lettuce",
            "Roșii" to "Tomatoes",
            "Iaurt" to "Yogurt"
        ),
        steps = listOf(
            "Fry the seasoned chicken strips.",
            "Warm the flatbreads in a dry pan.",
            "Fill with lettuce, tomatoes, chicken and garlic yogurt sauce.",
            "Roll up tightly."
        )
    ),
    "burger-casa" to RecipeEn(
        name = "Homemade Burger",
        difficulty = "Easy",
        tags = listOf("quick"),
        ingredientNames = mapOf(
            "Carne tocată" to "Ground meat",
            "Chifle" to "Burger buns",
            "Cașcaval" to "Kashkaval cheese",
            "Roșii" to "Tomatoes",
            "Salată verde" to "Lettuce"
        ),
        steps = listOf(
            "Shape the meat, seasoned with salt and pepper, into 2 large patties.",
            "Fry them for 5 minutes per side.",
            "Add the cheese and let it melt.",
            "Assemble in the buns with lettuce and tomatoes."
        )
    ),
    "carnati-cartofi" to RecipeEn(
        name = "Sausages with Tray-Baked Potatoes",
        difficulty = "Easy",
        tags = listOf("budget", "gluten-free"),
        ingredientNames = mapOf(
            "Cârnați" to "Sausages",
            "Cartofi" to "Potatoes",
            "Ceapă" to "Onions",
            "Ardei gras" to "Bell pepper"
        ),
        steps = listOf(
            "Cut the potatoes and vegetables into chunks.",
            "Toss with oil and seasonings in a baking tray.",
            "Place the sausages on top.",
            "Roast at 200°C (392°F) for 40 minutes."
        )
    ),
    "salata-boeuf" to RecipeEn(
        name = "Boeuf Salad (Simplified)",
        difficulty = "Medium",
        tags = listOf("gluten-free"),
        ingredientNames = mapOf(
            "Cartofi" to "Potatoes",
            "Morcovi" to "Carrots",
            "Mazăre congelată" to "Frozen peas",
            "Maioneză" to "Mayonnaise",
            "Muștar" to "Mustard",
            "Piept de pui" to "Chicken breast"
        ),
        steps = listOf(
            "Boil the vegetables and chicken, then dice them finely.",
            "Boil the peas for 5 minutes.",
            "Mix everything with mayonnaise and mustard.",
            "Chill for at least an hour."
        )
    ),
    "zacusca-rapida" to RecipeEn(
        name = "Quick Eggplant Zacusca",
        difficulty = "Medium",
        tags = listOf("vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Vinete" to "Eggplant",
            "Ardei gras" to "Bell pepper",
            "Ceapă" to "Onions",
            "Sos de roșii" to "Tomato sauce",
            "Ulei" to "Oil"
        ),
        steps = listOf(
            "Roast the eggplants and peppers, then peel them.",
            "Sauté the onion in oil.",
            "Add the chopped vegetables and the sauce.",
            "Simmer over low heat for 35 minutes, stirring."
        )
    ),
    "ciuperci-smantana" to RecipeEn(
        name = "Mushrooms in Sour Cream Sauce",
        difficulty = "Easy",
        tags = listOf("quick", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Ciuperci" to "Mushrooms",
            "Smântână" to "Sour cream",
            "Ceapă" to "Onions",
            "Usturoi" to "Garlic"
        ),
        steps = listOf(
            "Sauté the onion, then add the sliced mushrooms.",
            "Cook until their liquid has evaporated.",
            "Add the sour cream and garlic.",
            "Simmer for 3 minutes and serve with polenta or bread."
        )
    ),
    "dovlecel-pane" to RecipeEn(
        name = "Breaded Zucchini",
        difficulty = "Easy",
        tags = listOf("budget", "vegetarian"),
        ingredientNames = mapOf(
            "Dovlecel" to "Zucchini",
            "Ouă" to "Eggs",
            "Făină" to "Flour",
            "Usturoi" to "Garlic"
        ),
        steps = listOf(
            "Slice the zucchini and salt it for 10 minutes.",
            "Coat in flour, then in beaten egg.",
            "Fry in hot oil for 2-3 minutes per side.",
            "Serve with garlic sauce or garlic yogurt."
        )
    ),
    "tarta-mere" to RecipeEn(
        name = "Simple Apple Tart",
        difficulty = "Medium",
        tags = listOf("vegetarian"),
        ingredientNames = mapOf(
            "Mere" to "Apples",
            "Făină" to "Flour",
            "Unt" to "Butter",
            "Zahăr" to "Sugar",
            "Ouă" to "Eggs"
        ),
        steps = listOf(
            "Knead a dough from the flour, butter, sugar and egg; chill for 20 minutes.",
            "Roll it out into a tart pan and prick it with a fork.",
            "Arrange the sliced apples on top and sprinkle with sugar.",
            "Bake at 180°C (356°F) for 35 minutes."
        )
    ),
    "limonada" to RecipeEn(
        name = "Homemade Lemonade",
        difficulty = "Easy",
        tags = listOf("quick", "budget", "vegetarian", "gluten-free"),
        ingredientNames = mapOf(
            "Lămâi" to "Lemons",
            "Zahăr" to "Sugar",
            "Apă minerală" to "Sparkling water"
        ),
        steps = listOf(
            "Squeeze the lemons.",
            "Dissolve the sugar in the juice with a little warm water.",
            "Top up with cold sparkling water.",
            "Serve with ice and mint if you have some."
        )
    )
)
