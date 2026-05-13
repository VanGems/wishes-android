package com.vangelnum.wishes.features.profile.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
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
fun ProfileScreen(
    userInfoState: UiState<AuthResponse>,
    onNavigateEditProfilePage: () -> Unit,
    onLogoutAllDevices: () -> Unit
) {
    when (userInfoState) {
        is UiState.Error -> ErrorScreen(userInfoState.message)
        is UiState.Loading -> LoadingScreen(stringResource(R.string.loading_profile))
        is UiState.Success -> {
            ProfileContent(
                data = userInfoState.data,
                onNavigateEditProfilePage = onNavigateEditProfilePage,
                onLogoutAllDevices = onLogoutAllDevices
            )
        }

        is UiState.Idle -> {}
    }
}

@Composable
fun ProfileContent(
    data: AuthResponse,
    onNavigateEditProfilePage: () -> Unit,
    onLogoutAllDevices: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 3.5.dp,
                        cornerRadius = 70.dp,
                        fill = PaperWhite,
                        seed = 211,
                        wobbleAmount = 4f,
                        shadow = CrayonCoral.copy(alpha = 0.7f),
                        shadowOffset = 6.dp
                    )
                    .padding(6.dp)
                    .size(118.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                AsyncImage(
                    model = data.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            CrayonStar(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp),
                size = 24.dp,
                fillColor = CrayonSun,
                rotationDegrees = 14f,
                seed = 12
            )
            CrayonHeart(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 4.dp, start = 4.dp),
                size = 22.dp,
                fillColor = CrayonCoral,
                rotationDegrees = -10f,
                seed = 7
            )
            CrayonFlower(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 8.dp, start = 0.dp),
                size = 24.dp,
                petalColor = CrayonLavender,
                seed = 33
            )
            CrayonSparkle(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 8.dp, end = 0.dp),
                size = 20.dp,
                color = CrayonMint
            )
        }
        Spacer(modifier = Modifier.size(4.dp))
        Text(
            text = data.name,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
            color = PencilDark,
            modifier = Modifier.crayonUnderline(
                color = CrayonCoral,
                strokeWidth = 4.dp,
                seed = 47,
                wobbleAmount = 4f
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CrayonSparkle(size = 14.dp, color = CrayonSky)
            Text(
                text = data.email,
                color = PencilSoft,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
        Spacer(modifier = Modifier.size(8.dp))
        ProfileStatsRow(
            coins = data.coins,
            streak = data.dailyLoginBonusStreak,
            wishesCreated = data.wishesCreatedCount
        )
        Spacer(modifier = Modifier.size(8.dp))
        CrayonButton(
            onClick = onNavigateEditProfilePage,
            fillColor = CrayonMint,
            modifier = Modifier.fillMaxWidth(0.7f),
            seed = 91
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = PencilDark
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    stringResource(R.string.edit_profile),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark
                )
            }
        }
        CrayonButton(
            onClick = { showLogoutDialog = true },
            fillColor = CrayonPeach,
            modifier = Modifier.fillMaxWidth(0.7f),
            seed = 197
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = PencilDark
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    stringResource(R.string.logout_all_devices),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_all_dialog_title)) },
            text = { Text(stringResource(R.string.logout_all_dialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogoutAllDevices()
                }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun ProfileStatsRow(coins: Int, streak: Int, wishesCreated: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        ProfileStatCard(
            value = coins.toString(),
            label = stringResource(R.string.profile_coins),
            accent = CrayonSun,
            seed = 311
        )
        ProfileStatCard(
            value = streak.toString(),
            label = stringResource(R.string.profile_login_streak),
            accent = CrayonSky,
            seed = 317
        )
        ProfileStatCard(
            value = wishesCreated.toString(),
            label = stringResource(R.string.profile_wishes_created),
            accent = CrayonLavender,
            seed = 331
        )
    }
}

@Composable
private fun ProfileStatCard(value: String, label: String, accent: Color, seed: Int) {
    Column(
        modifier = Modifier
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 20.dp,
                fill = accent.copy(alpha = 0.45f),
                seed = seed,
                wobbleAmount = 3f,
                shadow = PencilDark.copy(alpha = 0.4f),
                shadowOffset = 3.dp
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = PencilDark
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PencilSoft
        )
    }
}
