package com.studynotes.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.studynotes.app.auth.AuthRepository
import com.studynotes.app.auth.authCatching
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppSpacing
import com.studynotes.app.theme.AppTypeScale
import com.studynotes.app.theme.appFontFamilies
import com.studynotes.app.theme.fluidDp
import com.studynotes.app.theme.fluidSp
import com.studynotes.app.ui.components.AppButton
import com.studynotes.app.ui.components.AppButtonVariant
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun VerifyEmailScreen(
    onBackToLogin: () -> Unit,
    authRepository: AuthRepository = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    var statusMessage by remember { mutableStateOf<String?>(null) }
    val user by authRepository.currentUser.collectAsState(initial = null)
    val email = user?.email ?: ""

    fun resend() {
        scope.launch {
            authCatching { authRepository.sendEmailVerification() }
                .onSuccess { statusMessage = "Verification email sent." }
                .onFailure { statusMessage = it.message ?: "Could not resend" }
        }
    }

    fun backToLogin() {
        scope.launch {
            authCatching { authRepository.signOut() }
            onBackToLogin()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Check your email",
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s4),
                textAlign = TextAlign.Center,
            )
            Text(
                text = "We sent a verification link to $email. Open it to activate your account.",
                modifier = Modifier.padding(top = 8.dp),
                color = AppColors.ink1,
                fontFamily = fonts.body,
                fontSize = fluidSp(AppTypeScale.s0),
                textAlign = TextAlign.Center,
            )
            statusMessage?.let {
                Text(
                    it,
                    modifier = Modifier.padding(top = 8.dp),
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                    textAlign = TextAlign.Center,
                )
            }

            AppButton(
                text = "Resend email",
                onClick = ::resend,
                variant = AppButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth().padding(top = fluidDp(AppSpacing.sp5)).height(52.dp),
            )
            AppButton(
                text = "Back to log in",
                onClick = ::backToLogin,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp),
            )
        }
    }
}
