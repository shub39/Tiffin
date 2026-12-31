package shub39.tiffin.data.model

object TrialPricing {
    const val TRIAL_PRICE_INR = 1
    const val MONTHLY_PRICE_INR = 249
    const val TRIAL_DURATION_MILLIS = 24L * 60L * 60L * 1000L

    fun planStartFor(trialStartedAt: Long): Long = trialStartedAt + TRIAL_DURATION_MILLIS
}

sealed interface SubscriptionStatus {
    val isPaid: Boolean get() = this !is Free
    val planStartsAt: Long? get() = null

    data object Free : SubscriptionStatus

    data class Trial(
        val startsAt: Long,
        override val planStartsAt: Long,
    ) : SubscriptionStatus

    data class Active(
        override val planStartsAt: Long,
    ) : SubscriptionStatus
}

fun subscriptionStatusAt(trialStartedAt: Long?, now: Long): SubscriptionStatus = when {
    trialStartedAt == null -> SubscriptionStatus.Free
    now < TrialPricing.planStartFor(trialStartedAt) -> SubscriptionStatus.Trial(
        startsAt = trialStartedAt,
        planStartsAt = TrialPricing.planStartFor(trialStartedAt),
    )
    else -> SubscriptionStatus.Active(
        planStartsAt = TrialPricing.planStartFor(trialStartedAt),
    )
}
