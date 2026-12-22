package com.notezap.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.notezap.app.auth.AuthRepository
import com.notezap.app.auth.AuthUser
import com.notezap.app.theme.AppColors
import com.notezap.app.ui.auth.ForgotPasswordScreen
import com.notezap.app.ui.auth.LoginScreen
import com.notezap.app.ui.auth.SignUpScreen
import com.notezap.app.ui.auth.VerifyEmailScreen
import com.notezap.app.ui.home.HomeScreen
import com.notezap.app.ui.home.SubjectPagesScreen
import com.notezap.app.ui.note.NotePageScreen
import com.notezap.app.ui.settings.SettingsScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

internal object Routes {
    const val LOGIN = "login"
    const val SIGN_UP = "signUp"
    const val FORGOT_PASSWORD = "forgotPassword"
    const val VERIFY_EMAIL = "verifyEmail"
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val SUBJECT_PAGES = "subjectPages/{subjectId}"
    const val NOTE_PAGE = "notePage/{pageId}"

    fun subjectPages(subjectId: String) = "subjectPages/$subjectId"

    fun notePage(pageId: String) = "notePage/$pageId"

    /** Screens that make sense without a signed-in user. */
    val signedOut = setOf(LOGIN, SIGN_UP, FORGOT_PASSWORD)
}

/** Where a user belongs right after app start or log in. */
internal fun routeFor(user: AuthUser?): String =
    when {
        user == null -> Routes.LOGIN
        !user.isEmailVerified -> Routes.VERIFY_EMAIL
        else -> Routes.HOME
    }

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    authRepository: AuthRepository = koinInject(),
) {
    val scope = rememberCoroutineScope()
    // Read once. If this followed the live auth state, creating an account would rebuild the
    // graph and close the sign-up screen before it had sent the verification email.
    val startDestination by produceState<String?>(initialValue = null) {
        value = routeFor(authRepository.currentUser.first())
    }
    val startRoute = startDestination

    fun goTo(route: String) = navController.navigate(route) { popUpTo(0) { inclusive = true } }

    if (startRoute == null) {
        // Waiting on Firebase's initial auth-state callback.
        Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1))
        return
    }

    NavHost(
        navController = navController,
        startDestination = startRoute,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogIn = { scope.launch { goTo(routeFor(authRepository.currentUser.first())) } },
                onCreateAccount = { navController.navigate(Routes.SIGN_UP) },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
            )
        }
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onBack = { navController.popBackStack() },
                onCreateAccount = { goTo(Routes.VERIFY_EMAIL) },
                onLogIn = { navController.popBackStack() },
            )
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onSendResetLink = { navController.popBackStack() },
            )
        }
        composable(Routes.VERIFY_EMAIL) {
            VerifyEmailScreen()
        }
        composable(Routes.HOME) {
            HomeScreen(
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onSearch = {},
                onSubjectClick = { subjectId -> navController.navigate(Routes.subjectPages(subjectId)) },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SUBJECT_PAGES) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId").orEmpty()
            SubjectPagesScreen(
                subjectId = subjectId,
                onBack = { navController.popBackStack() },
                onPageClick = { pageId -> navController.navigate(Routes.notePage(pageId)) },
            )
        }
        composable(Routes.NOTE_PAGE) { backStackEntry ->
            val pageId = backStackEntry.arguments?.getString("pageId").orEmpty()
            NotePageScreen(
                pageId = pageId,
                onBack = { navController.popBackStack() },
            )
        }
    }

    // One place handles every way of being signed out: log out, account deletion, expired session.
    LaunchedEffect(navController) {
        authRepository.currentUser.collect { user ->
            if (user == null && navController.currentDestination?.route !in Routes.signedOut) goTo(Routes.LOGIN)
        }
    }
}
