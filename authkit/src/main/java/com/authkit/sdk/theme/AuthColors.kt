package com.authkit.sdk.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Color palette used by AuthKit components.
 *
 * Individual component configurations can override any color via nullable properties;
 * unspecified values fall back to the active [AuthColors].
 */
@Immutable
data class AuthColors(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val error: Color,
    val border: Color,
    val focusedBorder: Color,
    val disabledBackground: Color,
    val disabledText: Color,
    val disabledBorder: Color
)
