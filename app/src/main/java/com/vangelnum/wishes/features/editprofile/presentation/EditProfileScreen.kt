package com.vangelnum.wishes.features.editprofile.presentation

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonFlower
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonScribbleLine
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.CrayonTextField
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun EditProfileScreen(
    userAvatarUrl: String,
    userName: String,
    userEmail: String,
    onEditUserInfo: (
        userName: String,
        userEmail: String,
        avatar: String,
        newPassword: String,
        currentPassword: String
    ) -> Unit,
    editProfileState: UiState<AuthResponse>,
    onBackToEmptyState: () -> Unit,
    onNavigateToHome: () -> Unit,
    onUploadAvatar: (imageUri: Uri, context: Context) -> Unit,
    uploadAvatarState: UiState<String>
) {
    when (editProfileState) {
        is UiState.Error -> {
            ErrorScreen(
                editProfileState.message,
                buttonMessage = stringResource(R.string.back_button),
                onButtonClick = { onBackToEmptyState() }
            )
        }
        is UiState.Idle -> {
            EditProfileContent(
                userAvatarUrl = userAvatarUrl,
                userName = userName,
                userEmail = userEmail,
                onEditUserInfo = onEditUserInfo,
                onUploadAvatar = onUploadAvatar,
                uploadAvatarState = uploadAvatarState
            )
        }
        is UiState.Loading -> {
            LoadingScreen(stringResource(R.string.update_profile_waiting))
        }
        is UiState.Success -> ProfileUpdateSuccess(onNavigateToHome)
    }
}

@Composable
private fun ProfileUpdateSuccess(onNavigateToHome: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .crayonBorder(
                            color = PencilDark,
                            strokeWidth = 3.5.dp,
                            cornerRadius = 80.dp,
                            fill = CrayonMint.copy(alpha = 0.35f),
                            seed = 119,
                            wobbleAmount = 4.5f,
                            shadow = CrayonCoral.copy(alpha = 0.7f),
                            shadowOffset = 6.dp
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.happystate),
                        contentDescription = null,
                        modifier = Modifier.size(110.dp)
                    )
                }
                CrayonStar(
                    modifier = Modifier.align(Alignment.TopEnd),
                    size = 22.dp, fillColor = CrayonSun, rotationDegrees = 14f, seed = 7
                )
                CrayonHeart(
                    modifier = Modifier.align(Alignment.BottomStart),
                    size = 20.dp, fillColor = CrayonCoral, rotationDegrees = -10f, seed = 11
                )
            }
            Text(
                stringResource(R.string.profile_updated_successfully),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 41,
                    wobbleAmount = 4f
                )
            )
            Text(
                stringResource(R.string.profile_update_success_subtitle),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = PencilSoft,
                textAlign = TextAlign.Center
            )
            CrayonButton(
                onClick = onNavigateToHome,
                modifier = Modifier.fillMaxWidth(),
                fillColor = CrayonCoral,
                seed = 79
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CrayonSparkle(size = 16.dp, color = CrayonSun)
                    Text(
                        stringResource(R.string.back_to_home),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = PencilDark
                    )
                }
            }
        }
    }
}

@Composable
fun EditProfileContent(
    userAvatarUrl: String,
    userName: String,
    userEmail: String,
    onEditUserInfo: (
        userName: String,
        userEmail: String,
        avatar: String,
        newPassword: String,
        currentPassword: String
    ) -> Unit,
    onUploadAvatar: (imageUri: Uri, context: Context) -> Unit,
    uploadAvatarState: UiState<String>
) {
    val context = LocalContext.current

    var editableUserName by rememberSaveable { mutableStateOf(userName) }
    var editableEmail by rememberSaveable { mutableStateOf(userEmail) }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var currentPassword by rememberSaveable { mutableStateOf("") }

    var selectedImageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var newAvatarUrl by rememberSaveable { mutableStateOf<String?>(null) }
    val isAvatarUploading = uploadAvatarState is UiState.Loading

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                selectedImageUri = uri
                onUploadAvatar(uri, context)
            }
        }
    )

    LaunchedEffect(uploadAvatarState) {
        if (uploadAvatarState is UiState.Success) {
            newAvatarUrl = uploadAvatarState.data
        }
    }

    val focusRequesterName = remember { FocusRequester() }
    val focusRequesterEmail = remember { FocusRequester() }
    val focusRequesterNewPassword = remember { FocusRequester() }
    val focusRequesterCurrentPassword = remember { FocusRequester() }

    var isNewPasswordVisible by remember { mutableStateOf(false) }
    var isCurrentPasswordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonSparkle(size = 22.dp, color = CrayonSun)
            Text(
                stringResource(R.string.profile_editing),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 17,
                    wobbleAmount = 4f
                )
            )
            CrayonHeart(size = 20.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 21)
        }
        Spacer(modifier = Modifier.height(20.dp))

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 3.5.dp,
                        cornerRadius = 80.dp,
                        fill = PaperWhite,
                        seed = 53,
                        wobbleAmount = 4f,
                        shadow = CrayonLavender.copy(alpha = 0.7f),
                        shadowOffset = 6.dp
                    )
                    .padding(6.dp)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(enabled = !isAvatarUploading) {
                        imagePickerLauncher.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {
                SubcomposeAsyncImage(
                    model = selectedImageUri ?: newAvatarUrl ?: userAvatarUrl,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    contentDescription = stringResource(R.string.user_avatar),
                    loading = { SmallLoadingIndicator(modifier = Modifier.fillMaxSize()) }
                )
            }
            CrayonStar(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp),
                size = 22.dp, fillColor = CrayonSun, rotationDegrees = 16f, seed = 73
            )
            CrayonFlower(
                modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 2.dp, start = 2.dp),
                size = 24.dp, petalColor = CrayonMint, rotationDegrees = -10f, seed = 81
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.5.dp,
                        cornerRadius = 18.dp,
                        fill = CrayonCoral,
                        seed = 97,
                        wobbleAmount = 3f,
                        shadow = PencilDark.copy(alpha = 0.55f),
                        shadowOffset = 2.5.dp
                    )
                    .clickable(enabled = !isAvatarUploading) {
                        imagePickerLauncher.launch("image/*")
                    }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit_avatar),
                    tint = PencilDark,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CrayonStar(size = 12.dp, fillColor = CrayonSun, rotationDegrees = -8f, seed = 41)
            CrayonScribbleLine(
                modifier = Modifier.height(8.dp).weight(1f),
                color = PencilSoft,
                strokeWidth = 2.dp,
                seed = 31
            )
            CrayonHeart(size = 12.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 51)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CrayonInputField(
                labelResId = R.string.username,
                placeholderResId = R.string.enter_your_name,
                value = editableUserName,
                onValueChange = { editableUserName = it },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusRequesterEmail.requestFocus() }),
                focusRequester = focusRequesterName
            )
            CrayonInputField(
                labelResId = R.string.email,
                placeholderResId = R.string.enter_your_email,
                value = editableEmail,
                onValueChange = { editableEmail = it },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusRequesterNewPassword.requestFocus() }),
                focusRequester = focusRequesterEmail
            )
            CrayonInputField(
                labelResId = R.string.new_password,
                placeholderResId = R.string.enter_new_password_optional,
                value = newPassword,
                onValueChange = { newPassword = it.trim() },
                visualTransformation = if (isNewPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusRequesterCurrentPassword.requestFocus() }),
                focusRequester = focusRequesterNewPassword,
                trailingIcon = {
                    val image = if (isNewPasswordVisible) R.drawable.visibility else R.drawable.visibility_off
                    IconButton(onClick = { isNewPasswordVisible = !isNewPasswordVisible }) {
                        Icon(
                            painter = painterResource(image),
                            contentDescription = stringResource(R.string.toggle_password_visibility),
                            tint = PencilSoft
                        )
                    }
                }
            )
            CrayonInputField(
                labelResId = R.string.current_password,
                placeholderResId = R.string.enter_current_password_to_save,
                value = currentPassword,
                onValueChange = { currentPassword = it.trim() },
                visualTransformation = if (isCurrentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                focusRequester = focusRequesterCurrentPassword,
                trailingIcon = {
                    val image = if (isCurrentPasswordVisible) R.drawable.visibility else R.drawable.visibility_off
                    IconButton(onClick = { isCurrentPasswordVisible = !isCurrentPasswordVisible }) {
                        Icon(
                            painter = painterResource(image),
                            contentDescription = stringResource(R.string.toggle_password_visibility),
                            tint = PencilSoft
                        )
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        CrayonButton(
            onClick = {
                val avatarUrlToSave = newAvatarUrl ?: userAvatarUrl
                onEditUserInfo(
                    editableUserName.trim(),
                    editableEmail.trim(),
                    avatarUrlToSave,
                    newPassword.trim(),
                    currentPassword.trim()
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isAvatarUploading && currentPassword.isNotBlank(),
            fillColor = CrayonCoral,
            seed = 167
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CrayonSparkle(size = 16.dp, color = CrayonSun)
                Text(
                    stringResource(R.string.save_changes),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = PencilDark
                )
            }
        }
    }
}

@Composable
private fun CrayonInputField(
    @StringRes labelResId: Int,
    @StringRes placeholderResId: Int,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null,
    focusRequester: FocusRequester
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(labelResId),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = PencilDark,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )
        CrayonTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier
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
}
