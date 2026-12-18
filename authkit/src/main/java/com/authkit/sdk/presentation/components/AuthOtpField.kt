package com.authkit.sdk.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.authkit.sdk.internal.utils.AuthTestTags
import com.authkit.sdk.theme.LocalAuthTheme

/**
 * Multi-digit OTP verification input field supporting paste, backspace, and keyboard Done action.
 */
@Composable
fun AuthOtpField(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    length: Int = 6,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    errorMessage: String? = null,
    onDone: (() -> Unit)? = null
) {
    val theme = LocalAuthTheme.current
    val hasError = !errorMessage.isNullOrBlank()
    val boxShape = RoundedCornerShape(theme.cornerRadius)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicTextField(
            value = otpValue,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(length)
                onOtpChange(digits)
            },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { onDone?.invoke() }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(AuthTestTags.OTP_FIELD),
            decorationBox = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    repeat(length) { index ->
                        val char = otpValue.getOrNull(index)?.toString().orEmpty()
                        val isCurrent = index == otpValue.length && enabled
                        val borderColor = when {
                            hasError -> theme.colors.error
                            isCurrent || char.isNotEmpty() -> theme.colors.focusedBorder
                            else -> theme.colors.border
                        }

                        Box(
                            modifier = Modifier
                                .size(width = 46.dp, height = 54.dp)
                                .clip(boxShape)
                                .background(
                                    if (enabled) theme.colors.surface else theme.colors.disabledBackground
                                )
                                .border(
                                    width = if (isCurrent || hasError) 1.5.dp else 1.dp,
                                    color = borderColor,
                                    shape = boxShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                style = theme.typography.title.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (enabled) theme.colors.primaryText else theme.colors.disabledText
                            )
                        }
                    }
                }
            }
        )

        if (hasError) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                style = theme.typography.error,
                color = theme.colors.error
            )
        }
    }
}
