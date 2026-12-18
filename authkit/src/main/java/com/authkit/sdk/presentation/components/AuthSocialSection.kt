package com.authkit.sdk.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.api.model.SocialProvider
import com.authkit.sdk.config.SocialAuthConfig
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Optional social / SSO provider buttons section. Emits [onSocialClick] without bundling
 * third-party auth SDKs.
 */
@Composable
fun AuthSocialSection(
    config: SocialAuthConfig,
    onSocialClick: ((SocialProvider) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    if (!config.visible || config.providers.isEmpty() || onSocialClick == null) return

    val theme = LocalAuthTheme.current
    val dividerLabel = config.dividerText ?: stringResource(R.string.authkit_social_divider)
    val shape = RoundedCornerShape(theme.cornerRadius)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = theme.colors.border)
            Text(
                text = dividerLabel,
                style = theme.typography.caption,
                color = theme.colors.secondaryText,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = theme.colors.border)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            config.providers.forEach { provider ->
                val label = when (provider) {
                    SocialProvider.Google -> "Google"
                    SocialProvider.Apple -> "Apple"
                    SocialProvider.GitHub -> "GitHub"
                    is SocialProvider.Custom -> provider.label
                }
                OutlinedButton(
                    onClick = { onSocialClick(provider) },
                    enabled = enabled,
                    shape = shape,
                    border = BorderStroke(1.dp, theme.colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = theme.colors.primaryText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(AuthDefaults.ButtonHeight)
                ) {
                    Text(text = label, style = theme.typography.button)
                }
            }
        }
    }
}
