package com.vangelnum.wishes.features.auth.register.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonFlower
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun UploadAvatarScreen(
    modifier: Modifier = Modifier,
    registrationState: UiState<AuthResponse>,
    uploadAvatarState: UiState<String>,
    updateAvatarState: UiState<AuthResponse>,
    onNavigateToBunsScreen: () -> Unit,
    onEvent: (RegistrationEvent) -> Unit,
    onUpdateUserInfo: () -> Unit
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                selectedImageUri = it
                onEvent(RegistrationEvent.OnUploadAvatar(context, it))
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonStar(size = 26.dp, fillColor = CrayonSun, rotationDegrees = -10f, seed = 13)
            Text(
                stringResource(R.string.successful_registration),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 27,
                    wobbleAmount = 4f
                )
            )
            CrayonHeart(size = 22.dp, fillColor = CrayonCoral, rotationDegrees = 14f, seed = 17)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            stringResource(R.string.lets_add_a_photo),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = PencilSoft,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 3.5.dp,
                        cornerRadius = 90.dp,
                        fill = PaperWhite,
                        seed = 41,
                        wobbleAmount = 4f,
                        shadow = CrayonLavender.copy(alpha = 0.7f),
                        shadowOffset = 6.dp
                    )
                    .padding(6.dp)
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (uploadAvatarState is UiState.Success) {
                    AsyncImage(
                        model = uploadAvatarState.data,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (uploadAvatarState is UiState.Loading) {
                    SmallLoadingIndicator()
                } else {
                    Image(
                        painter = painterResource(R.drawable.defaultprofilephoto),
                        contentDescription = stringResource(R.string.default_avatar),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            CrayonStar(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp),
                size = 22.dp,
                fillColor = CrayonSun,
                rotationDegrees = 16f,
                seed = 51
            )
            CrayonFlower(
                modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 4.dp, start = 4.dp),
                size = 26.dp,
                petalColor = CrayonMint,
                rotationDegrees = -12f,
                seed = 63
            )
            CrayonSparkle(
                modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp),
                size = 18.dp,
                color = CrayonCoral
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (selectedImageUri != null && uploadAvatarState is UiState.Success) {
            Row(
                modifier = Modifier
                    .clickable {
                        selectedImageUri = null
                        onEvent(RegistrationEvent.OnBackToEmptyState)
                    }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CrayonSparkle(size = 14.dp, color = CrayonPeach)
                Text(
                    stringResource(R.string.delete_photo),
                    color = PencilDark,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.crayonUnderline(
                        color = CrayonPeach,
                        strokeWidth = 2.5.dp,
                        seed = 73,
                        wobbleAmount = 3f
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        CrayonButton(
            onClick = {
                singlePhotoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = updateAvatarState !is UiState.Loading,
            fillColor = CrayonSky,
            seed = 87
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrayonSparkle(size = 16.dp, color = CrayonSun)
                Text(
                    if (selectedImageUri != null) {
                        stringResource(R.string.select_another_photo_from_gallery)
                    } else {
                        stringResource(R.string.select_from_gallery)
                    },
                    color = PencilDark,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            ScribbleDot(color = CrayonLavender)
            Text(
                stringResource(R.string.or_text),
                color = PencilSoft,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
            ScribbleDot(color = CrayonMint)
            ScribbleDot(color = CrayonSun)
        }

        Spacer(modifier = Modifier.height(14.dp))

        CrayonButton(
            onClick = {
                if (selectedImageUri != null && uploadAvatarState is UiState.Success) {
                    onEvent(RegistrationEvent.OnUpdateAvatar(uploadAvatarState.data))
                    onNavigateToBunsScreen()
                } else {
                    onNavigateToBunsScreen()
                }
                onUpdateUserInfo()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = registrationState !is UiState.Loading,
            fillColor = CrayonCoral,
            seed = 111
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.continue_string),
                    color = PencilDark,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )
                if (registrationState is UiState.Loading || updateAvatarState is UiState.Loading) {
                    Spacer(modifier = Modifier.width(12.dp))
                    SmallLoadingIndicator()
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        listOfNotNull(
            (registrationState as? UiState.Error)?.message,
            (uploadAvatarState as? UiState.Error)?.message,
            (updateAvatarState as? UiState.Error)?.message
        ).forEach { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ScribbleDot(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 1.5.dp,
                cornerRadius = 10.dp,
                fill = color,
                seed = (color.hashCode() and 0x7fffffff) % 113,
                wobbleAmount = 2f,
                shadow = null
            )
    )
}

@Preview(showBackground = true)
@Composable
fun LoadAvatarScreenPreview() {
    MaterialTheme {
        UploadAvatarScreen(
            registrationState = UiState.Idle(),
            uploadAvatarState = UiState.Idle(),
            updateAvatarState = UiState.Idle(),
            onNavigateToBunsScreen = {},
            onEvent = {},
            onUpdateUserInfo = {}
        )
    }
}
