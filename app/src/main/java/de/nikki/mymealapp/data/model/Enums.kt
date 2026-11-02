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

// Oberkategorien: stehen NUR im Code, jederzeit frei änderbar
enum class RecipeGroup(val label: String) {
    FLEISCH("Fleischgerichte"),
    FISCH("Fischgerichte"),
    BACKWARE("Backware"),
    KARTOFFEL("Kartoffelgerichte"),
    NUDELN("Nudelgerichte"),
    REIS("Reisgerichte"),
    SUPPEN("Suppen & Eintöpfe"),
    AUFLAUF("Auflauf"),
    VEGGIE("Veggie / Vegan"),
    GEMUESE("Gemüse"),
    SALAT("Salate"),
    SONSTIGES("Sonstiges")
}

// Unterkategorien: DIESE Namen stehen in der Datenbank.
// Neue Einträge ergänzen ist jederzeit ok, umbenennen/löschen braucht eine Migration!
enum class RecipeCategory(val label: String, val group: RecipeGroup) {
    RIND("Rind", RecipeGroup.FLEISCH),
    SCHWEIN("Schwein", RecipeGroup.FLEISCH),
    GEFLUEGEL("Geflügel", RecipeGroup.FLEISCH),
    LAMM("Lamm", RecipeGroup.FLEISCH),
    WILD("Wild", RecipeGroup.FLEISCH),
    HACKFLEISCH("Hackfleisch", RecipeGroup.FLEISCH),

    FISCH("Fisch", RecipeGroup.FISCH),

    BACKWARE("Backware", RecipeGroup.BACKWARE),

    KARTOFFEL("Kartoffel", RecipeGroup.KARTOFFEL),

    SPAGHETTI("Spaghetti", RecipeGroup.NUDELN),
    KURZE_NUDELN("Kurze Nudeln", RecipeGroup.NUDELN),
    BANDNUDELN("Bandnudeln", RecipeGroup.NUDELN),
    GEFUELLTE_NUDELN("Gefüllte Nudeln", RecipeGroup.NUDELN),
    SPAETZLE("Spätzle & Schupfnudeln", RecipeGroup.NUDELN),

    Reis("Reis", RecipeGroup.REIS),

    SUPPE("Suppen & Eintopf", RecipeGroup.SUPPEN),

    AUFLAUF("Auflauf", RecipeGroup.AUFLAUF),

    VEGETARISCH("Vegetarisch", RecipeGroup.VEGGIE),
    VEGAN("Vegan", RecipeGroup.VEGGIE),

    GEMUESE("Gemüse", RecipeGroup.GEMUESE),

    SALAT("Salat", RecipeGroup.SALAT),

    SONSTIGES("Sonstiges", RecipeGroup.SONSTIGES)
}

// "Fleischgerichte > Rind"; hat eine Gruppe nur eine Unterkategorie, nur "Fischgerichte"
val RecipeCategory.fullLabel: String
    get() = if (RecipeCategory.entries.count { it.group == group } == 1) group.label
            else "${group.label} > $label"