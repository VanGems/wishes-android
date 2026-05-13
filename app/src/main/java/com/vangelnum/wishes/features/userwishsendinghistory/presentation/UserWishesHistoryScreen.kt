package com.vangelnum.wishes.features.userwishsendinghistory.presentation

import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.max
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonPalette
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.auth.core.model.User
import com.vangelnum.wishes.features.auth.core.utils.shareWish
import com.vangelnum.wishes.features.download.AndroidDownloader
import com.vangelnum.wishes.features.home.getwish.data.model.Wish
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonPeach
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserWishesHistoryScreen(
    state: UiState<List<Wish>>,
    editState: WishEditUiState,
    isRefreshing: Boolean,
    onNavigateToViewHistoryScreen: (wishId: Int) -> Unit,
    onNavigateToComments: (wishId: Int) -> Unit,
    modifier: Modifier = Modifier,
    onEvent: (UserWishesHistoryEvent) -> Unit,
    key: String
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { onEvent(UserWishesHistoryEvent.OnRefresh) },
        modifier = modifier
    ) {
        when (state) {
            is UiState.Idle -> {}
            is UiState.Error -> ErrorScreen(state.message)
            is UiState.Loading -> LoadingScreen(stringResource(R.string.loading_sent_wishes))
            is UiState.Success -> {
                if (state.data.isEmpty()) UserWishesHistoryEmptyContent()
                else UserWishesHistoryContent(state.data, editState, onNavigateToViewHistoryScreen, onNavigateToComments, Modifier, onEvent, key)
            }
        }
    }
}

@Composable
fun UserWishesHistoryEmptyContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize().padding(24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonStar(size = 22.dp, fillColor = CrayonSun, rotationDegrees = -10f, seed = 7)
            Text(
                stringResource(R.string.no_sent_wishes),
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
            contentDescription = stringResource(R.string.empty_sending_wishes)
        )
    }
}

@Composable
fun UserWishesHistoryContent(
    data: List<Wish>,
    editState: WishEditUiState,
    onNavigateToViewHistoryScreen: (wishId: Int) -> Unit,
    onNavigateToComments: (wishId: Int) -> Unit,
    modifier: Modifier,
    onEvent: (UserWishesHistoryEvent) -> Unit,
    key: String
) {
    val reversedData = remember(data) { data.reversed() }
    val totalItems = reversedData.size
    var editingWish by remember { mutableStateOf<Wish?>(null) }

    // если сохранение успешно — закрыть диалог
    androidx.compose.runtime.LaunchedEffect(editState.successMessage) {
        if (editState.successMessage != null) {
            editingWish = null
            onEvent(UserWishesHistoryEvent.OnConsumeUpdateMessage)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                CrayonSparkle(size = 18.dp, color = CrayonSun)
                Text(
                    stringResource(R.string.sent_wishes_history),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark,
                    modifier = Modifier.crayonUnderline(
                        color = CrayonCoral,
                        strokeWidth = 4.dp,
                        seed = 17,
                        wobbleAmount = 4f
                    )
                )
                CrayonHeart(size = 14.dp, fillColor = CrayonCoral, rotationDegrees = 12f, seed = 27)
            }
        }
        itemsIndexed(reversedData) { index, wish ->
            val displayNumber = totalItems - index
            WishHistoryCard(
                wish = wish,
                index = displayNumber,
                onNavigateToViewHistoryScreen = onNavigateToViewHistoryScreen,
                onNavigateToComments = onNavigateToComments,
                onEvent = onEvent,
                onEdit = { editingWish = wish },
                key = key
            )
        }
    }

    editingWish?.let { current ->
        EditWishDialog(
            wish = current,
            isSaving = editState.isSaving,
            onDismiss = { if (!editState.isSaving) editingWish = null },
            onSave = { text, openDate, maxViewers, isBlurred ->
                onEvent(
                    UserWishesHistoryEvent.OnUpdateWish(
                        id = current.id,
                        text = text,
                        openDate = openDate,
                        maxViewers = maxViewers,
                        isBlurred = isBlurred
                    )
                )
            }
        )
    }
}

@Composable
fun WishHistoryCard(
    wish: Wish,
    index: Int,
    onNavigateToViewHistoryScreen: (wishId: Int) -> Unit,
    onNavigateToComments: (wishId: Int) -> Unit,
    onEvent: (UserWishesHistoryEvent) -> Unit,
    onEdit: () -> Unit,
    key: String
) {
    var isFullScreenImageVisible by remember { mutableStateOf(false) }
    var textHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalContext.current.resources.displayMetrics.density
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val seed = (wish.id * 31 + index * 7) and 0x7fffffff
    val accent = CrayonPalette.pick(seed)

    val calculatedImageHeightDp = remember(textHeightPx) {
        max(280.dp, (textHeightPx / density).dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 3.dp,
                cornerRadius = 28.dp,
                fill = accent.copy(alpha = 0.25f),
                seed = seed % 211,
                wobbleAmount = 4f,
                shadow = PencilDark.copy(alpha = 0.5f),
                shadowOffset = 5.dp
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                CrayonStar(size = 18.dp, fillColor = CrayonSun, rotationDegrees = -10f, seed = seed % 41)
                Text(
                    text = stringResource(R.string.wish_number, index),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark,
                    modifier = Modifier.crayonUnderline(
                        color = CrayonCoral,
                        strokeWidth = 3.dp,
                        seed = seed % 89,
                        wobbleAmount = 3.5f
                    )
                )
            }
            CrayonIconButton(
                seed = seed % 67,
                onClick = { onEvent(UserWishesHistoryEvent.OnDeleteWish(wish.id)) },
                accent = CrayonPeach
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_delete_24),
                    contentDescription = stringResource(R.string.delete),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            CrayonIconButton(
                seed = seed % 59 + 19,
                onClick = onEdit,
                accent = CrayonSun
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.edit_wish_action),
                    tint = PencilDark
                )
            }
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            CrayonIconButton(
                seed = seed % 53 + 13,
                onClick = {
                    shareWish(
                        key = key,
                        wishText = wish.text,
                        wishImage = wish.image,
                        context = context,
                        scope = scope
                    )
                },
                accent = CrayonSky
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = stringResource(R.string.share_the_wish),
                    tint = PencilDark
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.dp,
                        cornerRadius = 22.dp,
                        fill = PaperWhite,
                        seed = seed % 73 + 5,
                        wobbleAmount = 3f
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = wish.text,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = PencilDark,
                    onTextLayout = { textLayoutResult ->
                        textHeightPx = textLayoutResult.size.height
                    },
                    textAlign = TextAlign.Center
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(calculatedImageHeightDp)
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.5.dp,
                        cornerRadius = 26.dp,
                        fill = PaperWhite,
                        seed = seed % 113 + 7,
                        wobbleAmount = 3.5f,
                        shadow = PencilDark.copy(alpha = 0.45f),
                        shadowOffset = 4.dp
                    )
                    .padding(4.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                SubcomposeAsyncImage(
                    model = wish.image,
                    contentDescription = stringResource(R.string.wish_image),
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { isFullScreenImageVisible = true },
                    contentScale = ContentScale.Crop,
                    loading = { LoadingScreen(stringResource(R.string.loading_image)) }
                )
                IconButton(
                    onClick = { isFullScreenImageVisible = true },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_open_in_full_24),
                        contentDescription = stringResource(R.string.open_in_full),
                        tint = PaperWhite
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
        ) {
            WishDetailItem(
                text = if (wish.maxViewers == null || wish.maxViewers == 0) stringResource(R.string.no_view_limit)
                else stringResource(R.string.view_limit, wish.maxViewers),
                iconResId = R.drawable.baseline_remove_red_eye_24,
                seed = seed % 91 + 3,
                modifier = Modifier.weight(1f)
            )
            WishDetailItem(
                text = if (wish.isBlurred) stringResource(R.string.wish_blurred) else stringResource(R.string.wish_not_blurred),
                iconResId = R.drawable.baseline_blur_on_24,
                seed = seed % 79 + 17,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
        ) {
            WishDetailItem(
                text = stringResource(R.string.wish_date_is, wish.wishDate),
                iconResId = R.drawable.baseline_calendar_month_24,
                seed = seed % 137 + 11,
                modifier = Modifier.weight(1f)
            )
            WishDetailItem(
                text = stringResource(R.string.open_date_is, wish.openDate),
                iconResId = R.drawable.baseline_calendar_month_24,
                seed = seed % 151 + 13,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CrayonButton(
                text = stringResource(R.string.view_history),
                onClick = { onNavigateToViewHistoryScreen(wish.id) },
                modifier = Modifier.weight(1f),
                fillColor = CrayonMint,
                seed = seed % 191
            )
            CrayonButton(
                text = stringResource(R.string.comments_show),
                onClick = { onNavigateToComments(wish.id) },
                modifier = Modifier.weight(1f),
                fillColor = CrayonLavender,
                seed = seed % 173 + 5
            )
        }
    }

    if (isFullScreenImageVisible) {
        FullScreenImageDialog(imageUrl = wish.image) { isFullScreenImageVisible = false }
    }
}

@Composable
private fun CrayonIconButton(
    seed: Int,
    onClick: () -> Unit,
    accent: Color,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.crayonBorder(
            color = PencilDark,
            strokeWidth = 2.dp,
            cornerRadius = 20.dp,
            fill = accent.copy(alpha = 0.4f),
            seed = seed,
            wobbleAmount = 3f,
            shadow = PencilDark.copy(alpha = 0.4f),
            shadowOffset = 2.5.dp
        )
    ) { content() }
}

@Composable
fun FullScreenImageDialog(imageUrl: String, onDismissRequest: () -> Unit) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .clickable(onClick = onDismissRequest)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = stringResource(R.string.full_screen_wish_image),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .animateContentSize(animationSpec = tween(durationMillis = 500)),
                contentScale = ContentScale.Fit,
                loading = { SmallLoadingIndicator() }
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Top
            ) {
                FullScreenIconButton(
                    onClick = { downloadImage(imageUrl, context) },
                    iconRes = R.drawable.baseline_download_24,
                    fill = CrayonSky
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                FullScreenIconButton(
                    onClick = onDismissRequest,
                    iconRes = R.drawable.baseline_close_24,
                    fill = CrayonCoral
                )
            }
        }
    }
}

@Composable
private fun FullScreenIconButton(onClick: () -> Unit, iconRes: Int, fill: Color) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.crayonBorder(
            color = PencilDark,
            strokeWidth = 2.5.dp,
            cornerRadius = 22.dp,
            fill = fill,
            seed = 211,
            wobbleAmount = 3f,
            shadow = PencilDark.copy(alpha = 0.7f),
            shadowOffset = 3.dp
        )
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = PencilDark
        )
    }
}

private fun downloadImage(imageUrl: String, context: Context) {
    AndroidDownloader(context).downloadFile(imageUrl)
}

@Composable
fun WishDetailItem(text: String, iconResId: Int, seed: Int, modifier: Modifier = Modifier) {
    val accent = CrayonPalette.pick(seed)
    Row(
        modifier = modifier
            .fillMaxHeight()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.dp,
                cornerRadius = 18.dp,
                fill = accent.copy(alpha = 0.30f),
                seed = seed,
                wobbleAmount = 3f,
                shadow = PencilDark.copy(alpha = 0.35f),
                shadowOffset = 2.5.dp
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            tint = PencilDark,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = PencilDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun UserWishesHistoryEmptyContentPreview() {
    UserWishesHistoryEmptyContent()
}
