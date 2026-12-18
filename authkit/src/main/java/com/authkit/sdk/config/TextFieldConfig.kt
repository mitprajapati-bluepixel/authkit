package com.authkit.sdk.config

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp

/**
 * Reusable configuration for text input fields in AuthKit.
 *
 * Nullable styling and color properties inherit from the active [com.authkit.sdk.theme.AuthTheme]
 * when omitted.
 */
data class TextFieldConfig(
    val label: String? = null,
    val placeholder: String? = null,
    val supportingText: String? = null,
    val textStyle: TextStyle? = null,
    val labelStyle: TextStyle? = null,
    val placeholderStyle: TextStyle? = null,
    val textColor: Color? = null,
    val labelColor: Color? = null,
    val placeholderColor: Color? = null,
    val containerColor: Color? = null,
    val focusedBorderColor: Color? = null,
    val unfocusedBorderColor: Color? = null,
    val errorBorderColor: Color? = null,
    val disabledTextColor: Color? = null,
    val disabledContainerColor: Color? = null,
    val disabledBorderColor: Color? = null,
    val cornerRadius: Dp? = null,
    val shape: Shape? = null,
    val borderThickness: Dp? = null,
    val minHeight: Dp? = null,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val trailingIcon: (@Composable () -> Unit)? = null,
    val keyboardType: KeyboardType = KeyboardType.Email,
    val capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    val autoCorrectEnabled: Boolean = false,
    val enabled: Boolean = true,
    val singleLine: Boolean = true,
    val showClearButton: Boolean = false,
    val clearButtonContentDescription: String? = null
)
