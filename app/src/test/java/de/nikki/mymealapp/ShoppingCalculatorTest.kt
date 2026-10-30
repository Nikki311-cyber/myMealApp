package de.nikki.mymealapp

import de.nikki.mymealapp.data.RecipeIngredientDetail
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MealPlanEntry
import de.nikki.mymealapp.data.model.MealType
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.domain.ShoppingCalculator
import junit.framework.TestCase.assertEquals
import org.junit.Test
import java.time.LocalDate

class ShoppingCalculatorTest {
    private val monday = LocalDate.of(2026, 11, 2)

    private fun ingredient(recipeId: Long, productId: Long, name: String, amount: Double, unit: MeasureUnit) =
        RecipeIngredientDetail(recipeId, productId, name, Category.SONSTIGES, amount, unit)

    @Test
    fun gleicheZutatAusZweiRezeptenWirdZusammengerechnetUndAufgerundet() {
        val entries = listOf(
            MealPlanEntry(date = monday, mealType = MealType.LUNCH, persons = 2, mainRecipeId = 1),
            MealPlanEntry(date = monday, mealType = MealType.DINNER, persons = 1, mainRecipeId = 2)
        )
        val ingredients = listOf(
            ingredient(1, 10, "Zwiebel", 0.5, MeasureUnit.STUECK),
            ingredient(2, 10, "Zwiebel", 0.25, MeasureUnit.STUECK)
        )

        val result = ShoppingCalculator.calculate(entries, ingredients, emptyList())

        // 2 x 0.5 + 1 x 0.25 = 1,25 -> aufgerundet 2
        assertEquals(1, result.lines.size)
        assertEquals(2.0, result.lines[0].amount, 0.0001)
    }

    @Test
    fun kilogrammUndGrammWerdenZusammengerechnet() {
        val entries = listOf(
            MealPlanEntry(date = monday, mealType = MealType.LUNCH, persons = 1, mainRecipeId = 1, sideRecipeId = 2)
        )
        val ingredients = listOf(
            ingredient(1, 20, "Kartoffeln", 0.5, MeasureUnit.KILOGRAMM),
            ingredient(2, 20, "Kartoffeln", 250.0, MeasureUnit.GRAMM)
        )

        val result = ShoppingCalculator.calculate(entries, ingredients, emptyList())

        assertEquals(MeasureUnit.GRAMM, result.lines[0].unit)
        assertEquals(750.0, result.lines[0].amount, 0.0001)
    }

    @Test
    fun drittelAddierenSichNichtZuZweiZwiebeln() {
        // 3 x (1/3) darf durch Rechenungenauigkeit nicht zu 2 aufgerundet werden
        val entries = listOf(
            MealPlanEntry(date = monday, mealType = MealType.LUNCH, persons = 3, mainRecipeId = 1)
        )
        val ingredients = listOf(ingredient(1, 10, "Zwiebel", 1.0 / 3.0, MeasureUnit.STUECK))

        val result = ShoppingCalculator.calculate(entries, ingredients, emptyList())

        assertEquals(1.0, result.lines[0].amount, 0.0001)
    }
}