package com.authkit.sdk.presentation.reset

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.authkit.sdk.R
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.config.ResetPasswordConfig
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.domain.validation.Validator
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.presentation.components.AuthButton
import com.authkit.sdk.presentation.components.AuthErrorMessage
import com.authkit.sdk.presentation.components.AuthHeader
import com.authkit.sdk.presentation.components.AuthPasswordField
import com.authkit.sdk.presentation.components.AuthPasswordStrengthIndicator
import com.authkit.sdk.presentation.components.AuthScreenContainer
import com.authkit.sdk.theme.LocalAuthTheme

@Composable
internal fun ResetPasswordScreenContent(
    modifier: Modifier = Modifier,
    config: ResetPasswordConfig,
    requestState: AuthRequestState,
    passwordRules: List<ValidationRule>,
    onResetPassword: (newPassword: String) -> Unit,
    onPasswordEdited: (() -> Unit)?
) {
    AuthScreenContainer(
        theme = config.theme,
        layout = config.layout,
        screenTestTag = AuthTestTags.RESET_PASSWORD_SCREEN,
        modifier = modifier
    ) {
        val theme = LocalAuthTheme.current
        val layout = config.layout
        val brandingSpacing = layout.brandingSpacing ?: theme.spacing.extraLarge
        val fieldSpacing = layout.fieldSpacing ?: theme.spacing.medium
        val buttonSpacing = layout.buttonSpacing ?: theme.spacing.large

        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val confirmFocus = remember { FocusRequester() }

        // Never persist passwords in rememberSaveable
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var isNewVisible by rememberSaveable { mutableStateOf(config.passwordField.initiallyVisible) }
        var isConfirmVisible by rememberSaveable { mutableStateOf(config.confirmPasswordField.initiallyVisible) }
        var hasAttemptedSubmit by rememberSaveable { mutableStateOf(false) }
        var passwordError by remember { mutableStateOf<String?>(null) }
        var confirmError by remember { mutableStateOf<String?>(null) }

        val handleSubmit: () -> Unit = {
            if (!requestState.isLoading) {
                hasAttemptedSubmit = true
                passwordError = Validator.validate(newPassword, passwordRules).errorMessage
                confirmError = if (config.showConfirmPassword) {
                    Validator.validate(
                        confirmPassword,
                        listOf(
                            ValidationRule.Required("Please confirm your password"),
                            ValidationRule.Matches("Passwords do not match") { newPassword }
                        )
                    ).errorMessage
                } else {
                    null
                }
                if (passwordError == null && confirmError == null) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onResetPassword(newPassword)
                }
            }
        }

        AuthHeader(
            branding = config.branding.copy(
                title = config.branding.title ?: stringResource(R.string.authkit_reset_title),
                subtitle = config.branding.subtitle ?: stringResource(R.string.authkit_reset_subtitle)
            )
        )

        Spacer(modifier = Modifier.height(brandingSpacing))

        AuthPasswordField(
            value = newPassword,
            onValueChange = {
                newPassword = it
                if (hasAttemptedSubmit || passwordError != null) {
                    passwordError = Validator.validate(it, passwordRules).errorMessage
                }
                onPasswordEdited?.invoke()
            },
            isPasswordVisible = isNewVisible,
            onTogglePasswordVisibility = { isNewVisible = !isNewVisible },
            config = config.passwordField.copy(
                fieldConfig = config.passwordField.fieldConfig.copy(
                    label = config.passwordField.fieldConfig.label
                        ?: stringResource(R.string.authkit_reset_new_password_label),
                    enabled = config.passwordField.fieldConfig.enabled && !requestState.isLoading
                )
            ),
            errorMessage = passwordError ?: requestState.passwordError,
            imeAction = if (config.showConfirmPassword) ImeAction.Next else ImeAction.Done,
            keyboardActions = KeyboardActions(
                onNext = { confirmFocus.requestFocus() },
                onDone = { handleSubmit() }
            )
        )

        if (config.passwordStrength.visible) {
            Spacer(modifier = Modifier.height(theme.spacing.small))
            AuthPasswordStrengthIndicator(
                password = newPassword,
                config = config.passwordStrength
            )
        }

        if (config.showConfirmPassword) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthPasswordField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    if (hasAttemptedSubmit || confirmError != null) {
                        confirmError = Validator.validate(
                            it,
                            listOf(
                                ValidationRule.Required("Please confirm your password"),
                                ValidationRule.Matches("Passwords do not match") { newPassword }
                            )
                        ).errorMessage
                    }
                    onPasswordEdited?.invoke()
                },
                isPasswordVisible = isConfirmVisible,
                onTogglePasswordVisibility = { isConfirmVisible = !isConfirmVisible },
                config = config.confirmPasswordField.copy(
                    fieldConfig = config.confirmPasswordField.fieldConfig.copy(
                        label = config.confirmPasswordField.fieldConfig.label
                            ?: stringResource(R.string.authkit_default_confirm_password_label),
                        placeholder = config.confirmPasswordField.fieldConfig.placeholder
                            ?: stringResource(R.string.authkit_default_confirm_password_placeholder),
                        enabled = config.confirmPasswordField.fieldConfig.enabled && !requestState.isLoading
                    )
                ),
                modifier = Modifier.focusRequester(confirmFocus),
                errorMessage = confirmError ?: requestState.confirmPasswordError,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { handleSubmit() })
            )
        }

        if (!requestState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthErrorMessage(message = requestState.errorMessage)
        }

        Spacer(modifier = Modifier.height(buttonSpacing))

        AuthButton(
            config = config.submitButton.copy(
                text = config.submitButton.text ?: stringResource(R.string.authkit_reset_button)
            ),
            onClick = handleSubmit,
            isLoading = requestState.isLoading
        )
    }
}
