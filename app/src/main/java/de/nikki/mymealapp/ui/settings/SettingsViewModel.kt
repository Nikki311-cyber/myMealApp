package de.nikki.mymealapp.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import de.nikki.mymealapp.data.AppSettings
import de.nikki.mymealapp.data.ReminderSettings
import de.nikki.mymealapp.data.SettingsRepository
import de.nikki.mymealapp.reminders.Notifications
import de.nikki.mymealapp.reminders.ReminderScheduler
import de.nikki.mymealapp.reminders.ReminderType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)

    // null = Einstellungen werden noch geladen
    val settings: StateFlow<AppSettings?> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun updateReminder(type: ReminderType, reminder: ReminderSettings) {
        viewModelScope.launch {
            repository.updateReminder(type, reminder)
            // Neue Einstellung -> sofort neu planen
            ReminderScheduler.schedule(getApplication(), type, reminder)
        }
    }

    fun sendTestNotification(type: ReminderType) {
        Notifications.show(getApplication(), type)
    }
}