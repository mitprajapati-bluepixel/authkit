package com.authkit.sdk.domain.validation

/**
 * Validation configuration for the login form.
 *
 * By default:
 * - Identifier requires a non-blank, valid email address.
 * - Password requires a non-blank value (no length or complexity rules are enforced by default
 *   so existing users with legacy passwords can still sign in).
 * - Validation runs on submit ([ValidationMode.OnSubmit]), then revalidates erroneous fields
 *   as the user edits them.
 */
data class LoginValidationConfig(
    val identifierRules: List<ValidationRule> = listOf(
        ValidationRule.Required(message = "Email is required"),
        ValidationRule.Email(message = "Enter a valid email address")
    ),
    val passwordRules: List<ValidationRule> = listOf(
        ValidationRule.Required(message = "Password is required")
    ),
    val validationMode: ValidationMode = ValidationMode.OnSubmit
)
