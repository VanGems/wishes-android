package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark

@Composable
fun CrayonChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = PencilDark,
    selectedFill: Color = accent,
    seed: Int = 23
) {
    val fill = if (selected) selectedFill else PaperWhite
    val contentColor = if (selected) PencilDark else PencilDark
    val strokeColor = if (selected) PencilDark else PencilDark.copy(alpha = 0.7f)
    val stroke = if (selected) 3.dp else 2.5.dp
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .crayonBorder(
                    color = strokeColor,
                    strokeWidth = stroke,
                    cornerRadius = 22.dp,
                    fill = fill,
                    seed = seed,
                    wobbleAmount = 3.5f,
                    shadow = if (selected) PencilDark.copy(alpha = 0.55f) else null,
                    shadowOffset = 3.dp
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
                ),
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
