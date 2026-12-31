package com.authkit.sdk.presentation.flow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.authkit.sdk.api.model.RemoteCanvasWidget
import com.authkit.sdk.api.model.RemoteCustomBackgroundItem
import com.authkit.sdk.api.model.RemoteCustomVectorAsset
import com.authkit.sdk.api.model.RemoteScreenData
import com.authkit.sdk.internal.utils.rememberRemoteImage
import kotlin.math.cos
import kotlin.math.sin

private class DynamicPasswordCounter(var count: Int = 0)

@Composable
internal fun DynamicCanvasScreen(
    screenKey: String,
    screen: RemoteScreenData,
    customBackgrounds: List<RemoteCustomBackgroundItem> = emptyList(),
    customAssets: List<RemoteCustomVectorAsset> = emptyList(),
    primaryColorHex: String = "#0f172a",
    baseUrl: String = "",
    identifier: String,
    onIdentifierChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    fullName: String = "",
    onFullNameChange: (String) -> Unit = {},
    phoneValue: String = "",
    onPhoneChange: (String) -> Unit = {},
    customFields: Map<String, String> = emptyMap(),
    onCustomFieldChange: (String, String) -> Unit = { _, _ -> },
    otp: String,
    onOtpChange: (String) -> Unit,
    termsAccepted: Boolean,
    onTermsChange: (Boolean) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    statusMessage: String? = null,
    identifierError: String? = null,
    passwordError: String? = null,
    customFieldErrors: Map<String, String> = emptyMap(),
    allowSignUp: Boolean = true,
    allowForgotPassword: Boolean = true,
    onPrimaryClick: () -> Unit,
    onNavigateSignUp: (() -> Unit)?,
    onNavigateLogin: (() -> Unit)?,
    onForgotClick: (() -> Unit)?,
    onResendClick: (() -> Unit)?,
    onBackClick: (() -> Unit)?
) {
    val bgStart = parseHex(screen.backgroundColor, Color.White)
    val bgEnd = parseHex(screen.screenGradientEnd, Color(0xFFE2E8F0))
    val useGradient = screen.backgroundType == "gradient" ||
        (screen.backgroundType != "image" && screen.screenGradientEnabled)

    val bgBrush = if (useGradient) {
        val rad = Math.toRadians(screen.gradientAngle.toDouble())
        val dx = cos(rad).toFloat()
        val dy = sin(rad).toFloat()
        Brush.linearGradient(
            colors = listOf(bgStart, bgEnd),
            start = Offset(if (dx < 0) 1000f else 0f, if (dy < 0) 1000f else 0f),
            end = Offset(if (dx >= 0) 1000f else 0f, if (dy >= 0) 1000f else 0f)
        )
    } else {
        SolidColor(bgStart)
    }

    val bgBitmap = if (screen.backgroundType == "image" && screen.backgroundImageUrl.isNotBlank()) {
        rememberRemoteImage(rawUrl = screen.backgroundImageUrl, baseUrl = baseUrl)
    } else {
        null
    }

    val verticalArrangement = when (screen.verticalAlign) {
        "top" -> Arrangement.Top
        "bottom" -> Arrangement.Bottom
        else -> Arrangement.Center
    }

    val passwordCounter = DynamicPasswordCounter()

    val customBg = if (screen.backgroundType == "custom" && screen.customBackgroundId.isNotBlank()) {
        customBackgrounds.firstOrNull { it.id == screen.customBackgroundId }
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        if (customBg != null) {
            CustomBackgroundOverlay(bg = customBg)
        }
        if (bgBitmap != null) {
            Image(
                bitmap = bgBitmap,
                contentDescription = null,
                contentScale = when (screen.backgroundImageScale) {
                    "contain" -> ContentScale.Fit
                    "fill" -> ContentScale.FillBounds
                    else -> ContentScale.Crop
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (screen.backgroundVectorPreset != "none" && screen.backgroundVectorPreset.isNotBlank()) {
            BackgroundVectorOverlay(
                preset = screen.backgroundVectorPreset,
                color = parseHex(screen.backgroundVectorColor, Color(0xFF0F172A)),
                opacity = screen.backgroundVectorOpacity.toFloat().coerceIn(0f, 1f)
            )
        }

        if (screen.backgroundOverlayOpacity > 0.0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        parseHex(screen.backgroundOverlayColor, Color.Black)
                            .copy(alpha = screen.backgroundOverlayOpacity.toFloat().coerceIn(0f, 0.95f))
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(screen.screenPadding.dp),
            verticalArrangement = verticalArrangement,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val maxWidthMod = if (screen.contentMaxWidth > 0) {
                Modifier.widthIn(max = screen.contentMaxWidth.dp).fillMaxWidth()
            } else {
                Modifier.fillMaxWidth()
            }

            val cardShape = RoundedCornerShape(screen.cardCornerRadius.dp)
            val containerModifier = if (screen.cardStyleEnabled) {
                maxWidthMod
                    .shadow(10.dp, cardShape)
                    .clip(cardShape)
                    .background(parseHex(screen.cardBackgroundColor, Color.White))
                    .padding(screen.cardPadding.dp)
            } else {
                maxWidthMod
            }

            Column(
                modifier = containerModifier,
                verticalArrangement = Arrangement.spacedBy(screen.widgetGap.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                screen.widgets.forEach { w ->
                    RenderCanvasWidget(
                        w = w,
                        screenKey = screenKey,
                        customAssets = customAssets,
                        primaryColorHex = primaryColorHex,
                        baseUrl = baseUrl,
                        identifier = identifier,
                        onIdentifierChange = onIdentifierChange,
                        password = password,
                        onPasswordChange = onPasswordChange,
                        confirmPassword = confirmPassword,
                        onConfirmPasswordChange = onConfirmPasswordChange,
                        fullName = fullName,
                        onFullNameChange = onFullNameChange,
                        phoneValue = phoneValue,
                        onPhoneChange = onPhoneChange,
                        customFields = customFields,
                        onCustomFieldChange = onCustomFieldChange,
                        otp = otp,
                        onOtpChange = onOtpChange,
                        termsAccepted = termsAccepted,
                        onTermsChange = onTermsChange,
                        isLoading = isLoading,
                        identifierError = identifierError,
                        passwordError = passwordError,
                        customFieldErrors = customFieldErrors,
                        allowSignUp = allowSignUp,
                        allowForgotPassword = allowForgotPassword,
                        passwordCounter = passwordCounter,
                        onPrimaryClick = onPrimaryClick,
                        onNavigateSignUp = onNavigateSignUp,
                        onNavigateLogin = onNavigateLogin,
                        onForgotClick = onForgotClick,
                        onResendClick = onResendClick,
                        onBackClick = onBackClick,
                        depth = 0
                    )
                }

                if (!statusMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFECFDF5))
                            .border(BorderStroke(1.dp, Color(0xFFA7F3D0)), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = statusMessage,
                            color = Color(0xFF047857),
                            fontSize = 12.sp
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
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
    }
}

@Composable
private fun RenderCanvasWidget(
    w: RemoteCanvasWidget,
    screenKey: String,
    customAssets: List<RemoteCustomVectorAsset> = emptyList(),
    primaryColorHex: String = "#0f172a",
    baseUrl: String,
    identifier: String,
    onIdentifierChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    fullName: String,
    onFullNameChange: (String) -> Unit,
    phoneValue: String,
    onPhoneChange: (String) -> Unit,
    customFields: Map<String, String>,
    onCustomFieldChange: (String, String) -> Unit,
    otp: String,
    onOtpChange: (String) -> Unit,
    termsAccepted: Boolean,
    onTermsChange: (Boolean) -> Unit,
    isLoading: Boolean,
    identifierError: String?,
    passwordError: String?,
    customFieldErrors: Map<String, String>,
    allowSignUp: Boolean,
    allowForgotPassword: Boolean,
    passwordCounter: DynamicPasswordCounter,
    onPrimaryClick: () -> Unit,
    onNavigateSignUp: (() -> Unit)?,
    onNavigateLogin: (() -> Unit)?,
    onForgotClick: (() -> Unit)?,
    onResendClick: (() -> Unit)?,
    onBackClick: (() -> Unit)?,
    depth: Int,
    modifier: Modifier = Modifier
) {
    if (depth > 6) return

    val resolvedAction = resolveWidgetAction(w)
    if (resolvedAction == "navigate_signup" && !allowSignUp) return
    if (resolvedAction == "navigate_forgot" && !allowForgotPassword) return

    val widthFraction = if (w.fullWidth) 1f else (w.widthPercent.coerceIn(20, 100) / 100f)
    val alignHorizontal = when (w.align) {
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
        "bold" -> FontWeight.Bold
        "semibold" -> FontWeight.SemiBold
        "medium" -> FontWeight.Medium
        else -> FontWeight.Normal
    }
    val fontFamily = when (w.fontFamily) {
        "sans" -> FontFamily.SansSerif
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        else -> FontFamily.Default
    }
    val fontStyle = if (w.fontStyle == "italic") FontStyle.Italic else FontStyle.Normal
    val textDecoration = if (w.underline) TextDecoration.Underline else TextDecoration.None
    val txtClr = parseHex(w.textColor, Color(0xFF0F172A))

    val triggerAction: () -> Unit = {
        when (resolvedAction) {
            "submit" -> onPrimaryClick()
            "navigate_signup" -> onNavigateSignUp?.invoke()
            "navigate_login" -> onNavigateLogin?.invoke()
            "navigate_forgot" -> onForgotClick?.invoke()
            "resend_otp" -> onResendClick?.invoke()
            "go_back" -> onBackClick?.invoke()
        }
    }

    val boxModifier = modifier
        .padding(top = w.marginTop.dp, bottom = w.marginBottom.dp)
        .alpha(w.opacity.toFloat().coerceIn(0f, 1f))

    val widthModifier = if (w.fullWidth) {
        boxModifier.fillMaxWidth()
    } else if (w.widthPercent in 20..99) {
        boxModifier.fillMaxWidth(widthFraction)
    } else {
        boxModifier
    }

    when (w.type) {
        "row" -> {
            val arrangement = when (w.mainAxisAlign) {
                "center" -> Arrangement.spacedBy(w.gap.dp, Alignment.CenterHorizontally)
                "end" -> Arrangement.spacedBy(w.gap.dp, Alignment.End)
                "space_between" -> Arrangement.SpaceBetween
                "space_evenly" -> Arrangement.SpaceEvenly
                else -> Arrangement.spacedBy(w.gap.dp, Alignment.Start)
            }
            val verticalAlign = when (w.crossAxisAlign) {
                "start" -> Alignment.Top
                "end" -> Alignment.Bottom
                else -> Alignment.CenterVertically
            }
            Row(
                modifier = widthModifier
                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                    .background(widgetBrush(w))
                    .then(widgetBorder(w))
                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
                horizontalArrangement = arrangement,
                verticalAlignment = verticalAlign
            ) {
                w.children.forEach { child ->
                    val childMod = if (child.flexWeight > 0.0) {
                        Modifier.weight(child.flexWeight.toFloat())
                    } else {
                        Modifier
                    }
                    RenderCanvasWidget(
                        w = child,
                        screenKey = screenKey,
                        baseUrl = baseUrl,
                        identifier = identifier,
                        onIdentifierChange = onIdentifierChange,
                        password = password,
                        onPasswordChange = onPasswordChange,
                        confirmPassword = confirmPassword,
                        onConfirmPasswordChange = onConfirmPasswordChange,
                        fullName = fullName,
                        onFullNameChange = onFullNameChange,
                        phoneValue = phoneValue,
                        onPhoneChange = onPhoneChange,
                        customFields = customFields,
                        onCustomFieldChange = onCustomFieldChange,
                        otp = otp,
                        onOtpChange = onOtpChange,
                        termsAccepted = termsAccepted,
                        onTermsChange = onTermsChange,
                        isLoading = isLoading,
                        identifierError = identifierError,
                        passwordError = passwordError,
                        customFieldErrors = customFieldErrors,
                        allowSignUp = allowSignUp,
                        allowForgotPassword = allowForgotPassword,
                        passwordCounter = passwordCounter,
                        onPrimaryClick = onPrimaryClick,
                        onNavigateSignUp = onNavigateSignUp,
                        onNavigateLogin = onNavigateLogin,
                        onForgotClick = onForgotClick,
                        onResendClick = onResendClick,
                        onBackClick = onBackClick,
                        depth = depth + 1,
                        modifier = childMod
                    )
                }
            }
        }

        "column" -> {
            val colAlign = when (w.crossAxisAlign) {
                "start" -> Alignment.Start
                "end" -> Alignment.End
                else -> Alignment.CenterHorizontally
            }
            Column(
                modifier = widthModifier
                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                    .background(widgetBrush(w))
                    .then(widgetBorder(w))
                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
                verticalArrangement = Arrangement.spacedBy(w.gap.dp),
                horizontalAlignment = colAlign
            ) {
                w.children.forEach { child ->
                    RenderCanvasWidget(
                        w = child,
                        screenKey = screenKey,
                        baseUrl = baseUrl,
                        identifier = identifier,
                        onIdentifierChange = onIdentifierChange,
                        password = password,
                        onPasswordChange = onPasswordChange,
                        confirmPassword = confirmPassword,
                        onConfirmPasswordChange = onConfirmPasswordChange,
                        fullName = fullName,
                        onFullNameChange = onFullNameChange,
                        phoneValue = phoneValue,
                        onPhoneChange = onPhoneChange,
                        customFields = customFields,
                        onCustomFieldChange = onCustomFieldChange,
                        otp = otp,
                        onOtpChange = onOtpChange,
                        termsAccepted = termsAccepted,
                        onTermsChange = onTermsChange,
                        isLoading = isLoading,
                        identifierError = identifierError,
                        passwordError = passwordError,
                        customFieldErrors = customFieldErrors,
                        allowSignUp = allowSignUp,
                        allowForgotPassword = allowForgotPassword,
                        passwordCounter = passwordCounter,
                        onPrimaryClick = onPrimaryClick,
                        onNavigateSignUp = onNavigateSignUp,
                        onNavigateLogin = onNavigateLogin,
                        onForgotClick = onForgotClick,
                        onResendClick = onResendClick,
                        onBackClick = onBackClick,
                        depth = depth + 1
                    )
                }
            }
        }

        "stack" -> {
            val boxAlign = when (w.stackAlign) {
                "top_start" -> Alignment.TopStart
                "top_center" -> Alignment.TopCenter
                "top_end" -> Alignment.TopEnd
                "bottom_start" -> Alignment.BottomStart
                "bottom_center" -> Alignment.BottomCenter
                "bottom_end" -> Alignment.BottomEnd
                else -> Alignment.Center
            }
            val heightMod = if (w.height > 0) Modifier.height(w.height.dp) else Modifier.height(140.dp)
            Box(
                modifier = widthModifier
                    .then(heightMod)
                    .let { if (w.clipContent) it.clip(RoundedCornerShape(w.cornerRadius.dp)) else it }
                    .background(widgetBrush(w))
                    .then(widgetBorder(w))
                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
                contentAlignment = boxAlign
            ) {
                w.children.forEach { child ->
                    RenderCanvasWidget(
                        w = child,
                        screenKey = screenKey,
                        baseUrl = baseUrl,
                        identifier = identifier,
                        onIdentifierChange = onIdentifierChange,
                        password = password,
                        onPasswordChange = onPasswordChange,
                        confirmPassword = confirmPassword,
                        onConfirmPasswordChange = onConfirmPasswordChange,
                        fullName = fullName,
                        onFullNameChange = onFullNameChange,
                        phoneValue = phoneValue,
                        onPhoneChange = onPhoneChange,
                        customFields = customFields,
                        onCustomFieldChange = onCustomFieldChange,
                        otp = otp,
                        onOtpChange = onOtpChange,
                        termsAccepted = termsAccepted,
                        onTermsChange = onTermsChange,
                        isLoading = isLoading,
                        identifierError = identifierError,
                        passwordError = passwordError,
                        customFieldErrors = customFieldErrors,
                        allowSignUp = allowSignUp,
                        allowForgotPassword = allowForgotPassword,
                        passwordCounter = passwordCounter,
                        onPrimaryClick = onPrimaryClick,
                        onNavigateSignUp = onNavigateSignUp,
                        onNavigateLogin = onNavigateLogin,
                        onForgotClick = onForgotClick,
                        onResendClick = onResendClick,
                        onBackClick = onBackClick,
                        depth = depth + 1
                    )
                }
            }
        }

        "logo" -> {
            val fallbackSize = if (w.logoSize > 0) w.logoSize else 48
            val logoW = (if (w.width > 0) w.width else fallbackSize).dp
            val logoH = (if (w.height > 0) w.height else fallbackSize).dp
            val logoBitmap = if (w.imageUrl.isNotBlank()) {
                rememberRemoteImage(rawUrl = w.imageUrl, baseUrl = baseUrl)
            } else {
                null
            }
            val logoSizeMod = if (w.fullWidth) {
                boxModifier.fillMaxWidth().height(logoH)
            } else {
                boxModifier.size(width = logoW, height = logoH)
            }
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignHorizontal) {
                Box(
                    modifier = logoSizeMod
                        .clip(RoundedCornerShape(w.cornerRadius.dp))
                        .background(widgetBrush(w))
                        .then(widgetBorder(w)),
                    contentAlignment = Alignment.Center
                ) {
                    if (logoBitmap != null) {
                        Image(
                            bitmap = logoBitmap,
                            contentDescription = null,
                            contentScale = when (w.imageScale) {
                                "contain" -> ContentScale.Fit
                                "fill" -> ContentScale.FillBounds
                                else -> ContentScale.Crop
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (w.prefixIcon != "none") {
                        WidgetVectorIcon(w.prefixIcon, txtClr, (minOf(logoW.value, logoH.value) * 0.44f).dp)
                    } else {
                        Text(
                            text = w.text.ifBlank { "AK" },
                            color = parseHex(w.textColor, Color.White),
                            fontSize = w.fontSize.sp,
                            fontWeight = weight,
                            fontFamily = fontFamily
                        )
                    }
                }
            }
        }

        "image" -> {
            val imgBitmap = if (w.imageUrl.isNotBlank()) {
                rememberRemoteImage(rawUrl = w.imageUrl, baseUrl = baseUrl)
            } else {
                null
            }
            val heightDp = (if (w.height > 0) w.height else 120).dp
            Box(
                modifier = widthModifier
                    .height(heightDp)
                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                    .background(widgetBrush(w))
                    .then(widgetBorder(w)),
                contentAlignment = Alignment.Center
            ) {
                if (imgBitmap != null) {
                    Image(
                        bitmap = imgBitmap,
                        contentDescription = null,
                        contentScale = when (w.imageScale) {
                            "contain" -> ContentScale.Fit
                            "fill" -> ContentScale.FillBounds
                            else -> ContentScale.Crop
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        "vector_graphic" -> {
            val size = (if (w.logoSize > 0) w.logoSize else 64).dp
            val customAsset = if (w.customAssetId.isNotBlank()) {
                customAssets.firstOrNull { it.id == w.customAssetId }
            } else {
                null
            }
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = alignHorizontal) {
                Box(
                    modifier = boxModifier
                        .size(size)
                        .clip(RoundedCornerShape(w.cornerRadius.dp))
                        .background(widgetBrush(w))
                        .then(widgetBorder(w)),
                    contentAlignment = Alignment.Center
                ) {
                    if (customAsset != null) {
                        CustomVectorAssetCanvas(
                            asset = customAsset,
                            primaryColorHex = primaryColorHex,
                            modifier = Modifier.size(size * 0.8f)
                        )
                    } else {
                        VectorIllustration(
                            name = w.vectorName,
                            tint = txtClr,
                            size = (size.value * 0.6f).dp
                        )
                    }
                }
            }
        }

        "spacer" -> {
            val h = if (w.height > 0) w.height else 16
            Spacer(modifier = Modifier.height(h.dp))
        }

        "title", "subtitle" -> {
            Row(
                modifier = widthModifier.padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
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
                    fontFamily = fontFamily,
                    fontStyle = fontStyle,
                    textDecoration = textDecoration,
                    lineHeight = (w.fontSize * w.lineHeight).sp,
                    textAlign = textAlign,
                    letterSpacing = w.letterSpacing.sp,
                    modifier = Modifier.weight(1f, fill = w.fullWidth)
                )
                if (w.suffixIcon != "none") {
                    Spacer(Modifier.width(6.dp))
                    WidgetVectorIcon(w.suffixIcon, txtClr, w.fontSize.dp)
                }
            }
        }

        "identifier_input", "password_input", "full_name_input", "phone_input", "custom_input" -> {
            val resolvedRole = w.fieldRole.ifBlank {
                when (w.type) {
                    "identifier_input" -> "identifier"
                    "password_input" -> {
                        val isConfirm = (screenKey == "reset" || screenKey == "signup") && passwordCounter.count > 0
                        passwordCounter.count++
                        if (isConfirm) "confirm_password" else "password"
                    }
                    "full_name_input" -> "full_name"
                    "phone_input" -> "phone"
                    else -> "custom"
                }
            }
            val kType = when (resolvedRole) {
                "phone" -> KeyboardType.Phone
                "password", "confirm_password" -> KeyboardType.Password
                else -> when (w.keyboardType) {
                    "phone" -> KeyboardType.Phone
                    "number" -> KeyboardType.Number
                    "email" -> KeyboardType.Email
                    else -> KeyboardType.Text
                }
            }
            val isPasswordRole = resolvedRole == "password" || resolvedRole == "confirm_password"
            var hidden by remember(w.id) { mutableStateOf(w.obscureText) }
            val customKey = w.fieldKey.ifBlank {
                w.text.lowercase().replace(Regex("[^a-z0-9_]"), "_").trim('_').ifBlank { w.id }
            }
            val fieldValue = when (resolvedRole) {
                "identifier" -> identifier
                "password" -> password
                "confirm_password" -> confirmPassword
                "full_name" -> fullName
                "phone" -> phoneValue
                else -> customFields[customKey].orEmpty()
            }
            val onFieldValueChange: (String) -> Unit = when (resolvedRole) {
                "identifier" -> onIdentifierChange
                "password" -> onPasswordChange
                "confirm_password" -> onConfirmPasswordChange
                "full_name" -> onFullNameChange
                "phone" -> onPhoneChange
                else -> { v -> onCustomFieldChange(customKey, v) }
            }
            val defaultPlaceholder = when (resolvedRole) {
                "identifier" -> "Email"
                "password" -> "Password"
                "confirm_password" -> "Confirm password"
                "full_name" -> "Full name"
                "phone" -> "Phone number"
                else -> "Enter value"
            }
            val fieldError = when (resolvedRole) {
                "identifier" -> identifierError ?: customFieldErrors[w.id]
                "password" -> passwordError ?: customFieldErrors[w.id]
                "custom" -> customFieldErrors[customKey] ?: customFieldErrors[w.id]
                else -> customFieldErrors[w.id] ?: customFieldErrors[resolvedRole]
            }

            Column(modifier = widthModifier) {
                StyledInputField(
                    value = fieldValue,
                    onValueChange = onFieldValueChange,
                    placeholder = w.placeholder.ifBlank { w.text.ifBlank { defaultPlaceholder } },
                    widget = w,
                    obscure = isPasswordRole && hidden,
                    keyboardType = kType,
                    fontFamily = fontFamily,
                    trailingContent = if (isPasswordRole && w.showPasswordToggle) {
                        {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.clickable { hidden = !hidden }
                            ) {
                                if (w.passwordToggleStyle == "eye_icon" || w.passwordToggleStyle == "icon_and_text") {
                                    WidgetVectorIcon(
                                        name = if (hidden) "eye" else "eye_off",
                                        tint = txtClr.copy(alpha = 0.78f),
                                        size = 16.dp
                                    )
                                }
                                if (w.passwordToggleStyle == "text" || w.passwordToggleStyle == "icon_and_text") {
                                    Text(
                                        text = if (hidden) w.showToggleText else w.hideToggleText,
                                        color = txtClr.copy(alpha = 0.78f),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    } else null
                )
                val liveValidationError = remember(fieldValue, password, confirmPassword, w.validationPreset, w.validationRegex, w.validationMinLength) {
                    if (fieldValue.isEmpty()) null
                    else validateDynamicField(fieldValue, w, password)
                }
                val displayedError = fieldError ?: liveValidationError
                if (!displayedError.isNullOrBlank()) {
                    Text(
                        text = displayedError,
                        color = if (w.errorBorderColor.isNotBlank()) parseHex(w.errorBorderColor, Color(0xFFB91C1C)) else Color(0xFFB91C1C),
                        fontSize = 11.5.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }
            }
        }

        "otp_input" -> {
            BasicTextField(
                value = otp,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) onOtpChange(it) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                decorationBox = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                    ) {
                        repeat(6) { idx ->
                            val ch = otp.getOrNull(idx)?.toString().orEmpty()
                            val borderColor = if (ch.isNotEmpty()) {
                                parseHex(w.borderColor, Color(0xFF0F172A))
                            } else {
                                parseHex(w.borderColor, Color(0xFFCBD5E1)).copy(alpha = 0.55f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 40.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                                    .background(widgetBrush(w))
                                    .border(BorderStroke(1.5.dp, borderColor), RoundedCornerShape(w.cornerRadius.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch,
                                    color = txtClr,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = fontFamily
                                )
                            }
                        }
                    }
                }
            )
        }

        "terms_checkbox" -> {
            Row(
                modifier = widthModifier
                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(BorderStroke(1.5.dp, txtClr), RoundedCornerShape(4.dp))
                        .background(if (termsAccepted) txtClr else Color.Transparent)
                        .clickable(enabled = !isLoading) { onTermsChange(!termsAccepted) },
                    contentAlignment = Alignment.Center
                ) {
                    if (termsAccepted) {
                        WidgetVectorIcon("check", Color.White, 10.dp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (w.termsLinks.isEmpty()) {
                    Text(
                        text = w.text,
                        color = txtClr,
                        fontSize = w.fontSize.sp,
                        fontWeight = weight,
                        fontFamily = fontFamily,
                        textAlign = textAlign,
                        modifier = Modifier.clickable(enabled = !isLoading) { onTermsChange(!termsAccepted) }
                    )
                } else {
                    val annotated = remember(w.text, w.termsLinks, txtClr) {
                        buildAnnotatedString {
                            val full = w.text
                            val activeLinks = w.termsLinks.filter { it.label.isNotBlank() }
                            if (activeLinks.isEmpty()) {
                                append(full)
                            } else {
                                var cursor = 0
                                while (cursor < full.length) {
                                    var bestIdx = -1
                                    var bestLink: com.authkit.sdk.api.model.RemoteTermsLink? = null
                                    for (link in activeLinks) {
                                        val found = full.indexOf(link.label, startIndex = cursor, ignoreCase = true)
                                        if (found >= 0 && (bestIdx < 0 || found < bestIdx || (found == bestIdx && link.label.length > (bestLink?.label?.length ?: 0)))) {
                                            bestIdx = found
                                            bestLink = link
                                        }
                                    }
                                    if (bestIdx < 0 || bestLink == null) {
                                        append(full.substring(cursor))
                                        break
                                    }
                                    if (bestIdx > cursor) {
                                        append(full.substring(cursor, bestIdx))
                                    }
                                    val matchedText = full.substring(bestIdx, bestIdx + bestLink.label.length)
                                    val spanStyle = SpanStyle(
                                        color = parseHex(bestLink.color, Color(0xFF2563EB)),
                                        textDecoration = if (bestLink.underline) TextDecoration.Underline else TextDecoration.None,
                                        fontStyle = if (bestLink.italic) FontStyle.Italic else FontStyle.Normal,
                                        fontWeight = if (bestLink.bold) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                    if (bestLink.url.isNotBlank()) {
                                        withLink(
                                            LinkAnnotation.Url(
                                                url = bestLink.url,
                                                styles = TextLinkStyles(style = spanStyle)
                                            )
                                        ) {
                                            append(matchedText)
                                        }
                                    } else {
                                        pushStyle(spanStyle)
                                        append(matchedText)
                                        pop()
                                    }
                                    cursor = bestIdx + bestLink.label.length
                                }
                            }
                        }
                    }
                    Text(
                        text = annotated,
                        color = txtClr,
                        fontSize = w.fontSize.sp,
                        fontWeight = weight,
                        fontFamily = fontFamily,
                        textAlign = textAlign
                    )
                }
            }
        }

        "password_strength" -> {
            val activeKeys = remember(w.strengthRules) {
                w.strengthRules.ifEmpty { listOf("min8", "uppercase", "number") }
            }
            val evaluatedRules = remember(password, activeKeys, w.validationRegex) {
                val base = activeKeys.map { key ->
                    val label = when (key) {
                        "min6" -> "6+ chars"
                        "min8" -> "8+ chars"
                        "uppercase" -> "Uppercase"
                        "lowercase" -> "Lowercase"
                        "number" -> "Number"
                        "special" -> "Symbol"
                        else -> key
                    }
                    val ok = password.isNotEmpty() && when (key) {
                        "min6" -> password.length >= 6
                        "min8" -> password.length >= 8
                        "uppercase" -> password.any(Char::isUpperCase)
                        "lowercase" -> password.any(Char::isLowerCase)
                        "number" -> password.any(Char::isDigit)
                        "special" -> password.any { !it.isLetterOrDigit() }
                        else -> false
                    }
                    label to ok
                }.toMutableList()
                if (w.validationRegex.isNotBlank()) {
                    val customOk = runCatching {
                        password.isNotEmpty() && Regex(w.validationRegex).containsMatchIn(password)
                    }.getOrDefault(false)
                    base += (w.validationErrorMessage.ifBlank { "Custom rule" } to customOk)
                }
                base
            }
            val passedCount = evaluatedRules.count { it.second }
            val totalCount = evaluatedRules.size.coerceAtLeast(1)
            val ratio = (passedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
            val passColor = if (w.strengthPassColor.isNotBlank()) parseHex(w.strengthPassColor, Color(0xFF10B981)) else parseHex(primaryColorHex, Color(0xFF0F172A))
            val trackColor = if (w.strengthFailColor.isNotBlank()) parseHex(w.strengthFailColor, Color(0xFFE2E8F0)) else Color(0xFFE2E8F0)

            Column(
                modifier = widthModifier
                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                    .background(widgetBrush(w))
                    .then(widgetBorder(w))
                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp)
            ) {
                when (w.strengthStyle) {
                    "checklist" -> {
                        evaluatedRules.forEach { (label, ok) ->
                            Text(
                                text = "${if (ok) "✓" else "○"} $label",
                                color = if (ok) passColor else txtClr,
                                fontSize = w.fontSize.sp,
                                fontWeight = if (ok) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.padding(vertical = 1.dp)
                            )
                        }
                    }
                    "segmented_bars" -> {
                        val activeSegs = kotlin.math.round(ratio * 4f).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            repeat(4) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (idx < activeSegs) passColor else trackColor)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = w.text.ifBlank { evaluatedRules.joinToString(" • ") { it.first } },
                            color = txtClr,
                            fontSize = w.fontSize.sp,
                            fontFamily = fontFamily
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(trackColor)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (password.isEmpty()) 0.08f else ratio)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(passColor)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = w.text.ifBlank { evaluatedRules.joinToString(" • ") { it.first } },
                            color = txtClr,
                            fontSize = w.fontSize.sp,
                            fontFamily = fontFamily
                        )
                    }
                }
            }
        }

        "primary_button", "secondary_button" -> {
            val isPrimary = w.type == "primary_button" || resolvedAction == "submit"
            Box(
                modifier = widthModifier
                    .clip(RoundedCornerShape(w.cornerRadius.dp))
                    .background(widgetBrush(w))
                    .then(widgetBorder(w))
                    .clickable(enabled = !isLoading && resolvedAction != "none", onClick = triggerAction)
                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading && isPrimary) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = txtClr,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (w.prefixIcon != "none") {
                            WidgetVectorIcon(w.prefixIcon, txtClr, 15.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = w.text,
                            color = txtClr,
                            fontSize = w.fontSize.sp,
                            fontWeight = weight,
                            fontFamily = fontFamily,
                            fontStyle = fontStyle,
                            textDecoration = textDecoration,
                            letterSpacing = w.letterSpacing.sp
                        )
                        if (w.suffixIcon != "none") {
                            Spacer(Modifier.width(8.dp))
                            WidgetVectorIcon(w.suffixIcon, txtClr, 15.dp)
                        }
                    }
                }
            }
        }

        "social_row" -> {
            val providers = remember(w.text) {
                (w.text.ifBlank { "Google,Apple,GitHub" })
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
            }
            Row(
                modifier = widthModifier,
                horizontalArrangement = Arrangement.spacedBy(w.gap.dp)
            ) {
                providers.forEach { p ->
                    val lower = p.lowercase()
                    val icon = when {
                        "google" in lower -> "google"
                        "apple" in lower -> "apple"
                        "git" in lower -> "github"
                        else -> "globe"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(w.cornerRadius.dp))
                            .background(widgetBrush(w))
                            .then(widgetBorder(w))
                            .clickable(enabled = !isLoading, onClick = triggerAction)
                            .padding(vertical = w.paddingY.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        WidgetVectorIcon(icon, txtClr, 16.dp)
                    }
                }
            }
        }

        "action_link", "back_button" -> {
            if (resolvedAction == "go_back" && onBackClick == null) return
            Row(
                modifier = widthModifier
                    .clickable(enabled = !isLoading && resolvedAction != "none", onClick = triggerAction)
                    .padding(horizontal = w.paddingX.dp, vertical = w.paddingY.dp),
                horizontalArrangement = when (w.align) {
                    "left" -> Arrangement.Start
                    "right" -> Arrangement.End
                    else -> Arrangement.Center
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (w.prefixIcon != "none") {
                    WidgetVectorIcon(w.prefixIcon, txtClr, w.fontSize.dp)
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = w.text,
                    color = txtClr,
                    fontSize = w.fontSize.sp,
                    fontWeight = weight,
                    fontFamily = fontFamily,
                    fontStyle = fontStyle,
                    textDecoration = textDecoration,
                    textAlign = textAlign
                )
                if (w.suffixIcon != "none") {
                    Spacer(Modifier.width(5.dp))
                    WidgetVectorIcon(w.suffixIcon, txtClr, w.fontSize.dp)
                }
            }
        }

        "divider" -> {
            Row(
                modifier = widthModifier.padding(vertical = w.paddingY.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                if (w.text.isNotBlank()) {
                    Text(
                        text = w.text,
                        fontSize = w.fontSize.sp,
                        fontFamily = fontFamily,
                        color = parseHex(w.textColor, Color(0xFF64748B)),
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }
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
    obscure: Boolean,
    keyboardType: KeyboardType,
    fontFamily: FontFamily,
    trailingContent: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier
) {
    val txtClr = parseHex(widget.textColor, Color(0xFF0F172A))
    val borderWidth = if (widget.borderWidth > 0) widget.borderWidth.dp else 1.dp
    val borderClr = parseHex(widget.borderColor, Color(0xFFE2E8F0))

    Column(modifier = modifier.fillMaxWidth()) {
        if (widget.showLabel && widget.text.isNotBlank()) {
            Text(
                text = buildAnnotatedString {
                    append(widget.text)
                    if (widget.required) {
                        pushStyle(SpanStyle(color = Color(0xFFEF4444), fontWeight = FontWeight.Bold))
                        append(" *")
                        pop()
                    }
                },
                color = txtClr.copy(alpha = 0.85f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                modifier = Modifier.padding(bottom = 5.dp, start = 2.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                        text = buildAnnotatedString {
                            append(placeholder)
                            if (widget.required && !(widget.showLabel && widget.text.isNotBlank())) {
                                pushStyle(SpanStyle(color = Color(0xFFEF4444), fontWeight = FontWeight.Bold))
                                append(" *")
                                pop()
                            }
                        },
                        color = txtClr.copy(alpha = 0.52f),
                        fontSize = widget.fontSize.sp,
                        fontFamily = fontFamily,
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
                        fontFamily = fontFamily,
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
}

@Composable
private fun BackgroundVectorOverlay(preset: String, color: Color, opacity: Float) {
    val tint = color.copy(alpha = opacity)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (preset) {
            "dots" -> {
                val step = 22.dp.toPx()
                val r = 1.8.dp.toPx()
                var y = step / 2f
                while (y < h) {
                    var x = step / 2f
                    while (x < w) {
                        drawCircle(color = tint, radius = r, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
            "grid" -> {
                val step = 28.dp.toPx()
                val stroke = 1.dp.toPx()
                var x = 0f
                while (x <= w) {
                    drawLine(color = tint, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = stroke)
                    x += step
                }
                var y = 0f
                while (y <= h) {
                    drawLine(color = tint, start = Offset(0f, y), end = Offset(w, y), strokeWidth = stroke)
                    y += step
                }
            }
            "waves" -> {
                val p1 = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.25f, h * 0.65f, w * 0.65f, h * 0.8f, w, h * 0.7f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(p1, color = tint)
                val p2 = Path().apply {
                    moveTo(0f, h * 0.81f)
                    cubicTo(w * 0.35f, h * 0.88f, w * 0.7f, h * 0.74f, w, h * 0.82f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(p2, color = tint.copy(alpha = opacity * 0.6f))
            }
            "blobs" -> {
                drawCircle(color = tint, radius = w * 0.28f, center = Offset(w * 0.15f, h * 0.14f))
                drawCircle(color = tint, radius = w * 0.34f, center = Offset(w * 0.88f, h * 0.85f))
            }
            "radial_glow" -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(tint, Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.18f),
                        radius = w * 0.72f
                    )
                )
            }
        }
    }
}

@Composable
private fun VectorIllustration(name: String, tint: Color, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (name) {
            "mail_sent" -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.1f, h * 0.2f),
                    size = Size(w * 0.8f, h * 0.6f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                    style = stroke
                )
                val p = Path().apply {
                    moveTo(w * 0.12f, h * 0.26f)
                    lineTo(w * 0.5f, h * 0.54f)
                    lineTo(w * 0.88f, h * 0.26f)
                }
                drawPath(p, color = tint, style = stroke)
            }
            "key" -> {
                drawCircle(color = tint, radius = w * 0.22f, center = Offset(w * 0.32f, h * 0.66f), style = stroke)
                drawLine(color = tint, start = Offset(w * 0.48f, h * 0.5f), end = Offset(w * 0.86f, h * 0.14f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(color = tint, start = Offset(w * 0.72f, h * 0.28f), end = Offset(w * 0.84f, h * 0.4f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            }
            "sparkle" -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    lineTo(w * 0.62f, h * 0.38f)
                    lineTo(w * 0.9f, h * 0.5f)
                    lineTo(w * 0.62f, h * 0.62f)
                    lineTo(w * 0.5f, h * 0.9f)
                    lineTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.1f, h * 0.5f)
                    lineTo(w * 0.38f, h * 0.38f)
                    close()
                }
                drawPath(p, color = tint, style = stroke)
            }
            else -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    lineTo(w * 0.84f, h * 0.24f)
                    lineTo(w * 0.8f, h * 0.58f)
                    quadraticTo(w * 0.7f, h * 0.82f, w * 0.5f, h * 0.92f)
                    quadraticTo(w * 0.3f, h * 0.82f, w * 0.2f, h * 0.58f)
                    lineTo(w * 0.16f, h * 0.24f)
                    close()
                }
                drawPath(p, color = tint, style = stroke)
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.37f, h * 0.46f),
                    size = Size(w * 0.26f, h * 0.2f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
                    style = stroke
                )
            }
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
            "arrow_left" -> {
                drawLine(
                    color = tint,
                    start = Offset(w * 0.84f, h * 0.5f),
                    end = Offset(w * 0.16f, h * 0.5f),
                    strokeWidth = w * 0.11f,
                    cap = StrokeCap.Round
                )
                val p = Path().apply {
                    moveTo(w * 0.44f, h * 0.24f)
                    lineTo(w * 0.16f, h * 0.5f)
                    lineTo(w * 0.44f, h * 0.76f)
                }
                drawPath(p, color = tint, style = stroke)
            }
            "chevron_left" -> {
                val p = Path().apply {
                    moveTo(w * 0.62f, h * 0.22f)
                    lineTo(w * 0.32f, h * 0.5f)
                    lineTo(w * 0.62f, h * 0.78f)
                }
                drawPath(p, color = tint, style = stroke)
            }
            "eye" -> {
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.08f, h * 0.24f),
                    size = Size(w * 0.84f, h * 0.52f),
                    style = stroke
                )
                drawCircle(color = tint, radius = w * 0.12f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
            }
            "eye_off" -> {
                drawOval(
                    color = tint,
                    topLeft = Offset(w * 0.08f, h * 0.24f),
                    size = Size(w * 0.84f, h * 0.52f),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.12f, h * 0.14f),
                    end = Offset(w * 0.88f, h * 0.86f),
                    strokeWidth = w * 0.11f,
                    cap = StrokeCap.Round
                )
            }
            "key" -> {
                drawCircle(color = tint, radius = w * 0.2f, center = Offset(w * 0.32f, h * 0.64f), style = stroke)
                drawLine(color = tint, start = Offset(w * 0.46f, h * 0.5f), end = Offset(w * 0.84f, h * 0.16f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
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
            "globe" -> {
                drawCircle(color = tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawLine(color = tint, start = Offset(w * 0.12f, h * 0.5f), end = Offset(w * 0.88f, h * 0.5f), strokeWidth = w * 0.09f)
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
            "apple", "github" -> {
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
    val clean = hex.trim()
    if (clean.equals("transparent", ignoreCase = true)) return Color.Transparent
    return runCatching {
        val normalized = if (clean.startsWith("#") && clean.length == 9) {
            // Convert CSS #RRGGBBAA to Android #AARRGGBB
            "#${clean.substring(7, 9)}${clean.substring(1, 7)}"
        } else {
            clean
        }
        Color(android.graphics.Color.parseColor(normalized))
    }.getOrDefault(fallback)
}

private fun resolveWidgetAction(w: RemoteCanvasWidget): String {
    if (w.action.isNotBlank()) return w.action
    if (w.type == "primary_button") return "submit"
    if (w.type == "back_button") return "go_back"
    if (w.type == "action_link") {
        val lower = w.text.lowercase()
        return when {
            "forgot" in lower -> "navigate_forgot"
            "sign up" in lower || "create" in lower -> "navigate_signup"
            "sign in" in lower || "back" in lower -> "navigate_login"
            "resend" in lower -> "resend_otp"
            else -> "none"
        }
    }
    return "none"
}

internal fun validateDynamicField(
    value: String,
    w: RemoteCanvasWidget,
    password: String
): String? {
    val preset = w.validationPreset
    if (preset == "none" || preset.isBlank()) return null
    if (preset == "match_field") {
        return if (value != password) w.validationErrorMessage.ifBlank { "Passwords do not match." } else null
    }
    if (preset == "min_length") {
        val min = w.validationMinLength.coerceAtLeast(1)
        return if (value.length < min) w.validationErrorMessage.ifBlank { "Must be at least $min characters." } else null
    }
    val pattern = when (preset) {
        "email" -> "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        "phone_e164" -> "^\\+?[1-9]\\d{7,14}$"
        "medium_password" -> "^(?=.*[A-Z])(?=.*\\d).{8,}$"
        "strong_password" -> "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$"
        "digits_6" -> "^\\d{6}$"
        "custom_regex" -> w.validationRegex
        else -> ""
    }
    if (pattern.isNotBlank()) {
        val matches = runCatching { Regex(pattern).containsMatchIn(value) }.getOrDefault(true)
        if (!matches) return w.validationErrorMessage.ifBlank { "Invalid format." }
    }
    return null
}

@Composable
private fun CustomBackgroundOverlay(bg: RemoteCustomBackgroundItem) {
    val baseStart = parseHex(bg.baseColor, Color(0xFF0F172A))
    val baseEnd = parseHex(bg.gradientEnd, Color(0xFF1E293B))
    val brush = if (bg.gradientEnabled) {
        Brush.linearGradient(colors = listOf(baseStart, baseEnd))
    } else {
        SolidColor(baseStart)
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(brush = brush)
        bg.shapes.forEach { shape ->
            val cx = (shape.x / 100f) * size.width
            val cy = (shape.y / 100f) * size.height
            val sw = (shape.width / 100f) * size.width
            val sh = (shape.height / 100f) * size.height
            val col = parseHex(shape.color, Color(0xFF6366F1)).copy(alpha = shape.opacity.coerceIn(0f, 1f))
            when (shape.kind) {
                "ring" -> drawCircle(
                    color = col,
                    radius = minOf(sw, sh) * 0.42f,
                    center = Offset(cx, cy),
                    style = Stroke(width = minOf(sw, sh) * 0.16f)
                )
                "rect" -> drawRoundRect(
                    color = col,
                    topLeft = Offset(cx - sw / 2f, cy - sh / 2f),
                    size = Size(sw, sh),
                    cornerRadius = CornerRadius(shape.borderRadius, shape.borderRadius)
                )
                else -> drawOval(
                    color = col,
                    topLeft = Offset(cx - sw / 2f, cy - sh / 2f),
                    size = Size(sw, sh)
                )
            }
        }
    }
}

@Composable
private fun CustomVectorAssetCanvas(
    asset: RemoteCustomVectorAsset,
    primaryColorHex: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val vb = asset.viewBoxSize.coerceAtLeast(1f)
        asset.layers.forEach { layer ->
            val col = when (layer.paletteBinding) {
                "primary" -> parseHex(primaryColorHex, Color(0xFF6366F1))
                else -> parseHex(layer.fill, Color(0xFF6366F1))
            }.copy(alpha = layer.opacity.coerceIn(0f, 1f))
            val cx = (layer.x / vb) * size.width
            val cy = (layer.y / vb) * size.height
            val r = (layer.size / vb) * minOf(size.width, size.height) * 0.45f
            when (layer.kind) {
                "ring" -> drawCircle(color = col, radius = r, center = Offset(cx, cy), style = Stroke(width = r * 0.25f))
                "rect" -> drawRoundRect(
                    color = col,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    cornerRadius = CornerRadius(r * 0.35f, r * 0.35f)
                )
                else -> drawCircle(color = col, radius = r, center = Offset(cx, cy))
            }
        }
    }
}
