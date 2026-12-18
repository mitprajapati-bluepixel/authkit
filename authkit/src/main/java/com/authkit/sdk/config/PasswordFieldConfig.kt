package com.authkit.sdk.config

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

/**
 * Configuration for the password input field in AuthKit.
 *
 * Wraps [TextFieldConfig] for common field styling while adding password-specific options
 * such as visibility toggle behavior and error styling. Passwords are always hidden by default
 * unless [initiallyVisible] is explicitly set to `true`.
 */
data class PasswordFieldConfig(
    val fieldConfig: TextFieldConfig = TextFieldConfig(
        keyboardType = KeyboardType.Password,
        capitalization = KeyboardCapitalization.None,
        autoCorrectEnabled = false,
        singleLine = true
    ),
    val showVisibilityToggle: Boolean = true,
    val initiallyVisible: Boolean = false,
    val showPasswordContentDescription: String? = null,
    val hidePasswordContentDescription: String? = null,
    val errorTextStyle: TextStyle? = null,
    val errorTextColor: Color? = null
)
