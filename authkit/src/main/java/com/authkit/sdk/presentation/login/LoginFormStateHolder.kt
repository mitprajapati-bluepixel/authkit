package com.authkit.sdk.presentation.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.domain.validation.ValidationMode
import com.authkit.sdk.domain.validation.Validator

/**
 * Lifecycle-safe, independently testable state holder for the login form.
 *
 * Each [com.authkit.sdk.api.AuthKit.LoginScreen] instance creates its own [LoginFormStateHolder]
 * so multiple login screens never share mutable state.
 */
internal class LoginFormStateHolder(
    initialIdentifier: String = "",
    initialPasswordVisible: Boolean = false,
    validationConfig: LoginValidationConfig = LoginValidationConfig()
) {
    private var validationConfig: LoginValidationConfig = validationConfig
    private var identifierWasFocused = false
    private var passwordWasFocused = false

    var state by mutableStateOf(
        LoginFormState(
            identifier = initialIdentifier,
            isPasswordVisible = initialPasswordVisible,
            isFormValid = computeIsFormValid(initialIdentifier, "")
        )
    )
        private set

    fun updateValidationConfig(newConfig: LoginValidationConfig) {
        if (this.validationConfig == newConfig) return
        this.validationConfig = newConfig
        val idError = if (state.identifierError != null || state.hasAttemptedSubmit) {
            Validator.validate(state.identifier, newConfig.identifierRules).errorMessage
        } else {
            null
        }
        val pwError = if (state.passwordError != null || state.hasAttemptedSubmit) {
            Validator.validate(state.password, newConfig.passwordRules).errorMessage
        } else {
            null
        }
        state = state.copy(
            identifierError = idError,
            passwordError = pwError,
            isFormValid = computeIsFormValid(state.identifier, state.password)
        )
    }

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.IdentifierChanged -> handleIdentifierChanged(event.value)
            is LoginEvent.PasswordChanged -> handlePasswordChanged(event.value)
            is LoginEvent.IdentifierFocusChanged -> handleIdentifierFocusChanged(event.isFocused)
            is LoginEvent.PasswordFocusChanged -> handlePasswordFocusChanged(event.isFocused)
            LoginEvent.TogglePasswordVisibility -> {
                state = state.copy(isPasswordVisible = !state.isPasswordVisible)
            }
            LoginEvent.ClearIdentifier -> handleIdentifierChanged("")
        }
    }

    /**
     * Validates both fields and returns [LoginCredentials] if valid, or `null` if invalid
     * or if [isLoading] is `true`.
     */
    fun submit(isLoading: Boolean): LoginCredentials? {
        if (isLoading) return null

        val identifierResult = Validator.validate(state.identifier, validationConfig.identifierRules)
        val passwordResult = Validator.validate(state.password, validationConfig.passwordRules)

        val idError = identifierResult.errorMessage
        val pwError = passwordResult.errorMessage
        val valid = idError == null && pwError == null

        state = state.copy(
            identifierError = idError,
            passwordError = pwError,
            identifierInteracted = true,
            passwordInteracted = true,
            hasAttemptedSubmit = true,
            isFormValid = valid
        )

        return if (valid) {
            LoginCredentials(
                identifier = state.identifier,
                password = state.password
            )
        } else {
            null
        }
    }

    private fun handleIdentifierChanged(newValue: String) {
        val shouldValidate = when (validationConfig.validationMode) {
            ValidationMode.OnChange -> true
            ValidationMode.OnFocusLost -> state.identifierError != null || state.hasAttemptedSubmit
            ValidationMode.OnSubmit -> state.hasAttemptedSubmit || state.identifierError != null
        }

        val error = if (shouldValidate) {
            Validator.validate(newValue, validationConfig.identifierRules).errorMessage
        } else {
            null
        }

        state = state.copy(
            identifier = newValue,
            identifierError = error,
            identifierInteracted = true,
            isFormValid = computeIsFormValid(newValue, state.password)
        )
    }

    private fun handlePasswordChanged(newValue: String) {
        // Never trim or alter the password value.
        val shouldValidate = when (validationConfig.validationMode) {
            ValidationMode.OnChange -> true
            ValidationMode.OnFocusLost -> state.passwordError != null || state.hasAttemptedSubmit
            ValidationMode.OnSubmit -> state.hasAttemptedSubmit || state.passwordError != null
        }

        val error = if (shouldValidate) {
            Validator.validate(newValue, validationConfig.passwordRules).errorMessage
        } else {
            null
        }

        state = state.copy(
            password = newValue,
            passwordError = error,
            passwordInteracted = true,
            isFormValid = computeIsFormValid(state.identifier, newValue)
        )
    }

    private fun handleIdentifierFocusChanged(isFocused: Boolean) {
        if (isFocused) {
            identifierWasFocused = true
        } else if (identifierWasFocused) {
            identifierWasFocused = false
            if (validationConfig.validationMode == ValidationMode.OnFocusLost) {
                val error = Validator.validate(state.identifier, validationConfig.identifierRules).errorMessage
                state = state.copy(
                    identifierError = error,
                    identifierInteracted = true
                )
            }
        }
    }

    private fun handlePasswordFocusChanged(isFocused: Boolean) {
        if (isFocused) {
            passwordWasFocused = true
        } else if (passwordWasFocused) {
            passwordWasFocused = false
            if (validationConfig.validationMode == ValidationMode.OnFocusLost) {
                val error = Validator.validate(state.password, validationConfig.passwordRules).errorMessage
                state = state.copy(
                    passwordError = error,
                    passwordInteracted = true
                )
            }
        }
    }

    private fun computeIsFormValid(identifier: String, password: String): Boolean {
        val idValid = Validator.validate(identifier, validationConfig.identifierRules).isValid
        val pwValid = Validator.validate(password, validationConfig.passwordRules).isValid
        return idValid && pwValid
    }
}
