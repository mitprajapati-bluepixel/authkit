# AuthKit Architecture

## Module Boundaries

AuthKit is structured into two Gradle modules with strict dependency direction:

- **`:authkit` (`com.authkit.sdk`)** — Standalone Android Library module. Has zero dependency on `:app`, networking libraries, DI frameworks, or navigation libraries.
- **`:app` (`com.authkit.demo`)** — Demo application that consumes `:authkit` via `implementation(project(":authkit"))` and interacts only with public SDK APIs.

```mermaid
flowchart LR
    App[":app (Demo Application)"] -->|public API only| SDK[":authkit (AuthKit SDK)"]
```

## Package Structure & Visibility

| Package | Visibility | Responsibility |
| --- | --- | --- |
| `com.authkit.sdk.api` | Public | `AuthKit` entry point, `LoginCredentials`, `LoginRequestState` |
| `com.authkit.sdk.config` | Public | Immutable configuration models (`LoginConfig`, `LoginBranding`, etc.) |
| `com.authkit.sdk.theme` | Public (provider `internal`) | Scoped theme tokens (`AuthTheme`, `AuthColors`, `AuthTypography`, `AuthDefaults`) |
| `com.authkit.sdk.domain.validation` | Public | Pure Kotlin `Validator`, `ValidationRule`, `ValidationMode`, `LoginValidationConfig` |
| `com.authkit.sdk.presentation.components` | Public | Reusable UI building blocks (`AuthHeader`, `AuthTextField`, `AuthPasswordField`, `AuthButton`, etc.) |
| `com.authkit.sdk.presentation.login` | Internal | `LoginScreenContent`, `LoginFormState`, `LoginFormStateHolder`, `LoginEvent` |
| `com.authkit.sdk.internal.utils` | Internal | Test tags and internal utilities |

## Unidirectional Data Flow (UDF)

Inside `:authkit`, state flows in a single direction:

```mermaid
flowchart TD
    User["User Input / Focus / Submit"] -->|"LoginEvent"| Holder["LoginFormStateHolder"]
    Holder -->|"Validator.validate()"| Engine["Validation Engine"]
    Engine -->|"ValidationResult"| Holder
    Holder -->|"LoginFormState"| UI["LoginScreenContent"]
    Host["Host App ViewModel"] -->|"LoginRequestState"| UI
    Holder -->|"Valid Submit -> LoginCredentials"| Host
```

- **Internal state:** Owned per `LoginScreen` instance by `LoginFormStateHolder`. Multiple `LoginScreen` instances never share state.
- **Non-sensitive persistence:** Only `identifier` and `isPasswordVisible` are preserved across configuration changes via `rememberSaveable`. Raw passwords are **never** saved in bundles or persistent storage.
- **External state:** `LoginRequestState` is owned by the host app and observed read-only by the SDK.

## Theme & Configuration Precedence

1. **Individual component overrides** (e.g. `LoginButtonConfig.backgroundColor`, `TextFieldConfig.cornerRadius`).
2. **Developer-provided `AuthTheme`** passed in `LoginConfig.theme`.
3. **SDK defaults** from `AuthDefaults` (automatically selecting light or dark based on `isSystemInDarkTheme()` if `theme == null`).

## Error Precedence

1. Local client-side validation errors (`formState.identifierError` / `formState.passwordError`) take precedence while a field is locally invalid.
2. External field errors (`requestState.identifierError` / `requestState.passwordError`) are displayed once local validation passes.
3. General authentication errors (`requestState.errorMessage`) are displayed in `AuthErrorMessage` above the login button.

## Future Extensibility

The validation engine (`Validator`, `ValidationRule`) and UI components (`AuthTextField`, `AuthPasswordField`, `AuthButton`, `AuthHeader`, `AuthErrorMessage`) are decoupled from `LoginScreenContent`, allowing future versions to compose Registration, Forgot Password, Reset Password, and OTP screens on top of the same primitives and introduce an optional authentication/session engine behind `AuthKit` without breaking the v0.1.0 UI API.
