package com.vangelnum.wishes.features.home.sendwish.createwish.presentation

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.SnackbarController
import com.vangelnum.wishes.core.presentation.SnackbarEvent
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonChip
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonPalette
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.CrayonTextField
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.core.utils.string
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonLavender
import com.vangelnum.wishes.ui.theme.CrayonMint
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Calendar
import java.util.Locale

@Composable
fun SendWishScreen(
    modifier: Modifier = Modifier,
    holidayDate: String,
    currentDate: String,
    key: String,
    languageCode: String,
    sendWishUiState: SendWishUiState,
    onNavigateToHomeScreen: () -> Unit,
    onEvent: (SendWishEvent) -> Unit,
    refreshUserInfo: () -> Unit,
    userCoins: Int
) {
    LaunchedEffect(sendWishUiState.sendWishState) {
        if (sendWishUiState.sendWishState is UiState.Success) refreshUserInfo()
    }

    val parsedHolidayDate = remember(holidayDate) { LocalDate.parse(holidayDate) }
    val parsedCurrentDate = remember(currentDate) { LocalDate.parse(currentDate) }

    val formattedHolidayDate by remember(parsedHolidayDate, languageCode) {
        derivedStateOf {
            val locale = Locale(languageCode)
            val formatter = DateTimeFormatter.ofPattern("dd MMMM", locale)
            parsedHolidayDate.format(formatter)
        }
    }

    when (val state = sendWishUiState.sendWishState) {
        is UiState.Success -> SuccessSendWishContent(
            modifier = modifier,
            key = key,
            wishImage = state.data.image,
            wishText = state.data.text,
            onNavigateToHomeScreen = onNavigateToHomeScreen
        )
        is UiState.Loading -> LoadingScreen(loadingText = stringResource(R.string.sending_wish_loading))
        is UiState.Error -> ErrorScreen(
            errorMessage = state.message,
            buttonMessage = stringResource(R.string.back_button),
            onButtonClick = { onEvent(SendWishEvent.OnSendBackState) }
        )
        else -> SendWishInputContent(
            modifier = modifier,
            formattedHolidayDate = formattedHolidayDate,
            holidayDate = holidayDate,
            parsedHolidayDate = parsedHolidayDate,
            parsedCurrentDate = parsedCurrentDate,
            languageCode = languageCode,
            sendWishUiState = sendWishUiState,
            onEvent = onEvent,
            userCoins = userCoins
        )
    }
}

@Composable
private fun SendWishInputContent(
    modifier: Modifier = Modifier,
    formattedHolidayDate: String,
    holidayDate: String,
    parsedHolidayDate: LocalDate,
    parsedCurrentDate: LocalDate,
    languageCode: String,
    sendWishUiState: SendWishUiState,
    onEvent: (SendWishEvent) -> Unit,
    userCoins: Int
) {
    var wishText by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isBlurred by remember { mutableStateOf(false) }
    var maxViews by remember { mutableStateOf("") }
    var additionalSettingsExpanded by remember { mutableStateOf(false) }
    var openDate by remember(holidayDate) { mutableStateOf(holidayDate) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(sendWishUiState.generateTextState) {
        val state = sendWishUiState.generateTextState
        if (state is UiState.Success) wishText = state.data
    }

    val imageToSend: String? by remember(
        selectedTabIndex,
        sendWishUiState.uploadImageState,
        sendWishUiState.generateImageState
    ) {
        derivedStateOf {
            when (selectedTabIndex) {
                0 -> (sendWishUiState.uploadImageState as? UiState.Success)?.data
                1 -> (sendWishUiState.generateImageState as? UiState.Success)?.data
                else -> null
            }
        }
    }

    val isSendButtonEnabled by remember(wishText, imageToSend, sendWishUiState) {
        derivedStateOf { wishText.isNotBlank() && imageToSend != null }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonStar(size = 22.dp, fillColor = CrayonSun, rotationDegrees = -12f, seed = 11)
            Text(
                formattedHolidayDate,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonCoral,
                    strokeWidth = 4.dp,
                    seed = 19,
                    wobbleAmount = 4f
                )
            )
            CrayonHeart(size = 18.dp, fillColor = CrayonCoral, rotationDegrees = 14f, seed = 17)
        }
        Spacer(modifier = Modifier.height(14.dp))

        WishTextContent(
            wishText = wishText,
            onWishTextChange = { wishText = it },
            generateTextState = sendWishUiState.generateTextState,
            onGenerateText = {
                onEvent(SendWishEvent.OnImproveWishPrompt(wishText, languageCode = languageCode))
            },
            sendWishUiState = sendWishUiState
        )
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CrayonSparkle(size = 16.dp, color = CrayonSky)
            Text(
                stringResource(R.string.image_section_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.crayonUnderline(
                    color = CrayonSky,
                    strokeWidth = 3.dp,
                    seed = 27,
                    wobbleAmount = 3f
                )
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        TabsSelect(
            selectedTabIndex = selectedTabIndex,
            onSelectedTabIndexChange = { selectedTabIndex = it }
        )
        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTabIndex) {
            0 -> ImageFromGallery(
                selectedImageUri = selectedImageUri,
                onSelectedImageUriChange = { uri ->
                    selectedImageUri = uri
                    uri?.let { onEvent(SendWishEvent.OnUploadImage(it)) }
                },
                isBlurred = isBlurred,
                uploadImageState = sendWishUiState.uploadImageState,
                onRetryUpload = { uri ->
                    uri?.let { onEvent(SendWishEvent.OnUploadImage(it)) }
                }
            )
            1 -> GeneratedImage(
                generateImageState = sendWishUiState.generateImageState,
                onGenerateImage = { model ->
                    onEvent(SendWishEvent.OnGenerateImage(wishText, model))
                },
                wishText = wishText,
                modelsState = sendWishUiState.modelsListState,
                isBlurred = isBlurred
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        AdditionalSettings(
            expanded = additionalSettingsExpanded,
            onExpand = { additionalSettingsExpanded = !additionalSettingsExpanded },
            isBlurred = isBlurred,
            onBlurredChange = { isBlurred = it },
            maxViews = maxViews,
            onMaxViewsChange = { newValue ->
                if (newValue.isEmpty() || (newValue.all { it.isDigit() } && (newValue.toLongOrNull() ?: 0) <= 100000)) {
                    maxViews = newValue
                }
            },
            openDate = openDate,
            onOpenDateChange = { openDate = it },
            holidayDate = parsedHolidayDate,
            currentDate = parsedCurrentDate
        )
        Spacer(modifier = Modifier.height(16.dp))

        SendWishButton(
            enabled = isSendButtonEnabled,
            onClick = {
                val cost = if (sendWishUiState.numberOfWishes != null && sendWishUiState.numberOfWishes < 5) 0 else 10
                if (cost > 0 && userCoins < 10) {
                    scope.launch {
                        SnackbarController.sendEvent(SnackbarEvent(string(context, R.string.not_enough_coins)))
                    }
                } else {
                    imageToSend?.let { imageUrl ->
                        val maxViewersInt = maxViews.toIntOrNull()
                        onEvent(
                            SendWishEvent.OnSendWish(
                                wishText, holidayDate, openDate, imageUrl,
                                maxViewersInt, isBlurred, cost
                            )
                        )
                    }
                }
            },
            sendWishUiState.numberOfWishes
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SendWishButton(
    enabled: Boolean,
    onClick: () -> Unit,
    numberOfWishes: Long?
) {
    CrayonButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        fillColor = CrayonCoral,
        seed = 199
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CrayonSparkle(size = 16.dp, color = CrayonSun)
            Text(
                stringResource(R.string.send_button),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = PencilDark
            )
            AnimatedVisibility(numberOfWishes != null) {
                if (numberOfWishes != null) {
                    Spacer(modifier = Modifier.width(2.dp))
                    if (numberOfWishes >= 5) {
                        CoinChip("10")
                    } else {
                        CrayonChip(
                            text = "Free",
                            selected = true,
                            onClick = {},
                            selectedFill = CrayonMint,
                            seed = 233
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoinChip(text: String) {
    Row(
        modifier = Modifier
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.dp,
                cornerRadius = 18.dp,
                fill = PaperWhite,
                seed = 173,
                wobbleAmount = 3f,
                shadow = PencilDark.copy(alpha = 0.45f),
                shadowOffset = 2.5.dp
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text,
            color = PencilDark,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
        )
        androidx.compose.foundation.Image(
            painter = painterResource(R.drawable.coin),
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun AdditionalSettings(
    expanded: Boolean,
    onExpand: () -> Unit,
    isBlurred: Boolean,
    onBlurredChange: (Boolean) -> Unit,
    maxViews: String,
    onMaxViewsChange: (String) -> Unit,
    openDate: String,
    onOpenDateChange: (String) -> Unit,
    holidayDate: LocalDate,
    currentDate: LocalDate
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 26.dp,
                fill = CrayonLavender.copy(alpha = 0.20f),
                seed = 251,
                wobbleAmount = 3.5f,
                shadow = PencilDark.copy(alpha = 0.4f),
                shadowOffset = 4.dp
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable(onClick = onExpand)
                .padding(bottom = if (expanded) 12.dp else 0.dp)
        ) {
            CrayonSparkle(size = 16.dp, color = CrayonSun, modifier = Modifier.padding(end = 8.dp))
            Text(
                text = stringResource(R.string.additional_settings_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = PencilDark,
                modifier = Modifier.weight(1f)
            )
            val iconRes = if (expanded) R.drawable.baseline_arrow_drop_up_24 else R.drawable.baseline_arrow_drop_down_24
            Icon(
                painterResource(id = iconRes),
                contentDescription = stringResource(if (expanded) R.string.collapse_settings else R.string.expand_settings),
                tint = PencilDark
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(300)),
            exit = shrinkVertically(animationSpec = tween(300))
        ) {
            Column {
                SettingRow(label = stringResource(R.string.blur_image_setting)) {
                    Switch(
                        checked = isBlurred,
                        onCheckedChange = onBlurredChange,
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
                MaxViewsSetting(maxViews = maxViews, onMaxViewsChange = onMaxViewsChange)
                Spacer(modifier = Modifier.height(12.dp))
                OpenDateSetting(openDate = openDate, onClick = { showDatePicker = true })
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialogComposable(
            context = LocalContext.current,
            initialDate = LocalDate.parse(openDate),
            minDate = currentDate,
            maxDate = holidayDate,
            onDateSelected = { selectedDate ->
                onOpenDateChange(selectedDate.toString())
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun SettingRow(label: String, content: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = PencilDark
        )
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaxViewsSetting(maxViews: String, onMaxViewsChange: (String) -> Unit) {
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()

    CrayonTextField(
        value = maxViews,
        onValueChange = onMaxViewsChange,
        label = {
            Text(
                stringResource(R.string.max_views_label),
                color = PencilSoft,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        placeholder = {
            Text(
                stringResource(R.string.max_views_placeholder),
                color = PencilSoft,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = { PlainTooltip { Text(stringResource(R.string.max_views_tooltip)) } },
                state = tooltipState
            ) {
                IconButton(onClick = { scope.launch { tooltipState.show() } }) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_info_24),
                        contentDescription = stringResource(R.string.info_icon_description),
                        tint = PencilSoft
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OpenDateSetting(openDate: String, onClick: () -> Unit) {
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()
    val displayDate by remember(openDate) {
        derivedStateOf {
            LocalDate.parse(openDate)?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
                ?: openDate
        }
    }
    CrayonTextField(
        value = displayDate,
        onValueChange = {},
        readOnly = true,
        label = {
            Text(
                stringResource(R.string.open_date_label),
                color = PencilSoft,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        trailingIcon = {
            Row {
                IconButton(onClick = onClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_calendar_month_24),
                        contentDescription = stringResource(R.string.calendar_icon_description),
                        tint = PencilSoft
                    )
                }
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    tooltip = { PlainTooltip { Text(stringResource(R.string.open_date_tooltip)) } },
                    state = tooltipState
                ) {
                    IconButton(onClick = { scope.launch { tooltipState.show() } }) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_info_24),
                            contentDescription = stringResource(R.string.info_icon_description),
                            tint = PencilSoft
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun DatePickerDialogComposable(
    context: android.content.Context,
    initialDate: LocalDate,
    minDate: LocalDate,
    maxDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = 0
    calendar.set(minDate.year, minDate.monthValue - 1, minDate.dayOfMonth)
    val minDateMillis = calendar.timeInMillis
    calendar.timeInMillis = 0
    calendar.set(maxDate.year, maxDate.monthValue - 1, maxDate.dayOfMonth)
    val maxDateMillis = calendar.timeInMillis

    val datePickerDialog = remember(context, initialDate, minDateMillis, maxDateMillis) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                onDateSelected(LocalDate.of(year, month + 1, dayOfMonth))
            },
            initialDate.year,
            initialDate.monthValue - 1,
            initialDate.dayOfMonth
        ).apply {
            datePicker.minDate = minDateMillis
            datePicker.maxDate = maxDateMillis
            setOnDismissListener { onDismiss() }
        }
    }
    LaunchedEffect(Unit) { datePickerDialog.show() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeneratedImage(
    generateImageState: UiState<String>,
    onGenerateImage: (model: String) -> Unit,
    wishText: String,
    modelsState: UiState<List<String>>,
    isBlurred: Boolean
) {
    var selectedModel by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(modelsState) {
        if (modelsState is UiState.Success && modelsState.data.isNotEmpty()) {
            selectedModel = modelsState.data.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 30.dp,
                fill = CrayonSky.copy(alpha = 0.20f),
                seed = 311,
                wobbleAmount = 3.5f,
                shadow = PencilDark.copy(alpha = 0.45f),
                shadowOffset = 4.dp
            )
            .animateContentSize(animationSpec = tween(300))
            .padding(14.dp)
    ) {
        when (modelsState) {
            is UiState.Loading -> LoadingScreen(loadingText = stringResource(R.string.loading_models))
            is UiState.Error -> ErrorScreen(errorMessage = modelsState.message)
            is UiState.Success -> {
                if (modelsState.data.isNotEmpty()) {
                    FlowRow(
                        maxItemsInEachRow = 3,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        modelsState.data.forEach { modelName ->
                            val color = CrayonPalette.pick(modelName.hashCode())
                            CrayonChip(
                                text = modelName,
                                selected = selectedModel == modelName,
                                onClick = { selectedModel = modelName },
                                selectedFill = color.copy(alpha = 0.65f),
                                seed = (modelName.hashCode() and 0x7fffffff) % 223
                            )
                        }
                    }
                } else {
                    Text(
                        stringResource(R.string.no_models_available),
                        modifier = Modifier.padding(16.dp),
                        color = PencilDark,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
            is UiState.Idle -> Unit
        }
        Spacer(modifier = Modifier.height(12.dp))

        val canGenerate = selectedModel != null && wishText.isNotBlank()
        when (generateImageState) {
            is UiState.Idle -> {
                CrayonButton(
                    text = stringResource(R.string.generate_image_button),
                    onClick = { selectedModel?.let { onGenerateImage(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canGenerate,
                    fillColor = CrayonSky,
                    seed = 281
                )
            }
            is UiState.Loading -> ImageLoadingPlaceholder(loadingText = stringResource(R.string.generating_image_loading))
            is UiState.Error -> ErrorScreen(
                errorMessage = generateImageState.message,
                buttonMessage = stringResource(R.string.retry_button),
                onButtonClick = { selectedModel?.let { onGenerateImage(it) } },
                modifier = Modifier.aspectRatio(1f),
                customPadding = 0.dp
            )
            is UiState.Success -> {
                GeneratedImageView(imageUrl = generateImageState.data, isBlurred = isBlurred)
                Spacer(modifier = Modifier.height(10.dp))
                CrayonButton(
                    text = stringResource(R.string.generate_again_button),
                    onClick = { selectedModel?.let { onGenerateImage(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canGenerate,
                    fillColor = CrayonSky,
                    seed = 293
                )
            }
        }
    }
}

@Composable
private fun ImageLoadingPlaceholder(loadingText: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 28.dp,
                fill = PaperWhite,
                seed = 317,
                wobbleAmount = 3.5f
            )
            .animateContentSize(),
        contentAlignment = Alignment.Center
    ) {
        LoadingScreen(loadingText = loadingText)
    }
}

@Composable
private fun GeneratedImageView(imageUrl: String, isBlurred: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 30.dp,
                fill = PaperWhite,
                seed = 329,
                wobbleAmount = 3.5f,
                shadow = PencilDark.copy(alpha = 0.45f),
                shadowOffset = 4.dp
            )
            .padding(4.dp)
            .clip(RoundedCornerShape(26.dp))
    ) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = stringResource(R.string.generated_image_description),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .then(if (isBlurred) Modifier.blur(32.dp) else Modifier),
            contentScale = ContentScale.Crop,
            loading = { ImageLoadingPlaceholder(loadingText = stringResource(R.string.loading_generated_image)) },
            error = {
                ErrorScreen(
                    errorMessage = stringResource(R.string.error_loading_image),
                    modifier = Modifier.aspectRatio(1f)
                )
            }
        )
    }
}

@Composable
private fun ImageFromGallery(
    selectedImageUri: Uri?,
    onSelectedImageUriChange: (Uri?) -> Unit,
    isBlurred: Boolean,
    uploadImageState: UiState<String>,
    onRetryUpload: (Uri?) -> Unit
) {
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        onSelectedImageUriChange(uri)
    }

    val isLoading = uploadImageState is UiState.Loading
    val hasError = uploadImageState is UiState.Error

    Column(modifier = Modifier.animateContentSize()) {
        if (selectedImageUri != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.5.dp,
                        cornerRadius = 30.dp,
                        fill = CrayonMint.copy(alpha = 0.20f),
                        seed = 337,
                        wobbleAmount = 3.5f,
                        shadow = PencilDark.copy(alpha = 0.45f),
                        shadowOffset = 4.dp
                    )
                    .padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .crayonBorder(
                            color = PencilDark,
                            strokeWidth = 2.dp,
                            cornerRadius = 26.dp,
                            fill = PaperWhite,
                            seed = 349,
                            wobbleAmount = 3f
                        )
                        .padding(4.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = stringResource(R.string.selected_image_description),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .then(if (isBlurred) Modifier.blur(16.dp) else Modifier),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                CrayonButton(
                    text = stringResource(R.string.select_other_image_button),
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    fillColor = CrayonMint,
                    seed = 361
                )
            }
            if (isLoading) {
                Spacer(modifier = Modifier.height(10.dp))
                LoadingScreen(loadingText = stringResource(R.string.uploading_image_loading))
            } else if (hasError) {
                Spacer(modifier = Modifier.height(10.dp))
                ErrorScreen(
                    errorMessage = uploadImageState.message,
                    buttonMessage = stringResource(R.string.retry_button),
                    onButtonClick = { onRetryUpload(selectedImageUri) }
                )
            }
        } else {
            CrayonButton(
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                fillColor = CrayonMint,
                seed = 373
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CrayonSparkle(size = 16.dp, color = CrayonSun)
                    Text(
                        stringResource(R.string.select_image_button),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = PencilDark
                    )
                }
            }
            if (hasError) {
                Spacer(modifier = Modifier.height(10.dp))
                ErrorScreen(errorMessage = uploadImageState.message)
            }
            if (isLoading) {
                Spacer(modifier = Modifier.height(10.dp))
                LoadingScreen(loadingText = stringResource(R.string.preparing_upload_loading))
            }
        }
    }
}

@Composable
private fun TabsSelect(
    selectedTabIndex: Int,
    onSelectedTabIndexChange: (Int) -> Unit
) {
    val tabTitles = listOf(stringResource(R.string.tab_gallery), stringResource(R.string.tab_generate))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 26.dp,
                fill = PaperWhite,
                seed = 397,
                wobbleAmount = 3.5f
            )
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tabTitles.forEachIndexed { index, title ->
            val isSelected = selectedTabIndex == index
            val accent = if (index == 0) CrayonMint else CrayonLavender
            Box(
                modifier = Modifier
                    .weight(1f)
                    .crayonBorder(
                        color = if (isSelected) PencilDark else Color.Transparent,
                        strokeWidth = if (isSelected) 3.dp else 0.dp,
                        cornerRadius = 22.dp,
                        fill = if (isSelected) accent.copy(alpha = 0.65f) else Color.Transparent,
                        seed = 400 + index * 13,
                        wobbleAmount = 3.5f,
                        shadow = if (isSelected) PencilDark.copy(alpha = 0.45f) else null,
                        shadowOffset = 3.dp
                    )
                    .clickable { onSelectedTabIndexChange(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                    ),
                    color = PencilDark,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WishTextContent(
    wishText: String,
    onWishTextChange: (String) -> Unit,
    generateTextState: UiState<String>,
    onGenerateText: () -> Unit,
    sendWishUiState: SendWishUiState
) {
    val isLoading = generateTextState is UiState.Loading
    val hasError = generateTextState is UiState.Error

    Column(modifier = Modifier.animateContentSize()) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.5.dp,
                        cornerRadius = 26.dp,
                        fill = PaperWhite,
                        seed = 421,
                        wobbleAmount = 3.5f
                    )
                    .padding(16.dp)
            ) {
                LoadingScreen(loadingText = stringResource(R.string.generating_text_loading))
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 2.5.dp,
                        cornerRadius = 26.dp,
                        fill = PaperWhite,
                        seed = 433,
                        wobbleAmount = 3.5f,
                        shadow = PencilDark.copy(alpha = 0.45f),
                        shadowOffset = 4.dp
                    )
            ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = wishText,
                    onValueChange = { if (it.length <= 250) onWishTextChange(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, top = 18.dp, end = 50.dp, bottom = 28.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = PencilDark,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(CrayonCoral),
                    decorationBox = { innerField ->
                        Box(modifier = Modifier.height(110.dp).fillMaxWidth()) {
                            if (wishText.isEmpty()) {
                                Text(
                                    stringResource(R.string.wish_text_placeholder),
                                    color = PencilSoft,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            innerField()
                        }
                    }
                )

                Box(modifier = Modifier.matchParentSize()) {
                    Row(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
                        AnimatedVisibility(
                            visible = wishText.isNotEmpty(),
                            enter = slideInHorizontally { it / 2 } + expandVertically(expandFrom = Alignment.Top),
                            exit = slideOutHorizontally { it / 2 } + shrinkVertically(shrinkTowards = Alignment.Top)
                        ) {
                            IconButton(
                                onClick = { onWishTextChange("") },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.baseline_close_24),
                                    contentDescription = stringResource(R.string.clear_text_button),
                                    tint = PencilSoft
                                )
                            }
                        }
                    }

                    Text(
                        text = "${wishText.length}/250",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = PencilSoft,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    )
                }
            }
            if (hasError) {
                Spacer(modifier = Modifier.height(10.dp))
                ErrorScreen(
                    errorMessage = generateTextState.message,
                    buttonMessage = stringResource(R.string.retry_button),
                    onButtonClick = onGenerateText,
                    customPadding = 0.dp
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        CrayonButton(
            onClick = onGenerateText,
            modifier = Modifier.fillMaxWidth(),
            enabled = wishText.isNotBlank() && sendWishUiState.generateTextState !is UiState.Loading,
            fillColor = CrayonSun,
            seed = 449
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CrayonSparkle(size = 16.dp, color = CrayonCoral)
                Text(
                    stringResource(R.string.regenerate_text_button),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = PencilDark
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, locale = "ru")
@Composable
private fun PreviewSendWishScreenIdle() {
    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize().background(PaperWhite)) {
            SendWishScreen(
                holidayDate = "2024-12-31",
                key = "previewKey",
                sendWishUiState = SendWishUiState(
                    modelsListState = UiState.Success(listOf("Cartoon", "Realistic", "Anime", "Pixel Art", "Fantasy")),
                    uploadImageState = UiState.Idle(),
                    generateImageState = UiState.Idle(),
                    generateTextState = UiState.Idle(),
                    sendWishState = UiState.Idle()
                ),
                currentDate = "2024-10-27",
                onNavigateToHomeScreen = {},
                onEvent = {},
                languageCode = "ru",
                refreshUserInfo = {},
                userCoins = 0
            )
        }
    }
}
