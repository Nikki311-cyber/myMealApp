package de.nikki.mymealapp.ui.shopping

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.domain.ShoppingCalculator
import de.nikki.mymealapp.domain.WeekShopping
import de.nikki.mymealapp.domain.planningWeekStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)

    private val _weekStart = MutableStateFlow(planningWeekStart())
    val weekStart: StateFlow<LocalDate> = _weekStart.asStateFlow()

    private val entries = _weekStart.flatMapLatest { start ->
        db.mealPlanDao().getForRange(start, start.plusDays(6))
    }

    // Ändert sich Plan, Rezept oder Zutat, wird automatisch neu gerechnet
    val shopping: StateFlow<WeekShopping> = combine(
        entries,
        db.ingredientDao().getAllDetails(),
        db.recipeDao().getAll()
    ) { entries, ingredients, recipes ->
        ShoppingCalculator.calculate(entries, ingredients, recipes)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WeekShopping.EMPTY)

    fun previousWeek() {
        _weekStart.value = _weekStart.value.minusWeeks(1)
    }

    fun nextWeek() {
        _weekStart.value = _weekStart.value.plusWeeks(1)
    }

    fun currentWeek() {
        _weekStart.value = planningWeekStart()
    }
}