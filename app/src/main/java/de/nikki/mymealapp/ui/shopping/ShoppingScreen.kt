package de.nikki.mymealapp.ui.shopping

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nikki.mymealapp.R
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.domain.ShoppingLine
import de.nikki.mymealapp.ui.SectionHeader
import de.nikki.mymealapp.ui.formatAmount
import de.nikki.mymealapp.ui.label
import de.nikki.mymealapp.ui.HintCard
import de.nikki.mymealapp.ui.SettingsButton
import de.nikki.mymealapp.ui.plan.WeekSwitcher
import java.time.format.DateTimeFormatter
import java.util.Locale

private val weekdayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(
    onOpenSettings: () -> Unit,
    viewModel: ShoppingViewModel = viewModel()
) {
    val weekStart by viewModel.weekStart.collectAsStateWithLifecycle()
    val shopping by viewModel.shopping.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shopping_title)) },
                actions = { SettingsButton(onClick = onOpenSettings) }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)) {
            WeekSwitcher(
                weekStart = weekStart,
                onPrevious = viewModel::previousWeek,
                onNext = viewModel::nextWeek,
                onToday = viewModel::currentWeek
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (shopping.recipesWithoutIngredients.isNotEmpty()) {
                    val names = shopping.recipesWithoutIngredients.joinToString(", ")
                    item {
                        HintCard(stringResource(R.string.shopping_missing_ingredients, names))
                    }
                }

                if (shopping.sauceDays.isNotEmpty()) {
                    val days = shopping.sauceDays.joinToString(", ") { it.format(weekdayFormatter) }
                    item {
                        HintCard(stringResource(R.string.shopping_sauce_days, days))
                    }
                }

                if (shopping.lines.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.shopping_empty),
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }

                // Nach Abteilung gruppiert; die Reihenfolge kommt schon sortiert aus der Rechnung
                shopping.lines.groupBy { it.category }.forEach { (category, lines) ->
                    item(key = category.name) {
                        SectionHeader(category.label())
                    }
                    items(lines, key = { "${it.productId}-${it.unit}" }) { line ->
                        Row {
                            Text(shoppingAmount(line), modifier = Modifier.width(110.dp))
                            Text(line.productName, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// 1500 g -> "1,5k g", 750 g -> "750 g"
@Composable
fun shoppingAmount(line: ShoppingLine): String = when {
    line.unit == MeasureUnit.GRAMM && line.amount >= 1000 ->
        "${formatAmount(line.amount / 1000 )} ${MeasureUnit.KILOGRAMM.label()}"
    line.unit == MeasureUnit.MILLILITER && line.amount >= 1000 ->
        "${formatAmount(line.amount / 1000 )} ${MeasureUnit.LITER.label()}"
    else ->
        "${formatAmount(line.amount)} ${line.unit.label()}"
}