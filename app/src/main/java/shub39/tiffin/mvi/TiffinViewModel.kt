package shub39.tiffin.mvi

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavBackStack
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import shub39.tiffin.Analytics
import shub39.tiffin.AnalyticsEvents
import shub39.tiffin.data.AppContainer
import shub39.tiffin.data.Clock
import shub39.tiffin.data.KitchenRepository
import shub39.tiffin.data.SubscriptionRepository
import shub39.tiffin.data.model.KitchenFilter
import shub39.tiffin.data.model.SubscriptionStatus
import shub39.tiffin.data.model.subscriptionStatusAt
import shub39.tiffin.ui.navigation.Route
import shub39.tiffin.ui.navigation.decodeRoutes
import shub39.tiffin.ui.navigation.encodeRoutes

class TiffinViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val kitchenRepository: KitchenRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val clock: Clock,
    private val analytics: Analytics,
) : ViewModel() {

    private val backStack: NavBackStack<Route> =
        NavBackStack(*restoredRoutes(savedStateHandle).toTypedArray())

    private val _uiState = MutableStateFlow(TiffinUiState())
    val uiState: StateFlow<TiffinUiState> = _uiState.asStateFlow()

    private var activationJob: Job? = null
    private var purchaseJob: Job? = null

    init {
        viewModelScope.launch { initialise() }
    }

    /** Navigation 3 back stack. Mirrors the navigation state from [TiffinUiState]'s intents. */
    val navBackStack: NavBackStack<Route>
        get() = backStack

    fun onIntent(intent: TiffinIntent) {
        val state = _uiState.value
        if (intent is TiffinIntent.RefreshNow) {
            if (!state.isLoading) refreshNow()
            return
        }
        if (state.isLoading) return

        when (intent) {
            is TiffinIntent.OpenKitchen -> openKitchen(intent.kitchenId)
            TiffinIntent.NavigateBack, TiffinIntent.DismissPaywall -> pop()
            is TiffinIntent.SetFilter -> setFilter(intent.filter)
            TiffinIntent.RequestSubscribe -> if (!state.subscription.isPaid) openPaywall(clock.now())
            TiffinIntent.StartTrial -> startTrial()
            TiffinIntent.FinishPaywall -> pop()
            TiffinIntent.RefreshNow -> Unit
        }
    }

    private suspend fun initialise() {
        val kitchens = runCatching { kitchenRepository.getKitchens() }.getOrDefault(emptyList())
        val launchRecorded = savedStateHandle.get<Boolean>(KEY_LAUNCH_RECORDED) ?: false
        val launchCount = if (launchRecorded) {
            // Restored after process death: never count the same launch twice.
            subscriptionRepository.launchCount.first()
        } else {
            savedStateHandle[KEY_LAUNCH_RECORDED] = true
            subscriptionRepository.incrementLaunchCount()
        }
        val trialStartedAt = subscriptionRepository.trialStartedAt.first()
        val now = clock.now()
        val subscription = subscriptionStatusAt(trialStartedAt, now)

        if (!launchRecorded && launchCount == LAUNCH_COUNT_FOR_PAYWALL && !subscription.isPaid) {
            if (backStack.lastOrNull() != Route.Paywall) {
                savedStateHandle[KEY_PAYWALL_OPENED_AT] = now
                pushPaywall(PaywallSource.FirstLaunch)
            }
        }

        _uiState.value = TiffinUiState(
            isLoading = false,
            kitchens = kitchens,
            filter = restoredFilter(savedStateHandle),
            trialStartedAt = trialStartedAt,
            subscription = subscription,
            paywallOpenedAt = savedStateHandle.get<Long>(KEY_PAYWALL_OPENED_AT),
            now = now,
        )

        scheduleActivation()
        observeSubscription()
    }

    private fun observeSubscription() {
        viewModelScope.launch {
            subscriptionRepository.trialStartedAt.collect { trial ->
                val now = clock.now()
                _uiState.update { current ->
                    current.copy(
                        trialStartedAt = trial,
                        subscription = subscriptionStatusAt(trial, now),
                        now = now,
                    )
                }
                scheduleActivation()
            }
        }
    }

    private fun openKitchen(kitchenId: String) {
        val kitchen = _uiState.value.kitchenById(kitchenId) ?: return
        if (backStack.lastOrNull() is Route.Detail) return
        backStack.add(Route.Detail(kitchen.id))
        persistRoutes()
        analytics.track(
            event = AnalyticsEvents.DETAIL_VIEWED,
            properties = mapOf(PROP_KITCHEN_ID to kitchen.id),
        )
    }

    private fun setFilter(filter: KitchenFilter) {
        savedStateHandle[KEY_FILTER] = filter.name
        _uiState.update { it.copy(filter = filter) }
    }

    private fun openPaywall(now: Long) {
        if (backStack.lastOrNull() == Route.Paywall) return
        savedStateHandle[KEY_PAYWALL_OPENED_AT] = now
        _uiState.update { it.copy(paywallOpenedAt = now) }
        pushPaywall(PaywallSource.SubscribeButton)
    }

    private fun pushPaywall(source: PaywallSource) {
        savedStateHandle[KEY_PAYWALL_SOURCE] = source.name
        backStack.add(Route.Paywall)
        persistRoutes()
        analytics.track(
            event = AnalyticsEvents.PAYWALL_VIEWED,
            properties = mapOf(PROP_SOURCE to source.analyticsValue),
        )
    }

    private fun pop() {
        if (backStack.size <= 1) return
        val removed = backStack.removeAt(backStack.lastIndex)
        persistRoutes()
        if (removed == Route.Paywall) {
            purchaseJob?.cancel()
            purchaseJob = null
            val completed = _uiState.value.subscription.isPaid
            val source = restoredPaywallSource()
            savedStateHandle.remove<Long>(KEY_PAYWALL_OPENED_AT)
            savedStateHandle.remove<String>(KEY_PAYWALL_SOURCE)
            _uiState.update { it.copy(paywallOpenedAt = null, isProcessingPurchase = false) }
            analytics.track(
                event = AnalyticsEvents.PAYWALL_CLOSE,
                properties = buildMap {
                    source?.let { put(PROP_SOURCE, it.analyticsValue) }
                    put(PROP_COMPLETED, completed.toString())
                },
            )
        }
    }

    private fun startTrial() {
        val state = _uiState.value
        if (state.subscription.isPaid || state.isProcessingPurchase) return
        _uiState.update { it.copy(isProcessingPurchase = true) }
        purchaseJob?.cancel()
        purchaseJob = viewModelScope.launch {
            delay(FAKE_PURCHASE_DELAY_MILLIS)
            val now = clock.now()
            subscriptionRepository.startTrial(now)
            analytics.track(
                event = AnalyticsEvents.PAYWALL_PURCHASE,
                properties = buildMap {
                    restoredPaywallSource()?.let { put(PROP_SOURCE, it.analyticsValue) }
                },
            )
            _uiState.update { current ->
                current.copy(
                    trialStartedAt = now,
                    subscription = subscriptionStatusAt(now, now),
                    isProcessingPurchase = false,
                    now = now,
                )
            }
            scheduleActivation()
        }
    }

    private fun refreshNow() {
        val now = clock.now()
        val trialStartedAt = _uiState.value.trialStartedAt
        _uiState.update {
            it.copy(now = now, subscription = subscriptionStatusAt(trialStartedAt, now))
        }
        scheduleActivation()
    }

    /** Flips the UI from Trial to Active the moment the 24 hour trial ends. */
    private fun scheduleActivation() {
        activationJob?.cancel()
        activationJob = null
        val state = _uiState.value
        val trial = state.subscription as? SubscriptionStatus.Trial ?: return
        val remaining = trial.planStartsAt - clock.now()
        if (remaining <= 0L) {
            refreshNow()
            return
        }
        activationJob = viewModelScope.launch {
            delay(remaining)
            val now = clock.now()
            val trialStartedAt = _uiState.value.trialStartedAt
            _uiState.update { current ->
                current.copy(now = now, subscription = subscriptionStatusAt(trialStartedAt, now))
            }
        }
    }

    private fun persistRoutes() {
        savedStateHandle[KEY_ROUTES] = encodeRoutes(backStack.toList())
    }

    private fun restoredRoutes(handle: SavedStateHandle): List<Route> {
        val raw = handle.get<String>(KEY_ROUTES) ?: return listOf(Route.Home)
        val routes = decodeRoutes(raw)
        return if (routes.isNullOrEmpty() || routes.first() != Route.Home) {
            listOf(Route.Home)
        } else {
            routes
        }
    }

    private fun restoredFilter(handle: SavedStateHandle): KitchenFilter {
        val name = handle.get<String>(KEY_FILTER) ?: return KitchenFilter.All
        return KitchenFilter.entries.firstOrNull { it.name == name } ?: KitchenFilter.All
    }

    private fun restoredPaywallSource(): PaywallSource? {
        val name = savedStateHandle.get<String>(KEY_PAYWALL_SOURCE) ?: return null
        return PaywallSource.entries.firstOrNull { it.name == name }
    }

    companion object {
        private const val KEY_ROUTES = "tiffin.nav.routes"
        private const val KEY_FILTER = "tiffin.filter"
        private const val KEY_PAYWALL_OPENED_AT = "tiffin.paywallOpenedAt"
        private const val KEY_PAYWALL_SOURCE = "tiffin.paywallSource"
        private const val KEY_LAUNCH_RECORDED = "tiffin.launchRecorded"
        private const val LAUNCH_COUNT_FOR_PAYWALL = 3
        private const val FAKE_PURCHASE_DELAY_MILLIS = 700L
        private const val PROP_SOURCE = "source"
        private const val PROP_KITCHEN_ID = "kitchen_id"
        private const val PROP_COMPLETED = "completed"

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TiffinViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    kitchenRepository = container.kitchenRepository,
                    subscriptionRepository = container.subscriptionRepository,
                    clock = container.clock,
                    analytics = container.analytics,
                )
            }
        }
    }
}
