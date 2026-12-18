package com.authkit.demo.presentation.examples

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.config.ActionTextConfig
import com.authkit.sdk.config.LoginBranding
import com.authkit.sdk.config.LoginButtonConfig
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.config.TextFieldConfig
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.AuthTheme
import kotlinx.coroutines.launch

@Composable
fun LivePlaygroundExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var controlsExpanded by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf("Welcome back") }
    var subtitle by remember { mutableStateOf("Customize every part of AuthKit live") }
    var identifierLabel by remember { mutableStateOf("Email") }
    var identifierPlaceholder by remember { mutableStateOf("you@example.com") }
    var buttonText by remember { mutableStateOf("Sign in") }
    var isDark by remember { mutableStateOf(false) }
    var showLogo by remember { mutableStateOf(true) }
    var showForgotPassword by remember { mutableStateOf(true) }
    var showSignUp by remember { mutableStateOf(false) }
    var cornerRadiusDp by remember { mutableFloatStateOf(12f) }

    val colorChoices = listOf(
        Color(0xFF111111),
        Color(0xFF4F46E5),
        Color(0xFF0F766E),
        Color(0xFFDC2626),
        Color(0xFF0284C7)
    )
    var selectedPrimaryColor by remember { mutableStateOf(colorChoices[1]) }

    val resolvedTheme = if (isDark) {
        val accent = if (selectedPrimaryColor == Color(0xFF111111)) Color.White else selectedPrimaryColor
        val onAccent = if (accent == Color.White) Color(0xFF0A0A0A) else Color.White
        AuthTheme.dark(
            colors = AuthDefaults.darkColors(
                primary = accent,
                onPrimary = onAccent,
                focusedBorder = accent
            ),
            cornerRadius = cornerRadiusDp.dp
        )
    } else {
        AuthTheme.light(
            colors = AuthDefaults.lightColors(
                primary = selectedPrimaryColor,
                onPrimary = Color.White,
                focusedBorder = selectedPrimaryColor
            ),
            cornerRadius = cornerRadiusDp.dp
        )
    }

    ExampleScaffold(
        title = "8. Live Playground",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        Column(modifier = modifier.fillMaxSize()) {
            Surface(
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { controlsExpanded = !controlsExpanded }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Configuration Controls",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = { controlsExpanded = !controlsExpanded },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (controlsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Toggle controls"
                            )
                        }
                    }

                    AnimatedVisibility(visible = controlsExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = subtitle,
                                onValueChange = { subtitle = it },
                                label = { Text("Subtitle") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = identifierLabel,
                                    onValueChange = { identifierLabel = it },
                                    label = { Text("ID Label") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = identifierPlaceholder,
                                    onValueChange = { identifierPlaceholder = it },
                                    label = { Text("ID Placeholder") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = buttonText,
                                onValueChange = { buttonText = it },
                                label = { Text("Button Text") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "Primary Color",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                colorChoices.forEach { color ->
                                    val selected = color == selectedPrimaryColor
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .then(
                                                if (selected) {
                                                    Modifier.border(2.5.dp, Color(0xFF94A3B8), CircleShape)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { selectedPrimaryColor = color }
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "Corner Radius: ${cornerRadiusDp.toInt()} dp",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Slider(
                                    value = cornerRadiusDp,
                                    onValueChange = { cornerRadiusDp = it },
                                    valueRange = 0f..28f
                                )
                            }

                            ToggleRow("Dark theme", isDark) { isDark = it }
                            ToggleRow("Show logo", showLogo) { showLogo = it }
                            ToggleRow("Show forgot password", showForgotPassword) { showForgotPassword = it }
                            ToggleRow("Show sign up", showSignUp) { showSignUp = it }
                        }
                    }
                }
            }

            HorizontalDivider()

            // Real AuthKit.LoginScreen rendered live
            AuthKit.LoginScreen(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                config = LoginConfig(
                    theme = resolvedTheme,
                    branding = LoginBranding(
                        showLogo = showLogo,
                        logoContent = {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(cornerRadiusDp.dp))
                                    .background(resolvedTheme.colors.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Brand logo",
                                    tint = resolvedTheme.colors.onPrimary
                                )
                            }
                        },
                        title = title,
                        subtitle = subtitle
                    ),
                    identifierField = TextFieldConfig(
                        label = identifierLabel,
                        placeholder = identifierPlaceholder
                    ),
                    loginButton = LoginButtonConfig(text = buttonText),
                    forgotPasswordAction = ActionTextConfig(visible = showForgotPassword),
                    signUpAction = ActionTextConfig(visible = showSignUp)
                ),
                onLogin = { credentials ->
                    scope.launch {
                        snackbarHostState.showSnackbar("Live preview submitted: ${credentials.identifier}")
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
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
