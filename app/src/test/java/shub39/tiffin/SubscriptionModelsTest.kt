package shub39.tiffin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import shub39.tiffin.data.model.SubscriptionStatus
import shub39.tiffin.data.model.TrialPricing
import shub39.tiffin.data.model.subscriptionStatusAt

class SubscriptionModelsTest {

    private val day = TrialPricing.TRIAL_DURATION_MILLIS
    private val trialStart = 1_700_000_000_000L

    @Test
    fun `pricing constants match the offer`() {
        assertEquals(1, TrialPricing.TRIAL_PRICE_INR)
        assertEquals(249, TrialPricing.MONTHLY_PRICE_INR)
        assertEquals(24L * 60L * 60L * 1000L, day)
    }

    @Test
    fun `no trial means free and unpaid`() {
        val status = subscriptionStatusAt(null, trialStart)
        assertEquals(SubscriptionStatus.Free, status)
        assertFalse(status.isPaid)
    }

    @Test
    fun `trial starts paid with the plan 24 hours later`() {
        val status = subscriptionStatusAt(trialStart, trialStart)
        assertEquals(
            SubscriptionStatus.Trial(startsAt = trialStart, planStartsAt = trialStart + day),
            status,
        )
        assertTrue(status.isPaid)
    }

    @Test
    fun `one millisecond before 24 hours is still a trial`() {
        val status = subscriptionStatusAt(trialStart, trialStart + day - 1)
        assertTrue(status is SubscriptionStatus.Trial)
        assertEquals(trialStart + day, status.planStartsAt)
    }

    @Test
    fun `exactly 24 hours later the plan activates on its own`() {
        val status = subscriptionStatusAt(trialStart, trialStart + day)
        assertEquals(SubscriptionStatus.Active(planStartsAt = trialStart + day), status)
        assertTrue(status.isPaid)
    }

    @Test
    fun `far past 24 hours stays active`() {
        val status = subscriptionStatusAt(trialStart, trialStart + 30 * day)
        assertEquals(SubscriptionStatus.Active(planStartsAt = trialStart + day), status)
    }
}
