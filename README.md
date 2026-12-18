# AuthKit

**AuthKit** is a lightweight, customizable Jetpack Compose Authentication UI SDK for Android.

- **Current Version:** `0.1.0`
- **Minimum Android SDK:** API 24 (Android 7.0)
- **Language & UI:** Kotlin + Jetpack Compose + Material 3

> **Scope Note (v0.1.0):** This initial release focuses exclusively on a customizable login screen, synchronous form validation, branding, theming, internal form state management, and external authentication event handling. It does **not** perform network requests, store credentials, or manage tokens/sessions.
>
> **Licensing Note:** Public open-source licensing must be finalized before public distribution.

---

## Features

- **Zero-config entry point:** Drop in `AuthKit.LoginScreen(...)` with sensible defaults.
- **Full branding & theming:** Built-in `AuthTheme.light()` and `AuthTheme.dark()`, `AuthDefaults.fromMaterialTheme()`, custom logos (composable or drawable), typography, colors, and corner radii.
- **Flexible identifier field:** Supports email (default), username, phone number, employee ID, or customer ID without forcing email validation.
- **Extensible validation engine:** 11 built-in `ValidationRule` types (`Required`, `Email`, `MinLength`, `MaxLength`, `PhoneNumber`, `Regex`, `ContainsUppercase`, `ContainsLowercase`, `ContainsNumber`, `ContainsSpecialCharacter`, `Custom`) and 3 `ValidationMode`s (`OnSubmit`, `OnChange`, `OnFocusLost`).
- **External request state:** Reacts to host-owned `LoginRequestState` (`isLoading`, `errorMessage`, `identifierError`, `passwordError`).
- **Composable slots:** `headerContent`, `beforeButtonContent`, and `footerContent`.
- **Security & privacy by design:** No `INTERNET` permission, no password logging, redacted `toString()`, and passwords are never persisted in `rememberSaveable` or storage.

---

## Project Structure

```text
AuthKit/
├── app/                     # Demo Android application (com.authkit.demo)
├── authkit/                 # Android Library SDK module (com.authkit.sdk)
├── docs/
│   ├── ARCHITECTURE.md
│   ├── INTEGRATION.md
│   └── CUSTOMIZATION.md
├── gradle/
│   └── libs.versions.toml
├── CHANGELOG.md
├── jitpack.yml
└── README.md
```

---

## Local Installation

### As a Gradle module

```kotlin
// settings.gradle.kts
include(":authkit")

// app/build.gradle.kts
dependencies {
    implementation(project(":authkit"))
}
```

### From Maven Local

Publish the library locally:

```bash
./gradlew :authkit:publishToMavenLocal
```

Then add `mavenLocal()` to `dependencyResolutionManagement.repositories` and depend on:

```kotlin
dependencies {
    implementation("com.authkit:authkit:0.1.0")
}
```

---

## Usage Examples

### Basic Integration

```kotlin
AuthKit.LoginScreen(
    onLogin = { credentials ->
        viewModel.login(credentials.identifier, credentials.password)
    },
    onForgotPassword = {
        navController.navigate("forgot-password")
    }
)
```

### Custom Branding & Theme

```kotlin
val brandColor = Color(0xFF4F46E5)

AuthKit.LoginScreen(
    config = LoginConfig(
        theme = AuthTheme.light(
            colors = AuthDefaults.lightColors(
                primary = brandColor,
                focusedBorder = brandColor
            ),
            cornerRadius = 16.dp
        ),
        branding = LoginBranding(
            title = "Acme Workspace",
            subtitle = "Sign in to continue"
        ),
        loginButton = LoginButtonConfig(text = "Continue")
    ),
    onLogin = { credentials -> /* ... */ }
)
```

### Username Login (Without Email Validation)

```kotlin
AuthKit.LoginScreen(
    config = LoginConfig(
        identifierField = TextFieldConfig(
            label = "Username",
            placeholder = "e.g. pixel_knight",
            keyboardType = KeyboardType.Text
        )
    ),
    validation = LoginValidationConfig(
        identifierRules = listOf(
            ValidationRule.Required("Username is required"),
            ValidationRule.MinLength(3, "At least 3 characters")
        )
    ),
    onLogin = { credentials -> /* ... */ }
)
```

### Custom Validation & Validation Mode

```kotlin
AuthKit.LoginScreen(
    validation = LoginValidationConfig(
        identifierRules = listOf(
            ValidationRule.Required("Company email is required"),
            ValidationRule.Email("Enter a valid email"),
            ValidationRule.Custom("Use your @company.com email") {
                it.trim().endsWith("@company.com", ignoreCase = true)
            }
        ),
        passwordRules = listOf(
            ValidationRule.Required("Password is required"),
            ValidationRule.MinLength(8, "At least 8 characters")
        ),
        validationMode = ValidationMode.OnChange
    ),
    onLogin = { credentials -> /* ... */ }
)
```

### Loading & External Error Handling

```kotlin
val requestState by viewModel.requestState.collectAsStateWithLifecycle()

AuthKit.LoginScreen(
    requestState = requestState,
    onLogin = viewModel::login,
    onIdentifierChange = { viewModel.clearIdentifierError() },
    onPasswordChange = { viewModel.clearPasswordError() }
)
```

### Custom Composable Slots

```kotlin
AuthKit.LoginScreen(
    onLogin = { /* ... */ },
    beforeButtonContent = {
        Text("Protected by hardware-backed encryption")
    },
    footerContent = {
        Text("By continuing, you agree to our Terms and Privacy Policy.")
    }
)
```

---

## Demo Application

The `:app` module provides **AuthKit Playground** with 8 interactive examples:

1. Default Login
2. Custom Branding
3. Dark Theme
4. Username Login
5. Custom Validation
6. Authentication Flow Simulation (`demo@authkit.dev` / `Demo@123`)
7. Custom Content Slots
8. Live Customization Playground

---

## Build, Test, and Publish Commands

```bash
# Build Demo APK
./gradlew :app:assembleDebug

# Build SDK Release AAR
./gradlew :authkit:assembleRelease

# Run Unit Tests
./gradlew :authkit:testDebugUnitTest :app:testDebugUnitTest

# Compile Instrumentation Tests
./gradlew :authkit:compileDebugAndroidTestKotlin

# Run Lint
./gradlew :authkit:lintDebug :app:lintDebug

# Publish to Maven Local
./gradlew :authkit:publishToMavenLocal
```

---

## Current Limitations & Roadmap

- **Current limitations (v0.1.0):** Login UI and client-side validation only; no networking, token storage, or registration/forgot-password screens.
- **Future roadmap:** Registration, Forgot/Reset Password, OTP verification, Phone & Social Auth, configurable API engine, secure token/session storage, and Biometric authentication.

---

## Further Documentation

- [Architecture Guide](docs/ARCHITECTURE.md)
- [Integration Guide](docs/INTEGRATION.md)
- [Customization Reference](docs/CUSTOMIZATION.md)
- [Changelog](CHANGELOG.md)
