package de.nikki.mymealapp.data.model

// Mengeneinheiten. Bewusst nicht "Unit" genannt,
// weil Kotlin schon einen eingebauten Typ namens Unit hat.
enum class MeasureUnit {
    GRAMM, KILOGRAMM, MILLILITER, LITER,
    STUECK, ESSLOEFFEL, TEELOEFFEL, PRISE, PACKUNG
}

// Supermarkt-Abteilungen, nach denen der Einkaufszettel sortiert wird
enum class Category {
    OBST_GEMUESE, BROT_BACKWAREN, KUEHLREGAL, FLEISCH_FISCH,
    TROCKENWARE, GEWUERZE, TIEFKUEHL, GETRAENKE, SONSTIGES
}

// Welche Mahlzeit im Wochenplan
enum class MealType {
    LUNCH, DINNER
}

// Welche Rolle ein Rezept normalerweise spielt
enum class RecipeType {
    MAIN, SIDE
}