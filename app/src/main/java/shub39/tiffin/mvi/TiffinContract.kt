package shub39.tiffin.mvi

import shub39.tiffin.data.model.Kitchen
import shub39.tiffin.data.model.KitchenFilter
import shub39.tiffin.data.model.SubscriptionStatus
import shub39.tiffin.data.model.TrialPricing
import shub39.tiffin.data.model.applyFilter

sealed interface TiffinIntent {
    data class OpenKitchen(val kitchenId: String) : TiffinIntent
    data object NavigateBack : TiffinIntent
    data class SetFilter(val filter: KitchenFilter) : TiffinIntent
    data object RequestSubscribe : TiffinIntent
    data object StartTrial : TiffinIntent
    data object FinishPaywall : TiffinIntent
    data object DismissPaywall : TiffinIntent
    data object RefreshNow : TiffinIntent
}

enum class PaywallSource(val analyticsValue: String) {
    FirstLaunch("first_launch"),
    SubscribeButton("subscribe_button"),
}

sealed interface PaywallPhase {
    data object Offer : PaywallPhase
    data object Processing : PaywallPhase
    data class Completed(val planStartsAt: Long) : PaywallPhase
}

data class TiffinUiState(
    val isLoading: Boolean = true,
    val kitchens: List<Kitchen> = emptyList(),
    val filter: KitchenFilter = KitchenFilter.All,
    val trialStartedAt: Long? = null,
    val subscription: SubscriptionStatus = SubscriptionStatus.Free,
    val paywallOpenedAt: Long? = null,
    val isProcessingPurchase: Boolean = false,
    val now: Long = 0L,
) {
    val visibleKitchens: List<Kitchen> get() = kitchens.applyFilter(filter)

    fun kitchenById(id: String): Kitchen? = kitchens.firstOrNull { it.id == id }

    /** Named date shown to the user before the trial is bought (paywall offer). */
    val paywallPlanStartsAt: Long
        get() = subscription.planStartsAt
            ?: ((paywallOpenedAt ?: now) + TrialPricing.TRIAL_DURATION_MILLIS)

    val paywallPhase: PaywallPhase
        get() = when {
            subscription.isPaid -> PaywallPhase.Completed(
                planStartsAt = subscription.planStartsAt ?: paywallPlanStartsAt,
            )
            isProcessingPurchase -> PaywallPhase.Processing
            else -> PaywallPhase.Offer
        }
}
