package com.authkit.sdk.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Layout and spacing configuration for [com.authkit.sdk.api.AuthKit.LoginScreen].
 */
data class LoginLayoutConfig(
    val contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
    val horizontalPadding: Dp? = null,
    val verticalSpacing: Dp? = null,
    val brandingSpacing: Dp? = null,
    val fieldSpacing: Dp? = null,
    val buttonSpacing: Dp? = null,
    val maxContentWidth: Dp = 480.dp,
    val horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    val verticalArrangement: Arrangement.Vertical = Arrangement.Center,
    val scrollEnabled: Boolean = true,
    val handleKeyboardInsets: Boolean = true
)
