package com.authkit.sdk.api.model

/**
 * Credentials submitted by the user upon valid form submission.
 *
 * **Important:** Receiving [LoginCredentials] in the `onLogin` callback only indicates that
 * client-side form validation passed. Actual authentication, token handling, and session
 * management remain the responsibility of the host application.
 *
 * @property identifier The user identifier (for example, email, username, or phone number).
 * @property password The raw password entered by the user. Never logged or persisted by AuthKit.
 */
data class LoginCredentials(
    val identifier: String,
    val password: String
) {
    /**
     * Redacts [password] to prevent accidental exposure in logs or crash reports.
     */
    override fun toString(): String {
        return "LoginCredentials(identifier='$identifier', password='***')"
    }
}
