package com.authkit.sdk.config

import androidx.compose.ui.Alignment
import com.authkit.sdk.api.model.CountryCode
import com.authkit.sdk.api.model.DefaultCountryCodes
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.AuthTheme

/**
 * Top-level configuration for [com.authkit.sdk.api.AuthKit.LoginScreen].
 *
 * Configuration precedence:
 * 1. Individual component overrides (for example, [LoginButtonConfig.backgroundColor])
 * 2. Developer-provided [theme]
 * 3. SDK default values from [AuthDefaults]
 */
data class LoginConfig(
    val theme: AuthTheme? = null,
    val branding: LoginBranding = LoginBranding(),
    val channel: IdentifierChannel = IdentifierChannel.Email,
    val countryCodes: List<CountryCode> = DefaultCountryCodes.all,
    val defaultCountryCode: CountryCode = DefaultCountryCodes.US,
    val identifierField: TextFieldConfig = AuthDefaults.defaultIdentifierFieldConfig(),
    val passwordField: PasswordFieldConfig = PasswordFieldConfig(),
    val loginButton: LoginButtonConfig = LoginButtonConfig(),
    val forgotPasswordAction: ActionTextConfig = ActionTextConfig(
        visible = true,
        alignment = Alignment.End
    ),
    val signUpAction: ActionTextConfig = ActionTextConfig(
        visible = false,
        alignment = Alignment.CenterHorizontally
    ),
    val social: SocialAuthConfig = SocialAuthConfig(),
    val layout: LoginLayoutConfig = LoginLayoutConfig()
)
