package com.authkit.demo.data

import kotlinx.coroutines.delay

/**
 * Result of a simulated authentication request in the demo application.
 */
sealed interface FakeAuthResult {
    data class Success(val userDisplayName: String) : FakeAuthResult
    data class Failure(
        val generalError: String? = null,
        val identifierError: String? = null,
        val passwordError: String? = null
    ) : FakeAuthResult
}

/**
 * Simulated authentication repository used strictly by the demo application.
 */
class FakeAuthRepository {

    companion object {
        const val DEMO_EMAIL = "demo@authkit.dev"
        const val DEMO_PASSWORD = "Demo@123"
        const val LOCKED_EMAIL = "locked@authkit.dev"
        const val DEMO_OTP = "123456"
    }

    suspend fun login(identifier: String, password: String): FakeAuthResult {
        delay(1500L)

        val normalizedIdentifier = identifier.trim()
        return when {
            normalizedIdentifier.equals(LOCKED_EMAIL, ignoreCase = true) -> {
                FakeAuthResult.Failure(
                    identifierError = "This account is temporarily locked. Contact support."
                )
            }
            normalizedIdentifier.equals(DEMO_EMAIL, ignoreCase = true) && password == DEMO_PASSWORD -> {
                FakeAuthResult.Success(userDisplayName = normalizedIdentifier)
            }
            normalizedIdentifier.equals(DEMO_EMAIL, ignoreCase = true) -> {
                FakeAuthResult.Failure(
                    passwordError = "Incorrect password for $DEMO_EMAIL."
                )
            }
            else -> {
                FakeAuthResult.Failure(
                    generalError = "Invalid credentials. Use $DEMO_EMAIL / $DEMO_PASSWORD to sign in."
                )
            }
        }
    }
}
