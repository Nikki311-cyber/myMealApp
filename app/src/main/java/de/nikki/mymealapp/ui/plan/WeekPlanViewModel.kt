package de.nikki.mymealapp.ui.plan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.data.model.MealPlanEntry
import de.nikki.mymealapp.data.model.MealType
import de.nikki.mymealapp.data.model.Recipe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// Ein geplanter Platz samt den dazugehörigen Rezepten
data class PlannedMeal(
    val entry: MealPlanEntry,
    val main: Recipe?,
    val side: Recipe?
)

// Ein Tag mit seinen zwei Plätzen (null = nichts geplant)
data class DayPlan(
    val date: LocalDate,
    val lunch: PlannedMeal?,
    val dinner: PlannedMeal?
)

// Der Montag der Woche, in der "date" liegt
fun mondayOf(date: LocalDate): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

@OptIn(ExperimentalCoroutinesApi::class)
class WeekPlanViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val mealPlanDao = db.mealPlanDao()

    // Welche Woche wird gerade angezeigt?
    private val _weekStart = MutableStateFlow(mondayOf(LocalDate.now()))
    val weekStart: StateFlow<LocalDate> = _weekStart.asStateFlow()

    val recipes: StateFlow<List<Recipe>> = db.recipeDao().getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Wechselt die Woche, wird automatisch die neue Woche aus der Datenbank geladen
    private val entries = _weekStart.flatMapLatest { start ->
        mealPlanDao.getForRange(start, start.plusDays(6))
    }

    // Woche + Einträge + Rezepte zusammengesetzt zu 7 fertigen Tagen
    val days: StateFlow<List<DayPlan>> = combine(_weekStart, entries, recipes) { start, entries, recipes ->
        val recipesById = recipes.associateBy { it.id }

        fun mealFor(date: LocalDate, type: MealType): PlannedMeal? =
            entries.firstOrNull { it.date == date && it.mealType == type }
                // Weder Gericht noch Notiz? Dann gilt der Platz als frei
                ?.takeIf { it.mainRecipeId != null || it.note != null }
                ?.let { entry ->
                PlannedMeal(
                    entry = entry,
                    main = entry.mainRecipeId?.let { recipesById[it] },
                    side = entry.sideRecipeId?.let { recipesById[it] }
                )
            }

        (0L..6L).map { offset ->
            val date = start.plusDays(offset)
            DayPlan(
                date = date,
                lunch = mealFor(date, MealType.LUNCH),
                dinner = mealFor(date, MealType.DINNER)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val suggestions: StateFlow<Map<Long, Set<Long>>> = db.sideSuggestionDao().getAll()
        .map { list ->
            list.groupBy({ it.mainRecipeId }, { it.sideRecipeId })
                .mapValues { it.value.toSet() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun previousWeek() {
        _weekStart.value = _weekStart.value.minusWeeks(1)
    }

    fun nextWeek() {
        _weekStart.value = _weekStart.value.plusWeeks(1)
    }

    fun currentWeek() {
        _weekStart.value = mondayOf(LocalDate.now())
    }

    fun saveMeal(
        date: LocalDate,
        mealType: MealType,
        persons: Int,
        mainRecipeId: Long?,
        sideRecipeId: Long?,
        withSauce: Boolean,
        note: String
    ) {
        val main = recipes.value.firstOrNull { it.id == mainRecipeId }
        viewModelScope.launch {
            mealPlanDao.save(
                MealPlanEntry(
                    date = date,
                    mealType = mealType,
                    persons = persons,
                    mainRecipeId = mainRecipeId,
                    // Bringt das Hauptgericht Beilage oder Soße mit, wird das ignoriert
                    sideRecipeId = if (main == null || main.includesSide) null else sideRecipeId,
                    withSauce = main != null && !main.includesSauce && withSauce,
                    note = note.trim().ifBlank { null }
                )
            )
        }
    }

    fun clearMeal(date: LocalDate, mealType: MealType) {
        viewModelScope.launch {
            mealPlanDao.clear(date, mealType)
        }
    }
}