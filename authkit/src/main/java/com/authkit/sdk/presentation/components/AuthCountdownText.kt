package com.authkit.sdk.presentation.components

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.LocalAuthTheme
import kotlinx.coroutines.delay

/**
 * Resend button with an automatic countdown timer.
 */
@Composable
fun AuthCountdownText(
    timeoutSeconds: Int,
    resendText: String,
    countdownTextProvider: (Int) -> String,
    onResend: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    timerKey: Any = Unit
) {
    val theme = LocalAuthTheme.current
    var remainingSeconds by rememberSaveable(timerKey) { mutableIntStateOf(timeoutSeconds) }

    LaunchedEffect(timerKey, remainingSeconds) {
        if (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    val canResend = remainingSeconds <= 0 && enabled

    TextButton(
        onClick = {
            if (canResend) {
                remainingSeconds = timeoutSeconds
                onResend()
            }
        },
        enabled = canResend,
        modifier = modifier.testTag(AuthTestTags.OTP_RESEND_BUTTON)
    ) {
        Text(
            text = if (remainingSeconds > 0) countdownTextProvider(remainingSeconds) else resendText,
            style = theme.typography.caption,
            color = if (canResend) theme.colors.primary else theme.colors.secondaryText
        )
    }
}
