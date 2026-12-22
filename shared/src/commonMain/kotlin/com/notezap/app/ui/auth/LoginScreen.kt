package com.notezap.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notezap.app.AppInfo
import com.notezap.app.auth.AuthRepository
import com.notezap.app.auth.GoogleSignInProvider
import com.notezap.app.auth.authCatching
import com.notezap.app.theme.AppColors
import com.notezap.app.theme.AppSpacing
import com.notezap.app.theme.AppTypeScale
import com.notezap.app.theme.appFontFamilies
import com.notezap.app.theme.fluidDp
import com.notezap.app.theme.fluidSp
import com.notezap.app.ui.components.AppButton
import com.notezap.app.ui.components.AppButtonVariant
import com.notezap.app.ui.components.AppTextField
import com.notezap.app.ui.icons.AppIcons
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun LoginScreen(
    onLogIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
    authRepository: AuthRepository = koinInject(),
    googleSignInProvider: GoogleSignInProvider = koinInject(),
) {
    val fonts = appFontFamilies()
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun logIn() {
        if (isLoading) return
        isLoading = true
        errorMessage = null
        scope.launch {
            authCatching { authRepository.signIn(email, password) }
                .onSuccess { onLogIn() }
                .onFailure { errorMessage = it.message ?: "Could not log in" }
            isLoading = false
        }
    }

    fun logInWithGoogle() {
        if (isLoading) return
        isLoading = true
        errorMessage = null
        scope.launch {
            authCatching {
                val idToken = googleSignInProvider.signIn()
                authRepository.signInWithGoogleIdToken(idToken)
            }.onSuccess { onLogIn() }
                .onFailure { errorMessage = it.message ?: "Google sign-in failed" }
            isLoading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.paper1)) {
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(90.dp, (-60).dp)
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(AppColors.blue.copy(alpha = 0.5f)),
        )

        StickyNote(
            color = AppColors.butter,
            rotationDegrees = -5f,
            offsetX = 36.dp,
            offsetY = 70.dp,
            width = 150.dp,
            height = 118.dp,
        ) {
            Text(
                text = stickyNoteLine("Newton II", AppColors.penBlue, "F = m × a", "units!", AppColors.penRed),
                fontFamily = fonts.handwriting,
                fontSize = fluidSp(AppTypeScale.s2),
                lineHeight = fluidSp(AppTypeScale.s2),
                color = AppColors.ink0,
            )
        }
        StickyNote(
            color = AppColors.sage,
            rotationDegrees = 4f,
            offsetX = 190.dp,
            offsetY = 104.dp,
            width = 156.dp,
            height = 112.dp,
        ) {
            Text(
                text = stickyNoteLine("to revise", AppColors.penGreen, "ch. 4 joins", "ch. 5 indexing"),
                fontFamily = fonts.handwriting,
                fontSize = fluidSp(AppTypeScale.s2),
                lineHeight = fluidSp(AppTypeScale.s2),
                color = AppColors.ink0,
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = fluidDp(AppSpacing.margin))
                    .padding(bottom = 28.dp),
        ) {
            Spacer(modifier = Modifier.height(232.dp))

            Text(
                text = AppInfo.APP_NAME,
                color = AppColors.penBlue,
                fontFamily = fonts.handwriting,
                fontWeight = FontWeight.Bold,
                fontSize = fluidSp(AppTypeScale.s3),
            )
            Text(
                text = "Notes that write themselves.",
                modifier = Modifier.padding(top = 4.dp),
                color = AppColors.ink0,
                fontFamily = fonts.display,
                fontSize = fluidSp(AppTypeScale.s4),
            )
            Text(
                text = "Log in to open your notebooks.",
                modifier = Modifier.padding(top = 8.dp),
                color = AppColors.ink1,
                fontFamily = fonts.body,
                fontSize = fluidSp(AppTypeScale.s0),
            )

            Column(
                modifier = Modifier.padding(top = fluidDp(AppSpacing.sp4)),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email",
                    placeholder = "you@college.edu",
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Password",
                            color = AppColors.ink2,
                            fontFamily = fonts.mono,
                            fontSize = fluidSp(AppTypeScale.sMinus1),
                        )
                        Text(
                            text = "Forgot?",
                            modifier = Modifier.clickable(onClick = onForgotPassword),
                            color = AppColors.penBlue,
                            fontFamily = fonts.mono,
                            fontSize = fluidSp(AppTypeScale.sMinus1),
                        )
                    }
                    AppTextField(
                        value = password,
                        onValueChange = { password = it },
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
                }

                errorMessage?.let {
                    Text(
                        it,
                        color = AppColors.penRed,
                        fontFamily = fonts.body,
                        fontSize = fluidSp(AppTypeScale.sMinus1),
                    )
                }

                AppButton(
                    text = if (isLoading) "Logging in…" else "Log in",
                    onClick = ::logIn,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(56.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Divider()
                Text("or", color = AppColors.ink2, fontFamily = fonts.mono, fontSize = fluidSp(AppTypeScale.sMinus1))
                Divider()
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(fluidDp(AppSpacing.gutter)),
            ) {
                AppButton(
                    text = "Google",
                    onClick = ::logInWithGoogle,
                    variant = AppButtonVariant.Secondary,
                    modifier = Modifier.weight(1f).height(52.dp),
                )
                if (AppInfo.SHOW_UNFINISHED) {
                    AppButton(
                        text = "Apple",
                        onClick = {},
                        variant = AppButtonVariant.Secondary,
                        modifier = Modifier.weight(1f).height(52.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("New here? ", color = AppColors.ink1, fontFamily = fonts.body, fontSize = fluidSp(AppTypeScale.s0))
                Text(
                    text = "Create an account",
                    modifier = Modifier.clickable(onClick = onCreateAccount),
                    color = AppColors.penBlue,
                    fontFamily = fonts.body,
                    fontSize = fluidSp(AppTypeScale.s0),
                )
            }
            // Neither document is written yet.
            if (AppInfo.SHOW_UNFINISHED) {
                Text(
                    text = "By continuing you agree to the Terms and Privacy Policy.",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    color = AppColors.ink2,
                    fontFamily = fonts.mono,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RowScope.Divider() {
    Box(
        modifier =
            Modifier
                .weight(1f)
                .height(2.dp)
                .background(AppColors.paper3),
    )
}
