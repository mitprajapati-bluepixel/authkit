package com.authkit.sdk.presentation.link

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.config.LinkSentConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.presentation.components.AuthButton
import com.authkit.sdk.presentation.components.AuthCountdownText
import com.authkit.sdk.presentation.components.AuthErrorMessage
import com.authkit.sdk.presentation.components.AuthHeader
import com.authkit.sdk.presentation.components.AuthScreenContainer
import com.authkit.sdk.theme.LocalAuthTheme

@Composable
internal fun LinkSentScreenContent(
    modifier: Modifier = Modifier,
    targetIdentifier: String,
    config: LinkSentConfig,
    requestState: AuthRequestState,
    onResendLink: () -> Unit,
    onBackToLogin: () -> Unit
) {
    AuthScreenContainer(
        theme = config.theme,
        layout = config.layout,
        screenTestTag = AuthTestTags.LINK_SENT_SCREEN,
        modifier = modifier
    ) {
        val theme = LocalAuthTheme.current
        val context = LocalContext.current
        val layout = config.layout
        val fieldSpacing = layout.fieldSpacing ?: theme.spacing.medium
        val buttonSpacing = layout.buttonSpacing ?: theme.spacing.large
        var timerGeneration by rememberSaveable { mutableIntStateOf(0) }

        val defaultLogo: (@Composable () -> Unit) = {
            Icon(
                imageVector = Icons.Outlined.MarkEmailRead,
                contentDescription = null,
                tint = theme.colors.primary,
                modifier = Modifier.size(64.dp)
            )
        }

        AuthHeader(
            branding = config.branding.copy(
                logoContent = config.branding.logoContent ?: defaultLogo,
                title = config.branding.title ?: stringResource(R.string.authkit_link_sent_title),
                subtitle = config.branding.subtitle
                    ?: "${stringResource(R.string.authkit_link_sent_subtitle_prefix)}$targetIdentifier"
            )
        )

        Spacer(modifier = Modifier.height(fieldSpacing))

        AuthCountdownText(
            timeoutSeconds = config.resendTimeoutSeconds,
            resendText = config.resendActionText ?: stringResource(R.string.authkit_link_sent_resend),
            countdownTextProvider = { seconds ->
                context.getString(R.string.authkit_link_sent_resend_countdown, seconds)
            },
            onResend = {
                timerGeneration += 1
                onResendLink()
            },
            enabled = !requestState.isLoading,
            timerKey = timerGeneration
        )

        if (!requestState.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthErrorMessage(message = requestState.errorMessage)
        }

        Spacer(modifier = Modifier.height(buttonSpacing))

        AuthButton(
            config = config.primaryButton.copy(
                text = config.primaryButton.text ?: stringResource(R.string.authkit_back_to_login)
            ),
            onClick = onBackToLogin,
            isLoading = requestState.isLoading
        )
    }
}
