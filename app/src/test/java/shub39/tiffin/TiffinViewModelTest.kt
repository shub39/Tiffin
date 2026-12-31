package shub39.tiffin

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import shub39.tiffin.data.Clock
import shub39.tiffin.data.KitchenRepository
import shub39.tiffin.data.SubscriptionRepository
import shub39.tiffin.data.model.DailyMenu
import shub39.tiffin.data.model.Kitchen
import shub39.tiffin.data.model.KitchenFilter
import shub39.tiffin.data.model.SubscriptionStatus
import shub39.tiffin.data.model.TrialPricing
import shub39.tiffin.mvi.PaywallPhase
import shub39.tiffin.mvi.TiffinIntent
import shub39.tiffin.mvi.TiffinViewModel
import shub39.tiffin.ui.navigation.Route

@OptIn(ExperimentalCoroutinesApi::class)
class TiffinViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val day = TrialPricing.TRIAL_DURATION_MILLIS
    private val baseTime = 1_780_000_000_000L

    private val kitchens = listOf(
        Kitchen(
            id = "aai-kitchen",
            name = "Aai's Kitchen",
            cuisine = "Maharashtrian",
            pricePerTiffin = 120,
            isVeg = true,
            rating = 4.8,
            description = "Homestyle Maharashtrian thali.",
            deliverySlots = listOf("12:30 PM – 1:30 PM"),
            weeklyMenu = listOf(DailyMenu("Monday", listOf("Poli", "Pithla"))),
        ),
        Kitchen(
            id = "biryani-begum",
            name = "Biryani Begum",
            cuisine = "Hyderabadi",
            pricePerTiffin = 180,
            isVeg = false,
            rating = 4.5,
            description = "Dum biryani.",
            deliverySlots = listOf("7:00 PM – 9:00 PM"),
            weeklyMenu = listOf(DailyMenu("Monday", listOf("Chicken Dum Biryani"))),
        ),
    )

    private lateinit var kitchenRepository: FakeKitchenRepository
    private lateinit var subscriptionRepository: FakeSubscriptionRepository
    private lateinit var clock: FakeClock
    private lateinit var analytics: RecordingAnalytics

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        kitchenRepository = FakeKitchenRepository(kitchens)
        subscriptionRepository = FakeSubscriptionRepository()
        clock = FakeClock(baseTime)
        analytics = RecordingAnalytics()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.createViewModel(
        handle: SavedStateHandle = SavedStateHandle(),
    ): TiffinViewModel {
        val viewModel = TiffinViewModel(
            savedStateHandle = handle,
            kitchenRepository = kitchenRepository,
            subscriptionRepository = subscriptionRepository,
            clock = clock,
            analytics = analytics,
        )
        runCurrent()
        return viewModel
    }

    @Test
    fun `first and second launches stay on home`() = runTest(dispatcher) {
        val first = createViewModel()
        assertEquals(listOf<Route>(Route.Home), first.navBackStack.toList())
        assertFalse(first.uiState.value.isLoading)
        assertEquals(2, first.uiState.value.kitchens.size)

        val second = createViewModel()
        assertEquals(listOf<Route>(Route.Home), second.navBackStack.toList())
        assertEquals(2, subscriptionRepository.incrementCalls)
    }

    @Test
    fun `third launch opens the paywall over home`() = runTest(dispatcher) {
        subscriptionRepository.launchCountState.value = 2

        val viewModel = createViewModel()

        assertEquals(listOf(Route.Home, Route.Paywall), viewModel.navBackStack.toList())
        assertEquals(3, subscriptionRepository.launchCount.first())
        val openedAt = viewModel.uiState.value.paywallOpenedAt
        assertNotNull(openedAt)
        assertEquals(openedAt!! + day, viewModel.uiState.value.paywallPlanStartsAt)
        assertEquals(PaywallPhase.Offer, viewModel.uiState.value.paywallPhase)
    }

    @Test
    fun `fourth launch does not auto open the paywall`() = runTest(dispatcher) {
        subscriptionRepository.launchCountState.value = 3

        val viewModel = createViewModel()

        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())
        assertNull(viewModel.uiState.value.paywallOpenedAt)
    }

    @Test
    fun `third launch when already paid does not open the paywall`() = runTest(dispatcher) {
        subscriptionRepository.launchCountState.value = 2
        subscriptionRepository.trialState.value = baseTime - 1_000L

        val viewModel = createViewModel()

        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())
        assertTrue(viewModel.uiState.value.subscription is SubscriptionStatus.Trial)
    }

    @Test
    fun `subscribe tap pushes paywall over detail and dismiss returns to detail`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.onIntent(TiffinIntent.OpenKitchen("aai-kitchen"))
        assertEquals(
            listOf(Route.Home, Route.Detail("aai-kitchen")),
            viewModel.navBackStack.toList(),
        )

        viewModel.onIntent(TiffinIntent.RequestSubscribe)
        assertEquals(
            listOf(Route.Home, Route.Detail("aai-kitchen"), Route.Paywall),
            viewModel.navBackStack.toList(),
        )
        val offerDate = viewModel.uiState.value.paywallPlanStartsAt
        assertEquals(baseTime + day, offerDate)

        viewModel.onIntent(TiffinIntent.DismissPaywall)
        assertEquals(
            listOf(Route.Home, Route.Detail("aai-kitchen")),
            viewModel.navBackStack.toList(),
        )
        assertNull(viewModel.uiState.value.paywallOpenedAt)
    }

    @Test
    fun `back never pops below home and unknown kitchens are ignored`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.onIntent(TiffinIntent.NavigateBack)
        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())

        viewModel.onIntent(TiffinIntent.OpenKitchen("missing-kitchen"))
        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())

        viewModel.onIntent(TiffinIntent.OpenKitchen("biryani-begum"))
        viewModel.onIntent(TiffinIntent.NavigateBack)
        viewModel.onIntent(TiffinIntent.NavigateBack)
        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())
    }

    @Test
    fun `payload is only shown while unpaid even after a subscribe tap`() = runTest(dispatcher) {
        subscriptionRepository.trialState.value = baseTime - 1_000L
        val viewModel = createViewModel()

        viewModel.onIntent(TiffinIntent.OpenKitchen("aai-kitchen"))
        viewModel.onIntent(TiffinIntent.RequestSubscribe)

        assertEquals(
            listOf(Route.Home, Route.Detail("aai-kitchen")),
            viewModel.navBackStack.toList(),
        )
    }

    @Test
    fun `start trial persists the purchase and completes the paywall`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onIntent(TiffinIntent.RequestSubscribe)

        viewModel.onIntent(TiffinIntent.StartTrial)
        assertEquals(PaywallPhase.Processing, viewModel.uiState.value.paywallPhase)
        runCurrent()

        clock.currentTimeMillis = baseTime + 700L
        advanceTimeBy(700L)
        runCurrent()

        val expectedTrialStart = baseTime + 700L
        assertEquals(expectedTrialStart, subscriptionRepository.trialState.value)
        assertEquals(
            PaywallPhase.Completed(planStartsAt = expectedTrialStart + day),
            viewModel.uiState.value.paywallPhase,
        )
        assertEquals(
            SubscriptionStatus.Trial(
                startsAt = expectedTrialStart,
                planStartsAt = expectedTrialStart + day,
            ),
            viewModel.uiState.value.subscription,
        )

        viewModel.onIntent(TiffinIntent.FinishPaywall)
        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())

        // A later third launch must not show the paywall again because the user is paid.
        subscriptionRepository.launchCountState.value = 2
        val nextLaunch = createViewModel()
        assertEquals(listOf<Route>(Route.Home), nextLaunch.navBackStack.toList())
    }

    @Test
    fun `dismissing the paywall cancels a processing purchase`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onIntent(TiffinIntent.RequestSubscribe)
        viewModel.onIntent(TiffinIntent.StartTrial)
        runCurrent()

        viewModel.onIntent(TiffinIntent.DismissPaywall)
        clock.currentTimeMillis = baseTime + 2_000L
        advanceTimeBy(2_000L)
        runCurrent()

        assertNull(subscriptionRepository.trialState.value)
        assertFalse(viewModel.uiState.value.isProcessingPurchase)
        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())
    }

    @Test
    fun `trial flips to active automatically 24 hours later`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onIntent(TiffinIntent.RequestSubscribe)
        viewModel.onIntent(TiffinIntent.StartTrial)
        runCurrent()
        val trialStartedAt = baseTime + 700L
        clock.currentTimeMillis = trialStartedAt
        advanceTimeBy(700L)
        runCurrent()

        clock.currentTimeMillis = trialStartedAt + day
        advanceTimeBy(day)
        runCurrent()

        assertEquals(
            SubscriptionStatus.Active(planStartsAt = trialStartedAt + day),
            viewModel.uiState.value.subscription,
        )
    }

    @Test
    fun `refresh after 24 hours makes the plan active`() = runTest(dispatcher) {
        subscriptionRepository.trialState.value = baseTime - day - 1L

        val viewModel = createViewModel()
        assertEquals(
            SubscriptionStatus.Active(planStartsAt = baseTime - 1L),
            viewModel.uiState.value.subscription,
        )

        clock.currentTimeMillis = baseTime + 5 * day
        viewModel.onIntent(TiffinIntent.RefreshNow)
        assertEquals(
            SubscriptionStatus.Active(planStartsAt = baseTime - 1L),
            viewModel.uiState.value.subscription,
        )
    }

    @Test
    fun `reopening during a trial shows the paid state on home`() = runTest(dispatcher) {
        subscriptionRepository.trialState.value = baseTime - 60_000L

        val viewModel = createViewModel()

        assertEquals(listOf<Route>(Route.Home), viewModel.navBackStack.toList())
        assertEquals(
            SubscriptionStatus.Trial(
                startsAt = baseTime - 60_000L,
                planStartsAt = baseTime - 60_000L + day,
            ),
            viewModel.uiState.value.subscription,
        )
    }

    @Test
    fun `process death restore keeps the route stack and does not double count the launch`() =
        runTest(dispatcher) {
            subscriptionRepository.launchCountState.value = 2
            val handle = SavedStateHandle()

            val first = createViewModel(handle)
            assertEquals(listOf(Route.Home, Route.Paywall), first.navBackStack.toList())
            assertEquals(1, subscriptionRepository.incrementCalls)

            // Same SavedStateHandle contents handed to a fresh ViewModel = process death restore.
            val restored = createViewModel(handle)
            assertEquals(listOf(Route.Home, Route.Paywall), restored.navBackStack.toList())
            assertEquals(1, subscriptionRepository.incrementCalls)
            assertEquals(3, subscriptionRepository.launchCount.first())
        }

    @Test
    fun `process death restore keeps detail screen and paywall offer date`() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = createViewModel(handle)
        first.onIntent(TiffinIntent.OpenKitchen("aai-kitchen"))
        first.onIntent(TiffinIntent.RequestSubscribe)
        val offerDate = first.uiState.value.paywallPlanStartsAt

        val restored = createViewModel(handle)

        assertEquals(
            listOf(Route.Home, Route.Detail("aai-kitchen"), Route.Paywall),
            restored.navBackStack.toList(),
        )
        assertEquals(offerDate, restored.uiState.value.paywallPlanStartsAt)
    }

    @Test
    fun `paywall date stays stable across other intents`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onIntent(TiffinIntent.RequestSubscribe)
        val firstDate = viewModel.uiState.value.paywallPlanStartsAt

        viewModel.onIntent(TiffinIntent.SetFilter(KitchenFilter.Veg))
        clock.currentTimeMillis = baseTime + 5_000L
        viewModel.onIntent(TiffinIntent.RefreshNow)

        assertEquals(firstDate, viewModel.uiState.value.paywallPlanStartsAt)
    }

    @Test
    fun `filters narrow the visible kitchens`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.onIntent(TiffinIntent.SetFilter(KitchenFilter.Veg))
        assertEquals(listOf("aai-kitchen"), viewModel.uiState.value.visibleKitchens.map { it.id })

        viewModel.onIntent(TiffinIntent.SetFilter(KitchenFilter.NonVeg))
        assertEquals(listOf("biryani-begum"), viewModel.uiState.value.visibleKitchens.map { it.id })

        viewModel.onIntent(TiffinIntent.SetFilter(KitchenFilter.TopRated))
        assertEquals(listOf("aai-kitchen"), viewModel.uiState.value.visibleKitchens.map { it.id })

        viewModel.onIntent(TiffinIntent.SetFilter(KitchenFilter.All))
        assertEquals(2, viewModel.uiState.value.visibleKitchens.size)
    }

    @Test
    fun `opening a detail screen tracks the kitchen id`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.onIntent(TiffinIntent.OpenKitchen("aai-kitchen"))
        // Already on detail: must not double count.
        viewModel.onIntent(TiffinIntent.OpenKitchen("aai-kitchen"))
        // Unknown kitchen: no navigation, no event.
        viewModel.onIntent(TiffinIntent.NavigateBack)
        viewModel.onIntent(TiffinIntent.OpenKitchen("missing-kitchen"))

        assertEquals(
            listOf(
                AnalyticsEvents.DETAIL_VIEWED to mapOf("kitchen_id" to "aai-kitchen"),
            ),
            analytics.events,
        )
    }

    @Test
    fun `third launch paywall tracks view and close with first launch source`() =
        runTest(dispatcher) {
            subscriptionRepository.launchCountState.value = 2

            val viewModel = createViewModel()
            assertEquals(
                listOf(
                    AnalyticsEvents.PAYWALL_VIEWED to mapOf("source" to "first_launch"),
                ),
                analytics.events,
            )

            viewModel.onIntent(TiffinIntent.DismissPaywall)
            assertEquals(
                listOf(
                    AnalyticsEvents.PAYWALL_VIEWED to mapOf("source" to "first_launch"),
                    AnalyticsEvents.PAYWALL_CLOSE to mapOf(
                        "source" to "first_launch",
                        "completed" to "false",
                    ),
                ),
                analytics.events,
            )
        }

    @Test
    fun `subscribe tap tracks paywall view purchase and close with subscribe source`() =
        runTest(dispatcher) {
            val viewModel = createViewModel()
            viewModel.onIntent(TiffinIntent.OpenKitchen("aai-kitchen"))
            viewModel.onIntent(TiffinIntent.RequestSubscribe)
            // Re-requesting while already on the paywall must not duplicate the view event.
            viewModel.onIntent(TiffinIntent.RequestSubscribe)

            viewModel.onIntent(TiffinIntent.StartTrial)
            runCurrent()
            clock.currentTimeMillis = baseTime + 700L
            advanceTimeBy(700L)
            runCurrent()
            viewModel.onIntent(TiffinIntent.FinishPaywall)

            assertEquals(
                listOf(
                    AnalyticsEvents.DETAIL_VIEWED to mapOf("kitchen_id" to "aai-kitchen"),
                    AnalyticsEvents.PAYWALL_VIEWED to mapOf("source" to "subscribe_button"),
                    AnalyticsEvents.PAYWALL_PURCHASE to mapOf("source" to "subscribe_button"),
                    AnalyticsEvents.PAYWALL_CLOSE to mapOf(
                        "source" to "subscribe_button",
                        "completed" to "true",
                    ),
                ),
                analytics.events,
            )
        }

    @Test
    fun `paywall close keeps its source after process death restore`() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val first = createViewModel(handle)
        first.onIntent(TiffinIntent.RequestSubscribe)

        val restored = createViewModel(handle)
        restored.onIntent(TiffinIntent.DismissPaywall)

        assertEquals(
            listOf(
                AnalyticsEvents.PAYWALL_VIEWED to mapOf("source" to "subscribe_button"),
                AnalyticsEvents.PAYWALL_CLOSE to mapOf(
                    "source" to "subscribe_button",
                    "completed" to "false",
                ),
            ),
            analytics.events,
        )
    }
}

private class FakeKitchenRepository(
    private val kitchens: List<Kitchen>,
) : KitchenRepository {
    override suspend fun getKitchens(): List<Kitchen> = kitchens
}

private class FakeSubscriptionRepository : SubscriptionRepository {
    val launchCountState = MutableStateFlow(0)
    val trialState = MutableStateFlow<Long?>(null)
    var incrementCalls = 0
        private set

    override val launchCount: Flow<Int> = launchCountState
    override val trialStartedAt: Flow<Long?> = trialState

    override suspend fun incrementLaunchCount(): Int {
        incrementCalls += 1
        val updated = launchCountState.value + 1
        launchCountState.value = updated
        return updated
    }

    override suspend fun startTrial(atMillis: Long) {
        trialState.value = atMillis
    }
}

private class FakeClock(
    var currentTimeMillis: Long,
) : Clock {
    override fun now(): Long = currentTimeMillis
}

private class RecordingAnalytics : Analytics {
    val events = mutableListOf<Pair<String, Map<String, String>>>()

    override fun track(event: String, properties: Map<String, String>) {
        events += event to properties
    }
}
