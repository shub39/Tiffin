package shub39.tiffin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import shub39.tiffin.ui.navigation.Route
import shub39.tiffin.ui.navigation.decodeRoutes
import shub39.tiffin.ui.navigation.encodeRoutes

class RouteSerializationTest {

    @Test
    fun `route stack round trips through json`() {
        val routes = listOf(
            Route.Home,
            Route.Detail("aai-kitchen"),
            Route.Paywall,
        )
        val encoded = encodeRoutes(routes)
        assertEquals(routes, decodeRoutes(encoded))
    }

    @Test
    fun `home only stack round trips`() {
        assertEquals(listOf(Route.Home), decodeRoutes(encodeRoutes(listOf(Route.Home))))
    }

    @Test
    fun `corrupt json decodes to null`() {
        assertNull(decodeRoutes("not a route list"))
    }
}
