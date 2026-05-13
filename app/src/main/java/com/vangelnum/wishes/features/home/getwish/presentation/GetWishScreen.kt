package com.vangelnum.wishes.features.home.getwish.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.vangelnum.wishes.core.presentation.SnackbarController
import com.vangelnum.wishes.core.presentation.SnackbarEvent
import com.vangelnum.wishes.core.presentation.crayon.CrayonPalette
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.core.utils.string
import com.vangelnum.wishes.features.home.generateLightColor
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import com.vangelnum.wishes.features.home.getwish.data.model.Wish
import com.vangelnum.wishes.features.home.getwish.data.model.WishDatesInfo
import com.vangelnum.wishes.features.home.sendwish.selectdate.worldtime.data.model.DateInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GetWishScreen(
    modifier: Modifier = Modifier,
    wishesDateState: UiState<List<WishDatesInfo>>,
    currentDateState: UiState<DateInfo>,
    wishState: UiState<Wish>,
    wishKey: MutableState<String>,
    onEvent: (event: GetWishEvent) -> Unit,
    wishKeyFromWidget: String?,
    onNavigateToComments: (Long) -> Unit = {}
) {
    var selectedWishId by remember { mutableStateOf<Int?>(null) }
    var bottomSheetVisible by remember { mutableStateOf(false) }
    val scaffoldState = rememberBottomSheetScaffoldState()
    var showPastWishes by remember { mutableStateOf(false) }

    LaunchedEffect(wishKeyFromWidget) {
        if (!wishKeyFromWidget.isNullOrBlank() && wishKey.value.isBlank()) {
            wishKey.value = wishKeyFromWidget
        }
    }

    LaunchedEffect(wishKey.value) {
        if (wishKey.value.isNotBlank()) {
            delay(500L)
            onEvent(GetWishEvent.OnGetWishesDates(wishKey.value))
        }
    }

    val currentDate = when (currentDateState) {
        is UiState.Success -> {
            LocalDate.of(
                currentDateState.data.year,
                currentDateState.data.month,
                currentDateState.data.day
            )
        }

        else -> {
            LocalDateTime.now(ZoneId.of("Europe/Moscow")).toLocalDate()
        }
    }

    BottomSheetScaffold(
        containerColor = Color.Transparent,
        scaffoldState = scaffoldState,
        sheetContent = {
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
            ) {
                if (bottomSheetVisible && selectedWishId != null && wishKey.value.isNotBlank()) {
                    LaunchedEffect(selectedWishId) {
                        onEvent(GetWishEvent.OnGetWishes(wishKey.value, selectedWishId!!))
                    }
                    GetWishScreenToBottomSheet(
                        state = wishState,
                        onNavigateToComments = onNavigateToComments
                    )
                }
            }
        },
        sheetPeekHeight = 0.dp,
        modifier = modifier
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                WishKeyTextField(wishKey.value, onWishKeyChange = {
                    wishKey.value = it
                })
            }
            if (wishesDateState is UiState.Success) {
                AnimatedVisibility(visible = wishesDateState.data.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .fillMaxWidth()
                            .crayonBorder(
                                color = PencilDark,
                                strokeWidth = 2.5.dp,
                                cornerRadius = 30.dp,
                                fill = PaperWhite,
                                seed = 167,
                                wobbleAmount = 3f,
                                shadow = PencilDark.copy(alpha = 0.35f),
                                shadowOffset = 3.dp
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            stringResource(R.string.show_past_wishes),
                            color = PencilDark,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Switch(
                            checked = showPastWishes,
                            onCheckedChange = { showPastWishes = it }
                        )
                    }
                }
            }
            when (wishesDateState) {
                is UiState.Loading -> {
                    LoadingScreen(
                        loadingText = stringResource(R.string.loading_dates),
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                is UiState.Success -> {
                    val wishesToShow = remember(wishesDateState.data, currentDate, showPastWishes) {
                        if (!showPastWishes) {
                            wishesDateState.data.filter {
                                LocalDate.parse(it.openDate).isAfter(currentDate.minusDays(1))
                            }
                        } else {
                            wishesDateState.data
                        }
                    }
                    WishDatesContent(
                        wishesDateState = UiState.Success(wishesToShow), // Use filtered list
                        currentDate,
                        scaffoldState,
                        wishKey.value,
                        onSelectedWishId = { selectedWishId = it },
                        onChangeBottomSheetVisible = { bottomSheetVisible = it }
                    )
                }

                is UiState.Error -> {
                    ErrorScreen(
                        errorMessage = wishesDateState.message,
                        textStyle = MaterialTheme.typography.headlineMedium,
                        content = {
                            Image(
                                painter = painterResource(R.drawable.emptystate),
                                contentDescription = stringResource(R.string.key_not_found)
                            )
                        },
                        contentAlignment = Alignment.Center
                    )
                }

                is UiState.Idle -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishDatesContent(
    wishesDateState: UiState.Success<List<WishDatesInfo>>,
    currentDate: LocalDate,
    scaffoldState: BottomSheetScaffoldState,
    wishKey: String,
    onSelectedWishId: (Int?) -> Unit,
    onChangeBottomSheetVisible: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    Column {
        if (wishesDateState.data.isEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = stringResource(R.string.no_wishes),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Image(
                    painter = painterResource(R.drawable.emptystate),
                    contentDescription = stringResource(R.string.empty_wish_list)
                )
            }
        } else {
            val sortedWishes = remember(wishesDateState.data) {
                wishesDateState.data.sortedBy { LocalDate.parse(it.wishDate) }
            }
            val groupedWishes = remember(sortedWishes) {
                sortedWishes.groupBy {
                    val parsedDate = LocalDate.parse(it.wishDate)
                    parsedDate.year to parsedDate.monthValue
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groupedWishes.forEach { (yearMonth, wishesForMonth) ->
                    header {
                        val userLocale = Locale.getDefault()
                        val monthName = LocalDate.of(yearMonth.first, yearMonth.second, 1)
                            .format(DateTimeFormatter.ofPattern("LLLL yyyy", userLocale))

                        Text(
                            text = monthName.replaceFirstChar {
                                if (it.isLowerCase()) it.titlecase(
                                    Locale.getDefault()
                                ) else it.toString()
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            modifier = Modifier
                                .padding(start = 14.dp, top = 10.dp, end = 14.dp)
                                .crayonUnderline(
                                    color = CrayonCoral,
                                    strokeWidth = 3.dp,
                                    seed = yearMonth.first * 13 + yearMonth.second,
                                    wobbleAmount = 3.5f
                                ),
                            color = PencilDark
                        )
                    }
                    items(
                        items = wishesForMonth,
                        key =  { it.id }
                    ) { wish ->
                        DateWishItem(wish, currentDate, wishKey, onOpenWish = { key, id ->
                            onSelectedWishId(id)
                            onChangeBottomSheetVisible(true)
                            scope.launch {
                                scaffoldState.bottomSheetState.expand()
                            }
                        }, modifier = Modifier.animateItem())
                    }
                }
            }
        }
    }
}

@Composable
fun DateWishItem(
    wishInfo: WishDatesInfo,
    currentDate: LocalDate,
    key: String,
    onOpenWish: (key: String, id: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedWishDate = LocalDate.parse(wishInfo.wishDate)
    val parsedOpenDate = LocalDate.parse(wishInfo.openDate)
    val formatter = DateTimeFormatter.ofPattern("d", Locale("ru"))
    val formattedDate = parsedWishDate.format(formatter)
    val openDateFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
    val formattedOpenDate = parsedOpenDate.format(openDateFormatter)
    val isFuture = parsedOpenDate.isAfter(currentDate)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val seed = (wishInfo.id.toInt() * 31 + parsedWishDate.dayOfMonth) and 0x7fffffff
    val bgColor = if (isFuture) PaperWhite else CrayonPalette.pick(seed).copy(alpha = 0.6f)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 22.dp,
                fill = bgColor,
                seed = seed + 11,
                wobbleAmount = 3.5f,
                shadow = PencilDark.copy(alpha = 0.4f),
                shadowOffset = 3.dp
            )
            .clickable {
                if (isFuture) {
                    scope.launch {
                        SnackbarController.sendEvent(SnackbarEvent(string(context, R.string.wish_open_date_message, formattedOpenDate)))
                    }
                } else {
                    onOpenWish(key, wishInfo.id.toInt())
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (isFuture) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formattedDate,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilSoft
                )
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = stringResource(R.string.future_wish),
                    tint = PencilSoft
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CrayonStar(
                    size = 14.dp,
                    fillColor = CrayonSun,
                    rotationDegrees = -10f,
                    seed = seed + 5
                )
                Text(
                    text = formattedDate,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark
                )
            }
        }
    }
}

@Composable
fun WishKeyTextField(wishKey: String, onWishKeyChange: (String) -> Unit) {
    com.vangelnum.wishes.core.presentation.crayon.CrayonTextField(
        value = wishKey,
        onValueChange = onWishKeyChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, start = 12.dp, end = 12.dp),
        placeholder = {
            Text(
                stringResource(R.string.enter_key_placeholder),
                color = PencilSoft
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.search_icon),
                tint = PencilSoft
            )
        },
        trailingIcon = {
            if (wishKey.isNotBlank()) {
                IconButton(
                    onClick = {
                        onWishKeyChange("")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.clear_text_button),
                        tint = PencilSoft
                    )
                }
            }
        },
        singleLine = true
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewGetWishScreen() {
    val wishKey = remember {
        mutableStateOf("")
    }
    MaterialTheme {
        GetWishScreen(
            wishesDateState = UiState.Success(
                data = listOf(
                    WishDatesInfo(
                        id = 0,
                        "2025-01-19",
                        "2025-01-17"
                    ),
                    WishDatesInfo(
                        id = 1,
                        "2025-01-18",
                        "2025-01-18"
                    ),
                    WishDatesInfo(
                        id = 2,
                        "2025-01-20",
                        "2025-01-19"
                    ),
                    WishDatesInfo(
                        id = 3,
                        "2024-02-10", // Past date
                        "2024-02-09" // Past open date
                    ),
                    WishDatesInfo(
                        id = 4,
                        "2024-02-15", // Past date
                        "2024-02-14" // Past open date
                    )
                )
            ),
            currentDateState = UiState.Success(
                DateInfo(
                    day = 16,
                    formatted = "2024-02-16T15:22:00+03:00",
                    hour = 15,
                    minute = 22,
                    month = 2,
                    timestamp = 1708086120,
                    timezone = "Europe/Moscow",
                    weekDay = 5,
                    year = 2024
                )
            ),
            wishState = UiState.Idle(),
            wishKey = wishKey,
            onEvent = {},
            wishKeyFromWidget = ""
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewEmptyGetWishScreen() {
    val wishKey = remember {
        mutableStateOf("")
    }
    MaterialTheme {
        GetWishScreen(
            wishesDateState = UiState.Success(emptyList()),
            currentDateState = UiState.Success(
                DateInfo(
                    day = 16,
                    formatted = "2024-02-16T15:22:00+03:00",
                    hour = 15,
                    minute = 22,
                    month = 2,
                    timestamp = 1708086120,
                    timezone = "Europe/Moscow",
                    weekDay = 5,
                    year = 2024
                )
            ),
            wishState = UiState.Idle(),
            wishKey = wishKey,
            onEvent = {},
            wishKeyFromWidget = ""
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLoadingGetWishScreen() {
    val wishKey = remember {
        mutableStateOf("")
    }
    MaterialTheme {
        GetWishScreen(
            wishesDateState = UiState.Loading(),
            currentDateState = UiState.Success(
                DateInfo(
                    day = 16,
                    formatted = "2024-02-16T15:22:00+03:00",
                    hour = 15,
                    minute = 22,
                    month = 2,
                    timestamp = 1708086120,
                    timezone = "Europe/Moscow",
                    weekDay = 5,
                    year = 2024
                )
            ),
            wishState = UiState.Idle(),
            wishKey = wishKey,
            onEvent = {},
            wishKeyFromWidget = ""
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewErrorGetWishScreen() {
    val wishKey = remember {
        mutableStateOf("")
    }
    MaterialTheme {
        GetWishScreen(
            wishesDateState = UiState.Error("Failed to fetch wishes"),
            currentDateState = UiState.Success(
                DateInfo(
                    day = 16,
                    formatted = "2024-02-16T15:22:00+03:00",
                    hour = 15,
                    minute = 22,
                    month = 2,
                    timestamp = 1708086120,
                    timezone = "Europe/Moscow",
                    weekDay = 5,
                    year = 2024
                )
            ),
            wishState = UiState.Idle(),
            wishKey = wishKey,
            onEvent = {},
            wishKeyFromWidget = ""
        )
    }
}

fun LazyGridScope.header(
    content: @Composable LazyGridItemScope.() -> Unit
) {
    item(span = { GridItemSpan(this.maxLineSpan) }, content = content)
}