package de.nikki.mymealapp.reminders

import androidx.annotation.StringRes
import de.nikki.mymealapp.R
import java.time.DayOfWeek
import java.time.LocalTime

enum class ReminderType(
    val key: String,                // Speicher-Schlüssel, wird NIE übersetzt
    @StringRes val labelRes: Int,
    @StringRes val descriptionRes: Int,
    val defaultDay: DayOfWeek,
    val defaultTime: LocalTime,
    @StringRes val notificationTitleRes: Int,
    @StringRes val notificationTextRes: Int,
    val notificationId: Int
) {
    PLANNING(
        key = "planning",
        labelRes = R.string.reminder_planning_label,
        descriptionRes = R.string.reminder_planning_description,
        defaultDay = DayOfWeek.SUNDAY,
        defaultTime = LocalTime.of(18,0),
        notificationTitleRes = R.string.reminder_planning_title,
        notificationTextRes = R.string.reminder_planning_text,
        notificationId = 1
    ),
    SHOPPING(
        key = "shopping",
        labelRes = R.string.reminder_shopping_label,
        descriptionRes = R.string.reminder_shopping_description,
        defaultDay = DayOfWeek.MONDAY,
        defaultTime = LocalTime.of(15,0),
        notificationTitleRes = R.string.reminder_shopping_title,
        notificationTextRes = R.string.reminder_shopping_text,
        notificationId = 2
    )
}