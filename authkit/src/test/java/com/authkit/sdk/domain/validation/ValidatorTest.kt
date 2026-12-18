package com.authkit.sdk.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorTest {

    @Test
    fun `empty required field returns invalid with custom message`() {
        val rules = listOf(ValidationRule.Required("Email cannot be empty"))
        assertEquals(ValidationResult.Invalid("Email cannot be empty"), Validator.validate("", rules))
        assertEquals(ValidationResult.Invalid("Email cannot be empty"), Validator.validate("   ", rules))
    }

    @Test
    fun `valid email passes email rule`() {
        val rules = listOf(ValidationRule.Email("Invalid email"))
        assertTrue(Validator.validate("user@example.com", rules).isValid)
        assertTrue(Validator.validate("first.last+tag@sub.domain.co", rules).isValid)
    }

    @Test
    fun `invalid email fails email rule with custom message`() {
        val rules = listOf(ValidationRule.Email("Please enter a valid email"))
        assertEquals(ValidationResult.Invalid("Please enter a valid email"), Validator.validate("not-an-email", rules))
        assertEquals(ValidationResult.Invalid("Please enter a valid email"), Validator.validate("user@domain", rules))
        assertEquals(ValidationResult.Invalid("Please enter a valid email"), Validator.validate("@domain.com", rules))
    }

    @Test
    fun `min length and max length rules validate boundaries`() {
        val rules = listOf(
            ValidationRule.MinLength(4, "Too short"),
            ValidationRule.MaxLength(8, "Too long")
        )
        assertEquals(ValidationResult.Invalid("Too short"), Validator.validate("abc", rules))
        assertTrue(Validator.validate("abcd", rules).isValid)
        assertTrue(Validator.validate("abcdefgh", rules).isValid)
        assertEquals(ValidationResult.Invalid("Too long"), Validator.validate("abcdefghi", rules))
    }

    @Test
    fun `regex validation matches expected pattern`() {
        val rules = listOf(
            ValidationRule.Regex("^[a-z0-9_]+$", "Only lowercase alphanumeric and underscore allowed")
        )
        assertTrue(Validator.validate("player_1", rules).isValid)
        assertEquals(
            ValidationResult.Invalid("Only lowercase alphanumeric and underscore allowed"),
            Validator.validate("Player-1", rules)
        )
    }

    @Test
    fun `phone number rule validates basic format`() {
        val rules = listOf(ValidationRule.PhoneNumber("Invalid phone"))
        assertTrue(Validator.validate("+1 (555) 123-4567", rules).isValid)
        assertEquals(ValidationResult.Invalid("Invalid phone"), Validator.validate("123", rules))
        assertEquals(ValidationResult.Invalid("Invalid phone"), Validator.validate("abc-def-ghij", rules))
    }

    @Test
    fun `custom validation rule evaluates predicate`() {
        val rules = listOf(
            ValidationRule.Custom("Must be company email") { it.endsWith("@company.com", ignoreCase = true) }
        )
        assertTrue(Validator.validate("alex@company.com", rules).isValid)
        assertEquals(
            ValidationResult.Invalid("Must be company email"),
            Validator.validate("alex@gmail.com", rules)
        )
    }

    @Test
    fun `password complexity rules enforce uppercase lowercase number and special character`() {
        val rules = listOf(
            ValidationRule.ContainsUppercase("Need uppercase"),
            ValidationRule.ContainsLowercase("Need lowercase"),
            ValidationRule.ContainsNumber("Need number"),
            ValidationRule.ContainsSpecialCharacter("Need special")
        )
        assertEquals(ValidationResult.Invalid("Need uppercase"), Validator.validate("abc1!", rules))
        assertEquals(ValidationResult.Invalid("Need lowercase"), Validator.validate("ABC1!", rules))
        assertEquals(ValidationResult.Invalid("Need number"), Validator.validate("Abc!", rules))
        assertEquals(ValidationResult.Invalid("Need special"), Validator.validate("Abc1", rules))
        assertTrue(Validator.validate("Abc1!", rules).isValid)
    }

    @Test
    fun `multiple rules evaluate in order and return first failing rule`() {
        val rules = listOf(
            ValidationRule.Required("First: required"),
            ValidationRule.MinLength(6, "Second: min 6"),
            ValidationRule.ContainsNumber("Third: number")
        )
        assertEquals(ValidationResult.Invalid("First: required"), Validator.validate("", rules))
        assertEquals(ValidationResult.Invalid("Second: min 6"), Validator.validate("abc", rules))
        assertEquals(ValidationResult.Invalid("Third: number"), Validator.validate("abcdef", rules))
        assertTrue(Validator.validate("abcdef1", rules).isValid)
    }

    @Test
    fun `empty rule list always returns valid`() {
        assertTrue(Validator.validate("", emptyList()).isValid)
        assertTrue(Validator.validate("anything", emptyList()).isValid)
    }

    @Test
    fun `username validation works without email rules`() {
        val usernameRules = listOf(
            ValidationRule.Required("Username required"),
            ValidationRule.MinLength(3, "At least 3 chars")
        )
        assertTrue(Validator.validate("pixel_user", usernameRules).isValid)
        assertEquals(ValidationResult.Invalid("At least 3 chars"), Validator.validate("ab", usernameRules))
    }

    @Test
    fun `matches rule validates matching and mismatching values`() {
        var password = "Password@1"
        val rules = listOf(
            ValidationRule.Matches("Passwords do not match") { password }
        )
        assertTrue(Validator.validate("Password@1", rules).isValid)
        assertEquals(
            ValidationResult.Invalid("Passwords do not match"),
            Validator.validate("Different@1", rules)
        )
    }
}
