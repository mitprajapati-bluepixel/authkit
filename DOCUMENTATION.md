# AuthKit SDK — Complete Integration & Architecture Guide

**Version:** `1.0.0` · **Min Android SDK:** API 24 · **UI:** Jetpack Compose (Material 3) · **Session Security:** Android Keystore (AES-256-GCM) · **Cloud Tokens:** RS256 + JWKS

AuthKit is a drop-in authentication SDK for Android paired with an optional AuthKit Cloud control plane. Whether you want **AuthKit Cloud** to manage users, OTPs, 2FA, UI screens, and RS256 tokens for you, or you already have your **own custom backend**, AuthKit adapts without forcing you to rewrite your architecture.

---

## Table of Contents

1. [Architecture Overview](#1-architecture-overview)
2. [Installation](#2-installation)
3. [The 4 Integration Modes](#3-the-4-integration-modes)
   - [Mode 1: AuthKit Cloud (Managed Auth + Dynamic UI Studio)](#mode-1-authkit-cloud-managed-auth--dynamic-ui-studio)
   - [Mode 2: Custom REST + JSON Dot-Path Mapper](#mode-2-custom-rest--json-dot-path-mapper)
   - [Mode 3: Custom `AuthProvider` (Retrofit / Ktor / Firebase)](#mode-3-custom-authprovider-retrofit--ktor--firebase)
   - [Mode 4: UI-Only / Standalone Screens](#mode-4-ui-only--standalone-screens)
4. [Integrating Your Own Application Backend (RS256 + JWKS)](#4-integrating-your-own-application-backend-rs256--jwks)
   - [How Multi-Tenant Verification Works](#how-multi-tenant-verification-works)
   - [Backend Verification: Python (FastAPI + PyJWT)](#backend-verification-python-fastapi--pyjwt)
   - [Backend Verification: Node.js (Express + jose)](#backend-verification-nodejs-express--jose)
   - [Calling Your Backend from Android](#calling-your-backend-from-android)
5. [Session Management & Token Lifecycle](#5-session-management--token-lifecycle)
6. [UI Studio, Groups, 2FA & Remote Auth Flow](#6-ui-studio-groups-2fa--remote-auth-flow)
7. [Theming, Branding & Validation](#7-theming-branding--validation)
8. [Troubleshooting & Checklist](#8-troubleshooting--checklist)

---

## 1. Architecture Overview

When using **AuthKit Cloud** with your own **Application Backend** (e.g., for orders, profiles, payments, or domain data):

```
┌─────────────────────────┐          1. Login / SignUp / 2FA           ┌──────────────────────────┐
│   Android Application   │ ─────────────────────────────────────────▶ │     AuthKit Cloud        │
│   (AuthKit Android SDK) │ ◀───────────────────────────────────────── │  • Issues RS256 JWT      │
│                         │   2. Access Token (RS256) + Refresh Token  │  • Syncs UI & Flow       │
│  • Stores tokens in     │                                            │  • Publishes JWKS        │
│    Keystore AES-256-GCM │                                            └──────────────────────────┘
│  • Auto-refreshes JWT   │                                                          │
└─────────────────────────┘                                                          │ 4. Fetch public keys
            │                                                                        │    (cached by kid)
            │ 3. API Request: Authorization: Bearer <accessToken>                    ▼
            └─────────────────────────────────────────────────────────▶ ┌──────────────────────────┐
                                                                        │  Your Application Backend│
                                                                        │  • Verifies RS256 sig    │
                                                                        │  • Checks aud==projectId │
                                                                        │  • Reads sub (user id)   │
                                                                        └──────────────────────────┘
```

- **AuthKit Cloud** handles identity (signup, login, OTP verification, 2FA, password reset, lockouts, refresh token rotation, and UI Studio sync).
- **Your Application Backend** remains stateless with respect to auth: it verifies incoming `Bearer` JWTs locally using AuthKit Cloud's public **JWKS** (`/.well-known/jwks.json`) and checks the `aud` claim against your project ID.

---

## 2. Installation

### Option A: Maven Local (for local SDK builds)

In `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
}
```

In `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.authkit:authkit:1.0.0")
}
```

### Option B: Local Gradle Module

In `settings.gradle.kts`:

```kotlin
include(":authkit")
project(":authkit").projectDir = file("../authkit/authkit")
```

In `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":authkit"))
}
```

---

## 3. The 4 Integration Modes

### Mode 1: AuthKit Cloud (Managed Auth + Dynamic UI Studio)

Initialize `AuthKit` once in your `Application` class with your project's API key (`X-AuthKit-Key`) and AuthKit Cloud URL:

```kotlin
import android.app.Application
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.AuthKitConfig

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AuthKit.initialize(
            context = this,
            config = AuthKitConfig(
                apiKey = "ak_live_your_project_key",
                baseUrl = "https://your-authkit-cloud-url" // or omit for default cloud URL
            )
        )
    }
}
```

Then wrap your root UI with `AuthKit.AuthGate(...)`:

```kotlin
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.config.AuthFlowConfig
import com.authkit.sdk.config.LoginBranding

AuthKit.AuthGate(
    flowConfig = AuthFlowConfig(
        branding = LoginBranding(
            title = "Your App",
            subtitle = "Sign in to continue"
        )
    )
) { session ->
    // Shown automatically once authenticated
    HomeScreen(
        userIdentifier = session.identifier,
        onSignOut = { AuthKit.logout() }
    )
}
```

**What you get automatically:**
- Fetches `GET /auth/config` on startup and caches it locally.
- Applies your active **UI Studio Group** (`screens`, widgets, colors, gradients, icons, padding, spacing, password obscure/toggle settings) and **Visual Auth Flow** rules (`allowSignUp`, `signUpMode`, `requireTwoFactor`, `forgotPasswordMode`, `redirectUnverifiedLoginToOtp`).
- Handles login, sign-up, OTP, 2FA (`two_factor_required`), forgot password, reset password, encrypted Keystore storage, and automatic refresh.

---

### Mode 2: Custom REST + JSON Dot-Path Mapper

If you already have your own authentication endpoints (`/v1/users/sign-in`, etc.) and want AuthKit to handle HTTP calls, form validation, token storage, and UI screens without writing networking code:

```kotlin
AuthKit.initialize(
    context = this,
    config = AuthKitConfig(
        baseUrl = "https://api.yourapp.com",
        endpoints = AuthEndpoints(
            loginPath = "/v1/auth/login",
            signUpPath = "/v1/auth/register",
            forgotPasswordPath = "/v1/auth/forgot",
            verifyOtpPath = "/v1/auth/otp/verify",
            resendOtpPath = "/v1/auth/otp/resend",
            resetPasswordPath = "/v1/auth/password/reset",
            refreshPath = "/v1/auth/token/refresh",
            logoutPath = "/v1/auth/logout"
        ),
        requestMapping = AuthRequestMapping(
            identifierKey = "email",
            passwordKey = "password",
            otpKey = "code"
        ),
        responseMapping = AuthResponseMapping(
            accessTokenPath = "data.tokens.accessToken",
            refreshTokenPath = "data.tokens.refreshToken",
            expiresInSecondsPath = "data.tokens.expiresIn",
            userIdPath = "data.user.id",
            errorMessagePath = "error.message"
        ),
        defaultHeaders = mapOf("X-App-Platform" to "android")
    )
)
```

---

### Mode 3: Custom `AuthProvider` (Retrofit / Ktor / Firebase)

If you want to keep your own Retrofit/Ktor client or Firebase SDK while still using `AuthKit.AuthGate`, `AuthKit.AuthFlow`, and Keystore `SessionManager`:

```kotlin
class MyCustomAuthProvider(
    private val api: MyRetrofitService
) : AuthProvider {
    override suspend fun login(credentials: LoginCredentials): AuthResult<AuthSession> {
        // Call your API and return AuthResult.Success(AuthSession(...)) or AuthResult.Error(...)
    }
    override suspend fun signUp(data: SignUpData): AuthResult<AuthSession?> { /* ... */ }
    override suspend fun requestForgotPassword(identifier: String, channel: SelectedChannel): AuthResult<Unit> { /* ... */ }
    override suspend fun verifyOtp(identifier: String, otp: String, purpose: OtpPurpose): AuthResult<AuthSession?> { /* ... */ }
    override suspend fun resendOtp(identifier: String, purpose: OtpPurpose): AuthResult<Unit> { /* ... */ }
    override suspend fun resetPassword(identifier: String, newPassword: String): AuthResult<Unit> { /* ... */ }
    override suspend fun refreshSession(refreshToken: String): AuthResult<AuthSession> { /* ... */ }
    override suspend fun logout(accessToken: String?): AuthResult<Unit> = AuthResult.Success(Unit)
}

AuthKit.initialize(
    context = this,
    config = AuthKitConfig(provider = MyCustomAuthProvider(myApi))
)
```

---

### Mode 4: UI-Only / Standalone Screens

Use AuthKit purely for its Jetpack Compose screens without calling `AuthKit.initialize(...)`:

- **Predefined Flow:** `AuthKit.AuthFlow(config = AuthFlowConfig(...), callbacks = AuthFlowCallbacks(...), onAuthSuccess = { ... })`
- **Individual Screens:**
  - `AuthKit.LoginScreen(...)`
  - `AuthKit.SignUpScreen(...)`
  - `AuthKit.OtpVerificationScreen(...)`
  - `AuthKit.ForgotPasswordScreen(...)`
  - `AuthKit.ResetPasswordScreen(...)`
  - `AuthKit.LinkSentScreen(...)`

---

## 4. Integrating Your Own Application Backend (RS256 + JWKS)

When your mobile app uses **AuthKit Cloud** for authentication and talks to **your own backend** for business data, your backend must verify the user's `accessToken` on every protected route.

### How Multi-Tenant Verification Works

Every developer's project on AuthKit Cloud shares the same public JWKS endpoint:

```
GET https://<authkit-cloud-url>/.well-known/jwks.json
```

How does your backend know a token belongs to **your app** and not another developer's project?

Every RS256 JWT issued by AuthKit Cloud contains:
- `iss`: `"authkit-cloud"`
- `aud`: **`"<your_project_id>"`** (e.g., `"proj_a1b2c3d4e5f6"`)
- `sub`: End-user's unique ID (`"usr_..."`)
- `identifier`: End-user's email or phone
- `role`: End-user's role (default `"user"`)
- `exp` / `iat`: Expiration and issued-at timestamps

**Your backend MUST verify:**
1. The **RS256 signature** using the matching public key (`kid`) from `/.well-known/jwks.json`.
2. `alg == "RS256"` (reject `none` or `HS256` algorithm confusion).
3. `iss == "authkit-cloud"`.
4. `aud == YOUR_AUTHKIT_PROJECT_ID` (prevents tokens from other AuthKit projects from accessing your backend).
5. `exp` is in the future.

---

### Backend Verification: Python (FastAPI + PyJWT)

```python
import jwt
from jwt import PyJWKClient
from fastapi import Depends, HTTPException, Security
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

AUTHKIT_JWKS_URL = "https://your-authkit-cloud-url/.well-known/jwks.json"
AUTHKIT_PROJECT_ID = "proj_your_project_id"
AUTHKIT_ISSUER = "authkit-cloud"

jwks_client = PyJWKClient(AUTHKIT_JWKS_URL, cache_keys=True)
bearer_scheme = HTTPBearer()

def get_current_user(
    creds: HTTPAuthorizationCredentials = Security(bearer_scheme),
) -> dict:
    token = creds.credentials
    try:
        signing_key = jwks_client.get_signing_key_from_jwt(token)
        payload = jwt.decode(
            token,
            signing_key.key,
            algorithms=["RS256"],
            audience=AUTHKIT_PROJECT_ID,
            issuer=AUTHKIT_ISSUER,
        )
        return payload  # Contains sub, identifier, role, aud, iss, exp
    except jwt.PyJWTError as exc:
        raise HTTPException(status_code=401, detail=f"Invalid token: {exc}")
```

---

### Backend Verification: Node.js (Express + jose)

```ts
import { createRemoteJWKSet, jwtVerify } from "jose";
import type { Request, Response, NextFunction } from "express";

const JWKS = createRemoteJWKSet(
  new URL("https://your-authkit-cloud-url/.well-known/jwks.json")
);
const AUTHKIT_PROJECT_ID = "proj_your_project_id";
const AUTHKIT_ISSUER = "authkit-cloud";

export async function requireAuth(req: Request, res: Response, next: NextFunction) {
  const header = req.headers.authorization;
  if (!header?.startsWith("Bearer ")) {
    return res.status(401).json({ error: "Missing Bearer token" });
  }
  const token = header.slice(7);
  try {
    const { payload } = await jwtVerify(token, JWKS, {
      algorithms: ["RS256"],
      audience: AUTHKIT_PROJECT_ID,
      issuer: AUTHKIT_ISSUER,
    });
    (req as any).user = payload; // payload.sub, payload.identifier, payload.role
    next();
  } catch {
    return res.status(401).json({ error: "Invalid or expired token" });
  }
}
```

---

### Calling Your Backend from Android

Always call `AuthKit.getValidAccessToken()` before sending an API request to your backend. It returns the cached access token if still valid, or automatically refreshes it using the stored refresh token (`Mutex`-protected so concurrent requests trigger only one refresh):

```kotlin
val token = AuthKit.getValidAccessToken()
if (token != null) {
    // Attach header: Authorization: Bearer $token
}
```

---

## 5. Session Management & Token Lifecycle

- **Encrypted Storage:** When `enableEncryptedStorage = true` (default), `KeystoreSessionStorage` encrypts session tokens with **AES-256-GCM** using a hardware-backed Android Keystore key before saving to `SharedPreferences`.
- **Reactive Session State:** Observe `AuthKit.session: StateFlow<AuthSession?>` anywhere in Compose or ViewModels.
- **Automatic Refresh:** `AuthKit.getValidAccessToken()` checks token expiry and invokes `AuthProvider.refreshSession(refreshToken)` transparently. If refresh fails (e.g., revoked session), `AuthKit` clears local storage and `AuthGate` returns the user to `Login`.
- **Sign Out:** Call `AuthKit.logout()` to revoke the remote session and clear local encrypted storage.

---

## 6. UI Studio, Groups, 2FA & Remote Auth Flow

From the **Developer Portal → UI Studio**, you can design and switch your app's authentication experience without shipping an APK update:

1. **Groups (`Default` + custom Groups):**
   - Each Group bundles all **6 screens** (`login`, `signup`, `otp`, `two_factor`, `forgot`, `reset`) and its own **Visual Auth Flow**.
   - Activate any Group to switch your mobile app's UI and flow immediately.
2. **Per-Screen Drag-and-Drop Canvas & Inspector:**
   - Customize each screen independently (background color, screen gradient, horizontal padding, widget vertical gap, enabled/disabled state).
   - Built-in widgets: `logo`, `title`, `subtitle`, `identifier_input`, `password_input`, `primary_button`, `secondary_button`, `action_link`, `terms_checkbox`, `password_strength`, `otp_input`, `divider`.
   - Password inputs support `obscureText`, `showPasswordToggle`, `showToggleText`, and `hideToggleText`.
3. **Visual Auth Flow & Two-Factor Authentication (2FA):**
   - Configure `allowSignUp`, `signUpMode` (`otp` / `link` / `direct`), `redirectUnverifiedLoginToOtp`, `requireTwoFactor`, `twoFactorMethod` (`otp` / `totp`), `allowForgotPassword`, and `forgotPasswordMode` (`otp_reset` / `reset_link`).
   - When `requireTwoFactor` is enabled, `POST /auth/login` issues a `2fa` challenge (`two_factor_required`) and `AuthFlow` automatically routes the user to the `two_factor` screen before issuing RS256 session tokens.

---

## 7. Theming, Branding & Validation

- **Theme Precedence:** Explicit `AuthTheme` passed in Kotlin code (`AuthFlowConfig(theme = ...)`) overrides the remote UI preset; otherwise, the active Group from `GET /auth/config` is applied automatically.
- **Validation Engine:** Use `ValidationRule` (`Required`, `Email`, `Phone`, `MinLength`, `MaxLength`, `ContainsUppercase`, `ContainsDigit`, `ContainsSpecialChar`, `Matches`, `Custom`, etc.) with `ValidationMode` (`OnSubmit`, `OnChange`, `OnFocusLost`).
- **Password Policy Sync:** `minPasswordLength` configured in **Auth & Token Controls** is synced via `GET /auth/config` and enforced automatically during Sign Up.

---

## 8. Troubleshooting & Checklist

| Symptom | Cause & Fix |
| :--- | :--- |
| `401 Invalid token` on your own backend | Ensure `aud` matches your exact `projectId` (`proj_...`), `iss == "authkit-cloud"`, and `JWKS` URL is reachable from your backend. |
| Emulator can't reach localhost backend | Use `http://10.0.2.2:8080` instead of `http://127.0.0.1:8080` in `AuthKitConfig(baseUrl = ...)` on Android Emulator. |
| `Forgot password?` or `Sign up` hidden on mobile | Check both the screen's **Enabled** toggle and the **Auth Flow** toggles (`Allow Sign Up Flow`, `Allow Forgot Password Flow`) in your active UI Studio Group. |
| Updated UI Group not visible on mobile | Click **Save <Screen> Screen** and ensure the Group is **Active**, then reopen or refresh the app so `AuthKit.refreshRemoteConfig()` fetches the latest `GET /auth/config`. |
