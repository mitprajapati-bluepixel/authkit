package com.authkit.demo.presentation.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.config.AuthFlowConfig
import com.authkit.sdk.config.LoginBranding
import kotlinx.coroutines.launch

@Composable
fun FullSdkAuthGateExample(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var lastToken by remember { mutableStateOf<String?>(null) }

    ExampleScaffold(
        title = "12. Full SDK (AuthGate)",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { modifier ->
        AuthKit.AuthGate(
            modifier = modifier,
            flowConfig = AuthFlowConfig(
                branding = LoginBranding(
                    title = "AuthGate SDK Demo",
                    subtitle = "Use demo@authkit.dev / Demo@123 (OTP: 123456)"
                ),
                identifierChannel = IdentifierChannel.EmailOrPhone
            )
        ) { session ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Authenticated via AuthKit SDK",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("User ID: ${session.user.id}")
                Text("Identifier: ${session.user.identifier}")
                Text("Token: ${lastToken ?: session.tokens.accessToken}")
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            lastToken = AuthKit.getValidAccessToken(forceRefresh = true)
                            snackbarHostState.showSnackbar("Token refreshed via SessionManager")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Force Refresh Access Token")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        scope.launch { AuthKit.logout() }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Logout (Clear Session)")
                }
            }
        }
    }
}
