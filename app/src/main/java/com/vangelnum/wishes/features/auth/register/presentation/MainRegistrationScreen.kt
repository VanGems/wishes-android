package com.vangelnum.wishes.features.auth.register.presentation

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.SnackbarController
import com.vangelnum.wishes.core.presentation.SnackbarEvent
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonFlower
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.CrayonTextField
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.register.data.model.RegistrationRequest
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonMintSoft
import com.vangelnum.wishes.ui.theme.CrayonRed
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun RegistrationScreen(
    onNavigateToLoginPage: () -> Unit,
    onNavigateToVerifyEmail: (email: String, password: String) -> Unit,
    pendingRegistrationState: UiState<String>,
    onEvent: (RegistrationEvent) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var isNameValid by remember { mutableStateOf(true) }
    var isEmailValid by remember { mutableStateOf(true) }
    var isPasswordValid by remember { mutableStateOf(true) }

    RegistrationContent(
        name = name,
        email = email,
        password = password,
        passwordVisible = passwordVisible,
        isNameValid = isNameValid,
        isEmailValid = isEmailValid,
        isPasswordValid = isPasswordValid,
        onNameChange = { newName ->
            name = newName.trim()
        },
        onEmailChange = { newEmail ->
            email = newEmail.trim()
        },
        onPasswordChange = { newPassword ->
            password = newPassword.trim()
        },
        onPasswordVisibleChange = { newPasswordVisible ->
            passwordVisible = newPasswordVisible
        },
        onNavigateToLoginPage = onNavigateToLoginPage,
        onRegisterClick = {
            isNameValid = name.length in 2..24 && name.isNotBlank()
            isEmailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
            isPasswordValid = password.length in 8..24 && password.isNotBlank()

            if (isNameValid && isEmailValid && isPasswordValid) {
                onEvent(
                    RegistrationEvent.OnRegisterUser(
                        RegistrationRequest(name, email, password)
                    )
                )
            }
        },
        pendingRegistrationState = pendingRegistrationState
    )

    LaunchedEffect(key1 = pendingRegistrationState) {
        if (pendingRegistrationState is UiState.Success) {
            onNavigateToVerifyEmail(email, password)
            onEvent(RegistrationEvent.OnBackToEmptyState)
        }
    }
}

@Composable
fun RegistrationContent(
    modifier: Modifier = Modifier,
    name: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    isNameValid: Boolean,
    isEmailValid: Boolean,
    isPasswordValid: Boolean,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibleChange: (Boolean) -> Unit,
    onNavigateToLoginPage: () -> Unit,
    onRegisterClick: () -> Unit,
    pendingRegistrationState: UiState<String>
) {
    val focusRequesterName = remember { FocusRequester() }
    val focusRequesterEmail = remember { FocusRequester() }
    val focusRequesterPassword = remember { FocusRequester() }

    LaunchedEffect(pendingRegistrationState) {
        if (pendingRegistrationState is UiState.Error) {
            SnackbarController.sendEvent(
                SnackbarEvent(
                    message = pendingRegistrationState.message
                )
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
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
                        fill = CrayonMintSoft,
                        seed = 29,
                        wobbleAmount = 4.5f,
                        shadow = CrayonLavender.copy(alpha = 0.7f),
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
            CrayonFlower(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 0.dp, start = 28.dp),
                size = 30.dp,
                petalColor = CrayonCoral,
                rotationDegrees = -8f,
                seed = 4
            )
            CrayonStar(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 4.dp, end = 36.dp),
                size = 22.dp,
                fillColor = CrayonSun,
                rotationDegrees = 18f,
                seed = 6
            )
        }
        VerticalSpacer(18.dp)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                stringResource(R.string.register_title),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonMint,
                    strokeWidth = 4.dp,
                    seed = 22,
                    wobbleAmount = 4f
                )
            )
            CrayonSparkle(size = 22.dp, color = CrayonCoral)
        }
        VerticalSpacer(6.dp)
        Text(
            stringResource(R.string.register_subtitle),
            color = PencilSoft,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
        )
        VerticalSpacer(20.dp)

        InputTextField(
            labelResId = R.string.username,
            placeholderResId = R.string.enter_your_name,
            value = name,
            onValueChange = onNameChange,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusRequesterEmail.requestFocus() }),
            focusRequester = focusRequesterName,
            isError = !isNameValid,
            errorMessage = if (!isNameValid) stringResource(R.string.name_invalid) else null
        )
        VerticalSpacer(14.dp)

        InputTextField(
            labelResId = R.string.email,
            placeholderResId = R.string.enter_your_email,
            value = email,
            onValueChange = onEmailChange,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusRequesterPassword.requestFocus() }),
            focusRequester = focusRequesterEmail,
            isError = !isEmailValid,
            errorMessage = if (!isEmailValid) stringResource(R.string.email_invalid) else null
        )
        VerticalSpacer(14.dp)

        InputTextField(
            labelResId = R.string.password,
            placeholderResId = R.string.enter_password,
            value = password,
            onValueChange = onPasswordChange,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                if (isNameValid && isEmailValid && isPasswordValid) {
                    onRegisterClick()
                }
            }),
            focusRequester = focusRequesterPassword,
            trailingIcon = {
                val image =
                    if (passwordVisible) R.drawable.visibility else R.drawable.visibility_off
                IconButton(onClick = {
                    onPasswordVisibleChange(!passwordVisible)
                }) {
                    Icon(painter = painterResource(image), contentDescription = null, tint = PencilSoft)
                }
            },
            isError = !isPasswordValid,
            errorMessage = if (!isPasswordValid) stringResource(R.string.password_invalid) else null
        )
        VerticalSpacer(22.dp)
        CrayonButton(
            onClick = { onRegisterClick() },
            modifier = Modifier.fillMaxWidth(),
            enabled = pendingRegistrationState !is UiState.Loading,
            fillColor = CrayonSky,
            seed = 73
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.continue_string),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = PencilDark
                )
                if (pendingRegistrationState is UiState.Loading) {
                    Spacer(modifier = Modifier.width(12.dp))
                    SmallLoadingIndicator()
                }
            }
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Row(
                modifier = Modifier
                    .padding(bottom = 18.dp)
                    .clickable { onNavigateToLoginPage() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.already_have_account),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = PencilDark,
                    modifier = Modifier.crayonUnderline(
                        color = CrayonCoral,
                        strokeWidth = 2.5.dp,
                        seed = 35,
                        wobbleAmount = 3f
                    )
                )
            }
        }
    }
}

@Composable
fun VerticalSpacer(height: Dp) {
    Spacer(modifier = Modifier.height(height))
}

@Composable
fun InputTextField(
    @StringRes labelResId: Int,
    @StringRes placeholderResId: Int,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    focusRequester: FocusRequester,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    Text(
        stringResource(labelResId),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
        color = PencilDark
    )
    VerticalSpacer(6.dp)
    CrayonTextField(
        value = value,
        onValueChange = onValueChange,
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
        trailingIcon = trailingIcon,
        isError = isError
    )
    if (isError && errorMessage != null) {
        Text(
            text = errorMessage,
            color = CrayonRed,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(start = 18.dp, top = 4.dp)
        )
    }
}
