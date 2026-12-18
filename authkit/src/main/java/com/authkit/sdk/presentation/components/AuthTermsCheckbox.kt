package com.authkit.sdk.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.authkit.sdk.R
import com.authkit.sdk.config.TermsConfig
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Terms of Service & Privacy Policy acceptance checkbox with clickable legal links.
 */
@Composable
fun AuthTermsCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    config: TermsConfig,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorMessage: String? = null,
    onTermsClick: (() -> Unit)? = null,
    onPrivacyClick: (() -> Unit)? = null
) {
    if (!config.visible) return

    val theme = LocalAuthTheme.current
    val prefix = config.prefixText ?: stringResource(R.string.authkit_terms_prefix)
    val terms = config.termsText ?: stringResource(R.string.authkit_terms_link)
    val andText = config.andText ?: stringResource(R.string.authkit_terms_and)
    val privacy = config.privacyText ?: stringResource(R.string.authkit_privacy_link)

    val annotated = buildAnnotatedString {
        append(prefix)
        pushStringAnnotation(tag = "TERMS", annotation = "terms")
        withStyle(
            SpanStyle(
                color = theme.colors.primary,
                textDecoration = TextDecoration.Underline
            )
        ) {
            append(terms)
        }
        pop()
        append(andText)
        pushStringAnnotation(tag = "PRIVACY", annotation = "privacy")
        withStyle(
            SpanStyle(
                color = theme.colors.primary,
                textDecoration = TextDecoration.Underline
            )
        ) {
            append(privacy)
        }
        pop()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                colors = CheckboxDefaults.colors(
                    checkedColor = theme.colors.primary,
                    checkmarkColor = theme.colors.onPrimary,
                    uncheckedColor = if (!errorMessage.isNullOrBlank()) theme.colors.error else theme.colors.border
                ),
                modifier = Modifier.testTag(AuthTestTags.TERMS_CHECKBOX)
            )
            Spacer(modifier = Modifier.width(4.dp))
            @Suppress("DEPRECATION")
            ClickableText(
                text = annotated,
                style = theme.typography.caption.copy(color = theme.colors.secondaryText),
                onClick = { offset ->
                    val termsHit = annotated.getStringAnnotations("TERMS", offset, offset).firstOrNull()
                    val privacyHit = annotated.getStringAnnotations("PRIVACY", offset, offset).firstOrNull()
                    when {
                        termsHit != null && onTermsClick != null -> onTermsClick()
                        privacyHit != null && onPrivacyClick != null -> onPrivacyClick()
                        else -> if (enabled) onCheckedChange(!checked)
                    }
                }
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = theme.typography.error,
                color = theme.colors.error,
                modifier = Modifier.padding(start = 12.dp, top = 2.dp)
            )
        }
    }
}
