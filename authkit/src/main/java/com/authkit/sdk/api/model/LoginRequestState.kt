package com.authkit.sdk.api.model

/**
 * Represents the external authentication request state owned by the host application.
 *
 * AuthKit observes this state without mutating it. When [isLoading] is `true`, the login
 * button displays a loading indicator and duplicate submissions are prevented.
 *
 * Precedence between local validation errors and external server errors:
 * - Local validation errors take precedence while a field is invalid locally.
 * - Once local validation passes, [identifierError] and [passwordError] are displayed on
 *   their respective fields.
 * - [errorMessage] is displayed as a general authentication error banner above the login button.
 *
 * @property isLoading Whether an authentication request is currently in flight.
 * @property errorMessage Optional general authentication error message from the host app.
 * @property identifierError Optional field-level error message for the identifier field.
 * @property passwordError Optional field-level error message for the password field.
 */
data class LoginRequestState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val identifierError: String? = null,
    val passwordError: String? = null
)
