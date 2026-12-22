package com.notezap.app

import com.notezap.app.auth.AuthUser
import com.notezap.app.ui.navigation.Routes
import com.notezap.app.ui.navigation.routeFor
import kotlin.test.Test
import kotlin.test.assertEquals

class RouteForTest {
    private fun user(verified: Boolean) =
        AuthUser(uid = "u1", email = "a@example.com", displayName = null, isEmailVerified = verified)

    @Test
    fun onlyVerifiedUsersReachHome() {
        assertEquals(Routes.LOGIN, routeFor(null))
        assertEquals(Routes.VERIFY_EMAIL, routeFor(user(verified = false)))
        assertEquals(Routes.HOME, routeFor(user(verified = true)))
    }
}
