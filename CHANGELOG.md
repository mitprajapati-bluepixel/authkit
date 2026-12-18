# Changelog

All notable changes to the AuthKit SDK will be documented in this file.

## [0.1.0] - 2026-12-18

### Added
- Public `AuthKit.LoginScreen` composable entry point.
- Public models: `LoginCredentials` (with password redaction in `toString()`) and `LoginRequestState`.
- Configuration models: `LoginConfig`, `LoginBranding`, `TextFieldConfig`, `PasswordFieldConfig`, `LoginButtonConfig`, `ActionTextConfig`, and `LoginLayoutConfig`.
- Scoped theme system: `AuthTheme`, `AuthColors`, `AuthTypography`, `AuthSpacing`, and `AuthDefaults` (including `lightColors()`, `darkColors()`, and `fromMaterialTheme()`).
- Independent synchronous validation engine (`Validator`, `ValidationRule`, `ValidationResult`, `ValidationMode`, `LoginValidationConfig`).
- Internal unidirectional form state management (`LoginFormState`, `LoginEvent`, `LoginFormStateHolder`).
- Reusable Compose UI components (`AuthHeader`, `AuthTextField`, `AuthPasswordField`, `AuthButton`, `AuthActionText`, `AuthErrorMessage`).
- Demo application (`:app`) with 8 interactive examples and a simulated authentication flow.
- Unit tests (`ValidatorTest`, `LoginFormStateHolderTest`, `FakeAuthRepositoryTest`) and Compose UI tests (`LoginScreenTest`).
- Maven Publish configuration (`com.authkit:authkit:0.1.0`) and `jitpack.yml`.
