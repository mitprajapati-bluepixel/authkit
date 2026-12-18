package com.authkit.sdk.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

/**
 * Complete theme configuration for AuthKit UI components.
 *
 * Scoped strictly to AuthKit content via [AuthThemeProvider] without modifying the host
 * application's global [androidx.compose.material3.MaterialTheme].
 */
@Immutable
data class AuthTheme(
    val colors: AuthColors = AuthDefaults.lightColors(),
    val typography: AuthTypography = AuthDefaults.typography(),
    val cornerRadius: Dp = AuthDefaults.CornerRadius,
    val spacing: AuthSpacing = AuthDefaults.spacing()
) {
    companion object {
        /**
         * Creates a default light [AuthTheme].
         */
        fun light(
            colors: AuthColors = AuthDefaults.lightColors(),
            typography: AuthTypography = AuthDefaults.typography(),
            cornerRadius: Dp = AuthDefaults.CornerRadius,
            spacing: AuthSpacing = AuthDefaults.spacing()
        ): AuthTheme = AuthTheme(
            colors = colors,
            typography = typography,
            cornerRadius = cornerRadius,
            spacing = spacing
        )

        /**
         * Creates a default dark [AuthTheme].
         */
        fun dark(
            colors: AuthColors = AuthDefaults.darkColors(),
            typography: AuthTypography = AuthDefaults.typography(),
            cornerRadius: Dp = AuthDefaults.CornerRadius,
            spacing: AuthSpacing = AuthDefaults.spacing()
        ): AuthTheme = AuthTheme(
            colors = colors,
            typography = typography,
            cornerRadius = cornerRadius,
            spacing = spacing
        )
    }
}

internal val LocalAuthTheme = staticCompositionLocalOf { AuthTheme() }

/**
 * Provides an [AuthTheme] to AuthKit composables within [content].
 * If [theme] is `null`, selects [AuthTheme.light] or [AuthTheme.dark] based on system theme.
 */
@Composable
internal fun AuthThemeProvider(
    theme: AuthTheme?,
    content: @Composable () -> Unit
) {
    val resolvedTheme = theme ?: if (isSystemInDarkTheme()) {
        AuthTheme.dark()
    } else {
        AuthTheme.light()
    }
    CompositionLocalProvider(LocalAuthTheme provides resolvedTheme) {
        content()
    }
}
