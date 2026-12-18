package com.authkit.sdk.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.authkit.sdk.config.PasswordStrengthConfig
import com.authkit.sdk.domain.validation.Validator
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Live password strength progress bar and optional requirement checklist driven by [config.rules].
 */
@Composable
fun AuthPasswordStrengthIndicator(
    password: String,
    config: PasswordStrengthConfig,
    modifier: Modifier = Modifier
) {
    if (!config.visible || config.rules.isEmpty()) return

    val theme = LocalAuthTheme.current
    val results = config.rules.map { rule ->
        rule.message to Validator.validate(password, listOf(rule)).isValid
    }
    val passedCount = results.count { it.second }
    val totalCount = results.size
    val progress = passedCount.toFloat() / totalCount.toFloat()

    val activeColor = when {
        password.isEmpty() -> theme.colors.border
        progress < 0.5f -> theme.colors.error
        progress < 1f -> Color(0xFFD97706)
        else -> Color(0xFF16A34A)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(totalCount) { index ->
                val filled = password.isNotEmpty() && index < passedCount
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (filled) activeColor else theme.colors.border)
                )
            }
        }

        if (config.showChecklist) {
            Spacer(modifier = Modifier.height(8.dp))
            results.forEach { (label, passed) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (passed) Color(0xFF16A34A) else theme.colors.secondaryText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = theme.typography.error,
                        color = if (passed) theme.colors.primaryText else theme.colors.secondaryText
                    )
                }
            }
        }
    }
}
