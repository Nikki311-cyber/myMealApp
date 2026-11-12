package de.nikki.mymealapp.ui.recipes

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nikki.mymealapp.R
import de.nikki.mymealapp.data.IngredientLine
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.data.model.Product
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.RecipeType
import de.nikki.mymealapp.ui.SelectDropdown
import de.nikki.mymealapp.ui.PersonsStepper
import de.nikki.mymealapp.ui.formatAmount
import de.nikki.mymealapp.ui.label
import de.nikki.mymealapp.ui.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Long,
    onBack: () -> Unit,
    onOpenRecipe: (Long) -> Unit
) {
    val app = LocalContext.current.applicationContext as Application
    val viewModel: RecipeDetailViewModel = viewModel(key = "recipe-$recipeId") {
        RecipeDetailViewModel(app, recipeId)
    }

    val recipe by viewModel.recipe.collectAsStateWithLifecycle()
    val allRecipes by viewModel.allRecipes.collectAsStateWithLifecycle()
    val ingredients by viewModel.ingredients.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val suggestedSides by viewModel.suggestedSides.collectAsStateWithLifecycle()

    var persons by rememberSaveable { mutableIntStateOf(1) }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var editingLine by remember { mutableStateOf<IngredientLine?>(null) }
    var showSuggestionDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) }
                },
                actions = {
                    TextButton(onClick = { showEditDialog = true }) { Text(stringResource(R.string.action_edit)) }
                    TextButton(onClick = { viewModel.duplicate(onOpenRecipe) }) { Text(stringResource(R.string.action_copy)) }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showDialog = true }) {
                Text("+ Zutat")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                PersonsStepper(persons = persons, onChange = { persons = it })
            }

            item { SectionHeader("Zutaten") }

            if (ingredients.isEmpty()) {
                item { Text("Noch keine Zutaten.") }
            } else {
                items(ingredients, key = { it.id }) { line ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { editingLine = line }
                    ) {
                        Text(
                            text = "${formatAmount(line.amount * persons)} ${line.unit.label()}",
                            modifier = Modifier.width(110.dp)
                        )
                        Text(line.productName, modifier = Modifier.weight(1f))
                        TextButton(onClick = { viewModel.deleteIngredient(line.id) }) {
                            Text("X")
                        }
                    }
                }
            }

            // Vorschläge nur bei Hauptgerichten, die überhaupt eine Beilage brauchen
            val r = recipe
            if (r != null && r.type == RecipeType.MAIN && !r.includesSide) {
                item { SectionHeader("Passt gut zu") }

                if (suggestedSides.isEmpty()) {
                    item {
                        Text("Noch keine Vorschläge.", style = MaterialTheme.typography.bodySmall)
                    }
                }

                items(suggestedSides, key = { "side-${it.id}" }) { side ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(side.name, modifier = Modifier.weight(1f))
                        TextButton(onClick = { viewModel.removeSuggestion(side.id) }) {
                            Text("X")
                        }
                    }
                }

                item {
                    TextButton(onClick = { showSuggestionDialog = true }) {
                        Text("+ Beilage vorschlagen")
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddIngredientDialog(
            products = products,
            persons = persons,
            onDismiss = { showDialog = false },
            onSave = { name, amount, unit, category ->
                viewModel.addIngredient(name, amount, unit, category, persons)
                showDialog = false
            }
        )
    }

    if (showEditDialog) {
        recipe?.let { r ->
            RecipeDialog(
                title = "Rezept bearbeiten",
                existingNames = allRecipes.filter { it.id != r.id }.map { it.name },
                initialName = r.name,
                initialType = r.type,
                initialIncludesSide = r.includesSide,
                initialIncludesSauce = r.includesSauce,
                initialCategory = r.category,
                onDismiss = { showEditDialog = false },
                onSave = { name, type, side, sauce, category ->
                    viewModel.updateRecipe(name, type, side, sauce, category)
                    showEditDialog = false
                }
            )
        }
    }

    if (showSuggestionDialog) {
        AddSuggestionDialog(
            allRecipes = allRecipes,
            excludedIds = suggestedSides.map { it.id }.toSet() + recipeId,
            onPick = { viewModel.addSuggestion(it.id) },
            onDismiss = { showSuggestionDialog = false }
        )
    }

    editingLine?.let { line ->
        EditIngredientDialog(
            line = line,
            persons = persons,
            onDismiss = { editingLine = null },
            onSave = { amountPerPerson, unit ->
                viewModel.updateIngredient(line.id, amountPerPerson, unit)
                editingLine = null
            }
        )
    }
}

@Composable
fun AddIngredientDialog(
    products: List<Product>,
    persons: Int,
    onDismiss: () -> Unit,
    onSave: (String, Double, MeasureUnit, Category) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("") }
    var unit by rememberSaveable { mutableStateOf(MeasureUnit.GRAMM) }
    var category by rememberSaveable { mutableStateOf(Category.SONSTIGES) }

    // Gibt es den Artikel schon? Dann kennen wir seine Abteilung bereits.
    val existing = products.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    // Vorschläge beim Tippen, z.B. "Zwi" -> "Zwiebel"
    val suggestions = if (name.isBlank() || existing != null) emptyList()
        else products.filter { it.name.contains(name.trim(), ignoreCase = true) }.take(4)

    val amount = amountText.replace(',', '.').toDoubleOrNull()
    val isValid = name.isNotBlank() && amount != null && amount > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Zutat hinzufügen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Menge für $persons ${if (persons == 1) "Person" else "Personen"}",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Artikel") },
                    singleLine = true
                )
                suggestions.forEach { product ->
                    TextButton(onClick = {
                        name = product.name
                        unit = product.defaultUnit
                    }) {
                        Text(product.name)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Menge") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    SelectDropdown(
                        selected = unit,
                        options = MeasureUnit.entries,
                        optionText = { it.label() },
                        onSelect = { unit = it }
                    )
                }
                if (existing == null) {
                    Text("Abteilung (neuer Artikel):", style = MaterialTheme.typography.bodySmall)
                    SelectDropdown(
                        selected = category,
                        options = Category.entries,
                        optionText = { it.label() },
                        onSelect = { category = it }
                    )
                } else {
                    Text(
                        text = "Abteilung: ${existing.category.label()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { amount?.let { onSave(name, it, unit, category) } },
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

@Composable
fun EditIngredientDialog(
    line: IngredientLine,
    persons: Int,
    onDismiss: () -> Unit,
    onSave: (Double, MeasureUnit) -> Unit
) {
    val initialText = remember { formatAmount(line.amount * persons) }
    var amountText by rememberSaveable { mutableStateOf(initialText) }
    var unit by rememberSaveable { mutableStateOf(line.unit) }

    val amount = amountText.replace(',', '.').toDoubleOrNull()
    val isValid = amount != null && amount > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(line.productName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Menge für $persons ${if (persons == 1) "Person" else "Personen"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Menge") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    SelectDropdown(
                        selected = unit,
                        options = MeasureUnit.entries,
                        optionText = { it.label() },
                        onSelect = { unit = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Menge nicht angefasst? Dann den exakten alten Wert behalten.
                    val perPerson = if (amountText == initialText) line.amount
                                    else amount!! / persons
                    onSave(perPerson, unit)
                },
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

@Composable
fun AddSuggestionDialog(
    allRecipes: List<Recipe>,
    excludedIds: Set<Long>,
    onPick: (Recipe) -> Unit,
    onDismiss: () -> Unit
) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    val candidates = allRecipes.filter {
        it.id !in excludedIds && (showAll || it.type == RecipeType.SIDE)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Passende Beilagen") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = showAll, onCheckedChange = { showAll = it })
                    Text("Alle Rezepte zeigen")
                }
                if (candidates.isEmpty()) {
                    Text("Keine weiteren Beilagen vorhanden.", style = MaterialTheme.typography.bodySmall)
                }
                candidates.forEach { recipe ->
                    TextButton(onClick = { onPick(recipe) }) {
                        Text(recipe.name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_done)) }
        }
    )
}