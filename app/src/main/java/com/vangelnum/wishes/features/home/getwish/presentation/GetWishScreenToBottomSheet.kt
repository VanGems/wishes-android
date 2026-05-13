package com.vangelnum.wishes.features.home.getwish.presentation

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.scale
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Size
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.features.auth.core.model.User
import com.vangelnum.wishes.features.home.getwish.data.model.Wish
import com.vangelnum.wishes.features.userwishsendinghistory.presentation.FullScreenImageDialog
import com.vangelnum.wishes.features.widget.BlurTransformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Path as ComposePath

@Composable
fun GetWishScreenToBottomSheet(
    state: UiState<Wish>,
    modifier: Modifier = Modifier,
    onNavigateToComments: (Long) -> Unit = {}
) {
    Column(
        modifier = modifier
    ) {
        when (state) {
            is UiState.Error -> {
                ErrorScreen(errorMessage = state.message)
            }

            is UiState.Idle -> {}

            is UiState.Loading -> {
                LoadingScreen(loadingText = stringResource(R.string.loading_wish))
            }

            is UiState.Success -> {
                WishContent(state.data, onNavigateToComments)
            }
        }
    }
}

@Composable
fun WishContent(wish: Wish, onNavigateToComments: (Long) -> Unit = {}) {
    var isFullScreenImageVisible by remember { mutableStateOf(false) }
    val seed = (wish.id * 23 + wish.user.name.hashCode()) and 0x7fffffff
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .crayonBorder(
                    color = PencilDark,
                    strokeWidth = 2.5.dp,
                    cornerRadius = 40.dp,
                    fill = PaperWhite,
                    seed = seed % 211,
                    wobbleAmount = 3f,
                    shadow = CrayonCoral.copy(alpha = 0.6f),
                    shadowOffset = 4.dp
                )
                .padding(start = 8.dp, top = 6.dp, bottom = 6.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.dp,
                        cornerRadius = 32.dp,
                        fill = PaperWhite,
                        seed = seed % 73,
                        wobbleAmount = 3f
                    )
                    .padding(2.dp)
                    .size(50.dp)
                    .clip(CircleShape)
            ) {
                if (wish.user.avatarUrl == null) {
                    Image(
                        painter = painterResource(R.drawable.defaultprofilephoto),
                        contentDescription = null,
                        modifier = Modifier.size(50.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    AsyncImage(
                        model = wish.user.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier.size(50.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.defaultprofilephoto),
                        error = painterResource(R.drawable.defaultprofilephoto)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = wish.user.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .crayonUnderline(
                        color = CrayonCoral,
                        strokeWidth = 3.dp,
                        seed = seed % 89,
                        wobbleAmount = 3f
                    )
            )
            CrayonStar(size = 18.dp, fillColor = CrayonSun, rotationDegrees = 14f, seed = seed % 41)
        }
        Spacer(modifier = Modifier.height(16.dp))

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
                        cornerRadius = 24.dp,
                        fill = PaperWhite,
                        seed = seed % 131,
                        wobbleAmount = 3f,
                        shadow = PencilDark.copy(alpha = 0.35f),
                        shadowOffset = 3.dp
                    )
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CrayonHeart(size = 14.dp, fillColor = CrayonCoral, rotationDegrees = -8f, seed = 19)
                        CrayonSparkle(size = 12.dp, color = CrayonSky)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    AnimatedText(
                        text = wish.text,
                        animationDelayPerChar = 35
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.5.dp,
                        cornerRadius = 30.dp,
                        fill = PaperWhite,
                        seed = seed % 177,
                        wobbleAmount = 3.5f,
                        shadow = PencilDark.copy(alpha = 0.45f),
                        shadowOffset = 4.dp
                    )
                    .padding(4.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                if (wish.isBlurred) {
                    InteractiveBlurredImage(
                        imageUrl = wish.image,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SubcomposeAsyncImage(
                        model = wish.image,
                        contentScale = ContentScale.Crop,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        loading = { SmallLoadingIndicator() },
                        error = {
                            Box(modifier = Modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
                                ErrorScreen(stringResource(R.string.error_loading_image))
                            }
                        }
                    )
                }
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
        CrayonButton(
            text = stringResource(R.string.comments_show),
            onClick = { onNavigateToComments(wish.id.toLong()) },
            modifier = Modifier.fillMaxWidth(),
            fillColor = CrayonLavender,
            seed = (wish.id * 41) and 0xff
        )
    }
    if (isFullScreenImageVisible) {
        FullScreenImageDialog(imageUrl = wish.image) {
            isFullScreenImageVisible = false
        }
    }
}

@Composable
fun AnimatedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
    animationDelayPerChar: Long
) {
    val displayedText = remember { mutableStateOf("") }

    LaunchedEffect(key1 = text) {
        displayedText.value = ""
        text.forEachIndexed { index, _ ->
            displayedText.value = text.substring(0, index + 1)
            delay(animationDelayPerChar)
        }
    }

    Text(
        text = displayedText.value,
        style = style,
        color = PencilDark,
        modifier = modifier
    )
}

@Composable
fun InteractiveBlurredImage(
    imageUrl: String,
    modifier: Modifier = Modifier,
    blurRadius: Int = 25,
    revealStrokeWidth: Float = 80f
) {
    val context = LocalContext.current
    val imageLoader = context.imageLoader

    val revealedPath = remember { mutableStateOf(ComposePath()) }
    val currentPosition = remember { mutableStateOf<Offset?>(null) }

    val imageState = produceState<Pair<ImageBitmap?, ImageBitmap?>>(
        initialValue = Pair(null, null),
        key1 = imageUrl,
        key2 = blurRadius
    ) {
        value = Pair(null, null)
        var clearBitmap: ImageBitmap? = null
        var blurredBitmap: ImageBitmap? = null

        try {
            val clearRequest = ImageRequest.Builder(context)
                .data(imageUrl)
                .allowHardware(false)
                .size(Size.ORIGINAL)
                .build()
            val clearResult = imageLoader.execute(clearRequest)
            val clearDrawable = clearResult.drawable
            val clearAndroidBitmap = (clearDrawable as? BitmapDrawable)?.bitmap

            if (clearAndroidBitmap != null) {
                val mutableClearBitmap = if (clearAndroidBitmap.isMutable) {
                    clearAndroidBitmap
                } else {
                    clearAndroidBitmap.copy(Bitmap.Config.ARGB_8888, true)
                }
                clearBitmap = mutableClearBitmap.asImageBitmap()

                val blurredAndroidBitmap = withContext(Dispatchers.IO) {
                    BlurTransformation(radius = blurRadius).transform(mutableClearBitmap, Size.ORIGINAL)
                }

                if (blurredAndroidBitmap.width == clearBitmap.width && blurredAndroidBitmap.height == clearBitmap.height) {
                    blurredBitmap = blurredAndroidBitmap.asImageBitmap()
                } else {
                    Log.e("BlurImage", "Blurred bitmap dimensions mismatch!")
                    val scaledBlurred = blurredAndroidBitmap.scale(clearBitmap.width, clearBitmap.height)
                    blurredBitmap = scaledBlurred.asImageBitmap()
                }


            } else {
                Log.d("BlurImage", "Error: Could not load bitmap from drawable")
            }
            value = Pair(clearBitmap, blurredBitmap)
        } catch (e: Exception) {
            Log.d("BlurImage", "Error loading/blurring image: $e")
            value = Pair(null, null)
        }
    }


    val (clearBitmap, blurredBitmap) = imageState.value

    Box(modifier = modifier.clip(RoundedCornerShape(32.dp))) {
        if (clearBitmap != null && blurredBitmap != null) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                currentPosition.value = startOffset
                                revealedPath.value = ComposePath().apply {
                                    addPath(revealedPath.value)
                                    moveTo(startOffset.x, startOffset.y)
                                }
                            },
                            onDrag = { change, _ ->
                                val newPosition = change.position
                                currentPosition.value = newPosition
                                revealedPath.value = ComposePath().apply {
                                    addPath(revealedPath.value)
                                    lineTo(newPosition.x, newPosition.y)
                                }
                                change.consume()
                            },
                            onDragEnd = { currentPosition.value = null },
                            onDragCancel = { currentPosition.value = null }
                        )
                    }
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val imageWidth = clearBitmap.width.toFloat()
                val imageHeight = clearBitmap.height.toFloat()

                val dstSize = IntSize(canvasWidth.roundToInt(), canvasHeight.roundToInt())
                val dstOffset = IntOffset.Zero

                var srcOffset = IntOffset.Zero
                var srcSize = IntSize(imageWidth.roundToInt(), imageHeight.roundToInt())

                if (imageWidth > 0 && imageHeight > 0 && canvasWidth > 0 && canvasHeight > 0) {
                    val canvasRatio = canvasWidth / canvasHeight
                    val imageRatio = imageWidth / imageHeight

                    val scale: Float
                    if (imageRatio > canvasRatio) {
                        scale = canvasHeight / imageHeight
                        val srcWidth = (canvasWidth / scale).roundToInt()
                        val srcOffsetX = ((imageWidth - srcWidth) / 2f).roundToInt()
                        srcOffset = IntOffset(srcOffsetX.coerceAtLeast(0), 0)
                        srcSize = IntSize(srcWidth.coerceAtMost(imageWidth.roundToInt()), imageHeight.roundToInt()) // Убедимся, что размер не больше исходного
                    } else {
                        scale = canvasWidth / imageWidth
                        val srcHeight = (canvasHeight / scale).roundToInt()
                        val srcOffsetY = ((imageHeight - srcHeight) / 2f).roundToInt()
                        srcOffset = IntOffset(0, srcOffsetY.coerceAtLeast(0))
                        srcSize = IntSize(imageWidth.roundToInt(), srcHeight.coerceAtMost(imageHeight.roundToInt())) // Убедимся, что размер не больше исходного
                    }

                }
                if (srcSize.width > 0 && srcSize.height > 0) {
                    // 1. Рисуем оригинальное изображение (обрезанное) как нижний слой
                    drawImage(
                        image = clearBitmap,
                        srcOffset = srcOffset,
                        srcSize = srcSize,
                        dstOffset = dstOffset,
                        dstSize = dstSize // Растягиваем выбранный кусок на весь холст
                    )

                    // 2. Рисуем размытое изображение поверх с тем же кадрированием
                    drawIntoCanvas { canvas ->
                        val paint = Paint().apply { alpha = 0.99f }
                        canvas.saveLayer(size.toRect(), paint)

                        drawImage(
                            image = blurredBitmap,
                            srcOffset = srcOffset,
                            srcSize = srcSize,
                            dstOffset = dstOffset,
                            dstSize = dstSize // Растягиваем тот же кусок на весь холст
                        )

                        // 3. "Стираем" размытый слой
                        drawPath(
                            path = revealedPath.value,
                            color = Color.Black,
                            style = Stroke(
                                width = revealStrokeWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            ),
                            blendMode = BlendMode.DstOut
                        )

                        canvas.restore()
                    }
                } else {
                    Log.w("BlurImage", "Calculated srcSize is invalid: $srcSize. Skipping draw.")
                    drawRect(Color.Gray)
                }
            }
        } else if (imageState.value == Pair(null, null) && imageUrl.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                SmallLoadingIndicator()
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.error_loading_image))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GetWishScreenToBottomSheetPreview() {
    GetWishScreenToBottomSheet(
        state = UiState.Success(
            Wish(
                id = 1,
                user = User(
                    id = 1,
                    name = "John Doe",
                    avatarUrl = null,
                    email = "vangel@mail.ru",
                    role = "",
                    coins = 100,
                    isEmailVerified = true
                ),
                text = "Happy birthday! Wishing you all the best on this special day.",
                image = "https://picsum.photos/seed/preview1/200",
                openDate = "2023-01-01T00:00:00Z",
                wishDate = "2023-01-01T00:00:00Z",
                maxViewers = 10,
                cost = 50,
                isBlurred = true
            )
        )
    )
}

@Preview(showBackground = true)
@Composable
fun GetWishScreenToBottomSheetNotBlurredPreview() {
    GetWishScreenToBottomSheet(
        state = UiState.Success(
            Wish(
                id = 2,
                user = User(
                    id = 2,
                    name = "Jane Smith",
                    avatarUrl = "https://picsum.photos/seed/avatar2/50",
                    email = "jane@mail.ru",
                    role = "",
                    coins = 200,
                    isEmailVerified = true
                ),
                text = "Congratulations!",
                image = "https://picsum.photos/seed/preview2/200",
                openDate = "2024-01-01T00:00:00Z",
                wishDate = "2024-01-01T00:00:00Z",
                maxViewers = 5,
                cost = 20,
                isBlurred = false
            )
        )
    )
}