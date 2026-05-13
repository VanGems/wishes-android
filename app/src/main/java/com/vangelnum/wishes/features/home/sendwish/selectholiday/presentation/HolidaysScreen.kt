package com.vangelnum.wishes.features.home.sendwish.selectholiday.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.R
import com.vangelnum.wishes.core.data.UiState
import com.vangelnum.wishes.core.presentation.ErrorScreen
import com.vangelnum.wishes.core.presentation.LoadingScreen
import com.vangelnum.wishes.core.presentation.crayon.CrayonButton
import com.vangelnum.wishes.core.presentation.crayon.CrayonHeart
import com.vangelnum.wishes.core.presentation.crayon.CrayonPalette
import com.vangelnum.wishes.core.presentation.crayon.CrayonSparkle
import com.vangelnum.wishes.core.presentation.crayon.CrayonStar
import com.vangelnum.wishes.core.presentation.crayon.crayonBorder
import com.vangelnum.wishes.core.presentation.crayon.crayonUnderline
import com.vangelnum.wishes.features.home.sendwish.selectholiday.data.model.Holiday
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.CrayonSky
import com.vangelnum.wishes.ui.theme.CrayonSun
import com.vangelnum.wishes.ui.theme.PencilDark

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HolidaysScreen(
    modifier: Modifier = Modifier,
    holidaysState: UiState<List<Holiday>>,
    onTryAgainLoadingHolidays: () -> Unit,
    onContinueClick: (holiday: Holiday) -> Unit
) {
    when (holidaysState) {
        is UiState.Error -> {
            ErrorScreen(
                errorMessage = stringResource(R.string.failed_holidays),
                onButtonClick = onTryAgainLoadingHolidays,
                buttonMessage = stringResource(R.string.retry_button),
                content = {
                    CrayonButton(
                        text = stringResource(R.string.continue_string),
                        onClick = { onContinueClick(Holiday("")) },
                        modifier = Modifier.fillMaxWidth(),
                        fillColor = CrayonSky,
                        seed = 109
                    )
                }
            )
        }
        is UiState.Idle -> {}
        is UiState.Loading -> LoadingScreen(loadingText = stringResource(R.string.loading_holidays))
        is UiState.Success -> {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = modifier
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        CrayonStar(size = 22.dp, fillColor = CrayonSun, rotationDegrees = -12f, seed = 5)
                        Text(
                            stringResource(R.string.holidays),
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                            color = PencilDark,
                            modifier = Modifier.crayonUnderline(
                                color = CrayonCoral,
                                strokeWidth = 4.dp,
                                seed = 17,
                                wobbleAmount = 4f
                            )
                        )
                        CrayonHeart(size = 18.dp, fillColor = CrayonCoral, rotationDegrees = 14f, seed = 13)
                    }
                }
                items(holidaysState.data, key = { it.name }) { holiday ->
                    HolidayItem(holiday.name, onClick = { onContinueClick(holiday) })
                }
                item {
                    CrayonButton(
                        text = stringResource(R.string.another_holiday),
                        onClick = { onContinueClick(Holiday("")) },
                        modifier = Modifier.fillMaxWidth(),
                        fillColor = CrayonCoral,
                        seed = 153
                    )
                }
            }
        }
    }
}

@Composable
fun HolidayItem(holiday: String, onClick: () -> Unit) {
    val seed = (holiday.hashCode() and 0x7fffffff)
    val color = CrayonPalette.pick(seed)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .crayonBorder(
                color = PencilDark,
                strokeWidth = 2.5.dp,
                cornerRadius = 24.dp,
                fill = color.copy(alpha = 0.45f),
                seed = seed % 233,
                wobbleAmount = 3.5f,
                shadow = PencilDark.copy(alpha = 0.5f),
                shadowOffset = 3.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CrayonSparkle(size = 14.dp, color = PencilDark)
        Text(
            text = holiday,
            color = PencilDark,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier.padding(start = 8.dp)
        ) {
            CrayonStar(size = 14.dp, fillColor = CrayonSun, rotationDegrees = 12f, seed = seed % 89)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, locale = "ru")
@Composable
fun PreviewHolidaysScreen() {
    HolidaysScreen(
        holidaysState = UiState.Success(
            listOf(Holiday("Christmas"), Holiday("Birthday party"))
        ),
        onTryAgainLoadingHolidays = {},
        onContinueClick = { }
    )
}
