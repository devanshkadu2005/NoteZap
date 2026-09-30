package com.studynotes.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.studynotes.app.ui.components.AppTextField
import com.studynotes.app.ui.components.BackButton
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onSendResetLink: () -> Unit,
    authRepository: AuthRepository = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun sendResetLink() {
        if (isLoading) return
        isLoading = true
        errorMessage = null
        scope.launch {
            authCatching { authRepository.sendPasswordReset(email) }
                .onSuccess { onSendResetLink() }
                .onFailure { errorMessage = it.message ?: "Could not send reset link" }
            isLoading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(top = 44.dp),
        ) {
            BackButton(onBack)

            Text(
                text = "Forgot password?",
                modifier = Modifier.padding(top = fluidDp(AppSpacing.sp5)),
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s4),
            )
            Text(
                text = "We'll email you a link to reset it.",
                modifier = Modifier.padding(top = 8.dp),
                color = AppColors.ink1,
                fontFamily = fonts.body,
                fontSize = fluidSp(AppTypeScale.s0),
            )

            AppTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.padding(top = fluidDp(AppSpacing.sp4)),
                label = "Email",
                placeholder = "you@college.edu",
            )

            errorMessage?.let {
                Text(
                    it,
                    modifier = Modifier.padding(top = 8.dp),
                    color = AppColors.penRed,
                    fontFamily = fonts.body,
                    fontSize = fluidSp(AppTypeScale.sMinus1),
                )
            }

            AppButton(
                text = if (isLoading) "Sending…" else "Send reset link",
                onClick = ::sendResetLink,
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp).height(56.dp),
            )
        }
    }
}
