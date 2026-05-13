package com.vangelnum.wishes.features.keylogshistory.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import com.vangelnum.wishes.features.auth.core.utils.copyKey
import com.vangelnum.wishes.features.keylogshistory.data.model.KeyLogsHistory
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyLogsHistoryScreen(
    state: UiState<List<KeyLogsHistory>>,
    isRefreshing: Boolean,
    onSearchByKey: (key: String) -> Unit,
    onEvent: (KeyLogsHistoryEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onEvent(KeyLogsHistoryEvent.OnRefresh) },
        modifier = modifier
    ) {
        when (state) {
            is UiState.Error -> ErrorScreen(stringResource(R.string.key_logs_history_error_message))
            is UiState.Idle -> {}
            is UiState.Loading -> LoadingScreen(stringResource(R.string.key_logs_history_loading_message))
            is UiState.Success -> {
                if (state.data.isEmpty()) KeyLogsHistoryEmpty()
                else KeyLogsHistoryContent(state.data, onSearchByKey, Modifier)
            }
        }
    }
}

@Composable
fun KeyLogsHistoryEmpty() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonStar(size = 22.dp, fillColor = CrayonSun, rotationDegrees = -10f, seed = 7)
            Text(
                stringResource(R.string.key_logs_history_empty_list),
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
            CrayonHeart(size = 18.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 23)
        }
        Image(
            painter = painterResource(R.drawable.emptystate),
            contentDescription = stringResource(R.string.key_logs_history_empty_image_description)
        )
    }
}

@Composable
fun KeyLogsHistoryContent(
    data: List<KeyLogsHistory>,
    onSearchByKey: (key: String) -> Unit,
    modifier: Modifier
) {
    val showDuplicatesState = remember { mutableStateOf(false) }
    val sortedData = remember(data) { data.sortedByDescending { it.id } }
    val filteredData = remember(showDuplicatesState.value, sortedData) {
        if (showDuplicatesState.value) sortedData else sortedData.distinctBy { it.key }
    }

    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            CrayonSparkle(size = 20.dp, color = CrayonSun)
            Text(
                text = stringResource(R.string.key_logs_history_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 31,
                    wobbleAmount = 4f
                )
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .crayonBorder(
                    color = PencilDark,
                    strokeWidth = 2.5.dp,
                    cornerRadius = 24.dp,
                    fill = PaperWhite,
                    seed = 49,
                    wobbleAmount = 3f,
                    shadow = PencilDark.copy(alpha = 0.4f),
                    shadowOffset = 3.dp
                )
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(R.string.key_logs_history_show_duplicates),
                color = PencilDark,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Switch(
                checked = showDuplicatesState.value,
                onCheckedChange = { showDuplicatesState.value = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PaperWhite,
                    checkedTrackColor = CrayonCoral,
                    checkedBorderColor = PencilDark,
                    uncheckedThumbColor = PaperWhite,
                    uncheckedTrackColor = PaperWhite,
                    uncheckedBorderColor = PencilDark
                )
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filteredData, key = { it.id }) { keyLogsInfo ->
                KeyLogsHistoryCard(keyLogsInfo, onSearchByKey, Modifier.animateItem())
            }
        }
    }
}

@Composable
fun KeyLogsHistoryCard(
    keyLogsInfo: KeyLogsHistory,
    onSearchByKey: (key: String) -> Unit,
    modifier: Modifier
) {
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val seed = (keyLogsInfo.id * 23 + keyLogsInfo.key.hashCode()) and 0x7fffffff
    val accent = CrayonPalette.pick(seed)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 24.dp,
                fill = accent.copy(alpha = 0.30f),
                seed = seed % 211,
                wobbleAmount = 3.5f,
                shadow = PencilDark.copy(alpha = 0.5f),
                shadowOffset = 4.dp
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = keyLogsInfo.key,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark
            )
            val viewedAtDateTime = LocalDateTime.parse(keyLogsInfo.viewedAt, DateTimeFormatter.ISO_DATE_TIME)
            val formattedDate = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").format(viewedAtDateTime)
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CrayonSparkle(size = 10.dp, color = CrayonSun)
                Text(
                    text = stringResource(R.string.key_logs_history_viewed_at, formattedDate),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = PencilSoft
                )
            }
        }
        IconCircle(
            seed = seed % 79,
            onClick = { copyKey(clipboardManager, keyLogsInfo.key, scope, context) }
        ) {
            Icon(
                painter = painterResource(R.drawable.baseline_content_copy_24),
                contentDescription = stringResource(R.string.copy_key_description),
                tint = PencilDark
            )
        }
        Spacer(modifier = Modifier.padding(horizontal = 3.dp))
        IconCircle(
            seed = seed % 53 + 7,
            onClick = { onSearchByKey(keyLogsInfo.key) }
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.key_logs_history_search_icon_description),
                tint = PencilDark
            )
        }
    }
}

@Composable
private fun IconCircle(seed: Int, onClick: () -> Unit, content: @Composable () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.crayonBorder(
            color = PencilDark,
            strokeWidth = 2.dp,
            cornerRadius = 22.dp,
            fill = PaperWhite,
            seed = seed,
            wobbleAmount = 3f,
            shadow = PencilDark.copy(alpha = 0.35f),
            shadowOffset = 2.5.dp
        )
    ) { content() }
}

@Preview(showBackground = true)
@Composable
fun KeyLogsHistoryScreenContentPreview() {
    val sampleData = listOf(
        KeyLogsHistory(
            id = 1,
            key = "ABC-123-DEF-456",
            viewedAt = LocalDateTime.now().minusHours(1).format(DateTimeFormatter.ISO_DATE_TIME),
            viewer = User(id = 101, name = "John", email = "john@example.com", avatarUrl = null, role = "user", coins = 100, isEmailVerified = true)
        )
    )
    KeyLogsHistoryScreen(
        state = UiState.Success(sampleData),
        isRefreshing = false,
        onSearchByKey = {},
        onEvent = {},
        modifier = Modifier
    )
}
