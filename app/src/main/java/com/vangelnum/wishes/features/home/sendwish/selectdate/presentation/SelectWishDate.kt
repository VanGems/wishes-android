package com.vangelnum.wishes.features.home.sendwish.selectdate.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.SmallLoadingIndicator
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonPalette
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.features.auth.core.utils.copyKey
import com.vangelnum.wishes.features.auth.core.utils.shareKey
import com.vangelnum.wishes.features.home.generateLightColor
import androidx.compose.ui.text.font.FontWeight
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft
import com.vangelnum.wishes.features.home.sendwish.selectdate.wishkey.data.model.WishKey
import com.vangelnum.wishes.features.home.sendwish.selectdate.worldtime.data.model.DateInfo
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

val ColorSaver = listSaver<Color, Float>(
    save = { listOf(it.red, it.green, it.blue, it.alpha) },
    restore = { Color(it[0], it[1], it[2], it[3]) }
)

@Composable
fun ColumnScope.SelectWishDate(
    keyUiState: UiState<WishKey>,
    currentDateUiState: UiState<DateInfo>,
    onShowRegenerateConfirmationDialogChange: (Boolean) -> Unit,
    onShowCalendarDialogChange: (Boolean) -> Unit,
    onNavigateHolidaysScreen: (String, String, String) -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LazyVerticalGrid(
        GridCells.Fixed(2),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .crayonBorder(
                        color = PencilDark,
                        strokeWidth = 3.dp,
                        cornerRadius = 40.dp,
                        fill = CrayonSun.copy(alpha = 0.35f),
                        seed = 101,
                        wobbleAmount = 4f,
                        shadow = PencilDark.copy(alpha = 0.55f),
                        shadowOffset = 4.dp
                    )
            ) {
                SelectionContainer(
                    modifier = Modifier.defaultMinSize(minHeight = OutlinedTextFieldDefaults.MinHeight)
                ) {
                    when (keyUiState) {
                        is UiState.Error -> {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    keyUiState.message,
                                    color = PencilDark,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        is UiState.Idle -> {}
                        is UiState.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                                SmallLoadingIndicator()
                            }
                        }

                        is UiState.Success -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    keyUiState.data.key.take(15),
                                    modifier = Modifier.padding(start = 14.dp, end = 8.dp),
                                    color = PencilDark,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = {
                                    onShowRegenerateConfirmationDialogChange(true)
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.baseline_cached_24),
                                        contentDescription = "Change key",
                                        tint = PencilDark
                                    )
                                }
                                IconButton(onClick = {
                                    copyKey(
                                        clipboardManager, keyUiState.data.key, scope, context
                                    )
                                }) {
                                    Icon(
                                        painter = painterResource(R.drawable.baseline_content_copy_24),
                                        contentDescription = "Copy",
                                        tint = PencilDark
                                    )
                                }
                                IconButton(onClick = {
                                    shareKey(keyUiState.data.key, context)
                                }) {
                                    Icon(
                                        Icons.Filled.Share,
                                        contentDescription = null,
                                        tint = PencilDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        when (currentDateUiState) {
            is UiState.Loading -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(modifier = Modifier.padding(top = 25.dp))
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LoadingDotsText(text = stringResource(R.string.loading_current_date))
                }
            }

            is UiState.Success -> {
                val dateInfo = currentDateUiState.data
                val currentDayOfMonth = dateInfo.day
                val daysInMonth =
                    YearMonth.of(dateInfo.year, dateInfo.month).lengthOfMonth()
                val daysRemaining = daysInMonth - currentDayOfMonth + 1
                val daysList = (0 until daysRemaining).toList()

                items(daysList) { day ->
                    val dayOfMonth = currentDayOfMonth + day
                    val crayonColor = CrayonPalette.pick(dayOfMonth * 7 + dateInfo.month)
                    val cardSeed = (dayOfMonth * 13 + dateInfo.month * 5) and 0x7fffffff

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(1f)
                            .crayonBorder(
                                color = PencilDark,
                                strokeWidth = 2.5.dp,
                                cornerRadius = 22.dp,
                                fill = crayonColor.copy(alpha = 0.6f),
                                seed = cardSeed,
                                wobbleAmount = 3.5f,
                                shadow = PencilDark.copy(alpha = 0.4f),
                                shadowOffset = 3.dp
                            )
                            .clickable {
                                if (keyUiState is UiState.Success) {
                                    val dateString =
                                        LocalDate
                                            .of(
                                                dateInfo.year,
                                                dateInfo.month,
                                                dayOfMonth
                                            )
                                            .toString()
                                    onNavigateHolidaysScreen(
                                        dateString,
                                        keyUiState.data.key,
                                        currentDateUiState.data.toString()
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                dayOfMonth.toString(),
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                                color = PencilDark
                            )
                            Text(
                                Month.of(dateInfo.month)
                                    .getDisplayName(
                                        TextStyle.FULL,
                                        Locale.getDefault()
                                    ),
                                color = PencilDark,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CrayonButton(
                        text = stringResource(R.string.another_date),
                        onClick = { onShowCalendarDialogChange(true) },
                        fillColor = CrayonCoral,
                        modifier = Modifier.fillMaxWidth(),
                        seed = 199
                    )
                }
            }

            is UiState.Error -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = currentDateUiState.message,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            is UiState.Idle -> {}
        }
    }
}
