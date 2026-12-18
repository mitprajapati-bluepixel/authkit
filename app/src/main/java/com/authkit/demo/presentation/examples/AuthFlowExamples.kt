package com.authkit.demo.presentation.examples

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.authkit.demo.data.FakeAuthRepository
import com.authkit.demo.data.FakeAuthResult
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.AuthFlowCallbacks
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.ForgotPasswordMode
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.api.model.SignUpVerification
import com.authkit.sdk.api.model.SocialProvider
import com.authkit.sdk.config.AuthFlowConfig
import com.authkit.sdk.config.LoginBranding
import com.authkit.sdk.config.OtpConfig
import com.authkit.sdk.config.SocialAuthConfig
import com.authkit.sdk.theme.AuthTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuthFlowOtpExample(
    onBack: () -> Unit,
    onNavigateToSuccess: (String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val repository = remember { FakeAuthRepository() }

    ExampleScaffold(
        title = "9. Complete AuthFlow (OTP)",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.AuthFlow(
            modifier = modifier,
            config = AuthFlowConfig(
                theme = AuthTheme.light(),
                branding = LoginBranding(
                    title = "AuthKit Flow",
                    subtitle = "Login, Sign Up (OTP: ${FakeAuthRepository.DEMO_OTP}), & Recovery"
                ),
                identifierChannel = IdentifierChannel.EmailOrPhone,
                signUpVerification = SignUpVerification.Otp,
                forgotPasswordMode = ForgotPasswordMode.OtpThenReset,
                otpConfig = OtpConfig(length = 6, resendTimeoutSeconds = 30),
                social = SocialAuthConfig(
                    visible = true,
                    providers = listOf(SocialProvider.Google, SocialProvider.Apple, SocialProvider.GitHub)
                )
            ),
            callbacks = AuthFlowCallbacks(
                onLogin = { credentials ->
                    when (val res = repository.login(credentials.identifier, credentials.password)) {
                        is FakeAuthResult.Success -> AuthResult.Success(Unit)
                        is FakeAuthResult.Failure -> AuthResult.Error(
                            message = res.generalError,
                            identifierError = res.identifierError,
                            passwordError = res.passwordError
                        )
                    }
                },
                onSignUp = {
                    delay(1000L)
                    AuthResult.Success(Unit)
                },
                onRequestForgotPassword = { _, _ ->
                    delay(1000L)
                    AuthResult.Success(Unit)
                },
                onVerifyOtp = { _, otp, _ ->
                    delay(800L)
                    if (otp == FakeAuthRepository.DEMO_OTP) {
                        AuthResult.Success(Unit)
                    } else {
                        AuthResult.Error(otpError = "Invalid OTP. Use ${FakeAuthRepository.DEMO_OTP} for demo.")
                    }
                },
                onResendOtp = { target, _ ->
                    delay(500L)
                    scope.launch { snackbarHostState.showSnackbar("OTP resent to $target (${FakeAuthRepository.DEMO_OTP})") }
                    AuthResult.Success(Unit)
                },
                onResetPassword = { _, _ ->
                    delay(1000L)
                    scope.launch { snackbarHostState.showSnackbar("Password updated! Please sign in.") }
                    AuthResult.Success(Unit)
                },
                onSocialLogin = { provider ->
                    scope.launch { snackbarHostState.showSnackbar("Social login clicked: $provider") }
                },
                onTermsClick = {
                    scope.launch { snackbarHostState.showSnackbar("Terms of Service clicked") }
                },
                onPrivacyClick = {
                    scope.launch { snackbarHostState.showSnackbar("Privacy Policy clicked") }
                }
            ),
            onAuthSuccess = { result ->
                onNavigateToSuccess("${result.identifier} (${result.type})")
            }
        )
    }
}

@Composable
fun AuthFlowLinkExample(
    onBack: () -> Unit,
    onNavigateToSuccess: (String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ExampleScaffold(
        title = "10. AuthFlow (Reset Link)",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.AuthFlow(
            modifier = modifier,
            config = AuthFlowConfig(
                theme = AuthTheme.dark(),
                branding = LoginBranding(
                    title = "Nightfall Auth",
                    subtitle = "Email link verification & password reset"
                ),
                identifierChannel = IdentifierChannel.Email,
                signUpVerification = SignUpVerification.Link,
                forgotPasswordMode = ForgotPasswordMode.ResetLink
            ),
            callbacks = AuthFlowCallbacks(
                onLogin = {
                    delay(1000L)
                    AuthResult.Success(Unit)
                },
                onSignUp = {
                    delay(1000L)
                    AuthResult.Success(Unit)
                },
                onRequestForgotPassword = { _, _ ->
                    delay(1000L)
                    AuthResult.Success(Unit)
                },
                onResendLink = { target, _ ->
                    delay(500L)
                    scope.launch { snackbarHostState.showSnackbar("Link resent to $target") }
                    AuthResult.Success(Unit)
                }
            ),
            onAuthSuccess = { result ->
                onNavigateToSuccess(result.identifier)
            }
        )
    }
}

@Composable
fun StandaloneScreensExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val tabs = listOf("Sign Up", "Forgot", "OTP", "Reset", "Link Sent")
    var selectedTab by remember { mutableIntStateOf(0) }

    ExampleScaffold(
        title = "11. Standalone Screens",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        Column(modifier = modifier.fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> AuthKit.SignUpScreen(
                    modifier = Modifier.weight(1f),
                    onSignUp = { data ->
                        scope.launch { snackbarHostState.showSnackbar("SignUp submitted: ${data.identifier}") }
                    },
                    onSignInClick = {
                        scope.launch { snackbarHostState.showSnackbar("Sign in clicked") }
                    }
                )
                1 -> AuthKit.ForgotPasswordScreen(
                    modifier = Modifier.weight(1f),
                    onSubmit = { id, channel ->
                        scope.launch { snackbarHostState.showSnackbar("Forgot submitted ($channel): $id") }
                    },
                    onBackToLogin = {
                        scope.launch { snackbarHostState.showSnackbar("Back to login clicked") }
                    }
                )
                2 -> AuthKit.OtpVerificationScreen(
                    targetIdentifier = "demo@authkit.dev",
                    modifier = Modifier.weight(1f),
                    onVerifyOtp = { otp ->
                        scope.launch { snackbarHostState.showSnackbar("OTP entered: $otp") }
                    },
                    onResendOtp = {
                        scope.launch { snackbarHostState.showSnackbar("Resend OTP clicked") }
                    },
                    onBack = {
                        scope.launch { snackbarHostState.showSnackbar("Back clicked") }
                    }
                )
                3 -> AuthKit.ResetPasswordScreen(
                    modifier = Modifier.weight(1f),
                    onResetPassword = { _ ->
                        scope.launch { snackbarHostState.showSnackbar("Password reset submitted") }
                    }
                )
                4 -> AuthKit.LinkSentScreen(
                    targetIdentifier = "demo@authkit.dev",
                    modifier = Modifier.weight(1f),
                    onResendLink = {
                        scope.launch { snackbarHostState.showSnackbar("Resend link clicked") }
                    },
                    onBackToLogin = {
                        scope.launch { snackbarHostState.showSnackbar("Back to login clicked") }
                    }
                )
            }
        }
    }
}
