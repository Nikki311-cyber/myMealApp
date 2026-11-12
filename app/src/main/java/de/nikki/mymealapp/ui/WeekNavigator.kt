package de.nikki.mymealapp.ui

import de.nikki.mymealapp.data.AppSettings
import de.nikki.mymealapp.domain.planningWeekStart
import de.nikki.mymealapp.reminders.ReminderType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

// Welche Woche gerade angezeigt wird, gemeinsam genutzt von Plan und Einkauf.
// Gemerkt wird nur der Abstand zur aktuellen Woche: 0 = aktuell, -1 = vorherige, +1 = nächste.
class WeekNavigator(settings: Flow<AppSettings>, scope: CoroutineScope) {
    private val offset = MutableStateFlow(0L)

    val weekStart: StateFlow<LocalDate> = combine(
        settings.map { it.shopping.day }.distinctUntilChanged(),
        offset
    ) { shoppingDay, weeks ->
        planningWeekStart(shoppingDay).plusWeeks(weeks)
    }.stateIn(
        scope,
        SharingStarted.Eagerly,
        // Bis die Einstellungen geladen sind (dauert Millisekunden): Standard-Einkaufstag
        planningWeekStart(ReminderType.SHOPPING.defaultDay)
    )

    fun previous() { offset.value -= 1 }
    fun next() { offset.value += 1 }
    fun current() { offset.value = 0 }
}