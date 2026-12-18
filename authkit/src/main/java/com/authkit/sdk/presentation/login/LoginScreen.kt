package com.authkit.sdk.presentation.login

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.authkit.sdk.R
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SocialProvider
import com.authkit.sdk.config.ButtonEnablementMode
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.presentation.components.AuthActionText
import com.authkit.sdk.presentation.components.AuthButton
import com.authkit.sdk.presentation.components.AuthChannelSwitcher
import com.authkit.sdk.presentation.components.AuthErrorMessage
import com.authkit.sdk.presentation.components.AuthHeader
import com.authkit.sdk.presentation.components.AuthPasswordField
import com.authkit.sdk.presentation.components.AuthPhoneField
import com.authkit.sdk.presentation.components.AuthSocialSection
import com.authkit.sdk.presentation.components.AuthTextField
import com.authkit.sdk.theme.AuthThemeProvider
import com.authkit.sdk.theme.LocalAuthTheme

@Composable
internal fun LoginScreenContent(
    modifier: Modifier = Modifier,
    config: LoginConfig,
    validation: LoginValidationConfig,
    requestState: LoginRequestState,
    initialIdentifier: String,
    onLogin: (LoginCredentials) -> Unit,
    onForgotPassword: (() -> Unit)?,
    onSignUp: (() -> Unit)?,
    onSocialLogin: ((SocialProvider) -> Unit)? = null,
    onIdentifierChange: ((String) -> Unit)?,
    onPasswordChange: ((String) -> Unit)?,
    headerContent: (@Composable () -> Unit)?,
    beforeButtonContent: (@Composable () -> Unit)?,
    footerContent: (@Composable () -> Unit)?
) {
    AuthThemeProvider(theme = config.theme) {
        val theme = LocalAuthTheme.current
        val layout = config.layout
        val layoutDirection = LocalLayoutDirection.current

        // Only non-sensitive state is preserved via rememberSaveable; passwords are never persisted.
        var savedIdentifier by rememberSaveable { mutableStateOf(initialIdentifier) }
        var savedPasswordVisible by rememberSaveable {
            mutableStateOf(config.passwordField.initiallyVisible)
        }
        var selectedChannel by rememberSaveable {
            mutableStateOf(
                if (config.channel == IdentifierChannel.Phone) SelectedChannel.Phone else SelectedChannel.Email
            )
        }
        var selectedCountryIso by rememberSaveable { mutableStateOf(config.defaultCountryCode.isoCode) }
        val selectedCountry = remember(selectedCountryIso, config.countryCodes) {
            config.countryCodes.firstOrNull { it.isoCode == selectedCountryIso } ?: config.defaultCountryCode
        }

        val effectiveValidation = remember(validation, selectedChannel, config.channel) {
            if (config.channel != IdentifierChannel.Email && selectedChannel == SelectedChannel.Phone) {
                validation.copy(
                    identifierRules = listOf(
                        ValidationRule.Required("Phone number is required"),
                        ValidationRule.PhoneNumber("Enter a valid phone number")
                    )
                )
            } else {
                validation
            }
        }

        val stateHolder = remember {
            LoginFormStateHolder(
                initialIdentifier = savedIdentifier,
                initialPasswordVisible = savedPasswordVisible,
                validationConfig = effectiveValidation
            )
        }

        LaunchedEffect(effectiveValidation) {
            stateHolder.updateValidationConfig(effectiveValidation)
        }

        val formState = stateHolder.state
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val identifierFocusRequester = remember { FocusRequester() }
        val passwordFocusRequester = remember { FocusRequester() }

        val handleSubmit: () -> Unit = {
            if (!requestState.isLoading) {
                val credentials = stateHolder.submit(isLoading = requestState.isLoading)
                if (credentials != null) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    val finalCredentials = if (selectedChannel == SelectedChannel.Phone) {
                        credentials.copy(identifier = "${selectedCountry.dialCode}${credentials.identifier}")
                    } else {
                        credentials
                    }
                    onLogin(finalCredentials)
                } else {
                    when {
                        stateHolder.state.identifierError != null -> identifierFocusRequester.requestFocus()
                        stateHolder.state.passwordError != null -> passwordFocusRequester.requestFocus()
                    }
                }
            }
        }

        val resolvedPadding = if (layout.horizontalPadding != null) {
            PaddingValues(
                start = layout.horizontalPadding,
                end = layout.horizontalPadding,
                top = layout.contentPadding.calculateTopPadding(),
                bottom = layout.contentPadding.calculateBottomPadding()
            )
        } else {
            PaddingValues(
                start = layout.contentPadding.calculateStartPadding(layoutDirection),
                end = layout.contentPadding.calculateEndPadding(layoutDirection),
                top = layout.contentPadding.calculateTopPadding(),
                bottom = layout.contentPadding.calculateBottomPadding()
            )
        }

        val brandingSpacing = layout.brandingSpacing ?: theme.spacing.extraLarge
        val fieldSpacing = layout.fieldSpacing ?: theme.spacing.medium
        val buttonSpacing = layout.buttonSpacing ?: theme.spacing.large
        val verticalSpacing = layout.verticalSpacing ?: theme.spacing.medium

        // Local validation errors take precedence over external errors; once local validation
        // passes, external field errors from the host application are displayed.
        val resolvedIdentifierError = formState.identifierError ?: requestState.identifierError
        val resolvedPasswordError = formState.passwordError ?: requestState.passwordError

        val isButtonEnabled = when (config.loginButton.enablementMode) {
            ButtonEnablementMode.AlwaysEnabledValidateOnSubmit -> true
            ButtonEnablementMode.DisabledUntilValid -> formState.isFormValid
        }

        Surface(
            color = theme.colors.background,
            modifier = modifier
                .fillMaxSize()
                .testTag(AuthTestTags.LOGIN_SCREEN)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (layout.handleKeyboardInsets) Modifier.imePadding() else Modifier)
                    .then(if (layout.scrollEnabled) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(resolvedPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = layout.maxContentWidth)
                        .fillMaxWidth(),
                    horizontalAlignment = layout.horizontalAlignment,
                    verticalArrangement = layout.verticalArrangement
                ) {
                    if (headerContent != null) {
                        headerContent()
                    } else {
                        AuthHeader(branding = config.branding)
                    }

                    Spacer(modifier = Modifier.height(brandingSpacing))

                    if (config.channel == IdentifierChannel.EmailOrPhone) {
                        AuthChannelSwitcher(
                            selectedChannel = selectedChannel,
                            onChannelSelected = { channel ->
                                selectedChannel = channel
                                savedIdentifier = ""
                                stateHolder.onEvent(LoginEvent.ClearIdentifier)
                                onIdentifierChange?.invoke("")
                            },
                            enabled = !requestState.isLoading
                        )
                        Spacer(modifier = Modifier.height(fieldSpacing))
                    }

                    if (selectedChannel == SelectedChannel.Phone) {
                        AuthPhoneField(
                            phoneNumber = formState.identifier,
                            onPhoneNumberChange = { newValue ->
                                savedIdentifier = newValue
                                stateHolder.onEvent(LoginEvent.IdentifierChanged(newValue))
                                onIdentifierChange?.invoke(newValue)
                            },
                            selectedCountry = selectedCountry,
                            onCountrySelected = { selectedCountryIso = it.isoCode },
                            config = config.identifierField.copy(
                                enabled = config.identifierField.enabled && !requestState.isLoading
                            ),
                            countryCodes = config.countryCodes,
                            modifier = Modifier.focusRequester(identifierFocusRequester),
                            errorMessage = resolvedIdentifierError,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { passwordFocusRequester.requestFocus() }
                            ),
                            onFocusChanged = { isFocused ->
                                stateHolder.onEvent(LoginEvent.IdentifierFocusChanged(isFocused))
                            }
                        )
                    } else {
                        AuthTextField(
                            value = formState.identifier,
                            onValueChange = { newValue ->
                                savedIdentifier = newValue
                                stateHolder.onEvent(LoginEvent.IdentifierChanged(newValue))
                                onIdentifierChange?.invoke(newValue)
                            },
                            config = config.identifierField.copy(
                                enabled = config.identifierField.enabled && !requestState.isLoading
                            ),
                            modifier = Modifier.focusRequester(identifierFocusRequester),
                            errorMessage = resolvedIdentifierError,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { passwordFocusRequester.requestFocus() }
                            ),
                            onFocusChanged = { isFocused ->
                                stateHolder.onEvent(LoginEvent.IdentifierFocusChanged(isFocused))
                            },
                            onClearClick = {
                                savedIdentifier = ""
                                stateHolder.onEvent(LoginEvent.ClearIdentifier)
                                onIdentifierChange?.invoke("")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(fieldSpacing))

                    AuthPasswordField(
                        value = formState.password,
                        onValueChange = { newValue ->
                            stateHolder.onEvent(LoginEvent.PasswordChanged(newValue))
                            onPasswordChange?.invoke(newValue)
                        },
                        isPasswordVisible = formState.isPasswordVisible,
                        onTogglePasswordVisibility = {
                            stateHolder.onEvent(LoginEvent.TogglePasswordVisibility)
                            savedPasswordVisible = stateHolder.state.isPasswordVisible
                        },
                        config = config.passwordField.copy(
                            fieldConfig = config.passwordField.fieldConfig.copy(
                                enabled = config.passwordField.fieldConfig.enabled && !requestState.isLoading
                            )
                        ),
                        modifier = Modifier.focusRequester(passwordFocusRequester),
                        errorMessage = resolvedPasswordError,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onDone = { handleSubmit() }
                        ),
                        onFocusChanged = { isFocused ->
                            stateHolder.onEvent(LoginEvent.PasswordFocusChanged(isFocused))
                        }
                    )

                    if (config.forgotPasswordAction.visible && onForgotPassword != null) {
                        Spacer(modifier = Modifier.height(theme.spacing.small))
                        AuthActionText(
                            config = config.forgotPasswordAction.copy(
                                enabled = config.forgotPasswordAction.enabled && !requestState.isLoading
                            ),
                            defaultText = stringResource(R.string.authkit_default_forgot_password),
                            onClick = onForgotPassword,
                            testTag = AuthTestTags.FORGOT_PASSWORD_ACTION
                        )
                    }

                    if (beforeButtonContent != null) {
                        Spacer(modifier = Modifier.height(verticalSpacing))
                        beforeButtonContent()
                    }

                    if (!requestState.errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(verticalSpacing))
                        AuthErrorMessage(message = requestState.errorMessage)
                    }

                    Spacer(modifier = Modifier.height(buttonSpacing))

                    AuthButton(
                        config = config.loginButton,
                        onClick = handleSubmit,
                        enabled = isButtonEnabled,
                        isLoading = requestState.isLoading
                    )

                    if (config.social.visible && onSocialLogin != null) {
                        Spacer(modifier = Modifier.height(verticalSpacing))
                        AuthSocialSection(
                            config = config.social,
                            onSocialClick = onSocialLogin,
                            enabled = !requestState.isLoading
                        )
                    }

                    if (config.signUpAction.visible && onSignUp != null) {
                        Spacer(modifier = Modifier.height(verticalSpacing))
                        AuthActionText(
                            config = config.signUpAction.copy(
                                enabled = config.signUpAction.enabled && !requestState.isLoading
                            ),
                            defaultText = stringResource(R.string.authkit_default_sign_up),
                            onClick = onSignUp,
                            testTag = AuthTestTags.SIGN_UP_ACTION
                        )
                    }

                    if (footerContent != null) {
                        Spacer(modifier = Modifier.height(verticalSpacing))
                        footerContent()
                    }
                }
            }
        }
    }
}
