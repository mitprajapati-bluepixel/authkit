package com.authkit.sdk.presentation.login

import androidx.compose.runtime.Immutable

/**
 * Internal immutable UI state for the login form.
 */
@Immutable
internal data class LoginFormState(
    val identifier: String = "",
    val password: String = "",
    val identifierError: String? = null,
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val identifierInteracted: Boolean = false,
    val passwordInteracted: Boolean = false,
    val hasAttemptedSubmit: Boolean = false,
    val isFormValid: Boolean = false
) {
    override fun toString(): String {
        return "LoginFormState(" +
            "identifier='$identifier', " +
            "password='***', " +
            "identifierError=$identifierError, " +
            "passwordError=$passwordError, " +
            "isPasswordVisible=$isPasswordVisible, " +
            "hasAttemptedSubmit=$hasAttemptedSubmit, " +
            "isFormValid=$isFormValid" +
            ")"
    }
}
