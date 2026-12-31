package shub39.tiffin.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.scene.Scene

/**
 * Navigation 3 transition effects for the Tiffin routes, driven by the Material 3
 * expressive motion scheme ([androidx.compose.material3.MotionScheme.expressive]).
 *
 * - Home -> Detail: shared-axis horizontal slide + fade
 * - Any -> Paywall: modal vertical rise + fade, underlying screen stays in place
 * - Pops and predictive back: the mirror of the matching push
 */
fun AnimatedContentTransitionScope<Scene<Route>>.forwardRouteTransition(
    spatial: FiniteAnimationSpec<IntOffset>,
    effects: FiniteAnimationSpec<Float>,
): ContentTransform {
    val from = initialState.routeKey()
    val to = targetState.routeKey()

    return when {
        to is Route.Paywall -> modalRise(spatial, effects)
        from is Route.Home && to is Route.Detail -> sharedAxisForward(spatial, effects)
        else -> fadeThrough(effects)
    }
}

fun AnimatedContentTransitionScope<Scene<Route>>.popRouteTransition(
    spatial: FiniteAnimationSpec<IntOffset>,
    effects: FiniteAnimationSpec<Float>,
): ContentTransform {
    val from = initialState.routeKey()
    val to = targetState.routeKey()

    return when (from) {
        is Route.Paywall -> modalFall(spatial, effects)
        is Route.Detail if to is Route.Home -> sharedAxisBack(spatial, effects)
        else -> fadeThrough(effects)
    }
}

fun AnimatedContentTransitionScope<Scene<Route>>.predictivePopRouteTransition(
    @Suppress("UNUSED_PARAMETER") progress: Int,
    spatial: FiniteAnimationSpec<IntOffset>,
    effects: FiniteAnimationSpec<Float>,
): ContentTransform {
    // The progress-driven gesture previews the same motion as the completed pop.
    return popRouteTransition(spatial, effects)
}

private fun Scene<Route>.routeKey(): Route? = entries.lastOrNull()?.contentKey as? Route

private fun sharedAxisForward(
    spatial: FiniteAnimationSpec<IntOffset>,
    effects: FiniteAnimationSpec<Float>,
): ContentTransform =
    (slideInHorizontally(animationSpec = spatial, initialOffsetX = { it / 4 }) +
        fadeIn(animationSpec = effects)) togetherWith
        (slideOutHorizontally(animationSpec = spatial, targetOffsetX = { -it / 8 }) +
            fadeOut(animationSpec = effects))

private fun sharedAxisBack(
    spatial: FiniteAnimationSpec<IntOffset>,
    effects: FiniteAnimationSpec<Float>,
): ContentTransform =
    (slideInHorizontally(animationSpec = spatial, initialOffsetX = { -it / 8 }) +
        fadeIn(animationSpec = effects)) togetherWith
        (slideOutHorizontally(animationSpec = spatial, targetOffsetX = { it / 4 }) +
            fadeOut(animationSpec = effects))

private fun modalRise(
    spatial: FiniteAnimationSpec<IntOffset>,
    effects: FiniteAnimationSpec<Float>,
): ContentTransform =
    (slideInVertically(animationSpec = spatial, initialOffsetY = { it / 4 }) +
        fadeIn(animationSpec = effects)) togetherWith
        // Slightly dim the screen underneath while the paywall rises over it.
        fadeOut(animationSpec = effects, targetAlpha = 0.7f)

private fun modalFall(
    spatial: FiniteAnimationSpec<IntOffset>,
    effects: FiniteAnimationSpec<Float>,
): ContentTransform =
    EnterTransition.None togetherWith
        (slideOutVertically(animationSpec = spatial, targetOffsetY = { it / 4 }) +
            fadeOut(animationSpec = effects))

private fun fadeThrough(effects: FiniteAnimationSpec<Float>): ContentTransform =
    fadeIn(animationSpec = effects, initialAlpha = 0.35f) togetherWith
        fadeOut(animationSpec = effects, targetAlpha = 0.35f)
