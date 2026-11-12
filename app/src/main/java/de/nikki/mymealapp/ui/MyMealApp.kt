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
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import de.nikki.mymealapp.R
import de.nikki.mymealapp.reminders.ReminderScheduler
import de.nikki.mymealapp.reminders.hasNotificationPermission
import de.nikki.mymealapp.ui.settings.SettingsScreen

// Alle "Adressen" der App an einem Ort
object Routes {
    const val RECIPES = "recipes"
    const val RECIPE_DETAIL = "recipes/{recipeId}"
    const val PRODUCTS = "products"
    const val PLAN = "plan"
    const val SHOPPING = "shopping"
    const val SETTINGS = "settings"

    fun recipeDetail(id: Long) = "recipes/$id"
}

// Ein Eintrag in der Leiste unten
private data class TopLevelDestination(
    val route: String,
    @StringRes val label: Int,
    val icon: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(Routes.PLAN, R.string.nav_plan, "\uD83D\uDCC5"),
    TopLevelDestination(Routes.SHOPPING, R.string.nav_shopping, "\uD83D\uDED2"),
    TopLevelDestination(Routes.RECIPES, R.string.nav_recipes, "\uD83C\uDF72"),
    TopLevelDestination(Routes.PRODUCTS, R.string.nav_products, "\uD83E\uDDFA")
)

@Composable
fun MyMealApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Ergebnis brauchen wir hier nicht */}

    // Einmal beim App-Start: Erinnerungen planen und ggf. um Erlaubnis bitten
    LaunchedEffect(Unit) {
        ReminderScheduler.scheduleAll(context.applicationContext)
        if (!hasNotificationPermission(context)) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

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
                        label = { Text(stringResource(destination.label)) }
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
            val openSettings = {
                navController.navigate(Routes.SETTINGS) { launchSingleTop = true }
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.PLAN) {
                WeekPlanScreen(onOpenSettings = openSettings)
            }

            composable(Routes.SHOPPING) {
                ShoppingScreen(onOpenSettings = openSettings)
            }

            composable(Routes.RECIPES) {
                RecipeListScreen(
                    onOpenSettings = openSettings,
                    onRecipeClick = { navController.navigate(Routes.recipeDetail(it.id)) }
                )
            }

            composable(Routes.PRODUCTS) {
                ProductListScreen(onOpenSettings = openSettings)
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
        }
    }
}