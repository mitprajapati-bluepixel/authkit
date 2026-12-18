package com.authkit.sdk.config

import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/**
 * Configuration for secondary action text links such as Forgot Password and Sign Up.
 */
data class ActionTextConfig(
    val visible: Boolean = true,
    val text: String? = null,
    val textColor: Color? = null,
    val textStyle: TextStyle? = null,
    val alignment: Alignment.Horizontal = Alignment.End,
    val underlined: Boolean = false,
    val enabled: Boolean = true
)
