package com.vangelnum.wishes.core.presentation.crayon

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.vangelnum.wishes.ui.theme.CrayonCoral
import com.vangelnum.wishes.ui.theme.PaperWhite
import com.vangelnum.wishes.ui.theme.PencilDark
import com.vangelnum.wishes.ui.theme.PencilSoft

@Composable
fun crayonTextFieldColors(
    container: Color = PaperWhite,
    border: Color = PencilDark,
    focusBorder: Color = CrayonCoral,
    text: Color = PencilDark
): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = container,
    unfocusedContainerColor = container,
    disabledContainerColor = container.copy(alpha = 0.5f),
    errorContainerColor = container,
    focusedBorderColor = focusBorder,
    unfocusedBorderColor = border,
    disabledBorderColor = border.copy(alpha = 0.4f),
    focusedTextColor = text,
    unfocusedTextColor = text,
    cursorColor = focusBorder,
    focusedLabelColor = focusBorder,
    unfocusedLabelColor = PencilSoft,
    focusedPlaceholderColor = PencilSoft,
    unfocusedPlaceholderColor = PencilSoft,
    focusedLeadingIconColor = focusBorder,
    unfocusedLeadingIconColor = PencilSoft,
    focusedTrailingIconColor = focusBorder,
    unfocusedTrailingIconColor = PencilSoft
)

@Composable
fun CrayonTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    textStyle: TextStyle = androidx.compose.material3.LocalTextStyle.current,
    shape: androidx.compose.ui.graphics.Shape = com.vangelnum.wishes.ui.theme.WobblyShape(
        cornerRadius = 56f,
        wobbleSeed = 19,
        wobbleAmount = 4f
    )
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        textStyle = textStyle,
        shape = shape,
        colors = crayonTextFieldColors()
    )
}
