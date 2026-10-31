package de.nikki.mymealapp.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import de.nikki.mymealapp.data.SettingsRepository
import kotlinx.coroutines.flow.first

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE)
            ?.let { name -> ReminderType.entries.firstOrNull { it.name == name } }
            ?: return Result.failure()

        val settings = SettingsRepository(applicationContext).settings.first().forType(type)

        if (settings.enabled) {
            Notifications.show(applicationContext, type)
            // Und gleich für nächste Woche wieder einplanen
            ReminderScheduler.schedule(applicationContext, type, settings)
        }
        return Result.success()
    }

    companion object {
        const val KEY_TYPE = "type"
    }
}