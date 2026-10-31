package de.nikki.mymealapp

import de.nikki.mymealapp.reminders.nextOccurrence
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

class NextOccurrenceTest {

    // Samstag, 31.10.2026, 21:00
    private val saturdayEvening = LocalDateTime.of(2026, 10, 31, 21, 0)

    @Test
    fun naechsterSonntagWirdGefunden() {
        val next = nextOccurrence(saturdayEvening, DayOfWeek.SUNDAY, LocalTime.of(18, 0))
        assertEquals(LocalDateTime.of(2026, 11, 1, 18, 0), next)
    }

    @Test
    fun heuteSpaeterNochAmSelbenTag() {
        val next = nextOccurrence(saturdayEvening, DayOfWeek.SATURDAY, LocalTime.of(22, 0))
        assertEquals(LocalDateTime.of(2026, 10, 31, 22, 0), next)
    }

    @Test
    fun heuteSchonVorbeiAlsoNaechsteWoche() {
        val next = nextOccurrence(saturdayEvening, DayOfWeek.SATURDAY, LocalTime.of(12, 0))
        assertEquals(LocalDateTime.of(2026, 11, 7, 12, 0), next)
    }
}