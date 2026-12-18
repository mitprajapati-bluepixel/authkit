package com.authkit.sdk.config

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Controls when the login button is enabled.
 */
enum class ButtonEnablementMode {
    /**
     * Button remains enabled when not loading, and runs validation on press. (Default)
     */
    AlwaysEnabledValidateOnSubmit,

    /**
     * Button remains disabled until the form passes validation.
     */
    DisabledUntilValid
}

/**
 * Configuration for the primary login submission button.
 */
data class LoginButtonConfig(
    val text: String? = null,
    val loadingText: String? = null,
    val backgroundColor: Color? = null,
    val textColor: Color? = null,
    val disabledBackgroundColor: Color? = null,
    val disabledTextColor: Color? = null,
    val cornerRadius: Dp? = null,
    val shape: Shape? = null,
    val height: Dp? = null,
    val textStyle: TextStyle? = null,
    val border: BorderStroke? = null,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val trailingIcon: (@Composable () -> Unit)? = null,
    val loadingIndicatorColor: Color? = null,
    val loadingIndicatorSize: Dp = 20.dp,
    val enablementMode: ButtonEnablementMode = ButtonEnablementMode.AlwaysEnabledValidateOnSubmit
)
