package de.nikki.mymealapp.data.model

import androidx.annotation.StringRes
import de.nikki.mymealapp.R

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
enum class RecipeGroup(@StringRes val labelRes: Int) {
    FLEISCH(R.string.group_meat),
    FISCH(R.string.group_fish),
    BACKWARE(R.string.group_baked),
    KARTOFFEL(R.string.group_potato),
    NUDELN(R.string.group_pasta),
    REIS(R.string.group_rice),
    SUPPEN(R.string.group_soup),
    AUFLAUF(R.string.group_casserole),
    VEGGIE(R.string.group_veggie),
    GEMUESE(R.string.group_vegetables),
    SALAT(R.string.group_salad),
    SONSTIGES(R.string.group_other)
}

// Unterkategorien: DIESE Namen stehen in der Datenbank.
// Neue Einträge ergänzen ist jederzeit ok, umbenennen/löschen braucht eine Migration!
// Hat eine Gruppe nur eine Unterkategorie, wird ohnehin der Gruppenname angezeigt,
// deshalb nutzen diese Einträge direkt den Text der Gruppe.
enum class RecipeCategory(@StringRes val labelRes: Int, val group: RecipeGroup) {
    RIND(R.string.cat_beef, RecipeGroup.FLEISCH),
    SCHWEIN(R.string.cat_pork, RecipeGroup.FLEISCH),
    GEFLUEGEL(R.string.cat_poultry, RecipeGroup.FLEISCH),
    LAMM(R.string.cat_lamb, RecipeGroup.FLEISCH),
    WILD(R.string.cat_game, RecipeGroup.FLEISCH),
    HACKFLEISCH(R.string.cat_minced, RecipeGroup.FLEISCH),

    FISCH(R.string.group_fish, RecipeGroup.FISCH),

    BACKWARE(R.string.group_baked, RecipeGroup.BACKWARE),

    KARTOFFEL(R.string.group_potato, RecipeGroup.KARTOFFEL),

    SPAGHETTI(R.string.cat_spaghetti, RecipeGroup.NUDELN),
    KURZE_NUDELN(R.string.cat_short_pasta, RecipeGroup.NUDELN),
    BANDNUDELN(R.string.cat_ribbon_pasta, RecipeGroup.NUDELN),
    GEFUELLTE_NUDELN(R.string.cat_filled_pasta, RecipeGroup.NUDELN),
    SPAETZLE(R.string.cat_spaetzle, RecipeGroup.NUDELN),

    Reis(R.string.group_rice, RecipeGroup.REIS),

    SUPPE(R.string.group_soup, RecipeGroup.SUPPEN),

    AUFLAUF(R.string.group_casserole, RecipeGroup.AUFLAUF),

    VEGETARISCH(R.string.cat_vegetarian, RecipeGroup.VEGGIE),
    VEGAN(R.string.cat_vegan, RecipeGroup.VEGGIE),

    GEMUESE(R.string.group_vegetables, RecipeGroup.GEMUESE),

    SALAT(R.string.group_salad, RecipeGroup.SALAT),

    SONSTIGES(R.string.group_other, RecipeGroup.SONSTIGES)
}