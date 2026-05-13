package com.vangelnum.wishes

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.features.auth.core.model.AuthResponse
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    modifier: Modifier = Modifier,
    loginState: UiState<AuthResponse>,
    onBack: () -> Unit,
    showMenuIcon: Boolean,
    scope: CoroutineScope,
    drawerState: DrawerState
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            titleContentColor = PencilDark,
            navigationIconContentColor = PencilDark,
            actionIconContentColor = PencilDark
        ),
        actions = {
            val coins = when {
                loginState is UiState.Success -> loginState.data.coins
                else -> null
            }
            coins?.let {
                CoinDisplay(coins = it)
            }
        },
        navigationIcon = {
            if (showMenuIcon) {
                IconButton(onClick = {
                    scope.launch {
                        drawerState.apply {
                            if (isClosed) open() else close()
                        }
                    }
                }) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = null,
                        tint = PencilDark
                    )
                }
            } else {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PencilDark
                    )
                }
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CrayonStar(
                    size = 22.dp,
                    fillColor = CrayonSun,
                    rotationDegrees = -14f,
                    seed = 17
                )
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.height(36.dp)
                )
                CrayonStar(
                    size = 18.dp,
                    fillColor = CrayonCoral,
                    rotationDegrees = 22f,
                    seed = 41
                )
            }
        }
    )
}

@Composable
private fun CoinDisplay(coins: Int) {
    Row(
        modifier = Modifier
            .padding(end = 10.dp)
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 30.dp,
                fill = PaperWhite,
                seed = 33,
                wobbleAmount = 3f,
                shadow = PencilDark.copy(alpha = 0.6f),
                shadowOffset = 2.5.dp
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            coins.toString(),
            color = PencilDark,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
        )
        Image(
            painter = painterResource(R.drawable.coin),
            contentDescription = "coin",
            modifier = Modifier.size(24.dp)
        )
    }
}
