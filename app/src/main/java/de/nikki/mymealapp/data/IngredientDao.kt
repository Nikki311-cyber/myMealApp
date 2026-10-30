package de.nikki.mymealapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.data.model.RecipeIngredient
import kotlinx.coroutines.flow.Flow

// Eine Zutat samt Artikelname, fertig zum Anzeigen
data class IngredientLine(
    val id: Long,
    val productId: Long,
    val productName: String,
    val amount: Double,     // pro Person
    val unit: MeasureUnit
)

// Eine Zutat mit allem, was die Einkaufsrechnung braucht
data class RecipeIngredientDetail(
    val recipeId: Long,
    val productId: Long,
    val productName: String,
    val category: Category,
    val amount: Double,     // pro Person
    val unit: MeasureUnit
)

@Dao
interface IngredientDao {
    @Query(
        """
        SELECT ri.id, ri.productId, p.name AS productName, ri.amount, ri.unit
        FROM recipe_ingredients ri
        JOIN products p ON p.id = ri.productId
        WHERE ri.recipeId = :recipeId
        ORDER BY p.name COLLATE NOCASE
        """
    )
    fun getLinesForRecipe(recipeId: Long): Flow<List<IngredientLine>>

    @Query("SELECT * FROM recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun getForRecipe(recipeId: Long): List<RecipeIngredient>

    @Query("UPDATE recipe_ingredients SET amount = :amount, unit = :unit WHERE id = :id")
    suspend fun updateAmount(id: Long, amount: Double, unit: MeasureUnit)

    @Query(
        """
            SELECT ri.recipeId, ri.productId, p.name AS productName, p.category, ri.amount, ri.unit
            FROM recipe_ingredients ri
            JOIN products p ON p.id = ri.productId
        """
    )
    fun getAllDetails(): Flow<List<RecipeIngredientDetail>>

    @Insert
    suspend fun insert(ingredient: RecipeIngredient): Long

    @Insert
    suspend fun insertAll(ingredients: List<RecipeIngredient>)

    @Query("DELETE FROM recipe_ingredients WHERE id = :id")
    suspend fun deleteById(id: Long)
}