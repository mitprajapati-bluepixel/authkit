# Customization Reference

All customization in AuthKit is passed through `LoginConfig` and `LoginValidationConfig` on `AuthKit.LoginScreen(...)`.

## `LoginConfig`

| Property | Default | Description |
| --- | --- | --- |
| `theme` | `null` (auto light/dark) | Scoped `AuthTheme` |
| `branding` | `LoginBranding()` | Logo, title, subtitle, alignment |
| `identifierField` | `AuthDefaults.defaultIdentifierFieldConfig()` | First input field configuration |
| `passwordField` | `PasswordFieldConfig()` | Password input field configuration |
| `loginButton` | `LoginButtonConfig()` | Primary CTA button configuration |
| `forgotPasswordAction` | `ActionTextConfig(visible = true, alignment = Alignment.End)` | Forgot password link |
| `signUpAction` | `ActionTextConfig(visible = false, alignment = Alignment.CenterHorizontally)` | Registration link |
| `layout` | `LoginLayoutConfig()` | Padding, spacing, max width, scroll, IME insets |

## `LoginBranding`

- `logoResId: Int?` / `logoContent: (@Composable () -> Unit)?` — Custom `logoContent` takes precedence if both are provided.
- `logoWidth`, `logoHeight`, `showLogo`, `logoAlignment`, `logoContentDescription`
- `title`, `subtitle`, `showTitle`, `showSubtitle`, `titleStyle`, `subtitleStyle`, `titleColor`, `subtitleColor`, `textAlignment`, `spacing`

## `AuthTheme`

- `AuthTheme.light(...)` and `AuthTheme.dark(...)`
- `AuthDefaults.fromMaterialTheme()` inherits colors and typography from the host app's `MaterialTheme`.
- Scoped strictly to `AuthKit.LoginScreen` via `CompositionLocalProvider`.

## `TextFieldConfig` & `PasswordFieldConfig`

- `TextFieldConfig` supports `label`, `placeholder`, `supportingText`, `textStyle`, `labelStyle`, `placeholderStyle`, colors, `cornerRadius`, `shape`, `borderThickness`, `minHeight`, `leadingIcon`, `trailingIcon`, `keyboardType`, `capitalization`, `autoCorrectEnabled`, `enabled`, `singleLine`, and `showClearButton`.
- `PasswordFieldConfig` wraps `fieldConfig` and adds `showVisibilityToggle`, `initiallyVisible` (`false` by default), `showPasswordContentDescription`, `hidePasswordContentDescription`, `errorTextStyle`, and `errorTextColor`.

## `LoginButtonConfig`

- `text`, `loadingText`, `backgroundColor`, `textColor`, `disabledBackgroundColor`, `disabledTextColor`, `cornerRadius`, `shape`, `height`, `textStyle`, `border`, `leadingIcon`, `trailingIcon`, `loadingIndicatorColor`, `loadingIndicatorSize`
- `enablementMode`: `ButtonEnablementMode.AlwaysEnabledValidateOnSubmit` (default) or `ButtonEnablementMode.DisabledUntilValid`

## `LoginValidationConfig`

Built-in `ValidationRule` types:
- `ValidationRule.Required(message)`
- `ValidationRule.Email(message)`
- `ValidationRule.MinLength(length, message)`
- `ValidationRule.MaxLength(length, message)`
- `ValidationRule.PhoneNumber(message)`
- `ValidationRule.Regex(pattern, message)`
- `ValidationRule.ContainsUppercase(message)`
- `ValidationRule.ContainsLowercase(message)`
- `ValidationRule.ContainsNumber(message)`
- `ValidationRule.ContainsSpecialCharacter(message)`
- `ValidationRule.Custom(message, validator)`

Validation modes (`ValidationMode`):
- `ValidationMode.OnSubmit` (default): Validates on submit, then revalidates erroneous fields on edit.
- `ValidationMode.OnChange`: Validates immediately on every edit.
- `ValidationMode.OnFocusLost`: Validates when focus leaves the field.
