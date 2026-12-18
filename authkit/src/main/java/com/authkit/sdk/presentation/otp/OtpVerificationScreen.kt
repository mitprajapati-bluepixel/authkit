package com.authkit.sdk.presentation.otp

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import com.authkit.sdk.R
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.config.OtpConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.presentation.components.AuthActionText
import com.authkit.sdk.presentation.components.AuthButton
import com.authkit.sdk.presentation.components.AuthCountdownText
import com.authkit.sdk.presentation.components.AuthErrorMessage
import com.authkit.sdk.presentation.components.AuthHeader
import com.authkit.sdk.presentation.components.AuthOtpField
import com.authkit.sdk.presentation.components.AuthScreenContainer
import com.authkit.sdk.theme.LocalAuthTheme

@Composable
internal fun OtpVerificationScreenContent(
    modifier: Modifier = Modifier,
    targetIdentifier: String,
    config: OtpConfig,
    requestState: AuthRequestState,
    onVerifyOtp: (String) -> Unit,
    onResendOtp: () -> Unit,
    onBack: (() -> Unit)?,
    onOtpEdited: (() -> Unit)?
) {
    AuthScreenContainer(
        theme = config.theme,
        layout = config.layout,
        screenTestTag = AuthTestTags.OTP_SCREEN,
        modifier = modifier
    ) {
        val theme = LocalAuthTheme.current
        val context = LocalContext.current
        val layout = config.layout
        val brandingSpacing = layout.brandingSpacing ?: theme.spacing.extraLarge
        val fieldSpacing = layout.fieldSpacing ?: theme.spacing.medium
        val buttonSpacing = layout.buttonSpacing ?: theme.spacing.large

        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current

        var otpValue by rememberSaveable { mutableStateOf("") }
        var otpError by remember { mutableStateOf<String?>(null) }
        var timerGeneration by rememberSaveable { mutableIntStateOf(0) }

        val invalidOtpText = stringResource(R.string.authkit_otp_invalid)

        val handleSubmit: () -> Unit = {
            if (!requestState.isLoading) {
                if (otpValue.length < config.length) {
                    otpError = invalidOtpText
                } else {
                    otpError = null
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onVerifyOtp(otpValue)
                }
            }
        }

        val subtitleText = config.branding.subtitle
            ?: "${stringResource(R.string.authkit_otp_subtitle_prefix)}$targetIdentifier"

        AuthHeader(
            branding = config.branding.copy(
                title = config.branding.title ?: stringResource(R.string.authkit_otp_title),
                subtitle = subtitleText
            )
        )

        Spacer(modifier = Modifier.height(brandingSpacing))

        AuthOtpField(
            otpValue = otpValue,
            onOtpChange = { value ->
                otpValue = value
                otpError = null
                onOtpEdited?.invoke()
            },
            length = config.length,
            enabled = !requestState.isLoading,
            errorMessage = otpError ?: requestState.otpError,
            onDone = handleSubmit
        )

        Spacer(modifier = Modifier.height(fieldSpacing))

        AuthCountdownText(
            timeoutSeconds = config.resendTimeoutSeconds,
            resendText = config.resendActionText ?: stringResource(R.string.authkit_otp_resend),
            countdownTextProvider = { seconds ->
                context.getString(R.string.authkit_otp_resend_countdown, seconds)
            },
            onResend = {
                timerGeneration += 1
                onResendOtp()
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
            config = config.submitButton.copy(
                text = config.submitButton.text ?: stringResource(R.string.authkit_otp_button)
            ),
            onClick = handleSubmit,
            isLoading = requestState.isLoading
        )

        if (config.backAction.visible && onBack != null) {
            Spacer(modifier = Modifier.height(fieldSpacing))
            AuthActionText(
                config = config.backAction.copy(
                    alignment = Alignment.CenterHorizontally,
                    enabled = config.backAction.enabled && !requestState.isLoading
                ),
                defaultText = stringResource(R.string.authkit_back_to_login),
                onClick = onBack
            )
        }
    }
}
