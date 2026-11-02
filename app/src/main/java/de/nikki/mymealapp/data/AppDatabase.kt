package de.nikki.mymealapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import de.nikki.mymealapp.data.model.MealPlanEntry
import de.nikki.mymealapp.data.model.PantryItem
import de.nikki.mymealapp.data.model.Product
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.RecipeIngredient
import de.nikki.mymealapp.data.model.ShoppingListItem
import de.nikki.mymealapp.data.model.SideSuggestion

@Database(
    entities = [
        Product::class,
        Recipe::class,
        RecipeIngredient::class,
        PantryItem::class,
        MealPlanEntry::class,
        ShoppingListItem::class,
        SideSuggestion::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun productDao(): ProductDao
    abstract fun ingredientDao(): IngredientDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun sideSuggestionDao(): SideSuggestionsDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mymealapp.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}