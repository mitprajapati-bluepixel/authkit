package com.authkit.sdk.api.model

/**
 * Configures which identifier channel(s) an authentication screen accepts.
 */
enum class IdentifierChannel {
    Email,
    Phone,
    EmailOrPhone
}

/**
 * Active channel selected by the user when [IdentifierChannel.EmailOrPhone] is enabled.
 */
enum class SelectedChannel {
    Email,
    Phone
}

/**
 * Represents a telephone country dial code for phone-based authentication.
 */
data class CountryCode(
    val name: String,
    val isoCode: String,
    val dialCode: String,
    val flagEmoji: String
)

/**
 * Common default country codes for the built-in phone country selector.
 */
object DefaultCountryCodes {
    val US = CountryCode("United States", "US", "+1", "🇺🇸")
    val IN = CountryCode("India", "IN", "+91", "🇮🇳")
    val GB = CountryCode("United Kingdom", "GB", "+44", "🇬🇧")
    val CA = CountryCode("Canada", "CA", "+1", "🇨🇦")
    val AU = CountryCode("Australia", "AU", "+61", "🇦🇺")
    val DE = CountryCode("Germany", "DE", "+49", "🇩🇪")
    val SG = CountryCode("Singapore", "SG", "+65", "🇸🇬")
    val AE = CountryCode("United Arab Emirates", "AE", "+971", "🇦🇪")

    val all: List<CountryCode> = listOf(US, IN, GB, CA, AU, DE, SG, AE)
}
