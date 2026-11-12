package de.nikki.mymealapp.ui.plan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nikki.mymealapp.R
import de.nikki.mymealapp.data.model.MealType
import de.nikki.mymealapp.data.model.Recipe
import de.nikki.mymealapp.data.model.RecipeType
import de.nikki.mymealapp.ui.PersonsStepper
import de.nikki.mymealapp.ui.SelectDropdown
import de.nikki.mymealapp.ui.SettingsButton
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayFormatter = DateTimeFormatter.ofPattern("EEEE, dd.MM.", Locale.getDefault())
private val rangeFormatter = DateTimeFormatter.ofPattern("EE dd.MM.", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekPlanScreen(
    onOpenSettings: () -> Unit,
    viewModel: WeekPlanViewModel = viewModel()
) {
    val weekStart by viewModel.weekStart.collectAsStateWithLifecycle()
    val days by viewModel.days.collectAsStateWithLifecycle()
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()

    // Welcher Platz wird gerade bearbeitet? (Datum + Mahlzeiten)
    var editing by remember { mutableStateOf<Pair<LocalDate, MealType>?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.plan_title)) },
                actions = { SettingsButton(onClick = onOpenSettings) }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            WeekSwitcher(
                weekStart = weekStart,
                onPrevious = viewModel::previousWeek,
                onNext = viewModel::nextWeek,
                onToday = viewModel::currentWeek
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(days, key = { it.date.toString() }) { day ->
                    DayCard(
                        day = day,
                        onSlotClick = { type -> editing = day.date to type }
                    )
                }
            }
        }
    }

    editing?.let { (date, type) ->
        val day = days.firstOrNull { it.date == date }
        val existing = if (type == MealType.LUNCH) day?.lunch else day?.dinner
        MealDialog(
            date = date,
            mealType = type,
            existing = existing,
            recipes = recipes,
            suggestions = suggestions,
            onDismiss = { editing = null },
            onSave = { persons, mainId, sideId, withSauce, note ->
                viewModel.saveMeal(date, type, persons, mainId, sideId, withSauce, note)
                editing = null
            },
            onClear = {
                viewModel.clearMeal(date, type)
                editing = null
            }
        )
    }
}

@Composable
fun WeekSwitcher(
    weekStart: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    val weekEnd = weekStart.plusDays(6)

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onPrevious) { Text("<") }
        // Antippen springt zurück zur aktuellen Woche
        TextButton(onClick = onToday, modifier = Modifier.weight(1f)) {
            Text("${weekStart.format(rangeFormatter)} - ${weekEnd.format(rangeFormatter)}")
        }
        TextButton(onClick = onNext) { Text(">") }
    }
}

@Composable
fun DayCard(
    day: DayPlan,
    onSlotClick: (MealType) -> Unit
) {
    val isToday = day.date == LocalDate.now()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (isToday) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(day.date.format(dayFormatter), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            MealRow(label = stringResource(R.string.meal_lunch), meal = day.lunch, onClick = { onSlotClick(MealType.LUNCH) })
            MealRow(label = stringResource(R.string.meal_dinner), meal = day.dinner, onClick = { onSlotClick(MealType.DINNER) })
        }
    }
}

@Composable
fun MealRow(
    label: String,
    meal: PlannedMeal?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(64.dp))
        Text(mealSummary(meal), modifier = Modifier.weight(1f))
    }
}

// z.B. "Schnitzel + Pommes · mit Soße · 2 Pers."
@Composable
fun mealSummary(meal: PlannedMeal?): String {
    if (meal == null) return "-"
    val parts = mutableListOf<String>()
    meal.main?.let { main ->
        parts += if (meal.side != null) "${main.name} + ${meal.side.name}" else main.name
        if (meal.entry.withSauce) parts += stringResource(R.string.with_sauce)
        parts += pluralStringResource(R.plurals.persons_short, meal.entry.persons, meal.entry.persons)
    }
    meal.entry.note?.let { parts += it }
    return parts.joinToString(" · ").ifEmpty { "-" }
}

@Composable
fun MealDialog(
    date: LocalDate,
    mealType: MealType,
    existing: PlannedMeal?,
    recipes: List<Recipe>,
    suggestions: Map<Long, Set<Long>>,
    onDismiss: () -> Unit,
    onSave: (persons: Int, mainId: Long?, sideId: Long?, withSauce: Boolean, note: String) -> Unit,
    onClear: () -> Unit
) {
    var persons by rememberSaveable { mutableIntStateOf(existing?.entry?.persons ?: 1) }
    var mainId by rememberSaveable { mutableStateOf(existing?.entry?.mainRecipeId) }
    var sideId by rememberSaveable { mutableStateOf(existing?.entry?.sideRecipeId) }
    var withSauce by rememberSaveable { mutableStateOf(existing?.entry?.withSauce ?: false) }
    var note by rememberSaveable { mutableStateOf(existing?.entry?.note ?: "") }
    var showAllSides by rememberSaveable { mutableStateOf(false) }

    val main = recipes.firstOrNull { it.id == mainId }
    val side = recipes.firstOrNull { it.id == sideId }

    // null steht für "nichts ausgewählt"
    val mainOptions: List<Recipe?> = listOf(null) + recipes.filter { it.type == RecipeType.MAIN }

    //Beilagen, die zum gewählten Hauptgericht vorgeschlagen sind
    val suggestedIds = mainId?.let { suggestions[it] } ?: emptySet()

    // Ohne Vorschläge gleich alle Beilagen zeigen, sonst erst auf Wunsch
    val showOtherSides = showAllSides || suggestedIds.isEmpty()
    val sideCandidates = recipes.filter {
        it.id != mainId &&
                (it.id in suggestedIds || (showOtherSides && it.type == RecipeType.SIDE))
    }
    // Vorschläge nach oben, innerhalb der Gruppen bleibt die Sortierung nach Name
    val sideOptions: List<Recipe?> = listOf(null) +
            sideCandidates.sortedBy { if (it.id in suggestedIds) 0 else 1 }

    // Speichern geht mit Gericht oder wenigstens einer Notiz ("Essen bei Mama")
    val canSave = main != null || note.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            val mealName = stringResource(
                if (mealType == MealType.LUNCH) R.string.meal_lunch else R.string.meal_dinner
            )
            Text(stringResource(R.string.plan_dialog_title, mealName, date.format(dayFormatter)))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.recipe_type_main), style = MaterialTheme.typography.bodySmall)
                SelectDropdown(
                    selected = main,
                    options = mainOptions,
                    optionText = { it?.name ?: stringResource(R.string.plan_nothing) },
                    onSelect = { mainId = it?.id }
                )

                if (main != null && !main.includesSide) {
                    Text(stringResource(R.string.recipe_type_side), style = MaterialTheme.typography.bodySmall)
                    SelectDropdown(
                        selected = side,
                        options = sideOptions,
                        optionText = {
                            when {
                                it == null -> stringResource(R.string.plan_no_side)
                                it.id in suggestedIds -> "★ ${it.name}"
                                else -> it.name
                            }
                        },
                        onSelect = { sideId = it?.id }
                    )
                    // Das Häkchen braucht es nur, wenn es überhaupt Vorschläge gibt
                    if(suggestedIds.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = showAllSides, onCheckedChange = { showAllSides = it })
                            Text(stringResource(R.string.plan_more_sides))
                        }
                    }
                }

                if (main != null && !main.includesSauce) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = withSauce, onCheckedChange = { withSauce = it })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.plan_with_sauce))
                    }
                }

                if (main != null) {
                    PersonsStepper(persons = persons, onChange = { persons = it }, label = stringResource(R.string.plan_persons))
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.plan_note)) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(persons, mainId, sideId, withSauce, note) },
                enabled = canSave
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            Row {
                if (existing != null) {
                    TextButton(onClick = onClear) { Text(stringResource(R.string.action_clear)) }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        }
    )
}