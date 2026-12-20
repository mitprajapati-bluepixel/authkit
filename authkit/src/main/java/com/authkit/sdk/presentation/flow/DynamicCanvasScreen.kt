package com.authkit.sdk.presentation.flow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.authkit.sdk.api.model.RemoteCanvasWidget
import com.authkit.sdk.api.model.RemoteScreenData

@Composable
internal fun DynamicCanvasScreen(
    screenKey: String,
    screen: RemoteScreenData,
    identifier: String,
    onIdentifierChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    otp: String,
    onOtpChange: (String) -> Unit,
    termsAccepted: Boolean,
    onTermsChange: (Boolean) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    allowSignUp: Boolean = true,
    allowForgotPassword: Boolean = true,
    onPrimaryClick: () -> Unit,
    onNavigateSignUp: () -> Unit,
    onNavigateLogin: () -> Unit,
    onForgotClick: () -> Unit,
    onResendClick: () -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    val bgPrimary = parseHex(screen.backgroundColor, Color.White)
    val bgBrush = if (screen.screenGradientEnabled) {
        Brush.verticalGradient(
            colors = listOf(bgPrimary, parseHex(screen.screenGradientEnd, Color(0xFFE2E8F0)))
        )
    } else {
        SolidColor(bgPrimary)
    }

    var passwordIndexSeen = 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = screen.screenPadding.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (onBackClick != null && screenKey != "login") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "← Back",
                    color = parseHex(screen.textColor, Color(0xFF0F172A)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(enabled = !isLoading) { onBackClick() }
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(screen.widgetGap.dp)
        ) {
            screen.widgets.forEach { w ->
                val boxModifier = Modifier
                    .fillMaxWidth()
                    .padding(top = w.marginTop.dp, bottom = w.marginBottom.dp)
                    .alpha(w.opacity.toFloat().coerceIn(0.1f, 1f))

                val horizontalAlign = when (w.align) {
                    "left" -> Alignment.Start
                    "right" -> Alignment.End
                    else -> Alignment.CenterHorizontally
                }

                val textAlign = when (w.align) {
                    "left" -> TextAlign.Start
                    "right" -> TextAlign.End
                    else -> TextAlign.Center
                }

                val weight = when (w.fontWeight) {
                    "normal" -> FontWeight.Normal
                    "medium" -> FontWeight.Medium
                    "bold" -> FontWeight.Bold
                    else -> FontWeight.SemiBold
                }

                val widthFraction = if (w.fullWidth) 1f else (w.widthPercent.coerceIn(20, 100) / 100f)
                val txtClr = parseHex(w.textColor, Color(0xFF0F172A))

                Column(modifier = boxModifier, horizontalAlignment = horizontalAlign) {
                    when (w.type) {
                        "logo" -> {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                                    .background(widgetBrush(w))
                                    .then(widgetBorder(w)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (w.prefixIcon != "none") {
                                    WidgetVectorIcon(w.prefixIcon, txtClr, 18.dp)
                                } else {
                                    Text(
                                        text = w.text.ifBlank { "AK" },
                                        color = parseHex(w.textColor, Color.White),
                                        fontSize = w.fontSize.sp,
                                        fontWeight = weight
                                    )
                                }
                            }
                        }

                        "title", "subtitle" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(widthFraction),
                                horizontalArrangement = when (w.align) {
                                    "left" -> Arrangement.Start
                                    "right" -> Arrangement.End
                                    else -> Arrangement.Center
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (w.prefixIcon != "none") {
                                    WidgetVectorIcon(w.prefixIcon, txtClr, w.fontSize.dp)
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    text = w.text,
                                    color = txtClr,
                                    fontSize = w.fontSize.sp,
                                    fontWeight = weight,
                                    textAlign = textAlign,
                                    letterSpacing = w.letterSpacing.sp
                                )
                                if (w.suffixIcon != "none") {
                                    Spacer(Modifier.width(6.dp))
                                    WidgetVectorIcon(w.suffixIcon, txtClr, w.fontSize.dp)
                                }
                            }
                        }

                        "identifier_input" -> {
                            StyledInputField(
                                value = identifier,
                                onValueChange = onIdentifierChange,
                                placeholder = w.placeholder.ifBlank { w.text.ifBlank { "Email" } },
                                widget = w,
                                widthFraction = widthFraction,
                                obscure = false,
                                keyboardType = KeyboardType.Email,
                                trailingContent = null
                            )
                        }

                        "password_input" -> {
                            val isConfirmField = screenKey == "reset" && passwordIndexSeen > 0
                            passwordIndexSeen += 1
                            var isObscured by remember(w.id, w.obscureText) {
                                mutableStateOf(w.obscureText)
                            }
                            val value = if (isConfirmField) confirmPassword else password
                            val onChange = if (isConfirmField) onConfirmPasswordChange else onPasswordChange

                            StyledInputField(
                                value = value,
                                onValueChange = onChange,
                                placeholder = w.placeholder.ifBlank { w.text.ifBlank { "Password" } },
                                widget = w,
                                widthFraction = widthFraction,
                                obscure = isObscured,
                                keyboardType = KeyboardType.Password,
                                trailingContent = if (w.showPasswordToggle) {
                                    {
                                        Text(
                                            text = if (isObscured) w.showToggleText else w.hideToggleText,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = txtClr.copy(alpha = 0.72f),
                                            modifier = Modifier
                                                .clickable { isObscured = !isObscured }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
                        }

                        "otp_input" -> {
                            StyledInputField(
                                value = otp,
                                onValueChange = { if (it.length <= 6) onOtpChange(it) },
                                placeholder = w.placeholder.ifBlank { "123456" },
                                widget = w,
                                widthFraction = widthFraction,
                                obscure = false,
                                keyboardType = KeyboardType.NumberPassword,
                                trailingContent = null
                            )
                        }

                        "terms_checkbox" -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(widthFraction)
                                    .clickable { onTermsChange(!termsAccepted) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = termsAccepted,
                                    onCheckedChange = onTermsChange
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = w.text.ifBlank { "I agree to Terms & Privacy" },
                                    color = parseHex(w.textColor, Color(0xFF475569)),
                                    fontSize = w.fontSize.sp
                                )
                            }
                        }

                        "password_strength" -> {
                            val score = listOf(
                                password.length >= 8,
                                password.any { it.isUpperCase() },
                                password.any { it.isDigit() }
                            ).count { it }
                            val barColor = when (score) {
                                0, 1 -> Color(0xFFEF4444)
                                2 -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            }
                            Column(modifier = Modifier.fillMaxWidth(widthFraction)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFFE2E8F0))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((score.coerceAtLeast(1) / 3f))
                                            .height(5.dp)
                                            .background(barColor)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = w.text.ifBlank { "8+ chars • Uppercase • Number" },
                                    fontSize = 11.sp,
                                    color = parseHex(w.textColor, Color(0xFF64748B))
                                )
                            }
                        }

                        "primary_button", "secondary_button" -> {
                            val isPrimary = w.type == "primary_button"
                            val btnTxtColor = parseHex(w.textColor, Color.White)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(widthFraction)
                                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                                    .background(widgetBrush(w))
                                    .then(widgetBorder(w))
                                    .clickable(enabled = !isLoading) {
                                        if (isPrimary) {
                                            onPrimaryClick()
                                        }
                                    }
                                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isPrimary && isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = btnTxtColor
                                    )
                                } else {
                                    if (w.prefixIcon != "none") {
                                        WidgetVectorIcon(w.prefixIcon, btnTxtColor, 15.dp)
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = w.text,
                                        color = btnTxtColor,
                                        fontSize = w.fontSize.sp,
                                        fontWeight = weight,
                                        letterSpacing = w.letterSpacing.sp
                                    )
                                    if (w.suffixIcon != "none") {
                                        Spacer(Modifier.width(8.dp))
                                        WidgetVectorIcon(w.suffixIcon, btnTxtColor, 15.dp)
                                    }
                                }
                            }
                        }

                        "action_link" -> {
                            val lower = w.text.lowercase()
                            val hidden = ("forgot" in lower && !allowForgotPassword) ||
                                (("sign up" in lower || "create" in lower) && !allowSignUp)
                            if (!hidden) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(widthFraction)
                                        .clickable(enabled = !isLoading) {
                                            when {
                                                "forgot" in lower -> onForgotClick()
                                                "sign up" in lower || "create" in lower -> onNavigateSignUp()
                                                "sign in" in lower || "back" in lower -> onNavigateLogin()
                                                "resend" in lower -> onResendClick()
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = when (w.align) {
                                        "left" -> Arrangement.Start
                                        "right" -> Arrangement.End
                                        else -> Arrangement.Center
                                    },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (w.prefixIcon != "none") {
                                        WidgetVectorIcon(w.prefixIcon, txtClr, w.fontSize.dp)
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = w.text,
                                        color = txtClr,
                                        fontSize = w.fontSize.sp,
                                        fontWeight = weight,
                                        textAlign = textAlign,
                                        letterSpacing = w.letterSpacing.sp
                                    )
                                    if (w.suffixIcon != "none") {
                                        Spacer(Modifier.width(6.dp))
                                        WidgetVectorIcon(w.suffixIcon, txtClr, w.fontSize.dp)
                                    }
                                }
                            }
                        }

                        "divider" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(widthFraction),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f))
                                if (w.text.isNotBlank()) {
                                    Text(
                                        text = w.text,
                                        fontSize = w.fontSize.sp,
                                        color = parseHex(w.textColor, Color(0xFF64748B)),
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    )
                                    HorizontalDivider(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFEF2F2))
                    .border(BorderStroke(1.dp, Color(0xFFFECACA)), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFB91C1C),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun StyledInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    widget: RemoteCanvasWidget,
    widthFraction: Float,
    obscure: Boolean,
    keyboardType: KeyboardType,
    trailingContent: (@Composable () -> Unit)?
) {
    val txtClr = parseHex(widget.textColor, Color(0xFF0F172A))
    val borderWidth = if (widget.borderWidth > 0) widget.borderWidth.dp else 1.dp
    val borderClr = parseHex(widget.borderColor, Color(0xFFE2E8F0))

    Row(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .clip(RoundedCornerShape(widget.cornerRadius.dp))
            .background(widgetBrush(widget))
            .border(BorderStroke(borderWidth, borderClr), RoundedCornerShape(widget.cornerRadius.dp))
            .padding(horizontal = widget.paddingX.dp, vertical = widget.paddingY.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (widget.prefixIcon != "none") {
            WidgetVectorIcon(widget.prefixIcon, txtClr.copy(alpha = 0.78f), 15.dp)
            Spacer(Modifier.width(9.dp))
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = txtClr.copy(alpha = 0.52f),
                    fontSize = widget.fontSize.sp,
                    letterSpacing = widget.letterSpacing.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = txtClr,
                    fontSize = widget.fontSize.sp,
                    letterSpacing = widget.letterSpacing.sp
                ),
                cursorBrush = SolidColor(txtClr),
                visualTransformation = if (obscure) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (trailingContent != null) {
            Spacer(Modifier.width(8.dp))
            trailingContent()
        }

        if (widget.suffixIcon != "none") {
            Spacer(Modifier.width(8.dp))
            WidgetVectorIcon(widget.suffixIcon, txtClr.copy(alpha = 0.78f), 15.dp)
        }
    }
}

@Composable
private fun WidgetVectorIcon(name: String, tint: Color, size: Dp) {
    if (name == "none" || name.isBlank()) return
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (name) {
            "mail" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.08f, h * 0.18f),
                    size = Size(w * 0.84f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
                    style = stroke
                )
                val p = Path().apply {
                    moveTo(w * 0.1f, h * 0.25f)
                    lineTo(w * 0.5f, h * 0.55f)
                    lineTo(w * 0.9f, h * 0.25f)
                }
                drawPath(p, color = tint, style = stroke)
            }
            "lock" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.44f),
                    size = Size(w * 0.68f, h * 0.46f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
                    style = stroke
                )
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.28f, h * 0.12f),
                    size = Size(w * 0.44f, h * 0.58f),
                    style = stroke
                )
            }
            "user" -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.18f,
                    center = Offset(w * 0.5f, h * 0.3f),
                    style = stroke
                )
                val p = Path().apply {
                    moveTo(w * 0.18f, h * 0.86f)
                    quadraticTo(w * 0.5f, h * 0.54f, w * 0.82f, h * 0.86f)
                }
                drawPath(p, color = tint, style = stroke)
            }
            "phone" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.24f, h * 0.1f),
                    size = Size(w * 0.52f, h * 0.8f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
                    style = stroke
                )
                drawCircle(color = tint, radius = w * 0.05f, center = Offset(w * 0.5f, h * 0.76f))
            }
            "arrow_right" -> {
                drawLine(
                    color = tint,
                    start = Offset(w * 0.16f, h * 0.5f),
                    end = Offset(w * 0.84f, h * 0.5f),
                    strokeWidth = w * 0.11f,
                    cap = StrokeCap.Round
                )
                val p = Path().apply {
                    moveTo(w * 0.56f, h * 0.24f)
                    lineTo(w * 0.84f, h * 0.5f)
                    lineTo(w * 0.56f, h * 0.76f)
                }
                drawPath(p, color = tint, style = stroke)
            }
            "shield" -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    lineTo(w * 0.86f, h * 0.26f)
                    lineTo(w * 0.82f, h * 0.6f)
                    quadraticTo(w * 0.7f, h * 0.84f, w * 0.5f, h * 0.92f)
                    quadraticTo(w * 0.3f, h * 0.84f, w * 0.18f, h * 0.6f)
                    lineTo(w * 0.14f, h * 0.26f)
                    close()
                }
                drawPath(p, color = tint, style = stroke)
            }
            "check" -> {
                val p = Path().apply {
                    moveTo(w * 0.18f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.74f)
                    lineTo(w * 0.84f, h * 0.28f)
                }
                drawPath(p, color = tint, style = stroke)
            }
            "google" -> {
                drawArc(
                    color = tint,
                    startAngle = -35f,
                    sweepAngle = -290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.72f, h * 0.72f),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.52f, h * 0.5f),
                    end = Offset(w * 0.86f, h * 0.5f),
                    strokeWidth = w * 0.11f,
                    cap = StrokeCap.Round
                )
            }
            "apple" -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.28f,
                    center = Offset(w * 0.5f, h * 0.58f),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.5f, h * 0.28f),
                    end = Offset(w * 0.6f, h * 0.12f),
                    strokeWidth = w * 0.11f,
                    cap = StrokeCap.Round
                )
            }
            else -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.32f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = stroke
                )
            }
        }
    }
}

private fun widgetBrush(w: RemoteCanvasWidget): Brush {
    val start = parseHex(w.bgColor, Color(0xFF0F172A))
    return if (w.useGradient) {
        Brush.linearGradient(colors = listOf(start, parseHex(w.gradientEnd, Color(0xFF334155))))
    } else {
        SolidColor(start)
    }
}

private fun widgetBorder(w: RemoteCanvasWidget): Modifier {
    return if (w.borderWidth > 0) {
        Modifier.border(
            BorderStroke(w.borderWidth.dp, parseHex(w.borderColor, Color(0xFFE2E8F0))),
            RoundedCornerShape(w.cornerRadius.dp)
        )
    } else {
        Modifier
    }
}

private fun parseHex(hex: String, fallback: Color): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}
