package com.authkit.sdk.domain.validation

/**
 * Result of evaluating a value against one or more [ValidationRule]s.
 */
sealed interface ValidationResult {
    /** Indicates that all validation rules passed. */
    data object Valid : ValidationResult

    /** Indicates that validation failed with [message]. */
    data class Invalid(val message: String) : ValidationResult

    val isValid: Boolean
        get() = this is Valid

    val errorMessage: String?
        get() = (this as? Invalid)?.message
}
