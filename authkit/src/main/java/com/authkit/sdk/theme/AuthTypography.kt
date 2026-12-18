package com.authkit.sdk.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

/**
 * Typography scale used by AuthKit components.
 *
 * If [fontFamily] is provided, it is applied to all styles when using [AuthDefaults.typography].
 */
@Immutable
data class AuthTypography(
    val fontFamily: FontFamily? = null,
    val title: TextStyle,
    val subtitle: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
    val button: TextStyle,
    val caption: TextStyle,
    val error: TextStyle
)
