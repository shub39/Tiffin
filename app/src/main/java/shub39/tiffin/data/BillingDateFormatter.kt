package shub39.tiffin.data

/**
 * Convenience wrapper so Compose screens and the ViewModel can format plan start dates
 * without repeating the default time zone and locale.
 */
object BillingDateFormatter {
    fun format(epochMillis: Long): String = formatPlanStartDate(epochMillis)
}
