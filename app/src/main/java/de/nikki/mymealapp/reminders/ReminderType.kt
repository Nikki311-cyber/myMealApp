package de.nikki.mymealapp.reminders

import java.time.DayOfWeek
import java.time.LocalTime

enum class ReminderType(
    val key: String,
    val label: String,
    val description: String,
    val defaultDay: DayOfWeek,
    val defaultTime: LocalTime,
    val notificationTitle: String,
    val notificationText: String,
    val notificationId: Int
) {
    PLANNING(
        key = "planning",
        label = "Wochenplan",
        description = "Erinnert dich daran, die nächste Woche zu planen.",
        defaultDay = DayOfWeek.SUNDAY,
        defaultTime = LocalTime.of(18,0),
        notificationTitle = "Zeit deine Essenswoche zu planen.",
        notificationText = "Was gibt's nächste Woche? Plane jetzt deine Mahlzeiten.",
        notificationId = 1
    ),
    SHOPPING(
        key = "shopping",
        label = "Einkauf",
        description = "Erinnert dich an deinen Einkaufstag. Mit diesem Tag beginnt auch deine Planungswoche",
        defaultDay = DayOfWeek.MONDAY,
        defaultTime = LocalTime.of(15,0),
        notificationTitle = "Heute ist Einkaufstag.",
        notificationText = "Deine Einkaufsliste für diese Woche wartet in der App.",
        notificationId = 2
    )
}