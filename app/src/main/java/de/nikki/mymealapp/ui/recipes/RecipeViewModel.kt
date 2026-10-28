package de.nikki.mymealapp.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.RecipeType
import de.nikki.mymealapp.data.model.normalized
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).recipeDao()

    // Die Rezeptliste, die sich automatisch aktualisiert
    val recipes: StateFlow<List<Recipe>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addRecipe(
        name: String,
        type: RecipeType,
        includesSide: Boolean,
        includesSauce: Boolean
    ) {
        viewModelScope.launch {
            dao.insert(
                Recipe(
                    name = name.trim(),
                    type = type,
                    includesSide = includesSide,
                    includesSauce = includesSauce
                ).normalized()
            )
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            dao.delete(recipe)
        }
    }
}