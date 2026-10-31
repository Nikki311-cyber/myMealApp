package de.nikki.mymealapp.reminders

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import de.nikki.mymealapp.data.ReminderSettings
import de.nikki.mymealapp.data.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

// Der nächste Zeitpunkt "Wochentag + Uhrzeit", der nach "now" liegt
fun nextOccurrence(now: LocalDateTime, day: DayOfWeek, time: LocalTime): LocalDateTime {
    val candidate = now.toLocalDate()
        .with(TemporalAdjusters.nextOrSame(day))
        .atTime(time)
    // Heute ist der richtige Tag, aber die Uhrzeit ist schon vorbei? Dann nächste Woche.
    return if (candidate.isAfter(now)) candidate else candidate.plusWeeks(1)
}

object ReminderScheduler {
    private fun workName(type: ReminderType) = "reminder_${type.key}"

    fun schedule(context: Context, type: ReminderType, settings: ReminderSettings) {
        val workManager = WorkManager.getInstance(context)

        if (!settings.enabled) {
            workManager.cancelUniqueWork(workName(type))
            return
        }

        val next = nextOccurrence(LocalDateTime.now(), settings.day, settings.time)
        // Über die Zeitzone gerechnet, damit Sommer-/Winterzeit stimmt
        val delay = Duration.between(ZonedDateTime.now(), next.atZone(ZoneId.systemDefault()))

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay)
            .setInputData(workDataOf(ReminderWorker.KEY_TYPE to type.name))
            .build()

        // Eine bereits geplante Erinnerung dieser Art wird ersetzt
        workManager.enqueueUniqueWork(workName(type), ExistingWorkPolicy.REPLACE, request)
    }

    // Beide Erinnerungen anhand der gespeicherten Einstellungen (neu) planen
    suspend fun scheduleAll(context: Context) {
        val settings = SettingsRepository(context).settings.first()
        ReminderType.entries.forEach { type ->
            schedule(context, type, settings.forType(type))
        }
    }
}