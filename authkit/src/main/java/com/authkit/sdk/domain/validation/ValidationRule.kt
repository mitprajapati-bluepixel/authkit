package com.authkit.sdk.domain.validation

/**
 * Synchronous, lightweight validation rule evaluated against a text input value.
 *
 * Every rule carries a customizable [message] returned when validation fails.
 */
sealed interface ValidationRule {
    val message: String

    /** Requires the value to contain at least one non-whitespace character. */
    data class Required(
        override val message: String = "This field is required"
    ) : ValidationRule

    /**
     * Validates that the value matches a standard email format.
     *
     * Note: Uses a practical pattern check and does not perform full RFC 5322 parsing
     * or verify domain/MX existence.
     */
    data class Email(
        override val message: String = "Enter a valid email address"
    ) : ValidationRule

    /** Requires the value length to be at least [length] characters. */
    data class MinLength(
        val length: Int,
        override val message: String = "Must be at least $length characters"
    ) : ValidationRule {
        init {
            require(length >= 0) { "MinLength must be non-negative" }
        }
    }

    /** Requires the value length to be at most [length] characters. */
    data class MaxLength(
        val length: Int,
        override val message: String = "Must be at most $length characters"
    ) : ValidationRule {
        init {
            require(length >= 0) { "MaxLength must be non-negative" }
        }
    }

    /**
     * Validates basic phone number formatting (7 to 15 digits, optional leading `+`, spaces,
     * hyphens, or parentheses). Does not verify whether the phone number actually exists.
     */
    data class PhoneNumber(
        override val message: String = "Enter a valid phone number"
    ) : ValidationRule

    /** Requires the value to match [pattern]. */
    data class Regex(
        val pattern: kotlin.text.Regex,
        override val message: String
    ) : ValidationRule {
        constructor(pattern: String, message: String) : this(kotlin.text.Regex(pattern), message)
    }

    /** Requires at least one uppercase letter. */
    data class ContainsUppercase(
        override val message: String = "Must contain at least one uppercase letter"
    ) : ValidationRule

    /** Requires at least one lowercase letter. */
    data class ContainsLowercase(
        override val message: String = "Must contain at least one lowercase letter"
    ) : ValidationRule

    /** Requires at least one numeric digit. */
    data class ContainsNumber(
        override val message: String = "Must contain at least one number"
    ) : ValidationRule

    /** Requires at least one non-alphanumeric, non-whitespace special character. */
    data class ContainsSpecialCharacter(
        override val message: String = "Must contain at least one special character"
    ) : ValidationRule

    /** Evaluates a custom synchronous [validator] predicate against the input value. */
    data class Custom(
        override val message: String,
        val validator: (String) -> Boolean
    ) : ValidationRule

    /** Requires the value to exactly match the string returned by [targetProvider]. */
    data class Matches(
        override val message: String = "Values do not match",
        val targetProvider: () -> String
    ) : ValidationRule
}
