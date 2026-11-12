package de.nikki.mymealapp.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import de.nikki.mymealapp.R
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.data.IngredientLine
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.data.model.Product
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.RecipeCategory
import de.nikki.mymealapp.data.model.RecipeIngredient
import de.nikki.mymealapp.data.model.RecipeType
import de.nikki.mymealapp.data.model.SideSuggestion
import de.nikki.mymealapp.data.model.normalized
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeDetailViewModel(
    application: Application,
    private val recipeId: Long
) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val recipeDao = db.recipeDao()
    private val productDao = db.productDao()
    private val ingredientDao = db.ingredientDao()
    private val sideSuggestionsDao = db.sideSuggestionDao()

    val recipe: StateFlow<Recipe?> = recipeDao.observeById(recipeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val allRecipes: StateFlow<List<Recipe>> = recipeDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val ingredients: StateFlow<List<IngredientLine>> = ingredientDao.getLinesForRecipe(recipeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val products: StateFlow<List<Product>> = productDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val suggestedSides: StateFlow<List<Recipe>> = sideSuggestionsDao.getSidesFor(recipeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // amount = Menge wie auf der Website, persons = für wie viele Personen sie gilt
    fun addIngredient(
        productName: String,
        amount: Double,
        unit: MeasureUnit,
        category: Category,
        persons: Int
    ) {
        viewModelScope.launch {
            val name = productName.trim()
            // Artikel wiederverwenden, falls es ihn schon gibt, sonst neu anlegen
            val productId = productDao.findByName(name)?.id
                ?: productDao.insert(Product(name = name, category = category, defaultUnit = unit))

            ingredientDao.insert(
                RecipeIngredient(
                    recipeId = recipeId,
                    productId = productId,
                    amount = amount / persons,      // gespeichert wird immer pro Person
                    unit = unit
                )
            )
        }
    }

    fun deleteIngredient(id: Long) {
        viewModelScope.launch {
            ingredientDao.deleteById(id)
        }
    }

    fun updateRecipe(
        name: String,
        type: RecipeType,
        includesSide: Boolean,
        includesSauce: Boolean,
        category: RecipeCategory
    ) {
        viewModelScope.launch {
            val current = recipeDao.getById(recipeId) ?: return@launch
            recipeDao.update(
                current.copy(
                    name = name.trim(),
                    type = type,
                    includesSide = includesSide,
                    includesSauce = includesSauce,
                    category = category
                ).normalized()
            )
        }
    }

    // amountPerPerson ist hier schon auf eine Person umgerechnet
    fun updateIngredient(
        id: Long,
        amountPerPerson: Double,
        unit: MeasureUnit
    ) {
       viewModelScope.launch {
           ingredientDao.updateAmount(id, amountPerPerson, unit)
       }
    }

    // Kopiert das Rezept samt Zutaten und meldet die neue ID zurück
    fun duplicate(onDone: (Long) -> Unit) {
        viewModelScope.launch {
            val original = recipeDao.getById(recipeId) ?: return@launch
            val newId = db.withTransaction {
                // "Kopie" bzw. "Copy", je nach Sprache des Handys
                val copyWord = getApplication<Application>().getString(R.string.recipe_copy_word)

                // Vorhandenen Zusatz wie " (Kopie)" oder " (Kopie 2)" entfernen
                val baseName = original.name.replace(
                    Regex("""\s*\(${Regex.escape(copyWord)}( \d+)?\)$"""), ""
                )

                // "Schnitzel (Kopie)", "Schnitzel (Kopie 2)", "Schnitzel (Kopie 3)" ...
                var newName = "$baseName ($copyWord)"
                var counter = 2
                while (recipeDao.countByName(newName) > 0) {
                    newName = "$baseName ($copyWord $counter)"
                    counter++
                }

                val id = recipeDao.insert(original.copy(id = 0, name = newName))
                val copies = ingredientDao.getForRecipe(recipeId)
                    .map { it.copy(id = 0, recipeId = id) }
                ingredientDao.insertAll(copies)

                val suggestionCopies = sideSuggestionsDao.getForMain(recipeId)
                    .map { it.copy(mainRecipeId = id) }
                sideSuggestionsDao.insertAll(suggestionCopies)
                id
            }
            onDone(newId)
        }
    }

    fun addSuggestion(sideRecipeId: Long) {
        viewModelScope.launch {
            sideSuggestionsDao.insert(SideSuggestion(mainRecipeId = recipeId, sideRecipeId = sideRecipeId))
        }
    }

    fun removeSuggestion(sideRecipeId: Long) {
        viewModelScope.launch {
            sideSuggestionsDao.delete(recipeId, sideRecipeId)
        }
    }
}