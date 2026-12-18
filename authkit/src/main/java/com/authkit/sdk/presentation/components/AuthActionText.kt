package com.authkit.sdk.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.authkit.sdk.config.ActionTextConfig
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Reusable secondary action link (such as Forgot Password or Sign Up) with minimum accessible
 * touch target sizing.
 */
@Composable
fun AuthActionText(
    config: ActionTextConfig,
    defaultText: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    if (!config.visible || onClick == null) return

    val theme = LocalAuthTheme.current
    val resolvedText = config.text ?: defaultText
    val baseStyle = config.textStyle ?: theme.typography.caption
    val styledText = if (config.underlined) {
        baseStyle.copy(textDecoration = TextDecoration.Underline)
    } else {
        baseStyle
    }
    val resolvedColor = if (config.enabled) {
        config.textColor ?: theme.colors.primary
    } else {
        theme.colors.disabledText
    }

    Box(modifier = modifier.fillMaxWidth()) {
        TextButton(
            onClick = onClick,
            enabled = config.enabled,
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
            modifier = Modifier
                .align(
                    when (config.alignment) {
                        androidx.compose.ui.Alignment.Start -> androidx.compose.ui.Alignment.CenterStart
                        androidx.compose.ui.Alignment.End -> androidx.compose.ui.Alignment.CenterEnd
                        else -> androidx.compose.ui.Alignment.Center
                    }
                )
                .defaultMinSize(minHeight = 48.dp)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        ) {
            Text(
                text = resolvedText,
                style = styledText,
                color = resolvedColor
            )
        }
    }
}
