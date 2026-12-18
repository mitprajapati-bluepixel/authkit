package com.authkit.demo.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.authkit.demo.presentation.examples.AuthFlowLinkExample
import com.authkit.demo.presentation.examples.AuthFlowOtpExample
import com.authkit.demo.presentation.examples.AuthSimulationExample
import com.authkit.demo.presentation.examples.CustomBrandingExample
import com.authkit.demo.presentation.examples.CustomContentExample
import com.authkit.demo.presentation.examples.CustomValidationExample
import com.authkit.demo.presentation.examples.DarkThemeExample
import com.authkit.demo.presentation.examples.DefaultLoginExample
import com.authkit.demo.presentation.examples.FullSdkAuthGateExample
import com.authkit.demo.presentation.examples.LivePlaygroundExample
import com.authkit.demo.presentation.examples.StandaloneScreensExample
import com.authkit.demo.presentation.examples.UsernameLoginExample
import com.authkit.demo.presentation.home.DemoExampleItem
import com.authkit.demo.presentation.home.HomeScreen
import com.authkit.demo.presentation.success.SuccessScreen

object DemoRoutes {
    const val HOME = "home"
    const val DEFAULT_LOGIN = "example_default"
    const val CUSTOM_BRANDING = "example_branding"
    const val DARK_THEME = "example_dark"
    const val USERNAME_LOGIN = "example_username"
    const val CUSTOM_VALIDATION = "example_validation"
    const val AUTH_SIMULATION = "example_simulation"
    const val CUSTOM_CONTENT = "example_custom_content"
    const val LIVE_PLAYGROUND = "example_playground"
    const val AUTH_FLOW_OTP = "example_flow_otp"
    const val AUTH_FLOW_LINK = "example_flow_link"
    const val STANDALONE_SCREENS = "example_standalone"
    const val FULL_SDK_GATE = "example_full_sdk_gate"
    const val SUCCESS = "success/{identifier}"

    fun success(identifier: String): String = "success/${Uri.encode(identifier)}"
}

val DemoExamples = listOf(
    DemoExampleItem(
        route = DemoRoutes.DEFAULT_LOGIN,
        number = 1,
        title = "Default Login",
        description = "Simplest integration using default config, theme, and email validation."
    ),
    DemoExampleItem(
        route = DemoRoutes.CUSTOM_BRANDING,
        number = 2,
        title = "Custom Branding",
        description = "Custom logo, title, subtitle, primary color, labels, corner radius, and typography."
    ),
    DemoExampleItem(
        route = DemoRoutes.DARK_THEME,
        number = 3,
        title = "Dark Theme",
        description = "Near-black surface with crisp white text and a single sky-blue accent."
    ),
    DemoExampleItem(
        route = DemoRoutes.USERNAME_LOGIN,
        number = 4,
        title = "Username Login",
        description = "Replaces email with username, custom regex rules, and standard text keyboard."
    ),
    DemoExampleItem(
        route = DemoRoutes.CUSTOM_VALIDATION,
        number = 5,
        title = "Custom Validation",
        description = "Company email domain rule, password complexity, and live OnChange validation."
    ),
    DemoExampleItem(
        route = DemoRoutes.AUTH_SIMULATION,
        number = 6,
        title = "Authentication Flow Simulation",
        description = "ViewModel + StateFlow + FakeAuthRepository with loading, field errors, and navigation."
    ),
    DemoExampleItem(
        route = DemoRoutes.CUSTOM_CONTENT,
        number = 7,
        title = "Custom Content Slots",
        description = "Demonstrates beforeButtonContent and footerContent composable slots."
    ),
    DemoExampleItem(
        route = DemoRoutes.LIVE_PLAYGROUND,
        number = 8,
        title = "Live Customization Playground",
        description = "Modify branding, colors, corner radius, and toggles in real time."
    ),
    DemoExampleItem(
        route = DemoRoutes.AUTH_FLOW_OTP,
        number = 9,
        title = "Complete AuthFlow (OTP)",
        description = "End-to-end Login, Sign Up, Email/Phone switcher, OTP timer, Reset Password, and Social buttons."
    ),
    DemoExampleItem(
        route = DemoRoutes.AUTH_FLOW_LINK,
        number = 10,
        title = "Complete AuthFlow (Reset Link)",
        description = "Dark theme flow using email verification & password reset links."
    ),
    DemoExampleItem(
        route = DemoRoutes.STANDALONE_SCREENS,
        number = 11,
        title = "Standalone Auth Screens",
        description = "Use SignUp, ForgotPassword, OTP, ResetPassword, and LinkSent independently."
    ),
    DemoExampleItem(
        route = DemoRoutes.FULL_SDK_GATE,
        number = 12,
        title = "Full SDK (AuthGate & Session)",
        description = "AuthKit.initialize(), encrypted Keystore session persistence, token refresh, and AuthGate."
    )
)

@Composable
fun DemoNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = DemoRoutes.HOME
    ) {
        composable(DemoRoutes.HOME) {
            HomeScreen(
                examples = DemoExamples,
                onExampleClick = { route -> navController.navigate(route) }
            )
        }
        composable(DemoRoutes.DEFAULT_LOGIN) {
            DefaultLoginExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.CUSTOM_BRANDING) {
            CustomBrandingExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.DARK_THEME) {
            DarkThemeExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.USERNAME_LOGIN) {
            UsernameLoginExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.CUSTOM_VALIDATION) {
            CustomValidationExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.AUTH_SIMULATION) {
            AuthSimulationExample(
                onBack = { navController.popBackStack() },
                onNavigateToSuccess = { identifier ->
                    navController.navigate(DemoRoutes.success(identifier))
                }
            )
        }
        composable(DemoRoutes.CUSTOM_CONTENT) {
            CustomContentExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.LIVE_PLAYGROUND) {
            LivePlaygroundExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.AUTH_FLOW_OTP) {
            AuthFlowOtpExample(
                onBack = { navController.popBackStack() },
                onNavigateToSuccess = { identifier ->
                    navController.navigate(DemoRoutes.success(identifier))
                }
            )
        }
        composable(DemoRoutes.AUTH_FLOW_LINK) {
            AuthFlowLinkExample(
                onBack = { navController.popBackStack() },
                onNavigateToSuccess = { identifier ->
                    navController.navigate(DemoRoutes.success(identifier))
                }
            )
        }
        composable(DemoRoutes.STANDALONE_SCREENS) {
            StandaloneScreensExample(onBack = { navController.popBackStack() })
        }
        composable(DemoRoutes.FULL_SDK_GATE) {
            FullSdkAuthGateExample(onBack = { navController.popBackStack() })
        }
        composable(
            route = DemoRoutes.SUCCESS,
            arguments = listOf(navArgument("identifier") { type = NavType.StringType })
        ) { backStackEntry ->
            val identifier = backStackEntry.arguments?.getString("identifier").orEmpty()
            SuccessScreen(
                identifier = identifier,
                onReturnToPlayground = {
                    navController.popBackStack(DemoRoutes.HOME, inclusive = false)
                }
            )
        }
    }
}
