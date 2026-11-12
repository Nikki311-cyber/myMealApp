package de.nikki.mymealapp.ui.shopping

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nikki.mymealapp.data.AppDatabase
import de.nikki.mymealapp.data.SettingsRepository
import de.nikki.mymealapp.domain.ShoppingCalculator
import de.nikki.mymealapp.domain.WeekShopping
import de.nikki.mymealapp.domain.planningWeekStart
import de.nikki.mymealapp.ui.WeekNavigator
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

    private val week = WeekNavigator(SettingsRepository(application).settings, viewModelScope)
    val weekStart: StateFlow<LocalDate> = week.weekStart

    private val entries = weekStart.flatMapLatest { start ->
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

    fun previousWeek() = week.previous()

    fun nextWeek() = week.next()
    fun currentWeek() = week.current()
}