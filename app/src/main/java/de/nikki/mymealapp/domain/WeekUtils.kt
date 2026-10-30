package de.nikki.mymealapp.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// Der Montag der Woche, in der "date" liegt
fun mondayOf(date: LocalDate): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

// Die Woche, die man gerade planen bzw. einkaufen will:
// sonntags ist das schon die kommende Woche
fun planningWeekStart(today: LocalDate = LocalDate.now()): LocalDate =
    if (today.dayOfWeek == DayOfWeek.SUNDAY) mondayOf(today).plusWeeks(1)
    else mondayOf(today)