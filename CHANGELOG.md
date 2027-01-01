# Changelog

All notable changes to the AuthKit SDK will be documented in this file.

## [1.0.0] - 2027-01-01

### Changed
- Default `AUTHKIT_CLOUD_BASE_URL` updated to production AuthKit Cloud backend (`https://authkit-backend.vercel.app`).
- Bumped SDK and sample app version to `1.0.0`.

## [0.4.0] - Unreleased (WIP)

### Added
- `AuthResponseMapping` and `AuthRequestMapping` on `AuthKitConfig` for custom REST server JSON schemas (supporting dot-path nested keys like `data.tokens.auth_token`, custom `identifierKey`, and `errorMessagePaths`).
- `AuthJsonMapper` for dot-path JSON response parsing in `RestAuthProvider`.

## [0.3.0] - 2026-12-18

### Added
- `AuthKit.initialize(context, AuthKitConfig)` for one-time SDK configuration.
- `AuthProvider` pluggable backend interface and built-in `RestAuthProvider` (`HttpURLConnection` + JSON).
- Encrypted Android Keystore session persistence (`KeystoreSessionStorage`) and `SessionManager` with `Mutex`-protected automatic token refresh.
- Reactive `AuthKit.session: StateFlow<AuthSession?>`, `AuthKit.isLoggedIn`, `AuthKit.getValidAccessToken()`, and `AuthKit.logout()`.
- `AuthKit.AuthGate(...)` root composable for reactive authenticated/unauthenticated routing.
- Demo app `DemoApplication` and Example 12 showcasing full SDK mode.

## [0.2.0] - 2026-12-18

### Added
- Predefined end-to-end `AuthKit.AuthFlow(...)` orchestrator with internal back-stack navigation and `AuthFlowConfig` / `AuthFlowCallbacks`.
- Standalone screens: `AuthKit.SignUpScreen`, `AuthKit.ForgotPasswordScreen`, `AuthKit.OtpVerificationScreen`, `AuthKit.ResetPasswordScreen`, and `AuthKit.LinkSentScreen`.
- Email / Phone / `EmailOrPhone` channel switcher (`AuthChannelSwitcher`) and country dial-code selector (`AuthPhoneField`, `DefaultCountryCodes`).
- OTP verification code input (`AuthOtpField`) and automatic resend countdown timer (`AuthCountdownText`).
- Live password strength meter & requirement checklist (`AuthPasswordStrengthIndicator`).
- Terms & Privacy acceptance checkbox (`AuthTermsCheckbox`) and social/SSO provider buttons (`AuthSocialSection`).
- `ValidationRule.Matches` for confirm-password validation.
- Demo app examples 9, 10, and 11 showcasing `AuthFlow` (OTP & Reset Link) and standalone screens.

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
