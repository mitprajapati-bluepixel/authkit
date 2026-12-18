package com.authkit.sdk.config

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Configuration for the branding header of the login screen (logo, title, and subtitle).
 *
 * **Logo precedence rule:** If both [logoContent] and [logoResId] are provided,
 * [logoContent] takes precedence and [logoResId] is ignored.
 *
 * Any `null` text or styling property falls back to the active [com.authkit.sdk.theme.AuthTheme]
 * or the SDK's default localized string resources.
 */
data class LoginBranding(
    @param:DrawableRes val logoResId: Int? = null,
    val logoContent: (@Composable () -> Unit)? = null,
    val logoWidth: Dp = 64.dp,
    val logoHeight: Dp = 64.dp,
    val showLogo: Boolean = true,
    val logoAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    val logoContentDescription: String? = null,
    val title: String? = null,
    val subtitle: String? = null,
    val showTitle: Boolean = true,
    val showSubtitle: Boolean = true,
    val titleStyle: TextStyle? = null,
    val subtitleStyle: TextStyle? = null,
    val titleColor: Color? = null,
    val subtitleColor: Color? = null,
    val textAlignment: TextAlign = TextAlign.Center,
    val spacing: Dp? = null
)
