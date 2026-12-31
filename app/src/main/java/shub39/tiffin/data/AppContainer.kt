package shub39.tiffin.data

import android.content.Context
import shub39.tiffin.Analytics
import shub39.tiffin.LogcatAnalytics

interface AppContainer {
    val kitchenRepository: KitchenRepository
    val subscriptionRepository: SubscriptionRepository
    val clock: Clock
    val analytics: Analytics
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val appContext = context.applicationContext

    override val kitchenRepository: KitchenRepository by lazy { AssetKitchenRepository(appContext) }

    override val subscriptionRepository: SubscriptionRepository by lazy {
        DataStoreSubscriptionRepository(appContext)
    }

    override val clock: Clock = WallClock

    override val analytics: Analytics = LogcatAnalytics()
}
