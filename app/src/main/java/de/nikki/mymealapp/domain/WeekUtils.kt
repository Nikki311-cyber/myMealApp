package de.nikki.mymealapp.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// Beginn der Woche, in der "date" liegt, wenn die Woche am "firstDay" beginnt.
// Beispiel: firstDay = Donnerstag, date = Montag 09.11. -> Donnerstag 05.11.
fun weekStartOf(date: LocalDate, firstDay: DayOfWeek): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(firstDay))

// Die Woche, die man gerade planen bzw. einkaufen will. Sie beginnt am Einkaufstag.
// Am Tag VOR dem Einkaufstag ist das schon die kommende Woche (=Planungstag).
fun planningWeekStart(shoppingDay: DayOfWeek, today: LocalDate = LocalDate.now()): LocalDate {
    val start = weekStartOf(today, shoppingDay)
    return if (today.dayOfWeek == shoppingDay.minus(1)) start.plusWeeks(1) else start
}