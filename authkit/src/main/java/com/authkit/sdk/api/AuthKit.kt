package com.authkit.sdk.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.presentation.login.LoginScreenContent

/**
 * Public entry point for the AuthKit SDK.
 *
 * AuthKit is stateless with respect to networking and session management: it manages internal
 * form state, validation, theming, and UI rendering, and delegates actual authentication and
 * navigation to the host application via callbacks.
 */
object AuthKit {

    /**
     * Renders a customizable login screen.
     *
     * Minimal usage:
     * ```kotlin
     * AuthKit.LoginScreen(
     *     onLogin = { credentials -> viewModel.login(credentials) },
     *     onForgotPassword = { navController.navigate("forgot-password") }
     * )
     * ```
     *
     * @param modifier Optional [Modifier] applied to the root container.
     * @param config Visual, branding, field, button, action, and layout configuration.
     * @param validation Validation rules and mode for identifier and password fields.
     * @param requestState External authentication request state owned by the host application.
     * @param initialIdentifier Optional pre-filled identifier value (for example, email or username).
     * @param onLogin Invoked only when client-side validation succeeds and the user submits the form.
     * @param onForgotPassword Optional callback for the forgot-password action. Hidden if `null`.
     * @param onSignUp Optional callback for the registration action. Hidden if `null` or disabled in config.
     * @param onIdentifierChange Optional callback invoked when the identifier text changes; useful for
     * clearing stale external errors in [requestState].
     * @param onPasswordChange Optional callback invoked when the password text changes; useful for
     * clearing stale external errors in [requestState].
     * @param headerContent Optional composable slot replacing the default [com.authkit.sdk.presentation.components.AuthHeader].
     * @param beforeButtonContent Optional composable slot rendered between the form fields and the login button.
     * @param footerContent Optional composable slot rendered at the bottom of the login form.
     */
    @Composable
    fun LoginScreen(
        modifier: Modifier = Modifier,
        config: LoginConfig = LoginConfig(),
        validation: LoginValidationConfig = LoginValidationConfig(),
        requestState: LoginRequestState = LoginRequestState(),
        initialIdentifier: String = "",
        onLogin: (LoginCredentials) -> Unit,
        onForgotPassword: (() -> Unit)? = null,
        onSignUp: (() -> Unit)? = null,
        onIdentifierChange: ((String) -> Unit)? = null,
        onPasswordChange: ((String) -> Unit)? = null,
        headerContent: (@Composable () -> Unit)? = null,
        beforeButtonContent: (@Composable () -> Unit)? = null,
        footerContent: (@Composable () -> Unit)? = null
    ) {
        LoginScreenContent(
            modifier = modifier,
            config = config,
            validation = validation,
            requestState = requestState,
            initialIdentifier = initialIdentifier,
            onLogin = onLogin,
            onForgotPassword = onForgotPassword,
            onSignUp = onSignUp,
            onIdentifierChange = onIdentifierChange,
            onPasswordChange = onPasswordChange,
            headerContent = headerContent,
            beforeButtonContent = beforeButtonContent,
            footerContent = footerContent
        )
    }
}
