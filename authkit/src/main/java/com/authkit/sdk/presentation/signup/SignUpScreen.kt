package com.authkit.sdk.presentation.signup

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.authkit.sdk.R
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData
import com.authkit.sdk.api.model.SocialProvider
import com.authkit.sdk.config.SignUpConfig
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.domain.validation.Validator
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.presentation.components.AuthActionText
import com.authkit.sdk.presentation.components.AuthButton
import com.authkit.sdk.presentation.components.AuthChannelSwitcher
import com.authkit.sdk.presentation.components.AuthErrorMessage
import com.authkit.sdk.presentation.components.AuthHeader
import com.authkit.sdk.presentation.components.AuthPasswordField
import com.authkit.sdk.presentation.components.AuthPasswordStrengthIndicator
import com.authkit.sdk.presentation.components.AuthPhoneField
import com.authkit.sdk.presentation.components.AuthScreenContainer
import com.authkit.sdk.presentation.components.AuthSocialSection
import com.authkit.sdk.presentation.components.AuthTermsCheckbox
import com.authkit.sdk.presentation.components.AuthTextField
import com.authkit.sdk.theme.LocalAuthTheme

@Composable
internal fun SignUpScreenContent(
    modifier: Modifier = Modifier,
    config: SignUpConfig,
    requestState: AuthRequestState,
    identifierRules: List<ValidationRule>?,
    passwordRules: List<ValidationRule>,
    onSignUp: (SignUpData) -> Unit,
    onSignInClick: (() -> Unit)?,
    onSocialLogin: ((SocialProvider) -> Unit)?,
    onTermsClick: (() -> Unit)?,
    onPrivacyClick: (() -> Unit)?,
    onFieldEdited: (() -> Unit)?
) {
    AuthScreenContainer(
        theme = config.theme,
        layout = config.layout,
        screenTestTag = AuthTestTags.SIGNUP_SCREEN,
        modifier = modifier
    ) {
        val theme = LocalAuthTheme.current
        val layout = config.layout
        val brandingSpacing = layout.brandingSpacing ?: theme.spacing.large
        val fieldSpacing = layout.fieldSpacing ?: theme.spacing.medium
        val buttonSpacing = layout.buttonSpacing ?: theme.spacing.large

        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val identifierFocus = remember { FocusRequester() }
        val passwordFocus = remember { FocusRequester() }
        val confirmPasswordFocus = remember { FocusRequester() }

        var fullName by rememberSaveable { mutableStateOf("") }
        var identifier by rememberSaveable { mutableStateOf("") }
        var selectedChannel by rememberSaveable {
            mutableStateOf(
                if (config.channel == IdentifierChannel.Phone) SelectedChannel.Phone else SelectedChannel.Email
            )
        }
        var selectedCountryIso by rememberSaveable { mutableStateOf(config.defaultCountryCode.isoCode) }
        val selectedCountry = remember(selectedCountryIso, config.countryCodes) {
            config.countryCodes.firstOrNull { it.isoCode == selectedCountryIso } ?: config.defaultCountryCode
        }

        // Never persist passwords in rememberSaveable
        var password by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var isPasswordVisible by rememberSaveable { mutableStateOf(config.passwordField.initiallyVisible) }
        var isConfirmVisible by rememberSaveable { mutableStateOf(config.confirmPasswordField.initiallyVisible) }
        var acceptedTerms by rememberSaveable { mutableStateOf(false) }

        var hasAttemptedSubmit by rememberSaveable { mutableStateOf(false) }
        var fullNameError by remember { mutableStateOf<String?>(null) }
        var identifierError by remember { mutableStateOf<String?>(null) }
        var passwordError by remember { mutableStateOf<String?>(null) }
        var confirmPasswordError by remember { mutableStateOf<String?>(null) }
        var termsError by remember { mutableStateOf<String?>(null) }

        val activeIdentifierRules = identifierRules ?: if (selectedChannel == SelectedChannel.Phone) {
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

        val defaultTermsError = config.terms.errorText ?: stringResource(R.string.authkit_terms_error)

        fun validateAll(): Boolean {
            fullNameError = if (config.showFullNameField) {
                Validator.validate(fullName, listOf(ValidationRule.Required("Full name is required"))).errorMessage
            } else {
                null
            }
            identifierError = Validator.validate(identifier, activeIdentifierRules).errorMessage
            passwordError = Validator.validate(password, passwordRules).errorMessage
            confirmPasswordError = if (config.showConfirmPassword) {
                Validator.validate(
                    confirmPassword,
                    listOf(
                        ValidationRule.Required("Please confirm your password"),
                        ValidationRule.Matches("Passwords do not match") { password }
                    )
                ).errorMessage
            } else {
                null
            }
            termsError = if (config.terms.visible && config.terms.required && !acceptedTerms) {
                defaultTermsError
            } else {
                null
            }
            return fullNameError == null &&
                identifierError == null &&
                passwordError == null &&
                confirmPasswordError == null &&
                termsError == null
        }

        val handleSubmit: () -> Unit = {
            if (!requestState.isLoading) {
                hasAttemptedSubmit = true
                if (validateAll()) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    val formattedIdentifier = if (selectedChannel == SelectedChannel.Phone) {
                        "${selectedCountry.dialCode}$identifier"
                    } else {
                        identifier.trim()
                    }
                    onSignUp(
                        SignUpData(
                            fullName = if (config.showFullNameField) fullName.trim() else null,
                            identifier = formattedIdentifier,
                            channel = selectedChannel,
                            countryCode = if (selectedChannel == SelectedChannel.Phone) selectedCountry else null,
                            password = password,
                            acceptedTerms = acceptedTerms
                        )
                    )
                }
            }
        }

        AuthHeader(
            branding = config.branding.copy(
                title = config.branding.title ?: stringResource(R.string.authkit_signup_title),
                subtitle = config.branding.subtitle ?: stringResource(R.string.authkit_signup_subtitle)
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
                    onFieldEdited?.invoke()
                },
                enabled = !requestState.isLoading
            )
            Spacer(modifier = Modifier.height(fieldSpacing))
        }

        if (config.showFullNameField) {
            AuthTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    if (hasAttemptedSubmit || fullNameError != null) {
                        fullNameError = Validator.validate(
                            it,
                            listOf(ValidationRule.Required("Full name is required"))
                        ).errorMessage
                    }
                    onFieldEdited?.invoke()
                },
                config = config.fullNameField.copy(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Words,
                    enabled = config.fullNameField.enabled && !requestState.isLoading
                ),
                defaultLabel = stringResource(R.string.authkit_default_full_name_label),
                defaultPlaceholder = stringResource(R.string.authkit_default_full_name_placeholder),
                errorMessage = fullNameError ?: requestState.fullNameError,
                imeAction = ImeAction.Next,
                keyboardActions = KeyboardActions(onNext = { identifierFocus.requestFocus() }),
                fieldTestTag = AuthTestTags.FULL_NAME_FIELD
            )
            Spacer(modifier = Modifier.height(fieldSpacing))
        }

        if (selectedChannel == SelectedChannel.Phone) {
            AuthPhoneField(
                phoneNumber = identifier,
                onPhoneNumberChange = {
                    identifier = it
                    if (hasAttemptedSubmit || identifierError != null) {
                        identifierError = Validator.validate(it, activeIdentifierRules).errorMessage
                    }
                    onFieldEdited?.invoke()
                },
                selectedCountry = selectedCountry,
                onCountrySelected = { selectedCountryIso = it.isoCode },
                config = config.identifierField.copy(enabled = config.identifierField.enabled && !requestState.isLoading),
                countryCodes = config.countryCodes,
                modifier = Modifier.focusRequester(identifierFocus),
                errorMessage = identifierError ?: requestState.identifierError,
                imeAction = ImeAction.Next,
                keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() })
            )
        } else {
            AuthTextField(
                value = identifier,
                onValueChange = {
                    identifier = it
                    if (hasAttemptedSubmit || identifierError != null) {
                        identifierError = Validator.validate(it, activeIdentifierRules).errorMessage
                    }
                    onFieldEdited?.invoke()
                },
                config = config.identifierField.copy(enabled = config.identifierField.enabled && !requestState.isLoading),
                modifier = Modifier.focusRequester(identifierFocus),
                errorMessage = identifierError ?: requestState.identifierError,
                imeAction = ImeAction.Next,
                keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() })
            )
        }

        Spacer(modifier = Modifier.height(fieldSpacing))

        AuthPasswordField(
            value = password,
            onValueChange = {
                password = it
                if (hasAttemptedSubmit || passwordError != null) {
                    passwordError = Validator.validate(it, passwordRules).errorMessage
                }
                if (hasAttemptedSubmit && config.showConfirmPassword) {
                    confirmPasswordError = Validator.validate(
                        confirmPassword,
                        listOf(
                            ValidationRule.Required("Please confirm your password"),
                            ValidationRule.Matches("Passwords do not match") { it }
                        )
                    ).errorMessage
                }
                onFieldEdited?.invoke()
            },
            isPasswordVisible = isPasswordVisible,
            onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
            config = config.passwordField.copy(
                fieldConfig = config.passwordField.fieldConfig.copy(
                    enabled = config.passwordField.fieldConfig.enabled && !requestState.isLoading
                )
            ),
            modifier = Modifier.focusRequester(passwordFocus),
            errorMessage = passwordError ?: requestState.passwordError,
            imeAction = if (config.showConfirmPassword) ImeAction.Next else ImeAction.Done,
            keyboardActions = KeyboardActions(
                onNext = { confirmPasswordFocus.requestFocus() },
                onDone = { handleSubmit() }
            )
        )

        if (config.passwordStrength.visible) {
            Spacer(modifier = Modifier.height(theme.spacing.small))
            AuthPasswordStrengthIndicator(
                password = password,
                config = config.passwordStrength
            )
        }

        if (config.showConfirmPassword) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthPasswordField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    if (hasAttemptedSubmit || confirmPasswordError != null) {
                        confirmPasswordError = Validator.validate(
                            it,
                            listOf(
                                ValidationRule.Required("Please confirm your password"),
                                ValidationRule.Matches("Passwords do not match") { password }
                            )
                        ).errorMessage
                    }
                    onFieldEdited?.invoke()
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
                modifier = Modifier.focusRequester(confirmPasswordFocus),
                errorMessage = confirmPasswordError ?: requestState.confirmPasswordError,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { handleSubmit() })
            )
        }

        if (config.terms.visible) {
            Spacer(modifier = Modifier.height(theme.spacing.small))
            AuthTermsCheckbox(
                checked = acceptedTerms,
                onCheckedChange = {
                    acceptedTerms = it
                    if (it) termsError = null
                    onFieldEdited?.invoke()
                },
                config = config.terms,
                enabled = !requestState.isLoading,
                errorMessage = termsError,
                onTermsClick = onTermsClick,
                onPrivacyClick = onPrivacyClick
            )
        }

        if (!requestState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthErrorMessage(message = requestState.errorMessage)
        }

        Spacer(modifier = Modifier.height(buttonSpacing))

        AuthButton(
            config = config.submitButton.copy(
                text = config.submitButton.text ?: stringResource(R.string.authkit_signup_button)
            ),
            onClick = handleSubmit,
            isLoading = requestState.isLoading
        )

        if (config.social.visible && onSocialLogin != null) {
            Spacer(modifier = Modifier.height(buttonSpacing))
            AuthSocialSection(
                config = config.social,
                onSocialClick = onSocialLogin,
                enabled = !requestState.isLoading
            )
        }

        if (config.signInAction.visible && onSignInClick != null) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthActionText(
                config = config.signInAction.copy(
                    alignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    enabled = config.signInAction.enabled && !requestState.isLoading
                ),
                defaultText = stringResource(R.string.authkit_signup_have_account),
                onClick = onSignInClick
            )
        }
    }
}
