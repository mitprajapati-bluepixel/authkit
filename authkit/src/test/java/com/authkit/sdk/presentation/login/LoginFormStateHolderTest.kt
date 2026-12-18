package com.authkit.sdk.presentation.login

import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.domain.validation.ValidationMode
import com.authkit.sdk.domain.validation.ValidationRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginFormStateHolderTest {

    @Test
    fun `field updates update state without showing errors in OnSubmit mode`() {
        val holder = LoginFormStateHolder()
        holder.onEvent(LoginEvent.IdentifierChanged("invalid"))
        holder.onEvent(LoginEvent.PasswordChanged("secret"))

        assertEquals("invalid", holder.state.identifier)
        assertEquals("secret", holder.state.password)
        assertNull(holder.state.identifierError)
        assertNull(holder.state.passwordError)
    }

    @Test
    fun `invalid submission sets errors and returns null`() {
        val holder = LoginFormStateHolder()
        holder.onEvent(LoginEvent.IdentifierChanged("bad-email"))

        val credentials = holder.submit(isLoading = false)

        assertNull(credentials)
        assertTrue(holder.state.hasAttemptedSubmit)
        assertNotNull(holder.state.identifierError)
        assertNotNull(holder.state.passwordError)
    }

    @Test
    fun `valid submission returns credentials without trimming password`() {
        val holder = LoginFormStateHolder()
        holder.onEvent(LoginEvent.IdentifierChanged("user@example.com"))
        holder.onEvent(LoginEvent.PasswordChanged("  secret  "))

        val credentials = holder.submit(isLoading = false)

        assertEquals(LoginCredentials("user@example.com", "  secret  "), credentials)
        assertNull(holder.state.identifierError)
        assertNull(holder.state.passwordError)
        assertTrue(holder.state.isFormValid)
    }

    @Test
    fun `erroneous fields clear errors as user fixes them after failed submit`() {
        val holder = LoginFormStateHolder()
        assertNull(holder.submit(isLoading = false))
        assertNotNull(holder.state.identifierError)
        assertNotNull(holder.state.passwordError)

        holder.onEvent(LoginEvent.IdentifierChanged("user@example.com"))
        assertNull(holder.state.identifierError)
        assertNotNull(holder.state.passwordError)

        holder.onEvent(LoginEvent.PasswordChanged("Password123"))
        assertNull(holder.state.passwordError)
        assertTrue(holder.state.isFormValid)
    }

    @Test
    fun `password visibility toggles cleanly`() {
        val holder = LoginFormStateHolder(initialPasswordVisible = false)
        assertFalse(holder.state.isPasswordVisible)

        holder.onEvent(LoginEvent.TogglePasswordVisibility)
        assertTrue(holder.state.isPasswordVisible)

        holder.onEvent(LoginEvent.TogglePasswordVisibility)
        assertFalse(holder.state.isPasswordVisible)
    }

    @Test
    fun `multiple state holder instances are completely independent`() {
        val first = LoginFormStateHolder(initialIdentifier = "first@example.com")
        val second = LoginFormStateHolder(initialIdentifier = "second@example.com")

        first.onEvent(LoginEvent.PasswordChanged("pass1"))
        assertEquals("", second.state.password)
        assertEquals("second@example.com", second.state.identifier)
    }

    @Test
    fun `loading state prevents submission`() {
        val holder = LoginFormStateHolder()
        holder.onEvent(LoginEvent.IdentifierChanged("user@example.com"))
        holder.onEvent(LoginEvent.PasswordChanged("secret"))

        val result = holder.submit(isLoading = true)
        assertNull(result)
    }

    @Test
    fun `OnChange mode validates immediately on edit`() {
        val holder = LoginFormStateHolder(
            validationConfig = LoginValidationConfig(
                identifierRules = listOf(ValidationRule.Required("Required")),
                passwordRules = listOf(ValidationRule.MinLength(6, "Min 6")),
                validationMode = ValidationMode.OnChange
            )
        )

        holder.onEvent(LoginEvent.PasswordChanged("123"))
        assertEquals("Min 6", holder.state.passwordError)

        holder.onEvent(LoginEvent.PasswordChanged("123456"))
        assertNull(holder.state.passwordError)
    }

    @Test
    fun `OnFocusLost mode validates only when focus is lost`() {
        val holder = LoginFormStateHolder(
            validationConfig = LoginValidationConfig(
                validationMode = ValidationMode.OnFocusLost
            )
        )

        holder.onEvent(LoginEvent.IdentifierFocusChanged(true))
        holder.onEvent(LoginEvent.IdentifierChanged("bad"))
        assertNull(holder.state.identifierError)

        holder.onEvent(LoginEvent.IdentifierFocusChanged(false))
        assertNotNull(holder.state.identifierError)
    }

    @Test
    fun `toString redacts password in LoginCredentials and LoginFormState`() {
        val credentials = LoginCredentials("user@example.com", "SuperSecret123!")
        assertFalse(credentials.toString().contains("SuperSecret123!"))

        val holder = LoginFormStateHolder()
        holder.onEvent(LoginEvent.PasswordChanged("SuperSecret123!"))
        assertFalse(holder.state.toString().contains("SuperSecret123!"))
    }
}
