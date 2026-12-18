package com.authkit.sdk.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Displays a general authentication error banner with an icon and accessible live-region semantics.
 */
@Composable
fun AuthErrorMessage(
    message: String?,
    modifier: Modifier = Modifier,
    textColor: Color? = null,
    textStyle: TextStyle? = null
) {
    if (message.isNullOrBlank()) return

    val theme = LocalAuthTheme.current
    val resolvedErrorColor = textColor ?: theme.colors.error
    val shape = RoundedCornerShape(theme.cornerRadius)
    val errorPrefix = stringResource(R.string.authkit_error_prefix)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(resolvedErrorColor.copy(alpha = 0.08f))
            .border(width = 1.dp, color = resolvedErrorColor.copy(alpha = 0.35f), shape = shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            }
            .testTag(AuthTestTags.GENERAL_ERROR_MESSAGE),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = errorPrefix,
            tint = resolvedErrorColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = message,
            color = resolvedErrorColor,
            style = textStyle ?: theme.typography.error
        )
    }
}
