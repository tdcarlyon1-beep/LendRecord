package com.carlyonapps.lendrecord.feature.records

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

/**
 * Regression coverage for the Material3 DatePickerDialog UTC-vs-local-midnight
 * gotcha documented in DateField.kt and IMPLEMENTATION_STATUS.md:
 * DatePickerState.selectedDateMillis is always UTC midnight of the chosen
 * day, independent of device timezone, while the rest of the app treats a
 * stored date Long as local-timezone wall-clock time. Without the two
 * conversion helpers tested here, a date picked or displayed during British
 * Summer Time (UTC+1) — or any other non-zero-offset timezone — can shift by
 * a calendar day.
 */
class DateFieldTimezoneTest {

    private lateinit var originalDefault: TimeZone

    @Before
    fun saveDefaultTimeZone() {
        originalDefault = TimeZone.getDefault()
    }

    @After
    fun restoreDefaultTimeZone() {
        // Changing the JVM-wide default timezone is global, process-wide
        // state — leaving it changed would make this test order-dependent
        // and could break unrelated tests run in the same JVM afterwards.
        TimeZone.setDefault(originalDefault)
    }

    /** Local midnight (00:00) of the given calendar day, in whatever the
     *  current default timezone is — mirrors how the rest of the app treats
     *  a stored date Long (see DateField.kt's class doc). */
    private fun localMidnight(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply { clear(); set(year, month, day) }.timeInMillis

    private fun dayFieldsIn(millis: Long, zone: TimeZone): Triple<Int, Int, Int> =
        Calendar.getInstance(zone).apply { timeInMillis = millis }
            .let { Triple(it.get(Calendar.YEAR), it.get(Calendar.MONTH), it.get(Calendar.DAY_OF_MONTH)) }

    @Test
    fun `round-trips a British Summer Time date (UTC+1) back to exactly the same local midnight`() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/London"))
        val original = localMidnight(2026, Calendar.JULY, 15) // firmly inside BST

        val utcMidnight = localMillisToUtcMidnight(original)
        val roundTripped = utcMidnightToLocalMidnight(utcMidnight)

        assertEquals(original, roundTripped)
    }

    @Test
    fun `round-trips a GMT-era date (UTC+0) back to exactly the same local midnight`() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/London"))
        val original = localMidnight(2026, Calendar.JANUARY, 15) // GMT, no offset

        val utcMidnight = localMillisToUtcMidnight(original)
        val roundTripped = utcMidnightToLocalMidnight(utcMidnight)

        assertEquals(original, roundTripped)
    }

    @Test
    fun `round-trips correctly in a negative-offset timezone too`() {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
        val original = localMidnight(2026, Calendar.JULY, 15)

        val utcMidnight = localMillisToUtcMidnight(original)
        val roundTripped = utcMidnightToLocalMidnight(utcMidnight)

        assertEquals(original, roundTripped)
    }

    @Test
    fun `the intermediate UTC value represents the same calendar day as the local date, for a positive offset`() {
        // This is the actual bug these two functions exist to prevent:
        // without the conversion, a positive-offset timezone like BST would
        // see local midnight of day D turn naively into a UTC instant that
        // falls on day D-1, which a picker reading it back as UTC midnight
        // would then show as the wrong day.
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/London"))
        val localMidnightJuly15 = localMidnight(2026, Calendar.JULY, 15)

        val utcMidnight = localMillisToUtcMidnight(localMidnightJuly15)

        assertEquals(
            dayFieldsIn(localMidnightJuly15, TimeZone.getTimeZone("Europe/London")),
            dayFieldsIn(utcMidnight, TimeZone.getTimeZone("UTC")),
        )
    }
}
