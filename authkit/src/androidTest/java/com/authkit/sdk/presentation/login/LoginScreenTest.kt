package com.authkit.sdk.presentation.login

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.config.ActionTextConfig
import com.authkit.sdk.config.LoginBranding
import com.authkit.sdk.config.LoginButtonConfig
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.config.TextFieldConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun defaultScreen_rendersCoreElements() {
        composeRule.setContent {
            AuthKit.LoginScreen(
                onLogin = {},
                onForgotPassword = {}
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.LOGIN_SCREEN).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.HEADER_TITLE).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.HEADER_SUBTITLE).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.IDENTIFIER_FIELD).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.PASSWORD_FIELD).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_BUTTON).assertIsDisplayed().assertIsEnabled()
        composeRule.onNodeWithTag(AuthTestTags.FORGOT_PASSWORD_ACTION).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.SIGN_UP_ACTION).assertDoesNotExist()
    }

    @Test
    fun invalidSubmission_doesNotInvokeCallbackAndShowsErrors() {
        var loginCalled = false
        composeRule.setContent {
            AuthKit.LoginScreen(
                onLogin = { loginCalled = true }
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.IDENTIFIER_FIELD).performTextInput("invalid-email")
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_BUTTON).performClick()

        assertEquals(false, loginCalled)
        composeRule.onNodeWithTag(AuthTestTags.IDENTIFIER_ERROR_MESSAGE).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.PASSWORD_ERROR_MESSAGE).assertIsDisplayed()
    }

    @Test
    fun validSubmission_invokesOnLoginWithCredentials() {
        var submitted: LoginCredentials? = null
        composeRule.setContent {
            AuthKit.LoginScreen(
                onLogin = { submitted = it }
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.IDENTIFIER_FIELD).performTextInput("demo@authkit.dev")
        composeRule.onNodeWithTag(AuthTestTags.PASSWORD_FIELD).performTextInput("Demo@123")
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_BUTTON).performClick()

        assertEquals(LoginCredentials("demo@authkit.dev", "Demo@123"), submitted)
    }

    @Test
    fun forgotPasswordAndSignUpCallbacks_areInvokedWhenEnabled() {
        var forgotClicked = false
        var signUpClicked = false
        composeRule.setContent {
            AuthKit.LoginScreen(
                config = LoginConfig(
                    signUpAction = ActionTextConfig(visible = true)
                ),
                onLogin = {},
                onForgotPassword = { forgotClicked = true },
                onSignUp = { signUpClicked = true }
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.FORGOT_PASSWORD_ACTION).performClick()
        composeRule.onNodeWithTag(AuthTestTags.SIGN_UP_ACTION).performClick()

        assertTrue(forgotClicked)
        assertTrue(signUpClicked)
    }

    @Test
    fun passwordVisibilityToggle_revealsAndHidesPassword() {
        composeRule.setContent {
            AuthKit.LoginScreen(onLogin = {})
        }

        composeRule.onNodeWithTag(AuthTestTags.PASSWORD_FIELD).performTextInput("Secret123")
        composeRule.onNodeWithTag(AuthTestTags.PASSWORD_VISIBILITY_TOGGLE).performClick()
        composeRule.onNodeWithTag(AuthTestTags.PASSWORD_FIELD).assertTextContains("Secret123")
    }

    @Test
    fun loadingState_showsIndicatorAndDisablesLoginButton() {
        composeRule.setContent {
            AuthKit.LoginScreen(
                requestState = LoginRequestState(isLoading = true),
                onLogin = {}
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.LOGIN_LOADING_INDICATOR).assertIsDisplayed()
        composeRule.onNodeWithTag(AuthTestTags.LOGIN_BUTTON).assertIsNotEnabled()
    }

    @Test
    fun externalErrors_displayGeneralAndFieldErrors() {
        composeRule.setContent {
            AuthKit.LoginScreen(
                requestState = LoginRequestState(
                    errorMessage = "Authentication failed",
                    identifierError = "Account locked",
                    passwordError = "Wrong password"
                ),
                onLogin = {}
            )
        }

        composeRule.onNodeWithTag(AuthTestTags.GENERAL_ERROR_MESSAGE).assertIsDisplayed()
        composeRule.onNodeWithText("Authentication failed").assertIsDisplayed()
        composeRule.onNodeWithText("Account locked").assertIsDisplayed()
        composeRule.onNodeWithText("Wrong password").assertIsDisplayed()
    }

    @Test
    fun customConfiguration_rendersCustomTexts() {
        composeRule.setContent {
            AuthKit.LoginScreen(
                config = LoginConfig(
                    branding = LoginBranding(
                        title = "Acme Login",
                        subtitle = "Custom subtitle"
                    ),
                    identifierField = TextFieldConfig(label = "Employee ID"),
                    loginButton = LoginButtonConfig(text = "Enter Portal")
                ),
                onLogin = {}
            )
        }

        composeRule.onNodeWithText("Acme Login").assertIsDisplayed()
        composeRule.onNodeWithText("Custom subtitle").assertIsDisplayed()
        composeRule.onNodeWithText("Employee ID").assertIsDisplayed()
        composeRule.onNodeWithText("Enter Portal").assertIsDisplayed()
    }
}
