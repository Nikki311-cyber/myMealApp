package de.nikki.mymealapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import de.nikki.mymealapp.domain.WeekShopping
import de.nikki.mymealapp.reminders.ReminderType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalTime

// Genau EIN DataStore für die ganze App
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class ReminderSettings(
    val enabled: Boolean,
    val day: DayOfWeek,
    val time: LocalTime
)

data class AppSettings(
    val planning: ReminderSettings,
    val shopping: ReminderSettings
) {
    fun forType(type: ReminderType): ReminderSettings = when (type) {
        ReminderType.PLANNING -> planning
        ReminderType.SHOPPING -> shopping
    }
}

class SettingsRepository(private val context: Context) {
    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            planning = readReminder(prefs, ReminderType.PLANNING),
            shopping = readReminder(prefs, ReminderType.SHOPPING)
        )
    }

    suspend fun updateReminder(type: ReminderType, reminder: ReminderSettings) {
        context.dataStore.edit { prefs ->
            prefs[enabledKey(type)] = reminder.enabled
            prefs[dayKey(type)] = reminder.day.name        // z.B. "SUNDAY"
            prefs[timeKey(type)] = reminder.time.toString() // z.B. "18:00"
        }
    }

    // Noch nichts gespeichert? Dann gelten die Standardwerte aus ReminderType
    private fun readReminder(prefs: Preferences, type: ReminderType) = ReminderSettings(
        enabled = prefs[enabledKey(type)] ?: true,
        day = prefs[dayKey(type)]?.let { DayOfWeek.valueOf(it) } ?: type.defaultDay,
        time = prefs[timeKey(type)]?.let { LocalTime.parse(it) } ?: type.defaultTime,
    )

    private fun enabledKey(type: ReminderType) = booleanPreferencesKey("${type.key}_enabled")
    private fun dayKey(type: ReminderType) = stringPreferencesKey("${type.key}_day")
    private fun timeKey(type: ReminderType) = stringPreferencesKey("${type.key}_time")
}