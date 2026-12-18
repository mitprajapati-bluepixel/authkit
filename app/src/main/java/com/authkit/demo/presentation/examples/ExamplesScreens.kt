package com.authkit.demo.presentation.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.authkit.demo.data.FakeAuthRepository
import com.authkit.demo.presentation.login.AuthSimulationEvent
import com.authkit.demo.presentation.login.AuthSimulationViewModel
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.config.ActionTextConfig
import com.authkit.sdk.config.LoginBranding
import com.authkit.sdk.config.LoginButtonConfig
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.config.PasswordFieldConfig
import com.authkit.sdk.config.TextFieldConfig
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.domain.validation.ValidationMode
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.AuthTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExampleScaffold(
    title: String,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}

@Composable
fun DefaultLoginExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ExampleScaffold(
        title = "1. Default Login",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.LoginScreen(
            modifier = modifier,
            onLogin = { credentials ->
                scope.launch {
                    snackbarHostState.showSnackbar("Submitted for ${credentials.identifier}")
                }
            },
            onForgotPassword = {
                scope.launch {
                    snackbarHostState.showSnackbar("Forgot password clicked")
                }
            }
        )
    }
}

@Composable
fun CustomBrandingExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val brandPrimary = Color(0xFF4F46E5)

    val customTheme = AuthTheme.light(
        colors = AuthDefaults.lightColors(
            primary = brandPrimary,
            focusedBorder = brandPrimary
        ),
        typography = AuthDefaults.typography(fontFamily = FontFamily.Serif).copy(
            title = AuthDefaults.typography(fontFamily = FontFamily.Serif).title.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        ),
        cornerRadius = 18.dp
    )

    ExampleScaffold(
        title = "2. Custom Branding",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.LoginScreen(
            modifier = modifier,
            config = LoginConfig(
                theme = customTheme,
                branding = LoginBranding(
                    logoContent = {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(brandPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Acme Logo",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    },
                    title = "Acme Studio",
                    subtitle = "Sign in to access your design workspace"
                ),
                identifierField = TextFieldConfig(
                    label = "Work Email",
                    placeholder = "alex@acmestudio.com",
                    leadingIcon = {
                        Icon(Icons.Outlined.Business, contentDescription = null)
                    }
                ),
                passwordField = PasswordFieldConfig(
                    fieldConfig = TextFieldConfig(
                        label = "Workspace Passkey",
                        placeholder = "Enter passkey",
                        keyboardType = KeyboardType.Password,
                        leadingIcon = {
                            Icon(Icons.Outlined.Lock, contentDescription = null)
                        }
                    )
                ),
                loginButton = LoginButtonConfig(
                    text = "Continue to Workspace",
                    cornerRadius = 28.dp
                )
            ),
            onLogin = { credentials ->
                scope.launch {
                    snackbarHostState.showSnackbar("Acme login submitted for ${credentials.identifier}")
                }
            },
            onForgotPassword = {
                scope.launch {
                    snackbarHostState.showSnackbar("Reset workspace passkey")
                }
            }
        )
    }
}

@Composable
fun DarkThemeExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF38BDF8)

    ExampleScaffold(
        title = "3. Dark Theme",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.LoginScreen(
            modifier = modifier,
            config = LoginConfig(
                theme = AuthTheme.dark(
                    colors = AuthDefaults.darkColors(
                        primary = accent,
                        onPrimary = Color(0xFF082F49),
                        focusedBorder = accent
                    )
                ),
                branding = LoginBranding(
                    title = "Nightfall",
                    subtitle = "Sign in to your dark mode workspace"
                ),
                signUpAction = ActionTextConfig(visible = true)
            ),
            onLogin = { credentials ->
                scope.launch {
                    snackbarHostState.showSnackbar("Dark theme login: ${credentials.identifier}")
                }
            },
            onForgotPassword = {
                scope.launch { snackbarHostState.showSnackbar("Forgot password clicked") }
            },
            onSignUp = {
                scope.launch { snackbarHostState.showSnackbar("Sign up clicked") }
            }
        )
    }
}

@Composable
fun UsernameLoginExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ExampleScaffold(
        title = "4. Username Login",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.LoginScreen(
            modifier = modifier,
            config = LoginConfig(
                theme = AuthTheme.light(),
                branding = LoginBranding(
                    title = "Player Sign In",
                    subtitle = "Use your handle instead of an email"
                ),
                identifierField = TextFieldConfig(
                    label = "Username",
                    placeholder = "e.g. pixel_knight",
                    keyboardType = KeyboardType.Text,
                    leadingIcon = {
                        Icon(Icons.Outlined.Badge, contentDescription = null)
                    },
                    showClearButton = true
                )
            ),
            validation = LoginValidationConfig(
                identifierRules = listOf(
                    ValidationRule.Required("Username is required"),
                    ValidationRule.MinLength(3, "Username must be at least 3 characters"),
                    ValidationRule.Regex("^[a-zA-Z0-9_]+$", "Only letters, numbers, and underscores allowed")
                ),
                passwordRules = listOf(
                    ValidationRule.Required("Password is required")
                )
            ),
            onLogin = { credentials ->
                scope.launch {
                    snackbarHostState.showSnackbar("Welcome, @${credentials.identifier}")
                }
            },
            onForgotPassword = {
                scope.launch { snackbarHostState.showSnackbar("Recover account") }
            }
        )
    }
}

@Composable
fun CustomValidationExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ExampleScaffold(
        title = "5. Custom Validation",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.LoginScreen(
            modifier = modifier,
            config = LoginConfig(
                theme = AuthTheme.light(),
                branding = LoginBranding(
                    title = "Enterprise SSO",
                    subtitle = "Live validation (OnChange) with company domain rules"
                ),
                identifierField = TextFieldConfig(
                    label = "Company Email",
                    placeholder = "name@company.com",
                    supportingText = "Must end with @company.com"
                ),
                passwordField = PasswordFieldConfig(
                    fieldConfig = TextFieldConfig(
                        label = "Password",
                        placeholder = "Min 8 chars, upper, number, special",
                        keyboardType = KeyboardType.Password,
                        supportingText = "At least 8 characters with uppercase, number & symbol"
                    )
                )
            ),
            validation = LoginValidationConfig(
                identifierRules = listOf(
                    ValidationRule.Required("Company email is required"),
                    ValidationRule.Email("Enter a valid email address"),
                    ValidationRule.Custom("Please use your @company.com email") { value ->
                        value.trim().endsWith("@company.com", ignoreCase = true)
                    }
                ),
                passwordRules = listOf(
                    ValidationRule.Required("Password is required"),
                    ValidationRule.MinLength(8, "Password must be at least 8 characters"),
                    ValidationRule.ContainsUppercase("Include at least one uppercase letter"),
                    ValidationRule.ContainsNumber("Include at least one number"),
                    ValidationRule.ContainsSpecialCharacter("Include at least one special character")
                ),
                validationMode = ValidationMode.OnChange
            ),
            onLogin = { credentials ->
                scope.launch {
                    snackbarHostState.showSnackbar("Validated enterprise user: ${credentials.identifier}")
                }
            },
            onForgotPassword = {
                scope.launch { snackbarHostState.showSnackbar("Contact IT helpdesk") }
            }
        )
    }
}

@Composable
fun AuthSimulationExample(
    onBack: () -> Unit,
    onNavigateToSuccess: (String) -> Unit,
    viewModel: AuthSimulationViewModel = viewModel()
) {
    val requestState by viewModel.requestState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is AuthSimulationEvent.NavigateToSuccess -> {
                    onNavigateToSuccess(event.identifier)
                }
            }
        }
    }

    ExampleScaffold(
        title = "6. Auth Flow Simulation",
        onBack = onBack
    ) { modifier ->
        AuthKit.LoginScreen(
            modifier = modifier,
            config = LoginConfig(
                theme = AuthTheme.light(),
                branding = LoginBranding(
                    title = "Simulated Sign In",
                    subtitle = "Connects AuthKit to a ViewModel + FakeAuthRepository"
                ),
                loginButton = LoginButtonConfig(
                    text = "Sign in",
                    loadingText = "Authenticating..."
                )
            ),
            requestState = requestState,
            initialIdentifier = FakeAuthRepository.DEMO_EMAIL,
            onLogin = viewModel::login,
            onForgotPassword = {},
            onIdentifierChange = { viewModel.onIdentifierChanged() },
            onPasswordChange = { viewModel.onPasswordChanged() },
            beforeButtonContent = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Demo credentials",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Success: ${FakeAuthRepository.DEMO_EMAIL} / ${FakeAuthRepository.DEMO_PASSWORD}\n" +
                                "Field error: ${FakeAuthRepository.LOCKED_EMAIL} (or wrong password)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun CustomContentExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ExampleScaffold(
        title = "7. Custom Content Slots",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.LoginScreen(
            modifier = modifier,
            config = LoginConfig(
                theme = AuthTheme.light(),
                branding = LoginBranding(
                    title = "Welcome to Horizon",
                    subtitle = "Demonstrating header, pre-button, and footer slots"
                ),
                signUpAction = ActionTextConfig(visible = true)
            ),
            onLogin = { credentials ->
                scope.launch {
                    snackbarHostState.showSnackbar("Signed in: ${credentials.identifier}")
                }
            },
            onForgotPassword = {
                scope.launch { snackbarHostState.showSnackbar("Forgot password") }
            },
            onSignUp = {
                scope.launch { snackbarHostState.showSnackbar("Create account") }
            },
            beforeButtonContent = {
                Text(
                    text = "Protected by hardware-backed session encryption",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0F766E),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            footerContent = {
                Text(
                    text = "By continuing, you agree to our Terms of Service and Privacy Policy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }
        )
    }
}
