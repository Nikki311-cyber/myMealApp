package de.nikki.mymealapp.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.RecipeCategory
import de.nikki.mymealapp.data.model.RecipeType
import de.nikki.mymealapp.data.model.normalized
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val dao = db.recipeDao()
    private val mealPlanDao = db.mealPlanDao()

    // Die Rezeptliste, die sich automatisch aktualisiert
    val recipes: StateFlow<List<Recipe>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addRecipe(
        name: String,
        type: RecipeType,
        includesSide: Boolean,
        includesSauce: Boolean,
        category: RecipeCategory
    ) {
        viewModelScope.launch {
            dao.insert(
                Recipe(
                    name = name.trim(),
                    type = type,
                    includesSide = includesSide,
                    includesSauce = includesSauce,
                    category = category
                ).normalized()
            )
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            dao.delete(recipe)
        }
    }

    // Wie oft steht das Rezept ab heute noch im Wochenplan?
    suspend fun countPlanUsages(recipeId: Long): Int =
        mealPlanDao.countUsages(recipeId, LocalDate.now())
}