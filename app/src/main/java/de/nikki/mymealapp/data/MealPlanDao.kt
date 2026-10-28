package de.nikki.mymealapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import de.nikki.mymealapp.data.model.MealPlanEntry
import de.nikki.mymealapp.data.model.MealType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface MealPlanDao {
    @Query("SELECT * FROM meal_plan_entries WHERE date BETWEEN :start AND :end")
    fun getForRange(start: LocalDate, end: LocalDate): Flow<List<MealPlanEntry>>

    // Gibt es für Tag + Mahlzeit schon einen Eintrag, wird er ersetzt
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entry: MealPlanEntry)

    @Query("DELETE FROM meal_plan_entries WHERE date = :date AND mealType = :mealType")
    suspend fun clear(date: LocalDate, mealType: MealType)

    @Query(
        """
            SELECT COUNT(*) FROM meal_plan_entries
            WHERE (mainRecipeId = :recipeId OR sideRecipeId = :recipeId)
            AND date >= :from
        """
    )
    suspend fun countUsages(recipeId: Long, from: LocalDate): Int
}