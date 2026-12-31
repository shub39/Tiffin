package shub39.tiffin

import android.util.Log

interface Analytics {
    fun track(event: String, properties: Map<String, String> = emptyMap())
}

object AnalyticsEvents {
    const val DETAIL_VIEWED = "detail_viewed"
    const val PAYWALL_VIEWED = "paywall_viewed"
    const val PAYWALL_PURCHASE = "paywall_purchase"
    const val PAYWALL_CLOSE = "paywall_close"
}

class LogcatAnalytics(
    private val tag: String = "TiffinAnalytics",
) : Analytics {
    override fun track(event: String, properties: Map<String, String>) {
        val payload = if (properties.isEmpty()) {
            event
        } else {
            properties.entries.joinToString(prefix = "$event { ", postfix = " }") { (key, value) ->
                "$key=$value"
            }
        }
        Log.d(tag, payload)
    }
}
