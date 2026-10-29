package de.nikki.mymealapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.SideSuggestion
import kotlinx.coroutines.flow.Flow

@Dao
interface SideSuggestionsDao {
    // Die vorgeschlagenen Beilagen eines Hauptgerichts, direkt als Rezepte
    @Query(
        """
            SELECT r.* FROM recipes r
            JOIN side_suggestions s ON s.sideRecipeId = r.id
            WHERE s.mainRecipeId = :mainRecipeId
            ORDER BY r.name COLLATE NOCASE
        """
    )
    fun getSidesFor(mainRecipeId: Long): Flow<List<Recipe>>

    // Alle Kombinationen, für den Wochenplan
    @Query("SELECT * FROM side_suggestions")
    fun getAll(): Flow<List<SideSuggestion>>

    @Query("SELECT * FROM side_suggestions WHERE mainRecipeId = :mainRecipeId")
    suspend fun getForMain(mainRecipeId: Long): List<SideSuggestion>

    // Gibt es die Kombination schon, passiert einfach nichts
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(suggestion: SideSuggestion)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(suggestion: List<SideSuggestion>)

    @Query("DELETE FROM side_suggestions WHERE mainRecipeId = :mainRecipeId AND sideRecipeId = :sideRecipeId")
    suspend fun delete(mainRecipeId: Long, sideRecipeId: Long)
}