package com.studynotes.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import com.studynotes.app.ui.icons.AppIcons
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onCreateAccount: () -> Unit,
    onLogIn: () -> Unit,
    authRepository: AuthRepository = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun createAccount() {
        if (isLoading) return
        isLoading = true
        errorMessage = null
        scope.launch {
            authCatching { authRepository.signUp(email, password, displayName = name) }
                .onSuccess { onCreateAccount() }
                .onFailure { errorMessage = it.message ?: "Could not create account" }
            isLoading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(top = 44.dp, bottom = 28.dp),
        ) {
            BackButton(onBack)

            Text(
                text = "Create an account",
                modifier = Modifier.padding(top = fluidDp(AppSpacing.sp5)),
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s4),
            )
            Text(
                text = "Start turning your sources into notes.",
                modifier = Modifier.padding(top = 8.dp),
                color = AppColors.ink1,
                fontFamily = fonts.body,
                fontSize = fluidSp(AppTypeScale.s0),
            )

            Column(
                modifier = Modifier.padding(top = fluidDp(AppSpacing.sp4)),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppTextField(value = name, onValueChange = { name = it }, label = "Name", placeholder = "Your name")
                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    placeholder = "you@college.edu",
                )
                AppTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    visualTransformation =
                        if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = AppIcons.Eye,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = AppColors.ink0,
                            )
                        }
                    },
                )
                errorMessage?.let {
                    Text(
                        it,
                        color = AppColors.penRed,
                        fontFamily = fonts.body,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                    )
                }
                AppButton(
                    text = if (isLoading) "Creating account…" else "Create account",
                    onClick = ::createAccount,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(56.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = fluidDp(AppSpacing.sp5)),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    "Already have an account? ",
                    color = AppColors.ink1,
                    fontFamily = fonts.body,
                    fontSize = fluidSp(AppTypeScale.s0),
                )
                Text(
                    text = "Log in",
                    modifier = Modifier.clickable(onClick = onLogIn),
                    color = AppColors.penBlue,
                    fontFamily = fonts.body,
                    fontSize = fluidSp(AppTypeScale.s0),
                )
            }
        }
    }
}
