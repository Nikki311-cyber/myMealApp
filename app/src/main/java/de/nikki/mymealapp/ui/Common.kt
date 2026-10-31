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
import androidx.compose.ui.unit.dp
import de.nikki.mymealapp.data.model.Category
import de.nikki.mymealapp.data.model.MeasureUnit
import java.util.Locale

// Anzeigenamen für die Einheiten
fun MeasureUnit.label(): String = when (this) {
    MeasureUnit.GRAMM -> "g"
    MeasureUnit.KILOGRAMM -> "kg"
    MeasureUnit.MILLILITER -> "ml"
    MeasureUnit.LITER -> "l"
    MeasureUnit.STUECK -> "Stk."
    MeasureUnit.ESSLOEFFEL -> "EL"
    MeasureUnit.TEELOEFFEL -> "TL"
    MeasureUnit.PRISE -> "Prise"
    MeasureUnit.PACKUNG -> "Pck."
}

// Anzeigenamen für die Abteilungen
fun Category.label(): String = when (this) {
    Category.OBST_GEMUESE -> "Obst & Gemüse"
    Category.BROT_BACKWAREN -> "Brot & Backwaren"
    Category.KUEHLREGAL -> "Kühlregal"
    Category.FLEISCH_FISCH -> "Fleisch & Fisch"
    Category.TROCKENWARE -> "Trockenware"
    Category.GEWUERZE -> "Gewürze"
    Category.TIEFKUEHL -> "Tiefkühl"
    Category.GETRAENKE -> "Getränke"
    Category.SONSTIGES -> "Sonstiges"
}

// 500.0 -> "500", 166.666 -> "166,67", 0.5 -> "0,5"
fun formatAmount(value: Double): String =
    String.format(Locale.GERMANY, "%.2f", value)
        .trimEnd('0')
        .trimEnd(',')

// Ein Knopf, der beim Antippen eine Auswahlliste öffnet
@Composable
fun <T> SelectDropdown(
    selected: T,
    options: List<T>,
    optionText: (T) -> String,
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
    label: String = "Mengen für"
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
        Text(if (persons == 1) " Person" else " Pers.")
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