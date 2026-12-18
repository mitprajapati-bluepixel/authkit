package com.authkit.sdk.domain.validation

/**
 * Pure, synchronous validation engine for evaluating [ValidationRule] lists.
 *
 * Rules are evaluated sequentially in list order; the first failing rule's message is returned
 * as [ValidationResult.Invalid]. Empty rule lists always return [ValidationResult.Valid].
 */
object Validator {

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    private val PHONE_FORMAT_REGEX = Regex(
        "^\\+?[0-9\\s\\-()]{7,20}$"
    )

    /**
     * Validates [value] against [rules] in order.
     */
    fun validate(value: String, rules: List<ValidationRule>): ValidationResult {
        for (rule in rules) {
            if (!evaluateRule(value, rule)) {
                return ValidationResult.Invalid(rule.message)
            }
        }
        return ValidationResult.Valid
    }

    private fun evaluateRule(value: String, rule: ValidationRule): Boolean = when (rule) {
        is ValidationRule.Required -> value.isNotBlank()
        is ValidationRule.Email -> EMAIL_REGEX.matches(value.trim())
        is ValidationRule.MinLength -> value.length >= rule.length
        is ValidationRule.MaxLength -> value.length <= rule.length
        is ValidationRule.PhoneNumber -> {
            val trimmed = value.trim()
            val digitCount = trimmed.count { it.isDigit() }
            PHONE_FORMAT_REGEX.matches(trimmed) && digitCount in 7..15
        }
        is ValidationRule.Regex -> rule.pattern.matches(value)
        is ValidationRule.ContainsUppercase -> value.any { it.isUpperCase() }
        is ValidationRule.ContainsLowercase -> value.any { it.isLowerCase() }
        is ValidationRule.ContainsNumber -> value.any { it.isDigit() }
        is ValidationRule.ContainsSpecialCharacter -> value.any { !it.isLetterOrDigit() && !it.isWhitespace() }
        is ValidationRule.Custom -> rule.validator(value)
        is ValidationRule.Matches -> value == rule.targetProvider()
    }
}
