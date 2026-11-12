package de.nikki.mymealapp.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nikki.mymealapp.R
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.RecipeType
import de.nikki.mymealapp.data.model.RecipeCategory
import de.nikki.mymealapp.ui.fullLabel
import de.nikki.mymealapp.ui.SelectDropdown
import de.nikki.mymealapp.ui.SettingsButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    onOpenSettings: () -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    viewModel: RecipeViewModel = viewModel()
) {
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }
    var planUsages by remember { mutableStateOf(0) }

    // Sobald ein Rezept zum Löschen ausgewählt wird: im Plan nachzählen
    LaunchedEffect(recipeToDelete) {
        planUsages = 0
        recipeToDelete?.let { planUsages = viewModel.countPlanUsages(it.id) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.recipes_title)) },
                actions = { SettingsButton(onClick = onOpenSettings) }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showDialog = true }) {
                Text(stringResource(R.string.recipes_add))
            }
        }
    ) { innerPadding ->
        if (recipes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.recipes_empty))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recipes, key = { it.id }) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe) },
                        onDelete = { recipeToDelete = recipe }
                    )
                }
            }
        }
    }

    if (showDialog) {
        RecipeDialog(
            title = stringResource(R.string.recipe_new),
            existingNames = recipes.map { it.name },
            onDismiss = { showDialog = false },
            onSave = { name, type, side, sauce, category ->
                viewModel.addRecipe(name, type, side, sauce, category)
                showDialog = false
            }
        )
    }

    recipeToDelete?.let { recipe ->
        AlertDialog(
            onDismissRequest = { recipeToDelete = null },
            title = { Text(stringResource(R.string.recipe_delete_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.recipe_delete_text, recipe.name))
                    if (planUsages > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.recipe_delete_plan_warning, planUsages),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteRecipe(recipe)
                    recipeToDelete = null
                }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { recipeToDelete = null }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium)
                Text(recipeSummary(recipe), style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onDelete) {
                Text(stringResource(R.string.action_delete))
            }
        }
    }
}

@Composable
fun recipeSummary(recipe: Recipe): String {
    val parts = mutableListOf<String>()
    parts += recipe.category.fullLabel()
    parts += if (recipe.type == RecipeType.MAIN) stringResource(R.string.recipe_type_main) else stringResource(R.string.recipe_type_side)
    if (recipe.includesSide) parts += stringResource(R.string.with_side)
    if (recipe.includesSauce) parts += stringResource(R.string.with_sauce)
    return parts.joinToString(", ")
}

@Composable
fun RecipeDialog(
    title: String,
    existingNames: List<String>,
    initialName: String = "",
    initialType: RecipeType = RecipeType.MAIN,
    initialIncludesSide: Boolean = false,
    initialIncludesSauce: Boolean = false,
    initialCategory: RecipeCategory = RecipeCategory.SONSTIGES,
    onDismiss: () -> Unit,
    onSave: (String, RecipeType, Boolean, Boolean, RecipeCategory) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var type by rememberSaveable { mutableStateOf(initialType) }
    var includesSide by rememberSaveable { mutableStateOf(initialIncludesSide) }
    var includesSauce by rememberSaveable { mutableStateOf(initialIncludesSauce) }
    var category by rememberSaveable { mutableStateOf(initialCategory) }

    val nameTaken = existingNames.any { it.equals(name.trim(), ignoreCase = true) }
    val isValid = name.isNotBlank() && !nameTaken

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_name)) },
                    singleLine = true,
                    isError = nameTaken,
                    supportingText = {
                        if (nameTaken) Text(stringResource(R.string.recipe_name_taken))
                    }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = type == RecipeType.MAIN,
                        onClick = { type = RecipeType.MAIN }
                    )
                    Text(stringResource(R.string.recipe_type_main))
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = type == RecipeType.SIDE,
                        onClick = { type = RecipeType.SIDE }
                    )
                    Text(stringResource(R.string.recipe_type_side))
                }
                Text(stringResource(R.string.recipe_category), style = MaterialTheme.typography.bodySmall)
                SelectDropdown(
                    selected = category,
                    options = RecipeCategory.entries,
                    optionText = { it.fullLabel() },
                    onSelect = { category = it }
                )
                // Die Häkchen gibt es nur bei Hauptgerichten
                if (type == RecipeType.MAIN) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includesSide, onCheckedChange = { includesSide = it })
                        Text(stringResource(R.string.recipe_includes_side))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = includesSauce, onCheckedChange = { includesSauce = it })
                        Text(stringResource(R.string.recipe_includes_sauce))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, type, includesSide, includesSauce, category) },
                enabled = isValid
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}