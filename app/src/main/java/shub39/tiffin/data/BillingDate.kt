package shub39.tiffin.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val PLAN_START_PATTERN = "EEEE, d MMMM 'at' h:mm a"
private val MERIDIEM = Regex("(?i)\\b(am|pm)\\b")

/**
 * Formats the moment the ₹249/month plan starts, e.g. "Wednesday, 4 June at 7:45 PM".
 * Uses java.text (not java.time) so it works on minSdk 24 without desugaring.
 */
fun formatPlanStartDate(
    epochMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    val formatter = SimpleDateFormat(PLAN_START_PATTERN, locale)
    formatter.timeZone = timeZone
    val formatted = formatter.format(Date(epochMillis))
    return MERIDIEM.replace(formatted) { it.value.uppercase(Locale.US) }
}
