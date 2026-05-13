package com.vangelnum.wishes.features.auth.register.presentation.email_verification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.SnackbarController
import com.vangelnum.wishes.core.presentation.SnackbarEvent
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonCard
import com.vangelnum.wishes.core.presentation.crayon.CrayonFlower
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import com.vangelnum.wishes.ui.theme.WishesappTheme
import kotlinx.coroutines.delay

@Composable
fun VerifyEmailScreen(
    email: String,
    registrationState: UiState<AuthResponse>,
    otpState: OtpState,
    focusRequesters: List<FocusRequester>,
    onAction: (OtpAction) -> Unit,
    onNavigateUploadAvatarScreen: () -> Unit,
    resendVerificationCodeUiState: String?,
    resendVerificationCode: () -> Unit
) {
    LaunchedEffect(key1 = registrationState) {
        if (registrationState is UiState.Success) onNavigateUploadAvatarScreen()
        if (registrationState is UiState.Error) {
            SnackbarController.sendEvent(SnackbarEvent(registrationState.message))
        }
    }
    LaunchedEffect(resendVerificationCodeUiState) {
        if (resendVerificationCodeUiState != null) {
            SnackbarController.sendEvent(SnackbarEvent(resendVerificationCodeUiState))
        }
    }

    var secondsLeft by rememberSaveable { mutableStateOf(60) }
    val isTimerRunning = secondsLeft > 0
    LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            CrayonCard(
                fillColor = CrayonLavender.copy(alpha = 0.35f),
                shadow = CrayonCoral.copy(alpha = 0.55f),
                seed = 91,
                cornerRadius = 36.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CrayonSparkle(size = 22.dp, color = CrayonSun)
                    Text(
                        stringResource(R.string.verify_email_enter_code),
                        textAlign = TextAlign.Center,
                        color = PencilDark,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                    CrayonHeart(size = 18.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 33)
                }
            }
            CrayonFlower(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp),
                size = 24.dp,
                petalColor = CrayonMint,
                rotationDegrees = -12f,
                seed = 7
            )
            CrayonStar(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 4.dp),
                size = 20.dp,
                fillColor = CrayonSun,
                rotationDegrees = 16f,
                seed = 9
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            stringResource(R.string.verify_email_message, email),
            textAlign = TextAlign.Center,
            color = PencilSoft,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            otpState.code.forEachIndexed { index, number ->
                OtpInputField(
                    number = number,
                    focusRequester = focusRequesters[index],
                    onFocusChanged = { isFocused ->
                        if (isFocused) onAction(OtpAction.OnChangeFieldFocused(index))
                    },
                    onNumberChanged = { newNumber ->
                        onAction(OtpAction.OnEnterNumber(newNumber, index))
                    },
                    onKeyboardBack = { onAction(OtpAction.OnKeyboardBack) },
                    seed = 11 + index * 17,
                    accent = index,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        CrayonButton(
            onClick = {
                if (!isTimerRunning) {
                    secondsLeft = 60
                    resendVerificationCode()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isTimerRunning,
            fillColor = if (isTimerRunning) CrayonSky.copy(alpha = 0.4f) else CrayonSky,
            seed = 67
        ) {
            Text(
                text = if (isTimerRunning) {
                    stringResource(R.string.resend_verification_code_timer, secondsLeft)
                } else {
                    stringResource(R.string.resend_verification_code)
                },
                color = PencilDark,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 2.dp,
                    seed = 81,
                    wobbleAmount = 2.5f
                )
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (registrationState is UiState.Loading) {
            SmallLoadingIndicator(text = stringResource(R.string.verifying_code_loading))
        }
    }
}

@Preview
@Composable
fun VerifyEmailScreenPreview() {
    val focusRequesters = remember { List(6) { FocusRequester() } }
    WishesappTheme {
        VerifyEmailScreen(
            email = "ena@mail.ru",
            registrationState = UiState.Idle(),
            otpState = OtpState(),
            focusRequesters = focusRequesters,
            onAction = {},
            onNavigateUploadAvatarScreen = {},
            resendVerificationCode = {},
            resendVerificationCodeUiState = null,
        )
    }
}
