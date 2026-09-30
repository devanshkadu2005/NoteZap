package com.studynotes.app.ui.navigation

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
import com.studynotes.app.auth.AuthRepository
import com.studynotes.app.data.FakeData
import com.studynotes.app.theme.AppColors
import com.studynotes.app.ui.auth.ForgotPasswordScreen
import com.studynotes.app.ui.auth.LoginScreen
import com.studynotes.app.ui.auth.SignUpScreen
import com.studynotes.app.ui.auth.VerifyEmailScreen
import com.studynotes.app.ui.home.HomeScreen
import com.studynotes.app.ui.home.SubjectPagesScreen
import com.studynotes.app.ui.settings.SettingsScreen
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

    fun subjectPages(subjectId: String) = "subjectPages/$subjectId"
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
                onAddNote = {},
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
            val subject = FakeData.subjects.firstOrNull { it.id == subjectId }
            SubjectPagesScreen(
                subjectName = subject?.name ?: "Subject",
                pages = FakeData.pagesFor(subjectId),
                onBack = { navController.popBackStack() },
                onPageClick = {},
            )
        }
    }
}
