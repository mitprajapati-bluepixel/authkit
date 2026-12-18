package com.authkit.sdk.presentation.forgot

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.authkit.sdk.R
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.api.model.ForgotPasswordMode
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.config.ForgotPasswordConfig
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.domain.validation.Validator
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.presentation.components.AuthActionText
import com.authkit.sdk.presentation.components.AuthButton
import com.authkit.sdk.presentation.components.AuthChannelSwitcher
import com.authkit.sdk.presentation.components.AuthErrorMessage
import com.authkit.sdk.presentation.components.AuthHeader
import com.authkit.sdk.presentation.components.AuthPhoneField
import com.authkit.sdk.presentation.components.AuthScreenContainer
import com.authkit.sdk.presentation.components.AuthTextField
import com.authkit.sdk.theme.LocalAuthTheme

@Composable
internal fun ForgotPasswordScreenContent(
    modifier: Modifier = Modifier,
    config: ForgotPasswordConfig,
    requestState: AuthRequestState,
    initialIdentifier: String,
    identifierRules: List<ValidationRule>?,
    onSubmit: (identifier: String, channel: SelectedChannel) -> Unit,
    onBackToLogin: (() -> Unit)?,
    onIdentifierEdited: (() -> Unit)?
) {
    AuthScreenContainer(
        theme = config.theme,
        layout = config.layout,
        screenTestTag = AuthTestTags.FORGOT_PASSWORD_SCREEN,
        modifier = modifier
    ) {
        val theme = LocalAuthTheme.current
        val layout = config.layout
        val brandingSpacing = layout.brandingSpacing ?: theme.spacing.extraLarge
        val fieldSpacing = layout.fieldSpacing ?: theme.spacing.medium
        val buttonSpacing = layout.buttonSpacing ?: theme.spacing.large

        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current

        var identifier by rememberSaveable { mutableStateOf(initialIdentifier) }
        var selectedChannel by rememberSaveable {
            mutableStateOf(
                if (config.channel == IdentifierChannel.Phone) SelectedChannel.Phone else SelectedChannel.Email
            )
        }
        var selectedCountryIso by rememberSaveable { mutableStateOf(config.defaultCountryCode.isoCode) }
        val selectedCountry = remember(selectedCountryIso, config.countryCodes) {
            config.countryCodes.firstOrNull { it.isoCode == selectedCountryIso } ?: config.defaultCountryCode
        }
        var hasAttemptedSubmit by rememberSaveable { mutableStateOf(false) }
        var identifierError by remember { mutableStateOf<String?>(null) }

        val activeRules = identifierRules ?: if (selectedChannel == SelectedChannel.Phone) {
            listOf(
                ValidationRule.Required("Phone number is required"),
                ValidationRule.PhoneNumber("Enter a valid phone number")
            )
        } else {
            listOf(
                ValidationRule.Required("Email is required"),
                ValidationRule.Email("Enter a valid email address")
            )
        }

        val handleSubmit: () -> Unit = {
            if (!requestState.isLoading) {
                hasAttemptedSubmit = true
                val err = Validator.validate(identifier, activeRules).errorMessage
                identifierError = err
                if (err == null) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    val formatted = if (selectedChannel == SelectedChannel.Phone) {
                        "${selectedCountry.dialCode}$identifier"
                    } else {
                        identifier.trim()
                    }
                    onSubmit(formatted, selectedChannel)
                }
            }
        }

        val defaultSubtitle = if (config.mode == ForgotPasswordMode.OtpThenReset) {
            stringResource(R.string.authkit_forgot_subtitle_otp)
        } else {
            stringResource(R.string.authkit_forgot_subtitle_link)
        }
        val defaultButtonText = if (config.mode == ForgotPasswordMode.OtpThenReset) {
            stringResource(R.string.authkit_forgot_button_otp)
        } else {
            stringResource(R.string.authkit_forgot_button_link)
        }

        AuthHeader(
            branding = config.branding.copy(
                title = config.branding.title ?: stringResource(R.string.authkit_forgot_title),
                subtitle = config.branding.subtitle ?: defaultSubtitle
            )
        )

        Spacer(modifier = Modifier.height(brandingSpacing))

        if (config.channel == IdentifierChannel.EmailOrPhone) {
            AuthChannelSwitcher(
                selectedChannel = selectedChannel,
                onChannelSelected = { channel ->
                    selectedChannel = channel
                    identifier = ""
                    identifierError = null
                    onIdentifierEdited?.invoke()
                },
                enabled = !requestState.isLoading
            )
            Spacer(modifier = Modifier.height(fieldSpacing))
        }

        if (selectedChannel == SelectedChannel.Phone) {
            AuthPhoneField(
                phoneNumber = identifier,
                onPhoneNumberChange = {
                    identifier = it
                    if (hasAttemptedSubmit || identifierError != null) {
                        identifierError = Validator.validate(it, activeRules).errorMessage
                    }
                    onIdentifierEdited?.invoke()
                },
                selectedCountry = selectedCountry,
                onCountrySelected = { selectedCountryIso = it.isoCode },
                config = config.identifierField.copy(enabled = config.identifierField.enabled && !requestState.isLoading),
                countryCodes = config.countryCodes,
                errorMessage = identifierError ?: requestState.identifierError,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { handleSubmit() })
            )
        } else {
            AuthTextField(
                value = identifier,
                onValueChange = {
                    identifier = it
                    if (hasAttemptedSubmit || identifierError != null) {
                        identifierError = Validator.validate(it, activeRules).errorMessage
                    }
                    onIdentifierEdited?.invoke()
                },
                config = config.identifierField.copy(enabled = config.identifierField.enabled && !requestState.isLoading),
                errorMessage = identifierError ?: requestState.identifierError,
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
                text = config.submitButton.text ?: defaultButtonText
            ),
            onClick = handleSubmit,
            isLoading = requestState.isLoading
        )

        if (config.backToLoginAction.visible && onBackToLogin != null) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthActionText(
                config = config.backToLoginAction.copy(
                    alignment = Alignment.CenterHorizontally,
                    enabled = config.backToLoginAction.enabled && !requestState.isLoading
                ),
                defaultText = stringResource(R.string.authkit_back_to_login),
                onClick = onBackToLogin
            )
        }
    }
}
