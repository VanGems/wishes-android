package com.vangelnum.wishes.features.userwishviewhistory.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonPalette
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.core.model.User
import com.vangelnum.wishes.features.home.getwish.data.model.Wish
import com.vangelnum.wishes.features.userwishviewhistory.data.model.ViewHistory
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ViewHistoryScreen(
    state: UiState<List<ViewHistory>>,
    onLoadViewHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        is UiState.Idle -> onLoadViewHistory()
        is UiState.Error -> ErrorScreen(state.message)
        is UiState.Loading -> LoadingScreen(stringResource(R.string.view_history_loading_message))
        is UiState.Success -> {
            if (state.data.isEmpty()) ViewHistoryEmpty()
            else ViewHistoryContent(state.data, modifier)
        }
    }
}

@Composable
fun ViewHistoryEmpty() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonStar(size = 22.dp, fillColor = CrayonSun, rotationDegrees = -10f, seed = 5)
            Text(
                stringResource(R.string.view_history_empty_message),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                textAlign = TextAlign.Center,
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 19,
                    wobbleAmount = 4f
                )
            )
            CrayonHeart(size = 18.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 11)
        }
        Image(
            painter = painterResource(R.drawable.emptystate),
            contentDescription = stringResource(R.string.view_history_empty_image_description)
        )
    }
}

private fun formatViewTime(viewTime: String): String {
    val inputFormatter = DateTimeFormatter.ISO_DATE_TIME
    val outputFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm", Locale.getDefault())
    val dateTime = LocalDateTime.parse(viewTime, inputFormatter)
    return dateTime.format(outputFormatter)
}

@Composable
fun ViewHistoryContent(data: List<ViewHistory>, modifier: Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                CrayonSparkle(size = 18.dp, color = CrayonSun)
                Text(
                    stringResource(R.string.view_history),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark,
                    modifier = Modifier.crayonUnderline(
                        color = CrayonCoral,
                        strokeWidth = 4.dp,
                        seed = 17,
                        wobbleAmount = 4f
                    )
                )
            }
        }
        items(data, key = { it.id.toString() + it.viewTime }) { view ->
            ViewHistoryItem(viewHistory = view)
        }
    }
}

@Composable
fun ViewHistoryItem(viewHistory: ViewHistory) {
    val seed = (viewHistory.id.toInt() * 17 + viewHistory.viewer.name.hashCode()) and 0x7fffffff
    val accent = CrayonPalette.pick(seed)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 24.dp,
                fill = PaperWhite,
                seed = seed % 211,
                wobbleAmount = 3.5f,
                shadow = accent.copy(alpha = 0.7f),
                shadowOffset = 4.dp
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .crayonBorder(
                    color = PencilDark,
                    strokeWidth = 2.5.dp,
                    cornerRadius = 36.dp,
                    fill = PaperWhite,
                    seed = seed % 89 + 11,
                    wobbleAmount = 3f
                )
                .padding(3.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            if (viewHistory.viewer.avatarUrl != null) {
                AsyncImage(
                    model = viewHistory.viewer.avatarUrl,
                    contentDescription = stringResource(R.string.user_icon_description),
                    modifier = Modifier.size(56.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.defaultprofilephoto),
                    contentDescription = stringResource(R.string.user_icon_description),
                    modifier = Modifier.size(56.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = viewHistory.viewer.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark
            )
            if (!viewHistory.viewer.email.isNullOrBlank()) {
                Text(
                    text = viewHistory.viewer.email,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = PencilSoft
                )
            }
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CrayonSparkle(size = 12.dp, color = accent)
                Text(
                    text = "${formatViewTime(viewHistory.viewTime)} (UTC+0)",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = PencilSoft
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ViewHistoryContentPreview() {
    ViewHistoryContent(
        listOf(
            ViewHistory(
                id = 1,
                viewer = User(
                    id = 55, name = "Anna", email = "anna@mail.ru", avatarUrl = null,
                    role = "USER", coins = 500, isEmailVerified = true
                ),
                wishOwner = User(
                    id = 1, name = "admin", email = "vangelnum@gmail.com", avatarUrl = null,
                    role = "ADMIN", coins = 950, isEmailVerified = true
                ),
                wish = Wish(
                    id = 1, text = "Happy!",
                    user = User(1, "admin", null, "vangelnum@gmail.com", "ADMIN", 950, true),
                    wishDate = "2025-01-25", image = "",
                    openDate = "2025-01-25", maxViewers = null, isBlurred = true, cost = 10
                ),
                viewTime = "2025-01-25T21:45:28.159775"
            )
        ),
        Modifier
    )
}
