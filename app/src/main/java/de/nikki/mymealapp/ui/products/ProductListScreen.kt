package de.nikki.mymealapp.ui.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nikki.mymealapp.R
import de.nikki.mymealapp.data.ProductWithUsage
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.data.model.Product
import de.nikki.mymealapp.ui.SelectDropdown
import de.nikki.mymealapp.ui.SettingsButton
import de.nikki.mymealapp.ui.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    onOpenSettings: () -> Unit,
    viewModel: ProductViewModel = viewModel()
) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<ProductWithUsage?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.products_title)) },
                actions = { SettingsButton(onClick = onOpenSettings) }
            )
        }
    ) { innerPadding ->
        if (products.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.products_empty),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products, key = { it.product.id }) { item ->
                    Card(
                        onClick = { editing = item },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(item.product.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${item.product.category.label()} - ${usageText(item.usageCount)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }

    editing?.let { item ->
        ProductDialog(
            product = item.product,
            usageCount = item.usageCount,
            allProducts = products.map { it.product },
            onDismiss = { editing = null },
            onSave = {
                viewModel.update(it)
                editing = null
            },
            onDelete = {
                viewModel.delete(item.product)
                editing = null
            }
        )
    }
}

// "nicht verwendet", "in einem Rezept", "in 3 Rezepten"
@Composable
fun usageText(count: Int): String =
    if (count == 0) stringResource(R.string.usage_none)
    else pluralStringResource(R.plurals.usage_recipes, count, count)

@Composable
fun ProductDialog(
    product: Product,
    usageCount: Int,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit,
    onDelete: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(product.name) }
    var category by rememberSaveable { mutableStateOf(product.category) }
    var unit by rememberSaveable { mutableStateOf(product.defaultUnit) }

    // Gibt es einen ANDEREN Artikel mit diesem Namen?
    val nameTaken = allProducts.any {
        it.id != product.id && it.name.equals(name.trim(), ignoreCase = true)
    }
    val isValid = name.isNotBlank() && !nameTaken

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.product_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_name)) },
                    singleLine = true,
                    isError = nameTaken,
                    supportingText = {
                        if (nameTaken) Text(stringResource(R.string.product_name_taken))
                    }
                )
                Text(stringResource(R.string.product_department), style = MaterialTheme.typography.bodySmall)
                SelectDropdown(
                    selected = category,
                    options = Category.entries,
                    optionText = { it.label() },
                    onSelect = { category = it }
                )
                Text(stringResource(R.string.product_default_unit), style = MaterialTheme.typography.bodySmall)
                SelectDropdown(
                    selected = unit,
                    options = MeasureUnit.entries,
                    optionText = { it.label() },
                    onSelect = { unit = it }
                )
                if (usageCount == 0) {
                    TextButton(onClick = onDelete) { Text(stringResource(R.string.product_delete)) }
                } else {
                    Text(
                        text = stringResource(R.string.product_not_deletable, usageText(usageCount)),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(product.copy(name = name.trim(), category = category, defaultUnit = unit))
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