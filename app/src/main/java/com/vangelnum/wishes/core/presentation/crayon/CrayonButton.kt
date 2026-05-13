package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.PaperShadow
import com.vangelnum.wishes.ui.theme.PencilDark

@Composable
fun CrayonButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillColor: Color = CrayonCoral,
    borderColor: Color = PencilDark,
    contentColor: Color = PencilDark,
    cornerRadius: Dp = 24.dp,
    strokeWidth: Dp = 3.dp,
    seed: Int = 11,
    wobbleAmount: Float = 3.5f,
    shadow: Color? = PencilDark.copy(alpha = 0.85f),
    shadowOffset: Dp = 4.dp,
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val translate by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        label = "crayon_btn_press"
    )

    val effectiveShadow = if (enabled) shadow else shadow?.copy(alpha = 0.3f)
    val effectiveFill = if (enabled) fillColor else fillColor.copy(alpha = 0.4f)
    val effectiveBorder = if (enabled) borderColor else borderColor.copy(alpha = 0.4f)
    val effectiveContent = if (enabled) contentColor else contentColor.copy(alpha = 0.5f)

    CompositionLocalProvider(LocalContentColor provides effectiveContent) {
        Box(
            modifier = modifier
                .defaultMinSize(minHeight = 52.dp)
                .graphicsLayer {
                    val off = translate * shadowOffset.toPx() * 0.6f
                    translationX = off
                    translationY = off
                }
                .crayonBorder(
                    color = effectiveBorder,
                    strokeWidth = strokeWidth,
                    cornerRadius = cornerRadius,
                    fill = effectiveFill,
                    seed = seed,
                    wobbleAmount = wobbleAmount,
                    shadow = effectiveShadow,
                    shadowOffset = if (isPressed) (shadowOffset.value * 0.4f).dp else shadowOffset
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun CrayonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillColor: Color = CrayonCoral,
    borderColor: Color = PencilDark,
    contentColor: Color = PencilDark,
    seed: Int = 11,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    CrayonButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        fillColor = fillColor,
        borderColor = borderColor,
        contentColor = contentColor,
        seed = seed
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            if (leadingIcon != null) leadingIcon()
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
