package de.nikki.mymealapp.ui.recipes

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nikki.mymealapp.data.IngredientLine
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.data.model.Product
import de.nikki.mymealapp.ui.EnumDropdown
import de.nikki.mymealapp.ui.formatAmount
import de.nikki.mymealapp.ui.label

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
    val ingredients by viewModel.ingredients.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()

    var persons by rememberSaveable { mutableIntStateOf(1) }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var editingLine by remember { mutableStateOf<IngredientLine?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Zurück") }
                },
                actions = {
                    TextButton(onClick = { showEditDialog = true }) { Text("Bearbeiten") }
                    TextButton(onClick = { viewModel.duplicate(onOpenRecipe) }) { Text("Kopieren") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showDialog = true }) {
                Text("+ Zutat")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            PersonsStepper(persons = persons, onChange = { persons = it })
            Spacer(modifier = Modifier.height(16.dp))

            if (ingredients.isEmpty()) {
                Text("Noch keine Zutaten.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)  // Platz für den Knopf unten
                ) {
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
                            TextButton(onClick =  { viewModel.deleteIngredient(line.id) }) {
                                Text("X")
                            }
                        }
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
                initialName = r.name,
                initialType = r.type,
                initialIncludesSide = r.includesSide,
                initialIncludesSauce = r.includesSauce,
                onDismiss = { showEditDialog = false },
                onSave = { name, type, side, sauce ->
                    viewModel.updateRecipe(name, type, side, sauce)
                    showEditDialog = false
                }
            )
        }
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
fun PersonsStepper(persons: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Mengen für", modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { onChange(persons - 1) }, enabled = persons > 1) {
            Text("-")
        }
        Text(
            text = "$persons",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        OutlinedButton(onClick = { onChange(persons + 1) }) {
            Text("+")
        }
        Text(if (persons == 1) " Person" else " Pers.")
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
                    EnumDropdown(
                        selected = unit,
                        options = MeasureUnit.entries,
                        optionText = { it.label() },
                        onSelect = { unit = it }
                    )
                }
                if (existing == null) {
                    Text("Abteilung (neuer Artikel):", style = MaterialTheme.typography.bodySmall)
                    EnumDropdown(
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
                Text("Speichern")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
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
                    EnumDropdown(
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
                Text("Speichern")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        }
    )
}