package shub39.tiffin

import org.junit.Assert.assertEquals
import org.junit.Test
import shub39.tiffin.data.formatPlanStartDate
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class BillingDateTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun epochUtc(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }.timeInMillis

    private fun format(epochMillis: Long): String =
        formatPlanStartDate(epochMillis, utc, Locale.US).replace('\u202F', ' ')

    @Test
    fun `named date spells out weekday, day, month and time`() {
        val wednesday = epochUtc(2025, 6, 4, 19, 45)
        assertEquals("Wednesday, 4 June at 7:45 PM", format(wednesday))
    }

    @Test
    fun `paywall date 24 hours later is the next named day`() {
        val wednesday = epochUtc(2025, 6, 4, 19, 45)
        val planStart = wednesday + 24L * 60L * 60L * 1000L
        assertEquals("Thursday, 5 June at 7:45 PM", format(planStart))
    }

    @Test
    fun `midday times are formatted with am and pm correctly`() {
        val morning = epochUtc(2025, 1, 15, 9, 5)
        assertEquals("Wednesday, 15 January at 9:05 AM", format(morning))
    }
}
