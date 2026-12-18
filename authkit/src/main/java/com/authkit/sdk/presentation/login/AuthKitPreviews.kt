package com.authkit.sdk.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.config.ActionTextConfig
import com.authkit.sdk.config.LoginBranding
import com.authkit.sdk.config.LoginButtonConfig
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.config.TextFieldConfig
import com.authkit.sdk.presentation.components.AuthButton
import com.authkit.sdk.presentation.components.AuthTextField
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.AuthTheme
import com.authkit.sdk.theme.AuthThemeProvider

@Preview(showBackground = true, name = "Default Light Login")
@Composable
private fun PreviewDefaultLightLogin() {
    AuthKit.LoginScreen(
        config = LoginConfig(theme = AuthTheme.light()),
        onLogin = {},
        onForgotPassword = {}
    )
}

@Preview(showBackground = true, name = "Dark Theme Login")
@Composable
private fun PreviewDarkLogin() {
    val accent = Color(0xFF38BDF8)
    AuthKit.LoginScreen(
        config = LoginConfig(
            theme = AuthTheme.dark(
                colors = AuthDefaults.darkColors(
                    primary = accent,
                    onPrimary = Color(0xFF042F2E),
                    focusedBorder = accent
                )
            ),
            signUpAction = ActionTextConfig(visible = true)
        ),
        onLogin = {},
        onForgotPassword = {},
        onSignUp = {}
    )
}

@Preview(showBackground = true, name = "Custom Branding Login")
@Composable
private fun PreviewCustomBrandingLogin() {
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
                logoContent = {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(brandColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Acme Logo",
                            tint = Color.White
                        )
                    }
                },
                title = "Acme Workspace",
                subtitle = "Sign in with your corporate account"
            ),
            loginButton = LoginButtonConfig(text = "Continue")
        ),
        onLogin = {},
        onForgotPassword = {}
    )
}

@Preview(showBackground = true, name = "Loading State Login")
@Composable
private fun PreviewLoadingStateLogin() {
    AuthKit.LoginScreen(
        initialIdentifier = "demo@authkit.dev",
        requestState = LoginRequestState(isLoading = true),
        config = LoginConfig(
            theme = AuthTheme.light(),
            loginButton = LoginButtonConfig(loadingText = "Signing in...")
        ),
        onLogin = {},
        onForgotPassword = {}
    )
}

@Preview(showBackground = true, name = "External API Error State")
@Composable
private fun PreviewExternalErrorLogin() {
    AuthKit.LoginScreen(
        initialIdentifier = "user@example.com",
        requestState = LoginRequestState(
            errorMessage = "Invalid credentials. Please check your email and password."
        ),
        config = LoginConfig(theme = AuthTheme.light()),
        onLogin = {},
        onForgotPassword = {}
    )
}

@Preview(showBackground = true, name = "Validation Error TextField")
@Composable
private fun PreviewValidationErrorField() {
    AuthThemeProvider(theme = AuthTheme.light()) {
        Box(modifier = Modifier.padding(16.dp)) {
            AuthTextField(
                value = "invalid-email",
                onValueChange = {},
                config = TextFieldConfig(
                    label = "Work Email",
                    placeholder = "name@company.com",
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Person, contentDescription = null)
                    }
                ),
                errorMessage = "Enter a valid email address"
            )
        }
    }
}

@Preview(showBackground = true, name = "Customized Login Button")
@Composable
private fun PreviewCustomButton() {
    AuthThemeProvider(theme = AuthTheme.light()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            AuthButton(
                config = LoginButtonConfig(
                    text = "Sign in securely",
                    backgroundColor = Color(0xFF0F766E),
                    textColor = Color.White,
                    cornerRadius = 24.dp
                ),
                onClick = {}
            )
        }
    }
}
