package com.authkit.sdk.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.authkit.sdk.config.TextFieldConfig

/**
 * Standard spacing tokens used by AuthKit layouts.
 */
@Immutable
data class AuthSpacing(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp
)

/**
 * Default values, color palettes, typography, and theme helpers for AuthKit.
 */
object AuthDefaults {

    val CornerRadius: Dp = 12.dp
    val ButtonHeight: Dp = 52.dp
    val TextFieldMinHeight: Dp = 56.dp
    val BorderThickness: Dp = 1.dp
    val FocusedBorderThickness: Dp = 1.5.dp

    /**
     * Clean, minimal light color palette (white background, black primary text and CTA).
     */
    fun lightColors(
        primary: Color = Color(0xFF111111),
        onPrimary: Color = Color(0xFFFFFFFF),
        secondary: Color = Color(0xFF52525B),
        background: Color = Color(0xFFFFFFFF),
        surface: Color = Color(0xFFFAFAFA),
        primaryText: Color = Color(0xFF111111),
        secondaryText: Color = Color(0xFF6B7280),
        error: Color = Color(0xFFDC2626),
        border: Color = Color(0xFFD1D5DB),
        focusedBorder: Color = primary,
        disabledBackground: Color = Color(0xFFF3F4F6),
        disabledText: Color = Color(0xFF9CA3AF),
        disabledBorder: Color = Color(0xFFE5E7EB)
    ): AuthColors = AuthColors(
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        background = background,
        surface = surface,
        primaryText = primaryText,
        secondaryText = secondaryText,
        error = error,
        border = border,
        focusedBorder = focusedBorder,
        disabledBackground = disabledBackground,
        disabledText = disabledText,
        disabledBorder = disabledBorder
    )

    /**
     * Modern dark color palette (near-black background, crisp white text, single accent).
     */
    fun darkColors(
        primary: Color = Color(0xFFFFFFFF),
        onPrimary: Color = Color(0xFF0A0A0A),
        secondary: Color = Color(0xFFA1A1AA),
        background: Color = Color(0xFF0A0A0A),
        surface: Color = Color(0xFF141414),
        primaryText: Color = Color(0xFFFAFAFA),
        secondaryText: Color = Color(0xFFA1A1AA),
        error: Color = Color(0xFFF87171),
        border: Color = Color(0xFF27272A),
        focusedBorder: Color = primary,
        disabledBackground: Color = Color(0xFF18181B),
        disabledText: Color = Color(0xFF71717A),
        disabledBorder: Color = Color(0xFF27272A)
    ): AuthColors = AuthColors(
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        background = background,
        surface = surface,
        primaryText = primaryText,
        secondaryText = secondaryText,
        error = error,
        border = border,
        focusedBorder = focusedBorder,
        disabledBackground = disabledBackground,
        disabledText = disabledText,
        disabledBorder = disabledBorder
    )

    /**
     * Default typography scale for AuthKit.
     */
    fun typography(fontFamily: FontFamily? = null): AuthTypography = AuthTypography(
        fontFamily = fontFamily,
        title = TextStyle(
            fontFamily = fontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 32.sp,
            letterSpacing = (-0.25).sp
        ),
        subtitle = TextStyle(
            fontFamily = fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 22.sp
        ),
        body = TextStyle(
            fontFamily = fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 22.sp
        ),
        label = TextStyle(
            fontFamily = fontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 18.sp
        ),
        button = TextStyle(
            fontFamily = fontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 20.sp
        ),
        caption = TextStyle(
            fontFamily = fontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 18.sp
        ),
        error = TextStyle(
            fontFamily = fontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 16.sp
        )
    )

    fun spacing(): AuthSpacing = AuthSpacing()

    /**
     * Creates an [AuthTheme] that inherits colors and typography from the host application's
     * [MaterialTheme].
     */
    @Composable
    fun fromMaterialTheme(
        cornerRadius: Dp = CornerRadius,
        spacing: AuthSpacing = spacing()
    ): AuthTheme {
        val colorScheme = MaterialTheme.colorScheme
        val m3Typography = MaterialTheme.typography
        return AuthTheme(
            colors = AuthColors(
                primary = colorScheme.primary,
                onPrimary = colorScheme.onPrimary,
                secondary = colorScheme.secondary,
                background = colorScheme.background,
                surface = colorScheme.surface,
                primaryText = colorScheme.onBackground,
                secondaryText = colorScheme.onSurfaceVariant,
                error = colorScheme.error,
                border = colorScheme.outline,
                focusedBorder = colorScheme.primary,
                disabledBackground = colorScheme.surfaceVariant.copy(alpha = 0.5f),
                disabledText = colorScheme.onSurface.copy(alpha = 0.38f),
                disabledBorder = colorScheme.outline.copy(alpha = 0.38f)
            ),
            typography = AuthTypography(
                fontFamily = m3Typography.bodyLarge.fontFamily,
                title = m3Typography.headlineSmall,
                subtitle = m3Typography.bodyMedium,
                body = m3Typography.bodyLarge,
                label = m3Typography.labelLarge,
                button = m3Typography.labelLarge,
                caption = m3Typography.bodySmall,
                error = m3Typography.bodySmall
            ),
            cornerRadius = cornerRadius,
            spacing = spacing
        )
    }

    /**
     * Default identifier field configuration for email login.
     */
    fun defaultIdentifierFieldConfig(): TextFieldConfig = TextFieldConfig(
        keyboardType = KeyboardType.Email,
        capitalization = KeyboardCapitalization.None,
        autoCorrectEnabled = false,
        singleLine = true
    )
}
