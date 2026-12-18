package com.authkit.sdk.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.config.TextFieldConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Reusable text input field styled with [TextFieldConfig] and the active [com.authkit.sdk.theme.AuthTheme].
 */
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    config: TextFieldConfig,
    modifier: Modifier = Modifier,
    defaultLabel: String = stringResource(R.string.authkit_default_identifier_label),
    defaultPlaceholder: String = stringResource(R.string.authkit_default_identifier_placeholder),
    errorMessage: String? = null,
    errorTextStyle: TextStyle? = null,
    errorTextColor: Color? = null,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onClearClick: (() -> Unit)? = null,
    fieldTestTag: String = AuthTestTags.IDENTIFIER_FIELD,
    errorTestTag: String = AuthTestTags.IDENTIFIER_ERROR_MESSAGE
) {
    val theme = LocalAuthTheme.current
    val resolvedLabel = config.label ?: defaultLabel
    val resolvedPlaceholder = config.placeholder ?: defaultPlaceholder
    val resolvedShape = config.shape ?: RoundedCornerShape(config.cornerRadius ?: theme.cornerRadius)
    val resolvedMinHeight = config.minHeight ?: AuthDefaults.TextFieldMinHeight
    val resolvedErrorColor = errorTextColor ?: config.errorBorderColor ?: theme.colors.error
    val hasError = !errorMessage.isNullOrBlank()

    val resolvedTrailingIcon: (@Composable () -> Unit)? = when {
        config.trailingIcon != null -> config.trailingIcon
        config.showClearButton && value.isNotEmpty() && config.enabled -> {
            {
                IconButton(
                    onClick = { onClearClick?.invoke() ?: onValueChange("") },
                    modifier = Modifier.testTag(AuthTestTags.CLEAR_IDENTIFIER_BUTTON)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = config.clearButtonContentDescription
                            ?: stringResource(R.string.authkit_clear_text),
                        tint = theme.colors.secondaryText
                    )
                }
            }
        }
        else -> null
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (resolvedLabel.isNotBlank()) {
            Text(
                text = resolvedLabel,
                style = config.labelStyle ?: theme.typography.label,
                color = if (hasError) {
                    resolvedErrorColor
                } else {
                    config.labelColor ?: theme.colors.primaryText
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = resolvedMinHeight)
                .onFocusChanged { focusState ->
                    onFocusChanged?.invoke(focusState.isFocused)
                }
                .testTag(fieldTestTag),
            enabled = config.enabled,
            singleLine = config.singleLine,
            textStyle = (config.textStyle ?: theme.typography.body).copy(
                color = if (config.enabled) {
                    config.textColor ?: theme.colors.primaryText
                } else {
                    config.disabledTextColor ?: theme.colors.disabledText
                }
            ),
            placeholder = if (resolvedPlaceholder.isNotBlank()) {
                {
                    Text(
                        text = resolvedPlaceholder,
                        style = config.placeholderStyle ?: theme.typography.body,
                        color = config.placeholderColor ?: theme.colors.secondaryText.copy(alpha = 0.7f)
                    )
                }
            } else {
                null
            },
            leadingIcon = config.leadingIcon,
            trailingIcon = resolvedTrailingIcon,
            isError = hasError,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = config.keyboardType,
                capitalization = config.capitalization,
                autoCorrectEnabled = config.autoCorrectEnabled,
                imeAction = imeAction
            ),
            keyboardActions = keyboardActions,
            shape = resolvedShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = config.textColor ?: theme.colors.primaryText,
                unfocusedTextColor = config.textColor ?: theme.colors.primaryText,
                disabledTextColor = config.disabledTextColor ?: theme.colors.disabledText,
                focusedContainerColor = config.containerColor ?: theme.colors.surface,
                unfocusedContainerColor = config.containerColor ?: theme.colors.surface,
                disabledContainerColor = config.disabledContainerColor ?: theme.colors.disabledBackground,
                focusedBorderColor = config.focusedBorderColor ?: theme.colors.focusedBorder,
                unfocusedBorderColor = config.unfocusedBorderColor ?: theme.colors.border,
                disabledBorderColor = config.disabledBorderColor ?: theme.colors.disabledBorder,
                errorBorderColor = resolvedErrorColor,
                cursorColor = config.focusedBorderColor ?: theme.colors.primary
            )
        )

        if (hasError) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .semantics(mergeDescendants = true) {
                        liveRegion = LiveRegionMode.Polite
                    }
                    .testTag(errorTestTag)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = stringResource(R.string.authkit_error_prefix),
                    tint = resolvedErrorColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = errorMessage,
                    style = errorTextStyle ?: theme.typography.error,
                    color = resolvedErrorColor
                )
            }
        } else if (!config.supportingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = config.supportingText,
                style = theme.typography.error,
                color = theme.colors.secondaryText,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
    }
}
