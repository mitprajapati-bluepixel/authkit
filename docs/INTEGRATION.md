# Integration Guide

This guide walks through integrating **AuthKit v0.1.0** into an Android Jetpack Compose application.

## 1. Requirements

- Android `minSdk` 24 or higher
- Kotlin + Jetpack Compose + Material 3

## 2. Add the Dependency

### Option A: Local Gradle Module

In `settings.gradle.kts`:
```kotlin
include(":authkit")
```

In your app module's `build.gradle.kts`:
```kotlin
dependencies {
    implementation(project(":authkit"))
}
```

### Option B: Maven Local

Publish AuthKit to your local Maven repository:
```bash
./gradlew :authkit:publishToMavenLocal
```

Ensure `mavenLocal()` is enabled in `settings.gradle.kts`, then add:
```kotlin
dependencies {
    implementation("com.authkit:authkit:0.1.0")
}
```

## 3. Minimal Login Screen

No SDK initialization or custom `Application` class is required:

```kotlin
@Composable
fun LoginRoute(
    onNavigateToForgotPassword: () -> Unit,
    onAuthenticated: (String) -> Unit
) {
    AuthKit.LoginScreen(
        onLogin = { credentials ->
            // Perform your authentication request with credentials.identifier and credentials.password
            onAuthenticated(credentials.identifier)
        },
        onForgotPassword = onNavigateToForgotPassword
    )
}
```

## 4. Connecting to a ViewModel

1. Expose `StateFlow<LoginRequestState>` from your `ViewModel`.
2. Collect it with `collectAsStateWithLifecycle()`.
3. Pass `onIdentifierChange` and `onPasswordChange` to clear stale external errors when the user edits a field.
4. Handle navigation via one-time events when your `ViewModel` reports authentication success.

```kotlin
val requestState by viewModel.requestState.collectAsStateWithLifecycle()

AuthKit.LoginScreen(
    requestState = requestState,
    onLogin = viewModel::login,
    onForgotPassword = onNavigateToForgotPassword,
    onIdentifierChange = { viewModel.clearIdentifierError() },
    onPasswordChange = { viewModel.clearPasswordError() }
)
```
