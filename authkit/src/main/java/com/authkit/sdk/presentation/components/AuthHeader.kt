package com.authkit.sdk.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.authkit.sdk.R
import com.authkit.sdk.config.LoginBranding
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Reusable header component rendering an optional logo, title, and subtitle according to [branding].
 */
@Composable
fun AuthHeader(
    branding: LoginBranding,
    modifier: Modifier = Modifier
) {
    val theme = LocalAuthTheme.current
    val itemSpacing = branding.spacing ?: theme.spacing.small

    val titleText = branding.title ?: stringResource(R.string.authkit_default_title)
    val subtitleText = branding.subtitle ?: stringResource(R.string.authkit_default_subtitle)

    val hasLogo = branding.showLogo && (branding.logoContent != null || branding.logoResId != null)
    val hasTitle = branding.showTitle && titleText.isNotBlank()
    val hasSubtitle = branding.showSubtitle && subtitleText.isNotBlank()

    if (!hasLogo && !hasTitle && !hasSubtitle) return

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        if (hasLogo) {
            Box(
                modifier = Modifier
                    .align(branding.logoAlignment)
                    .testTag(AuthTestTags.HEADER_LOGO)
            ) {
                if (branding.logoContent != null) {
                    branding.logoContent.invoke()
                } else if (branding.logoResId != null) {
                    Image(
                        painter = painterResource(id = branding.logoResId),
                        contentDescription = branding.logoContentDescription,
                        modifier = Modifier.size(width = branding.logoWidth, height = branding.logoHeight)
                    )
                }
            }
            if (hasTitle || hasSubtitle) {
                Spacer(modifier = Modifier.height(theme.spacing.medium))
            }
        }

        if (hasTitle) {
            Text(
                text = titleText,
                style = branding.titleStyle ?: theme.typography.title,
                color = branding.titleColor ?: theme.colors.primaryText,
                textAlign = branding.textAlignment,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
                    .testTag(AuthTestTags.HEADER_TITLE)
            )
            if (hasSubtitle) {
                Spacer(modifier = Modifier.height(itemSpacing))
            }
        }

        if (hasSubtitle) {
            Text(
                text = subtitleText,
                style = branding.subtitleStyle ?: theme.typography.subtitle,
                color = branding.subtitleColor ?: theme.colors.secondaryText,
                textAlign = branding.textAlignment,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(AuthTestTags.HEADER_SUBTITLE)
            )
        }
    }
}
