package de.nikki.mymealapp

import de.nikki.mymealapp.domain.planningWeekStart
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class WeekUtilsTest {
    private fun date(day: Int) = LocalDate.of(2026, 11, day)    // November 2026, der 9. ist ein Montag

    @Test
    fun montagsEinkaeufer_unterDerWoche_aktuelleWoche() {
        // Donnerstag 12.11. -> Woche ab Montag 09.11.
        assertEquals(date(9), planningWeekStart(DayOfWeek.MONDAY, today = date(12)))
    }

    @Test
    fun montagsEinkaeufer_amSonntag_schonNaechsteWoche() {
        // Sonntag 15.11. -> Woche ab Montag 16.11.
        assertEquals(date(16), planningWeekStart(DayOfWeek.MONDAY, today = date(15)))
    }

    @Test
    fun donnerstagsEinkaeufer_amEinkaufstag_wocheBeginntHeute() {
        assertEquals(date(12), planningWeekStart(DayOfWeek.THURSDAY, today = date(12)))
    }

    @Test
    fun donnerstagsEinkaeufer_amMontag_wocheBegannLetztenDonnerstag() {
        // Montag 09.11. -> Woche ab Donnerstag 05.11.
        assertEquals(date(5), planningWeekStart(DayOfWeek.THURSDAY, today = date(9)))
    }

    @Test
    fun donnerstagsEinkaeufer_amMittwoch_schonNaechsteWoche() {
        // Mittwoch 11.11. ist der Tag vor dem Einkauf -> Woche ab Donnerstag 12.11.
        assertEquals(date(12), planningWeekStart(DayOfWeek.THURSDAY, today = date(11)))
    }
}