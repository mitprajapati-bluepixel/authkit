package com.authkit.sdk.presentation.login

/**
 * Internal user interaction events dispatched to [LoginFormStateHolder].
 */
internal sealed interface LoginEvent {
    data class IdentifierChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data class IdentifierFocusChanged(val isFocused: Boolean) : LoginEvent
    data class PasswordFocusChanged(val isFocused: Boolean) : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
    data object ClearIdentifier : LoginEvent
}
