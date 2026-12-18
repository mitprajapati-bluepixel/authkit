package com.authkit.sdk.presentation.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.authkit.sdk.R
import com.authkit.sdk.config.PasswordFieldConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Reusable password input field built on top of [AuthTextField] with visibility toggle support.
 */
@Composable
fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    isPasswordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    config: PasswordFieldConfig,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    onFocusChanged: ((Boolean) -> Unit)? = null
) {
    val theme = LocalAuthTheme.current
    val showDescription = config.showPasswordContentDescription
        ?: stringResource(R.string.authkit_show_password)
    val hideDescription = config.hidePasswordContentDescription
        ?: stringResource(R.string.authkit_hide_password)

    val effectiveFieldConfig = if (config.showVisibilityToggle) {
        config.fieldConfig.copy(
            trailingIcon = {
                IconButton(
                    onClick = onTogglePasswordVisibility,
                    enabled = config.fieldConfig.enabled,
                    modifier = Modifier.testTag(AuthTestTags.PASSWORD_VISIBILITY_TOGGLE)
                ) {
                    Icon(
                        imageVector = if (isPasswordVisible) {
                            Icons.Filled.VisibilityOff
                        } else {
                            Icons.Filled.Visibility
                        },
                        contentDescription = if (isPasswordVisible) hideDescription else showDescription,
                        tint = theme.colors.secondaryText
                    )
                }
            }
        )
    } else {
        config.fieldConfig
    }

    AuthTextField(
        value = value,
        onValueChange = onValueChange,
        config = effectiveFieldConfig,
        modifier = modifier,
        defaultLabel = stringResource(R.string.authkit_default_password_label),
        defaultPlaceholder = stringResource(R.string.authkit_default_password_placeholder),
        errorMessage = errorMessage,
        errorTextStyle = config.errorTextStyle,
        errorTextColor = config.errorTextColor,
        imeAction = imeAction,
        keyboardActions = keyboardActions,
        visualTransformation = if (isPasswordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        onFocusChanged = onFocusChanged,
        fieldTestTag = AuthTestTags.PASSWORD_FIELD,
        errorTestTag = AuthTestTags.PASSWORD_ERROR_MESSAGE
    )
}
