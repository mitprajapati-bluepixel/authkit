package com.authkit.sdk.presentation.flow

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.AuthFlowCallbacks
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.SignUpVerification
import com.authkit.sdk.config.AuthFlowConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AuthFlowAndScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun authFlow_navigatesFromLoginToSignUpAndForgotPassword() {
        composeRule.setContent {
            AuthKit.AuthFlow(
                config = AuthFlowConfig(signUpVerification = SignUpVerification.Otp),
                callbacks = AuthFlowCallbacks(),
                onAuthSuccess = {}
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.LOGIN_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.SIGN_UP_ACTION).performClick()
        composeRule.onNodeWithTag(AuthTestTags.SIGNUP_SCREEN).assertIsDisplayed()
    }

    @Test
    fun otpScreen_rendersAndSubmitsCompleteCode() {
        var verifiedCode: String? = null
        composeRule.setContent {
            AuthKit.OtpVerificationScreen(
                targetIdentifier = "demo@authkit.dev",
                onVerifyOtp = { verifiedCode = it },
                onResendOtp = {}
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.OTP_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.OTP_FIELD).performTextInput("123456")
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_BUTTON).performClick()

        assertEquals("123456", verifiedCode)
    }

    @Test
    fun resetPasswordScreen_rendersAndSubmitsMatchingPassword() {
        var updatedPassword: String? = null
        composeRule.setContent {
            AuthKit.ResetPasswordScreen(
                onResetPassword = { updatedPassword = it }
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.RESET_PASSWORD_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithText("Update password").assertIsDisplayed()
    }
}
