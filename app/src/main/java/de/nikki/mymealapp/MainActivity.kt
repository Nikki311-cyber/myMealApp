package de.nikki.mymealapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import de.nikki.mymealapp.ui.recipes.RecipeDetailScreen
import de.nikki.mymealapp.ui.recipes.RecipeListScreen
import de.nikki.mymealapp.ui.theme.MyMealAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyMealAppTheme {
                var selectedRecipeId by rememberSaveable { mutableStateOf<Long?>(null) }
                val currentId = selectedRecipeId

                if (currentId == null) {
                    RecipeListScreen(onRecipeClick = { selectedRecipeId = it.id })
                } else {
                    // Zurück-Geste des Handys führt zur Liste statt die App zu schließen
                    BackHandler { selectedRecipeId = null }
                    RecipeDetailScreen(
                        recipeId = currentId,
                        onBack = { selectedRecipeId = null },
                        onOpenRecipe = { selectedRecipeId = it }
                    )
                }
            }
        }
    }
}