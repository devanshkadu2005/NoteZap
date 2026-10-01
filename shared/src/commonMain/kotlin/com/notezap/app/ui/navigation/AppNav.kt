package com.notezap.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.notezap.app.auth.AuthRepository
import com.notezap.app.theme.AppColors
import com.notezap.app.ui.auth.ForgotPasswordScreen
import com.notezap.app.ui.auth.LoginScreen
import com.notezap.app.ui.auth.SignUpScreen
import com.notezap.app.ui.auth.VerifyEmailScreen
import com.notezap.app.ui.home.HomeScreen
import com.notezap.app.ui.home.SubjectPagesScreen
import com.notezap.app.ui.note.NotePageScreen
import com.notezap.app.ui.settings.SettingsScreen
import kotlinx.coroutines.flow.map
import org.koin.compose.koinInject

private object Routes {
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
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    authRepository: AuthRepository = koinInject(),
) {
    val isSignedIn by authRepository.currentUser.map { it != null }.collectAsState(initial = null)
    val startDestination = isSignedIn

    if (startDestination == null) {
        // Waiting on Firebase's initial auth-state callback.
        Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1))
        return
    }

    NavHost(
        navController = navController,
        startDestination = if (startDestination) Routes.HOME else Routes.LOGIN,
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogIn = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onCreateAccount = { navController.navigate(Routes.SIGN_UP) },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
            )
        }
        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onBack = { navController.popBackStack() },
                onCreateAccount = { navController.navigate(Routes.VERIFY_EMAIL) },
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
            VerifyEmailScreen(
                onBackToLogin = {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onSearch = {},
                onSubjectClick = { subjectId -> navController.navigate(Routes.subjectPages(subjectId)) },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogOut = {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                },
                onDeleteAccount = {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                },
            )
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
}
