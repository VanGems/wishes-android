package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.LocalContentColor
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PaperShadow
import com.vangelnum.wishes.ui.theme.PencilDark

@Composable
fun CrayonCard(
    modifier: Modifier = Modifier,
    fillColor: Color = PaperWhite,
    borderColor: Color = PencilDark,
    contentColor: Color = PencilDark,
    cornerRadius: Dp = 22.dp,
    strokeWidth: Dp = 3.dp,
    seed: Int = 7,
    wobbleAmount: Float = 4f,
    shadow: Color? = PaperShadow,
    shadowOffset: Dp = 5.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .crayonBorder(
                    color = borderColor,
                    strokeWidth = strokeWidth,
                    cornerRadius = cornerRadius,
                    fill = fillColor,
                    seed = seed,
                    wobbleAmount = wobbleAmount,
                    shadow = shadow,
                    shadowOffset = shadowOffset
                )
                .padding(contentPadding)
        ) {
            content()
        }
    }
}
