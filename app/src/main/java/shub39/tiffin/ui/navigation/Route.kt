package shub39.tiffin.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Home : Route

    @Serializable
    data class Detail(val kitchenId: String) : Route

    @Serializable
    data object Paywall : Route
}

private val routeJson = Json { ignoreUnknownKeys = true }

internal fun encodeRoutes(routes: List<Route>): String =
    routeJson.encodeToString(ListSerializer(Route.serializer()), routes)

internal fun decodeRoutes(raw: String): List<Route>? =
    runCatching { routeJson.decodeFromString(ListSerializer(Route.serializer()), raw) }.getOrNull()
