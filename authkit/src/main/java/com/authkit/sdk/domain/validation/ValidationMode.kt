package com.authkit.sdk.domain.validation

/**
 * Determines when field validation errors are surfaced to the user.
 */
enum class ValidationMode {
    /** Validate and display errors immediately as the user types. */
    OnChange,

    /** Validate and display errors when a field loses focus (and revalidate erroneous fields on change). */
    OnFocusLost,

    /** Validate and display errors on submission, then revalidate erroneous fields as the user edits them. */
    OnSubmit
}
