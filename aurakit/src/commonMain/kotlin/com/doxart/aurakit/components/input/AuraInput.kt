package com.doxart.aurakit.components.input

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doxart.aurakit.foundation.AuraIcons
import com.doxart.aurakit.theme.AuraTheme

/**
 * Labeled form text field ported 1-to-1 from EasyWalletKMP's AppInput and adapted to AuraTheme.
 */
@Composable
fun AuraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    placeholder: String = "",
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    ),
    keyboardActions: KeyboardActions = KeyboardActions(),
    focusRequester: FocusRequester? = null,
    onFocusChange: (FocusState) -> Unit = {},
    shape: Shape = AuraTheme.shapes.lg,
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    borderColor: Color = AuraTheme.colors.outline,
    focusedBorderColor: Color = AuraTheme.colors.primary,
    errorColor: Color = AuraTheme.colors.error
) {
    val colors = AuraTheme.colors
    var isFocused by remember { mutableStateOf(false) }

    val activeBorderColor = when {
        isError -> errorColor
        isFocused -> focusedBorderColor
        else -> borderColor
    }
    val activeLabelColor = when {
        isError -> errorColor
        isFocused -> focusedBorderColor
        else -> colors.textSecondary
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = if (enabled) containerColor else containerColor.copy(alpha = 0.5f),
            border = BorderStroke(
                width = if (isFocused || isError) 1.5.dp else 1.dp,
                color = activeBorderColor
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (isFocused) focusedBorderColor else colors.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    if (label.isNotBlank()) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                            color = activeLabelColor
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty() && placeholder.isNotBlank()) {
                            Text(
                                text = placeholder,
                                color = colors.onSurface.copy(alpha = 0.35f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                lineHeight = 20.sp
                            )
                        }
                        BasicTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier
                                )
                                .onFocusChanged {
                                    isFocused = it.isFocused
                                    onFocusChange(it)
                                },
                            value = value,
                            onValueChange = onValueChange,
                            enabled = enabled,
                            readOnly = readOnly,
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                color = if (enabled) colors.textPrimary else colors.textMuted,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 20.sp
                            ),
                            keyboardOptions = keyboardOptions,
                            keyboardActions = keyboardActions,
                            cursorBrush = SolidColor(if (isError) errorColor else focusedBorderColor),
                            visualTransformation = visualTransformation,
                            singleLine = singleLine,
                            maxLines = maxLines
                        )
                    }
                }

                if (trailingContent != null) {
                    Spacer(Modifier.width(8.dp))
                    trailingContent()
                }
            }
        }

        if (!supportingText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = supportingText,
                style = AuraTheme.typography.bodySmall,
                color = if (isError) errorColor else colors.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

/**
 * Search field with leading search icon and animated clear chip button,
 * ported 1-to-1 from EasyWalletKMP's InputField and adapted to AuraTheme.
 */
@Composable
fun AuraSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    enabled: Boolean = true,
    searchIcon: ImageVector = AuraIcons.Search,
    clearIcon: ImageVector = AuraIcons.Close,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Search
    ),
    keyboardActions: KeyboardActions = KeyboardActions(),
    onFocusChange: (FocusState) -> Unit = {},
    shape: Shape = AuraTheme.shapes.lg,
    containerColor: Color = AuraTheme.colors.surfaceVariant,
    borderColor: Color = AuraTheme.colors.outline,
    focusedBorderColor: Color = AuraTheme.colors.primary
) {
    val colors = AuraTheme.colors
    var isFocused by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(
            width = if (isFocused) 1.5.dp else 1.dp,
            color = if (isFocused) focusedBorderColor else borderColor
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = searchIcon,
                contentDescription = placeholder,
                tint = if (isFocused) focusedBorderColor else colors.textMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = colors.onSurface.copy(alpha = 0.35f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 20.sp
                    )
                }
                BasicTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged {
                            isFocused = it.isFocused
                            onFocusChange(it)
                        },
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    textStyle = TextStyle(
                        fontSize = 15.sp,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    ),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    singleLine = true,
                    cursorBrush = SolidColor(focusedBorderColor)
                )
            }
            if (value.isNotEmpty() && enabled) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onValueChange("") },
                    shape = RoundedCornerShape(8.dp),
                    color = colors.surfaceElevated
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = clearIcon,
                            contentDescription = "Clear",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
