package com.authkit.sdk.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Segmented toggle allowing the user to switch between Email and Phone authentication.
 */
@Composable
fun AuthChannelSwitcher(
    selectedChannel: SelectedChannel,
    onChannelSelected: (SelectedChannel) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val theme = LocalAuthTheme.current
    val outerShape = RoundedCornerShape(theme.cornerRadius)
    val innerShape = RoundedCornerShape((theme.cornerRadius - 2.dp).coerceAtLeast(4.dp))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(theme.colors.surface)
            .border(1.dp, theme.colors.border, outerShape)
            .padding(4.dp)
    ) {
        ChannelTab(
            label = stringResource(R.string.authkit_channel_email),
            selected = selectedChannel == SelectedChannel.Email,
            enabled = enabled,
            shape = innerShape,
            onClick = { onChannelSelected(SelectedChannel.Email) },
            modifier = Modifier
                .weight(1f)
                .testTag(AuthTestTags.CHANNEL_EMAIL_TAB)
        )
        ChannelTab(
            label = stringResource(R.string.authkit_channel_phone),
            selected = selectedChannel == SelectedChannel.Phone,
            enabled = enabled,
            shape = innerShape,
            onClick = { onChannelSelected(SelectedChannel.Phone) },
            modifier = Modifier
                .weight(1f)
                .testTag(AuthTestTags.CHANNEL_PHONE_TAB)
        )
    }
}

@Composable
private fun ChannelTab(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAuthTheme.current
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) theme.colors.primary else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = theme.typography.label.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) theme.colors.onPrimary else theme.colors.secondaryText
        )
    }
}
