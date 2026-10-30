package de.nikki.mymealapp.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.nikki.mymealapp.ui.plan.WeekPlanScreen
import de.nikki.mymealapp.ui.products.ProductListScreen
import de.nikki.mymealapp.ui.recipes.RecipeDetailScreen
import de.nikki.mymealapp.ui.recipes.RecipeListScreen
import de.nikki.mymealapp.ui.shopping.ShoppingScreen

// Alle "Adressen" der App an einem Ort
object Routes {
    const val RECIPES = "recipes"
    const val RECIPE_DETAIL = "recipes/{recipeId}"
    const val PRODUCTS = "products"
    const val PLAN = "plan"
    const val SHOPPING = "shopping"

    fun recipeDetail(id: Long) = "recipes/$id"
}

// Ein Eintrag in der Leiste unten
private data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(Routes.PLAN, "Wochenplan", "\uD83D\uDCC5"),
    TopLevelDestination(Routes.SHOPPING, "Einkauf", "\uD83D\uDED2"),
    TopLevelDestination(Routes.RECIPES, "Rezepte", "\uD83C\uDF72"),
    TopLevelDestination(Routes.PRODUCTS, "Artikel", "\uD83E\uDDFA")
)

@Composable
fun MyMealApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        // "recipes/{recipeId}" zählt auch zum Bereich "Rezepte"
                        selected = currentRoute?.startsWith(destination.route) == true,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Text(destination.icon) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.PLAN,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Routes.PLAN) {
                WeekPlanScreen()
            }

            composable(Routes.SHOPPING) {
                ShoppingScreen()
            }

            composable(Routes.RECIPES) {
                RecipeListScreen(
                    onRecipeClick = { navController.navigate(Routes.recipeDetail(it.id)) }
                )
            }

            composable(
                route = Routes.RECIPE_DETAIL,
                arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
            ) { entry ->
                val recipeId = entry.arguments?.getLong("recipeId") ?: return@composable
                RecipeDetailScreen(
                    recipeId = recipeId,
                    onBack = { navController.popBackStack() },
                    onOpenRecipe = { newId ->
                        // Die Kopie ersetzt das Original im Verlauf,
                        // "Zurück" führt dann direkt in die Liste
                        navController.navigate(Routes.recipeDetail(newId)) {
                            popUpTo(Routes.RECIPE_DETAIL) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.PRODUCTS) {
                ProductListScreen()
            }
        }
    }
}