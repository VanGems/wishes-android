package com.vangelnum.wishes.features.auth.login.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.SnackbarController
import com.vangelnum.wishes.core.presentation.SnackbarEvent
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.CrayonTextField
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import com.vangelnum.wishes.features.auth.register.presentation.VerticalSpacer
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSkySoft
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun LoginScreen(
    loginState: UiState<AuthResponse>,
    onNavigateToHomeScreen: () -> Unit,
    onEvent: (LoginEvent) -> Unit,
    onNavigateToRegisterScreen: () -> Unit
) {
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val passwordVisible = remember { mutableStateOf(false) }
    val focusRequesterEmail = remember { FocusRequester() }
    val focusRequesterPassword = remember { FocusRequester() }

    LaunchedEffect(loginState) {
        if (loginState is UiState.Error) {
            SnackbarController.sendEvent(
                event = SnackbarEvent(
                    message = loginState.message
                )
            )
            onEvent(LoginEvent.OnBackToEmptyState)
        }
        if (loginState is UiState.Success) {
            onNavigateToHomeScreen()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Spacer(modifier = Modifier.size(8.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 3.5.dp,
                        cornerRadius = 80.dp,
                        fill = CrayonSkySoft,
                        seed = 23,
                        wobbleAmount = 4.5f,
                        shadow = CrayonCoral.copy(alpha = 0.7f),
                        shadowOffset = 6.dp
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.wishes),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = PencilDark
                )
            }
            CrayonStar(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 32.dp),
                size = 24.dp,
                fillColor = CrayonSun,
                rotationDegrees = -12f,
                seed = 5
            )
            CrayonSparkle(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 6.dp, start = 40.dp),
                size = 20.dp,
                color = CrayonMint
            )
        }
        VerticalSpacer(20.dp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                stringResource(R.string.login),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 17,
                    wobbleAmount = 4f
                )
            )
            CrayonHeart(size = 26.dp, fillColor = CrayonCoral, rotationDegrees = 14f, seed = 31)
        }
        VerticalSpacer(6.dp)
        Text(
            stringResource(R.string.login_to_countinue),
            color = PencilSoft,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
        )
        VerticalSpacer(22.dp)

        InputLoginTextField(
            labelResId = R.string.email,
            placeholderResId = R.string.enter_your_email,
            state = email,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusRequesterPassword.requestFocus() }),
            focusRequester = focusRequesterEmail
        )
        VerticalSpacer(16.dp)

        InputLoginTextField(
            labelResId = R.string.password,
            placeholderResId = R.string.enter_password,
            state = password,
            visualTransformation = if (passwordVisible.value) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                onEvent(LoginEvent.OnLoginUser(email.value, password.value))
            }),
            focusRequester = focusRequesterPassword,
            trailingIcon = {
                val image =
                    if (passwordVisible.value) R.drawable.visibility else R.drawable.visibility_off
                IconButton(onClick = {
                    passwordVisible.value = !passwordVisible.value
                }) {
                    Icon(painter = painterResource(image), contentDescription = null, tint = PencilSoft)
                }
            }
        )
        VerticalSpacer(24.dp)
        CrayonButton(
            onClick = {
                onEvent(LoginEvent.OnLoginUser(email.value, password.value))
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = loginState !is UiState.Loading,
            fillColor = CrayonCoral,
            seed = 51
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.login),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = PencilDark
                )
                if (loginState is UiState.Loading) {
                    Spacer(modifier = Modifier.width(12.dp))
                    SmallLoadingIndicator()
                }
            }
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier
                    .padding(bottom = 18.dp)
                    .clickable { onNavigateToRegisterScreen() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrayonStar(size = 16.dp, fillColor = CrayonSky, rotationDegrees = -10f, seed = 65)
                Text(
                    stringResource(R.string.dont_have_an_account),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = PencilDark,
                    modifier = Modifier.crayonUnderline(
                        color = CrayonSky,
                        strokeWidth = 2.5.dp,
                        seed = 27,
                        wobbleAmount = 3f
                    )
                )
                CrayonHeart(size = 14.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 83)
            }
        }
    }
}


@Composable
fun InputLoginTextField(
    @StringRes labelResId: Int,
    @StringRes placeholderResId: Int,
    state: MutableState<String>,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    focusRequester: FocusRequester
) {
    Text(
        stringResource(labelResId),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
        color = PencilDark
    )
    VerticalSpacer(6.dp)
    CrayonTextField(
        value = state.value,
        onValueChange = { state.value = it.trim() },
        singleLine = true,
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        placeholder = {
            Text(
                stringResource(placeholderResId),
                color = PencilSoft,
                style = MaterialTheme.typography.bodyLarge
            )
        },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon
    )
}
