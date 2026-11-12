package de.nikki.mymealapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MeasureUnit
import de.nikki.mymealapp.data.model.RecipeCategory
import de.nikki.mymealapp.R
import java.text.NumberFormat

// 500.0 -> "500", 166.666 -> "166,67" (bzw. "166.67" auf Englisch), 0.5 -> "0,5"
fun formatAmount(value: Double): String =
    NumberFormat.getNumberInstance().apply {
        maximumFractionDigits = 2
        isGroupingUsed = false   // "1500" statt "1.500"
    }.format(value)

// Ein Knopf, der beim Antippen eine Auswahlliste öffnet
@Composable
fun <T> SelectDropdown(
    selected: T,
    options: List<T>,
    optionText: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(onClick = { expanded = true }) {
            Text(optionText(selected))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionText(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun PersonsStepper(
    persons: Int,
    onChange: (Int) -> Unit,
    label: String = stringResource(R.string.persons_amounts_for)
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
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
        // Leerzeichen am Anfang würde Android in der strings.xml entfernen, deshalb padding
        Text(
            text = pluralStringResource(R.plurals.persons_word, persons),
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

@Composable
fun HintCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Text(text, modifier = Modifier.padding(16.dp))
    }
}

// Zahnrad oben rechts, auf allen Hauptbildschirmen gleich
@Composable
fun SettingsButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text("⚙\uFE0F")
    }
}

// Anzeigenamen für die Einheiten (Texte in strings.xml)
@Composable
fun MeasureUnit.label(): String = stringResource(
    when (this) {
        MeasureUnit.GRAMM -> R.string.unit_gram
        MeasureUnit.KILOGRAMM -> R.string.unit_kilogram
        MeasureUnit.MILLILITER -> R.string.unit_milliliter
        MeasureUnit.LITER -> R.string.unit_liter
        MeasureUnit.STUECK -> R.string.unit_piece
        MeasureUnit.ESSLOEFFEL -> R.string.unit_tablespoon
        MeasureUnit.TEELOEFFEL -> R.string.unit_teaspoon
        MeasureUnit.PRISE -> R.string.unit_pinch
        MeasureUnit.PACKUNG -> R.string.unit_package
    }
)

// Anzeigenamen für die Abteilung
@Composable
fun Category.label(): String = stringResource(
    when (this) {
        Category.OBST_GEMUESE -> R.string.dept_produce
        Category.BROT_BACKWAREN -> R.string.dept_bakery
        Category.KUEHLREGAL -> R.string.dept_chilled
        Category.FLEISCH_FISCH -> R.string.dept_meat_fish
        Category.TROCKENWARE -> R.string.dept_dry
        Category.GEWUERZE -> R.string.dept_spices
        Category.TIEFKUEHL -> R.string.dept_frozen
        Category.GETRAENKE -> R.string.dept_drinks
        Category.SONSTIGES -> R.string.dept_other
    }
)

// "Fleischgerichte > Rind"; hat eine Gruppe nur eine Unterkategorie, nur "Fischgerichte"
@Composable
fun RecipeCategory.fullLabel(): String {
    val groupName = stringResource(group.labelRes)
    return if (RecipeCategory.entries.count { it.group == group } == 1) groupName
    else stringResource(R.string.category_full_label, groupName, stringResource(labelRes))
}