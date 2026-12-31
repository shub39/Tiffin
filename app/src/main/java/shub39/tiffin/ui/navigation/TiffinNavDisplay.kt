package shub39.tiffin.ui.navigation

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import shub39.tiffin.mvi.TiffinIntent
import shub39.tiffin.mvi.TiffinViewModel
import shub39.tiffin.ui.detail.DetailScreen
import shub39.tiffin.ui.home.HomeScreen
import shub39.tiffin.ui.paywall.PaywallScreen

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TiffinNavDisplay(
    viewModel: TiffinViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val spatialSpec: FiniteAnimationSpec<IntOffset> =
        MaterialTheme.motionScheme.defaultSpatialSpec()
    val effectsSpec: FiniteAnimationSpec<Float> =
        MaterialTheme.motionScheme.defaultEffectsSpec()

    NavDisplay(
        backStack = viewModel.navBackStack,
        modifier = modifier,
        onBack = { viewModel.onIntent(TiffinIntent.NavigateBack) },
        transitionSpec = { forwardRouteTransition(spatialSpec, effectsSpec) },
        popTransitionSpec = { popRouteTransition(spatialSpec, effectsSpec) },
        predictivePopTransitionSpec = { progress ->
            predictivePopRouteTransition(progress, spatialSpec, effectsSpec)
        },
        entryProvider = entryProvider {
            entry<Route.Home> {
                HomeScreen(
                    state = state,
                    onKitchenClick = { kitchenId: String ->
                        viewModel.onIntent(TiffinIntent.OpenKitchen(kitchenId))
                    },
                    onFilterChange = { filter ->
                        viewModel.onIntent(TiffinIntent.SetFilter(filter))
                    },
                )
            }

            entry<Route.Detail> { route ->
                DetailScreen(
                    kitchenId = route.kitchenId,
                    state = state,
                    onBack = { viewModel.onIntent(TiffinIntent.NavigateBack) },
                    onSubscribe = { viewModel.onIntent(TiffinIntent.RequestSubscribe) },
                )
            }

            entry<Route.Paywall> {
                PaywallScreen(
                    planStartsAt = state.paywallPlanStartsAt,
                    phase = state.paywallPhase,
                    onDismiss = { viewModel.onIntent(TiffinIntent.DismissPaywall) },
                    onPay = { viewModel.onIntent(TiffinIntent.StartTrial) },
                    onContinue = { viewModel.onIntent(TiffinIntent.FinishPaywall) },
                )
            }
        },
    )
}
