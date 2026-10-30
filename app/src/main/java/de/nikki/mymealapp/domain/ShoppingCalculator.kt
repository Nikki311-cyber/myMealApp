package de.nikki.mymealapp.domain

import de.nikki.mymealapp.data.RecipeIngredientDetail
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MealPlanEntry
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.data.model.Recipe
import java.time.LocalDate
import kotlin.math.ceil

// Eine Zeile auf der Einkaufsliste
data class ShoppingLine(
    val productId: Long,
    val productName: String,
    val category: Category,
    val amount: Double,
    val unit: MeasureUnit
)

// Das komplette Ergebnis für eine Woche
data class WeekShopping(
    val lines: List<ShoppingLine>,
    val sauceDays: List<LocalDate>,
    val recipesWithoutIngredients: List<String>
) {
    companion object {
        val EMPTY = WeekShopping(emptyList(), emptyList(), emptyList())
    }
}

object ShoppingCalculator {
    // Gleicht winzige Rechenungenauigkeiten aus, da Computer mit Kommazahlen nicht ganz exakt rechnen (1/3 + 1/3 + 1/3 ergibt manchmal 1,0000000000000002)
    private const val EPSILON = 1e-6

    fun calculate(
        entries: List<MealPlanEntry>,
        ingredients: List<RecipeIngredientDetail>,
        recipes: List<Recipe>
    ): WeekShopping {
        val ingredientsByRecipe = ingredients.groupBy { it.recipeId }
        val recipeNames = recipes.associate { it.id to it.name }

        // Schlüssel: Artikel + Einheit, Wert: bisher aufsummierte Zeile
        val totals = mutableMapOf<Pair<Long, MeasureUnit>, ShoppingLine>()
        val withOutIngredients = mutableSetOf<String>()

        for (entry in entries) {
            // Hauptgericht und Beilage, sofern vorhanden
            val recipeIds = listOfNotNull(entry.mainRecipeId, entry.sideRecipeId)

            for (recipeId in recipeIds) {
                val recipeIngredients = ingredientsByRecipe[recipeId].orEmpty()
                if (recipeIngredients.isEmpty()) {
                    recipeNames[recipeId]?.let { withOutIngredients += it }
                    continue
                }

                for (ingredient in recipeIngredients) {
                    val (amount, unit) = toBaseUnit(ingredient.amount * entry.persons, ingredient.unit)
                    val key = ingredient.productId to unit
                    val existing = totals[key]
                    totals[key] = existing?.copy(amount = existing.amount + amount)
                        ?: ShoppingLine(
                            productId = ingredient.productId,
                            productName = ingredient.productName,
                            category = ingredient.category,
                            amount = amount,
                            unit = unit
                        )
                }
            }
        }

        val sauceDays = entries
            .filter { it.withSauce && it.mainRecipeId != null }
            .map { it.date }
            .distinct()
            .sorted()

        return WeekShopping(
            lines = totals.values
                .map { roundForShopping(it) }
                .sortedWith(compareBy({ it.category.ordinal }, { it.productName.lowercase() })),
            sauceDays = sauceDays,
            recipesWithoutIngredients = withOutIngredients.sorted()
        )
    }

    // kg -> g und l -> ml, damit sich alles zusammenrechnen lässt
    fun toBaseUnit(amount: Double, unit: MeasureUnit): Pair<Double, MeasureUnit> = when (unit) {
        MeasureUnit.KILOGRAMM -> amount * 1000 to MeasureUnit.GRAMM
        MeasureUnit.LITER -> amount * 1000 to MeasureUnit.MILLILITER
        else -> amount to unit
    }

    // Was man nur ganz kaufen kann, wird aufgerundet
    fun roundForShopping(line: ShoppingLine): ShoppingLine {
        val rounded = when (line.unit) {
            MeasureUnit.STUECK,
            MeasureUnit.PACKUNG,
            MeasureUnit.GRAMM,
            MeasureUnit.MILLILITER -> ceil(line.amount - EPSILON)
            else -> line.amount
        }
        return line.copy(amount = rounded)
    }
}