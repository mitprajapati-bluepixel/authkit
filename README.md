# AuthKit

**AuthKit** is a customizable Jetpack Compose Authentication SDK for Android.

- **Current Version:** `1.0.0`
- **Minimum Android SDK:** API 24 (Android 7.0)
- **Language & UI:** Kotlin + Jetpack Compose + Material 3

> **Full Guide:** See [DOCUMENTATION.md](./DOCUMENTATION.md) for the complete architecture, all 4 integration modes, custom backend RS256 + JWKS verification examples (Python/FastAPI & Node.js), UI Studio Groups, and 2FA setup.

> **Licensing Note:** Public open-source licensing must be finalized before public distribution.

---

## How AuthKit Works (Two Integration Modes)

AuthKit is designed so any Android developer can integrate authentication in minutes, regardless of how their backend is built:

1. **Built-in REST Mode (Zero networking code):**
   Give AuthKit your server's `baseUrl` and endpoint paths once in `Application.onCreate()`. When the user submits a form, AuthKit validates inputs locally, shows loading states, sends the HTTP request, displays server errors if any, encrypts and stores tokens in Android Keystore, refreshes expired tokens automatically, and routes the user to your Home screen via `AuthKit.AuthGate`.
2. **Custom Provider / UI-Only Mode (Bring your own Retrofit, Ktor, or Firebase):**
   Implement `AuthProvider` (or pass `AuthFlowCallbacks` / standalone screen callbacks). AuthKit still manages all UI screens, validation, loading spinners, OTP countdowns, back-stack navigation, and encrypted token storage while delegating API calls to your code.

---

## Features

- **Managed SDK & Session Engine:** `AuthKit.initialize(...)`, Android Keystore AES-256-GCM encrypted `SessionManager`, `Mutex`-protected token refresh (`AuthKit.getValidAccessToken()`), `AuthKit.session: StateFlow<AuthSession?>`, and `AuthKit.logout()`.
- **Reactive Root Wrapper:** `AuthKit.AuthGate(...)` automatically switches between `AuthFlow` and your authenticated UI.
- **Predefined Multi-Screen Flow:** `AuthKit.AuthFlow(...)` handles `Login` ↔ `SignUp` → `OTP` / `LinkSent` and `ForgotPassword` → `OTP` → `ResetPassword` with built-in back-stack and `BackHandler` protection.
- **Standalone Screens:** `LoginScreen`, `SignUpScreen`, `ForgotPasswordScreen`, `OtpVerificationScreen`, `ResetPasswordScreen`, and `LinkSentScreen`.
- **Rich Auth Components:** Email/Phone channel switcher, country dial-code picker, OTP box input with resend timer, live password strength checklist, Terms & Privacy checkbox, and social/SSO buttons.
- **Extensible Validation Engine:** 12 built-in `ValidationRule`s and 3 `ValidationMode`s (`OnSubmit`, `OnChange`, `OnFocusLost`).

---

## Installation

### Via JitPack

In `settings.gradle.kts`:
```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

In `app/build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.github.mitprajapati-bluepixel:authkit:0.3.0")
}
```

### Local Gradle Module / Maven Local

```kotlin
// Local module
implementation(project(":authkit"))

// Or Maven Local after running: ./gradlew :authkit:publishToMavenLocal
implementation("com.authkit:authkit:0.3.0")
```

---

## Quick Start (Full SDK Mode)

### 1. Initialize in your `Application` class

```kotlin
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AuthKit.initialize(
            context = this,
            config = AuthKitConfig(
                baseUrl = "https://api.example.com",
                defaultHeaders = mapOf("X-App-Key" to "your-key")
            )
        )
    }
}
```

### 2. Gate your app in `MainActivity`

```kotlin
AuthKit.AuthGate(
    flowConfig = AuthFlowConfig(
        branding = LoginBranding(title = "Acme App"),
        identifierChannel = IdentifierChannel.EmailOrPhone,
        signUpVerification = SignUpVerification.Otp,
        forgotPasswordMode = ForgotPasswordMode.OtpThenReset
    )
) { session ->
    // Automatically shown once signed in (and remembered across app restarts)
    HomeScreen(
        user = session.user,
        onLogout = { lifecycleScope.launch { AuthKit.logout() } }
    )
}
```

### 3. Get a valid token for your own API calls

```kotlin
// Automatically refreshes the access token in the background if expired
val token = AuthKit.getValidAccessToken()
```

---

## Standalone Screen Examples

### Basic Login Screen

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
    onLogin = { /* ... */ }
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
    onLogin = { /* ... */ }
)
```

---

## Demo Application

The `:app` module provides **AuthKit Playground** with 12 interactive examples covering `LoginScreen`, custom branding, dark theme, username login, custom validation, ViewModel simulation, composable slots, live customization playground, `AuthFlow` (OTP & Reset Link), standalone screens, and full `AuthGate` SDK mode.

---

## Build & Test Commands

```bash
./gradlew :app:assembleDebug
./gradlew :authkit:assembleRelease
./gradlew :authkit:testDebugUnitTest :app:testDebugUnitTest
./gradlew :authkit:compileDebugAndroidTestKotlin
./gradlew :authkit:lintDebug :app:lintDebug
./gradlew :authkit:publishToMavenLocal
```

---

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for version history (`0.1.0` → `0.3.0`).
