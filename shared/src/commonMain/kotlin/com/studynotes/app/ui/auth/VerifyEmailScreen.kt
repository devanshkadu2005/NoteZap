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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.studynotes.app.theme.AppColors
import com.studynotes.app.theme.AppSpacing
import com.studynotes.app.theme.AppTypeScale
import com.studynotes.app.theme.appFontFamilies
import com.studynotes.app.theme.fluidDp
import com.studynotes.app.theme.fluidSp
import com.studynotes.app.ui.components.AppButton
import com.studynotes.app.ui.components.AppButtonVariant

@Composable
fun VerifyEmailScreen(
    email: String,
    onResend: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    val fonts = appFontFamilies()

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

            AppButton(
                text = "Resend email",
                onClick = onResend,
                variant = AppButtonVariant.Secondary,
                modifier = Modifier.fillMaxWidth().padding(top = fluidDp(AppSpacing.sp5)).height(52.dp),
            )
            AppButton(
                text = "Back to log in",
                onClick = onBackToLogin,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp),
            )
        }
    }
}
