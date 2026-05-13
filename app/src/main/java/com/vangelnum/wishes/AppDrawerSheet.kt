package com.vangelnum.wishes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsCompat
import coil.compose.AsyncImage
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonScribbleLine
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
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
fun AppDrawerSheet(
    loginState: UiState<AuthResponse>,
    onCloseDrawer: () -> Unit,
    onNavigateSendingHistory: () -> Unit,
    onNavigateProfileScreen: () -> Unit,
    onNavigateToKeyLogsHistory: () -> Unit,
    onNavigateToWidgets: () -> Unit,
    onNavigateToShop: () -> Unit,
    onNavigateToFriends: () -> Unit,
    onExit: () -> Unit
) {
    val view = LocalView.current
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(view.rootWindowInsets, view)
            .getInsets(WindowInsetsCompat.Type.statusBars())
            .top.toDp()
    }
    val navigationBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(view.rootWindowInsets, view)
            .getInsets(WindowInsetsCompat.Type.navigationBars())
            .bottom.toDp()
    }

    ModalDrawerSheet(
        drawerContainerColor = PaperWhite,
        drawerContentColor = PencilDark,
        modifier = Modifier.padding(
            top = statusBarHeight,
            bottom = navigationBarHeight
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        14.dp,
                        Alignment.Start
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (loginState is UiState.Success) {
                        ProfileImage(
                            image = loginState.data.avatarUrl,
                            name = loginState.data.name
                        )
                    }
                }
                IconButton(onClick = onCloseDrawer) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.close_drawer),
                        tint = PencilDark
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrayonStar(size = 14.dp, fillColor = CrayonSun, rotationDegrees = -10f, seed = 3)
                CrayonScribbleLine(
                    modifier = Modifier.weight(1f).height(8.dp),
                    color = PencilSoft,
                    strokeWidth = 2.dp,
                    seed = 12
                )
                CrayonHeart(size = 14.dp, fillColor = CrayonCoral, rotationDegrees = 8f, seed = 7)
            }
            Spacer(modifier = Modifier.height(8.dp))
            CrayonDrawerItem(
                label = stringResource(R.string.profile),
                color = CrayonCoral,
                seed = 71,
                onClick = onNavigateProfileScreen
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(R.string.profile),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            CrayonDrawerItem(
                label = stringResource(R.string.sent_wishes),
                color = CrayonSky,
                seed = 89,
                onClick = onNavigateSendingHistory
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.sent_wishes),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            CrayonDrawerItem(
                label = stringResource(R.string.viewed_keys),
                color = CrayonMint,
                seed = 113,
                onClick = onNavigateToKeyLogsHistory
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_vpn_key_24),
                    contentDescription = stringResource(R.string.viewed_keys_icon),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            CrayonDrawerItem(
                label = stringResource(R.string.widgets),
                color = CrayonLavender,
                seed = 131,
                onClick = onNavigateToWidgets
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_widgets_24),
                    contentDescription = stringResource(R.string.widgets_icon),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            CrayonDrawerItem(
                label = stringResource(R.string.bonus),
                color = CrayonSun,
                seed = 149,
                onClick = onNavigateToShop
            ) {
                Icon(
                    painterResource(R.drawable.round_monetization_on_24),
                    contentDescription = stringResource(R.string.bonus),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            CrayonDrawerItem(
                label = stringResource(R.string.friends),
                color = CrayonCoral,
                seed = 167,
                onClick = onNavigateToFriends
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(R.string.friends),
                    tint = PencilDark
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            CrayonSparkle(
                modifier = Modifier.padding(start = 24.dp),
                size = 16.dp,
                color = CrayonLavender
            )
            Spacer(modifier = Modifier.height(6.dp))
            CrayonDrawerItem(
                label = stringResource(R.string.exit),
                color = CrayonPeach,
                seed = 173,
                onClick = onExit
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = stringResource(R.string.exit),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CrayonDrawerItem(
    label: String,
    color: Color,
    seed: Int,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 24.dp,
                fill = color.copy(alpha = 0.55f),
                seed = seed,
                wobbleAmount = 4f,
                shadow = PencilDark.copy(alpha = 0.5f),
                shadowOffset = 3.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            icon()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = PencilDark
        )
    }
}

@Composable
fun ProfileImage(modifier: Modifier = Modifier, image: String?, name: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = modifier
                .padding(start = 6.dp)
                .crayonBorder(
                    color = PencilDark,
                    strokeWidth = 3.dp,
                    cornerRadius = 60.dp,
                    fill = PaperWhite,
                    seed = 53,
                    wobbleAmount = 3.5f,
                    shadow = CrayonCoral.copy(alpha = 0.7f),
                    shadowOffset = 4.dp
                )
                .padding(4.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White, CircleShape)
        ) {
            if (image == null) {
                Image(
                    painter = painterResource(R.drawable.defaultprofilephoto),
                    contentDescription = stringResource(R.string.default_avatar),
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                AsyncImage(
                    model = image,
                    contentDescription = stringResource(R.string.user_avatar),
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = PencilDark
        )
    }
}
