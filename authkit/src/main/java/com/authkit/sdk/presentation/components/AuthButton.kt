package com.authkit.sdk.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.config.LoginButtonConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Primary submission button for AuthKit forms, supporting loading state, icons, and custom styling.
 */
@Composable
fun AuthButton(
    config: LoginButtonConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val theme = LocalAuthTheme.current
    val resolvedHeight = config.height ?: AuthDefaults.ButtonHeight
    val resolvedShape = config.shape ?: RoundedCornerShape(config.cornerRadius ?: theme.cornerRadius)
    val resolvedContainerColor = config.backgroundColor ?: theme.colors.primary
    val resolvedContentColor = config.textColor ?: theme.colors.onPrimary
    val resolvedDisabledContainerColor = config.disabledBackgroundColor ?: theme.colors.disabledBackground
    val resolvedDisabledContentColor = config.disabledTextColor ?: theme.colors.disabledText
    val resolvedIndicatorColor = config.loadingIndicatorColor ?: resolvedContentColor
    val resolvedText = config.text ?: stringResource(R.string.authkit_default_login_button)

    Button(
        onClick = {
            if (!isLoading) {
                onClick()
            }
        },
        enabled = enabled && !isLoading,
        shape = resolvedShape,
        border = config.border,
        colors = ButtonDefaults.buttonColors(
            containerColor = resolvedContainerColor,
            contentColor = resolvedContentColor,
            disabledContainerColor = resolvedDisabledContainerColor,
            disabledContentColor = resolvedDisabledContentColor
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(resolvedHeight)
            .testTag(AuthTestTags.LOGIN_BUTTON)
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(config.loadingIndicatorSize)
                        .testTag(AuthTestTags.LOGIN_LOADING_INDICATOR),
                    color = resolvedIndicatorColor,
                    strokeWidth = 2.dp
                )
                if (!config.loadingText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = config.loadingText,
                        style = config.textStyle ?: theme.typography.button,
                        color = resolvedDisabledContentColor
                    )
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (config.leadingIcon != null) {
                    config.leadingIcon.invoke()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = resolvedText,
                    style = config.textStyle ?: theme.typography.button
                )
                if (config.trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    config.trailingIcon.invoke()
                }
            }
        }
    }
}
