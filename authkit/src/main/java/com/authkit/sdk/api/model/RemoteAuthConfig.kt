package com.authkit.sdk.api.model

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.authkit.sdk.theme.AuthDefaults
import com.authkit.sdk.theme.AuthTheme
import org.json.JSONArray
import org.json.JSONObject

data class RemoteCanvasWidget(
    val id: String,
    val type: String,
    val text: String = "",
    val placeholder: String = "",
    val prefixIcon: String = "none",
    val suffixIcon: String = "none",
    val bgColor: String = "#0f172a",
    val useGradient: Boolean = false,
    val gradientEnd: String = "#334155",
    val gradientAngle: Int = 135,
    val textColor: String = "#0f172a",
    val borderColor: String = "#e2e8f0",
    val borderWidth: Int = 0,
    val cornerRadius: Int = 12,
    val shadow: String = "none",
    val fontSize: Int = 14,
    val fontWeight: String = "semibold",
    val align: String = "left",
    val paddingY: Int = 10,
    val paddingX: Int = 14,
    val fullWidth: Boolean = true,
    val widthPercent: Int = 100,
    val marginTop: Int = 0,
    val marginBottom: Int = 0,
    val letterSpacing: Double = 0.0,
    val opacity: Double = 1.0,
    val obscureText: Boolean = true,
    val showPasswordToggle: Boolean = true,
    val showToggleText: String = "Show",
    val hideToggleText: String = "Hide",
    val action: String = "",
    // Typography
    val lineHeight: Double = 1.35,
    val fontStyle: String = "normal",
    val underline: Boolean = false,
    val fontFamily: String = "default",
    // Media, Vector, Input & Container fields
    val imageUrl: String = "",
    val imageScale: String = "cover",
    val vectorName: String = "shield_lock",
    val width: Int = 0,
    val height: Int = 0,
    val logoSize: Int = 0,
    val keyboardType: String = "email",
    val fieldRole: String = "",
    val fieldKey: String = "",
    val showLabel: Boolean = false,
    val required: Boolean = false,
    val requiredErrorMessage: String = "",
    val children: List<RemoteCanvasWidget> = emptyList(),
    val gap: Int = 8,
    val mainAxisAlign: String = "space_between",
    val crossAxisAlign: String = "center",
    val stackAlign: String = "center",
    val flexWeight: Double = 0.0,
    val clipContent: Boolean = true,
    // Studio extensions
    val passwordToggleStyle: String = "text",
    val customAssetId: String = "",
    val validationPreset: String = "none",
    val validationRegex: String = "",
    val validationMinLength: Int = 6,
    val validationErrorMessage: String = "",
    val matchWidgetId: String = "",
    val targetWidgetId: String = "",
    val strengthStyle: String = "bar_with_text",
    val strengthRules: List<String> = emptyList(),
    val strengthPassColor: String = "",
    val strengthFailColor: String = "",
    val focusBorderColor: String = "",
    val errorBorderColor: String = "",
    val loadingText: String = "",
    val termsLinks: List<RemoteTermsLink> = emptyList()
)

data class RemoteTermsLink(
    val id: String = "",
    val label: String = "",
    val url: String = "",
    val color: String = "#2563eb",
    val underline: Boolean = true,
    val italic: Boolean = false,
    val bold: Boolean = false
)

data class RemoteCustomBgShape(
    val id: String = "",
    val kind: String = "circle",
    val x: Float = 50f,
    val y: Float = 50f,
    val width: Float = 50f,
    val height: Float = 30f,
    val rotation: Float = 0f,
    val color: String = "#6366f1",
    val colorEnd: String = "",
    val useGradient: Boolean = false,
    val opacity: Float = 0.45f,
    val blur: Float = 0f,
    val borderRadius: Float = 16f
)

data class RemoteCustomBackgroundItem(
    val id: String = "",
    val name: String = "",
    val baseColor: String = "#0f172a",
    val gradientEnabled: Boolean = false,
    val gradientType: String = "linear",
    val gradientEnd: String = "#1e293b",
    val gradientAngle: Int = 160,
    val pattern: String = "none",
    val patternOpacity: Float = 0.14f,
    val shapes: List<RemoteCustomBgShape> = emptyList()
)

data class RemoteCustomVectorLayer(
    val id: String = "",
    val kind: String = "circle",
    val x: Float = 50f,
    val y: Float = 50f,
    val size: Float = 50f,
    val rotation: Float = 0f,
    val fill: String = "#6366f1",
    val paletteBinding: String = "none",
    val strokeColor: String = "",
    val strokeWidth: Float = 0f,
    val opacity: Float = 1f
)

data class RemoteCustomVectorAsset(
    val id: String = "",
    val name: String = "",
    val viewBoxSize: Float = 100f,
    val layers: List<RemoteCustomVectorLayer> = emptyList()
)

data class RemoteScreenData(
    val enabled: Boolean = true,
    val backgroundColor: String = "#ffffff",
    val screenGradientEnabled: Boolean = false,
    val screenGradientEnd: String = "#e2e8f0",
    val gradientAngle: Int = 160,
    val backgroundType: String = "solid",
    val customBackgroundId: String = "",
    val backgroundImageUrl: String = "",
    val backgroundImageScale: String = "cover",
    val backgroundVectorPreset: String = "none",
    val backgroundVectorColor: String = "#0f172a",
    val backgroundVectorOpacity: Double = 0.16,
    val backgroundOverlayColor: String = "#000000",
    val backgroundOverlayOpacity: Double = 0.0,
    val verticalAlign: String = "center",
    val contentMaxWidth: Int = 0,
    val cardStyleEnabled: Boolean = false,
    val cardBackgroundColor: String = "#ffffff",
    val cardCornerRadius: Int = 18,
    val cardPadding: Int = 18,
    val allowSystemBack: Boolean = true,
    val screenPadding: Int = 20,
    val widgetGap: Int = 10,
    val textColor: String = "#0f172a",
    val widgets: List<RemoteCanvasWidget> = emptyList()
)

data class RemoteGroupFlow(
    val allowSignUp: Boolean = true,
    val allowForgotPassword: Boolean = true,
    val signUpMode: String = "otp",
    val forgotPasswordMode: String = "otp_reset",
    val redirectUnverifiedLoginToOtp: Boolean = true,
    val requireTwoFactor: Boolean = false,
    val twoFactorMethod: String = "otp",
    val requireBiometricLock: Boolean = false,
    val postResetAction: String = "login",
    val otpResendCooldownSec: Int = 30
)

data class RemoteThemePalette(
    val primaryColor: String,
    val backgroundColor: String,
    val surfaceColor: String,
    val textColor: String,
    val secondaryTextColor: String,
    val borderColor: String,
    val screenGradientEnd: String = ""
)

data class RemoteThemeConfig(
    val enabled: Boolean = false,
    val defaultTheme: String = "system",
    val light: RemoteThemePalette,
    val dark: RemoteThemePalette
)

/**
 * Dynamic UI preset returned by AuthKit Cloud `GET /auth/config`.
 */
data class RemoteUiPreset(
    val isDark: Boolean = false,
    val primaryColor: String = "#111827",
    val backgroundColor: String = "#FFFFFF",
    val surfaceColor: String = "#F9FAFB",
    val textColor: String = "#111827",
    val secondaryTextColor: String = "#6B7280",
    val borderColor: String = "#E5E7EB",
    val cornerRadiusDp: Int = 12,
    val title: String = "",
    val subtitle: String = "",
    val logoText: String = "",
    val loginButtonText: String = "Sign in",
    val signUpButtonText: String = "Create account",
    val identifierLabel: String = "Email",
    val showLogo: Boolean = true,
    val showPasswordStrength: Boolean = true,
    val showTerms: Boolean = true,
    val showSocialButtons: Boolean = false,
    val headerAlignment: String = "center",
    val screens: Map<String, RemoteScreenData> = emptyMap(),
    val flow: RemoteGroupFlow? = null,
    val themeConfig: RemoteThemeConfig? = null,
    val customBackgrounds: List<RemoteCustomBackgroundItem> = emptyList(),
    val customAssets: List<RemoteCustomVectorAsset> = emptyList()
) {
    fun resolvedPalette(isDarkMode: Boolean): RemoteThemePalette? {
        val tc = themeConfig ?: return null
        if (!tc.enabled) return null
        return if (isDarkMode) tc.dark else tc.light
    }

    fun toAuthTheme(isDarkOverride: Boolean? = null): AuthTheme {
        val effectiveIsDark = isDarkOverride ?: if (themeConfig?.enabled == true) {
            themeConfig.defaultTheme == "dark"
        } else {
            isDark
        }
        val palette = resolvedPalette(effectiveIsDark)
        val baseColors = if (effectiveIsDark) AuthDefaults.darkColors() else AuthDefaults.lightColors()
        val primary = parseHexColor(palette?.primaryColor ?: primaryColor, baseColors.primary)
        val background = parseHexColor(palette?.backgroundColor ?: backgroundColor, baseColors.background)
        val surface = parseHexColor(palette?.surfaceColor ?: surfaceColor, baseColors.surface)
        val text = parseHexColor(palette?.textColor ?: textColor, baseColors.primaryText)
        val secondaryText = parseHexColor(palette?.secondaryTextColor ?: secondaryTextColor, baseColors.secondaryText)
        val border = parseHexColor(palette?.borderColor ?: borderColor, baseColors.border)

        val colors = baseColors.copy(
            primary = primary,
            background = background,
            surface = surface,
            primaryText = text,
            secondaryText = secondaryText,
            border = border,
            focusedBorder = primary
        )
        return if (effectiveIsDark) {
            AuthTheme.dark(colors = colors, cornerRadius = cornerRadiusDp.dp)
        } else {
            AuthTheme.light(colors = colors, cornerRadius = cornerRadiusDp.dp)
        }
    }

    fun resolvedTextAlign(): TextAlign {
        return if (headerAlignment == "start") TextAlign.Start else TextAlign.Center
    }

    fun resolvedLogoAlignment(): Alignment.Horizontal {
        return if (headerAlignment == "start") Alignment.Start else Alignment.CenterHorizontally
    }

    fun buildLogoComposable(fallbackTitle: String?): (@Composable () -> Unit)? {
        if (!showLogo) return null
        val badgeText = logoText.ifBlank {
            (title.ifBlank { fallbackTitle } ?: "AK").take(2)
        }.uppercase()
        val bgColor = parseHexColor(primaryColor, Color(0xFF111827))
        val radius = cornerRadiusDp.dp
        return {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(radius))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }

    private fun parseHexColor(hex: String, fallback: Color): Color {
        val clean = hex.trim()
        if (clean.equals("transparent", ignoreCase = true)) return Color.Transparent
        return runCatching {
            val normalized = if (clean.startsWith("#") && clean.length == 9) {
                "#${clean.substring(7, 9)}${clean.substring(1, 7)}"
            } else {
                clean
            }
            Color(android.graphics.Color.parseColor(normalized))
        }.getOrDefault(fallback)
    }
}

/**
 * Remote policy and UI configuration fetched from AuthKit Cloud `GET /auth/config`.
 */
data class RemoteAuthConfig(
    val allowSignUp: Boolean = true,
    val allowForgotPassword: Boolean = true,
    val requireVerifiedEmail: Boolean = true,
    val minPasswordLength: Int = 6,
    val termsUrl: String? = null,
    val privacyUrl: String? = null,
    val activePresetName: String = "Default",
    val uiPreset: RemoteUiPreset? = null
)

internal object RemoteConfigMapper {
    fun parse(json: JSONObject): RemoteAuthConfig {
        val presetObj = json.optJSONObject("activeUiPreset")
        val preset = presetObj?.let {
            RemoteUiPreset(
                isDark = it.optBoolean("isDark", false),
                primaryColor = it.optString("primaryColor", "#111827"),
                backgroundColor = it.optString("backgroundColor", "#FFFFFF"),
                surfaceColor = it.optString("surfaceColor", "#F9FAFB"),
                textColor = it.optString("textColor", "#111827"),
                secondaryTextColor = it.optString("secondaryTextColor", "#6B7280"),
                borderColor = it.optString("borderColor", "#E5E7EB"),
                cornerRadiusDp = it.optInt("cornerRadiusDp", 12),
                title = it.optString("title", ""),
                subtitle = it.optString("subtitle", ""),
                logoText = it.optString("logoText", ""),
                loginButtonText = it.optString("loginButtonText", "Sign in"),
                signUpButtonText = it.optString("signUpButtonText", "Create account"),
                identifierLabel = it.optString("identifierLabel", "Email"),
                showLogo = it.optBoolean("showLogo", true),
                showPasswordStrength = it.optBoolean("showPasswordStrength", true),
                showTerms = it.optBoolean("showTerms", true),
                showSocialButtons = it.optBoolean("showSocialButtons", false),
                headerAlignment = it.optString("headerAlignment", "center"),
                screens = parseScreens(it.optJSONObject("screens"), it.optString("primaryColor", "#0f172a")),
                flow = parseFlow(it.optJSONObject("flow")),
                themeConfig = parseThemeConfig(it.optJSONObject("themeConfig")),
                customBackgrounds = parseCustomBackgrounds(it.optJSONArray("customBackgrounds")),
                customAssets = parseCustomAssets(it.optJSONArray("customAssets"))
            )
        }
        return RemoteAuthConfig(
            allowSignUp = json.optBoolean("allowSignUp", true),
            allowForgotPassword = json.optBoolean("allowForgotPassword", true),
            requireVerifiedEmail = json.optBoolean("requireVerifiedEmail", true),
            minPasswordLength = json.optInt("minPasswordLength", 6),
            termsUrl = if (json.isNull("termsUrl")) null else json.optString("termsUrl").ifBlank { null },
            privacyUrl = if (json.isNull("privacyUrl")) null else json.optString("privacyUrl").ifBlank { null },
            activePresetName = json.optString("activePresetName", "Default"),
            uiPreset = preset
        )
    }

    private fun parseFlow(obj: JSONObject?): RemoteGroupFlow? {
        if (obj == null) return null
        return RemoteGroupFlow(
            allowSignUp = obj.optBoolean("allowSignUp", true),
            allowForgotPassword = obj.optBoolean("allowForgotPassword", true),
            signUpMode = obj.optString("signUpMode", "otp"),
            forgotPasswordMode = obj.optString("forgotPasswordMode", "otp_reset"),
            redirectUnverifiedLoginToOtp = obj.optBoolean("redirectUnverifiedLoginToOtp", true),
            requireTwoFactor = obj.optBoolean("requireTwoFactor", false),
            twoFactorMethod = obj.optString("twoFactorMethod", "otp"),
            requireBiometricLock = obj.optBoolean("requireBiometricLock", false),
            postResetAction = obj.optString("postResetAction", "login").ifBlank { "login" },
            otpResendCooldownSec = obj.optInt("otpResendCooldownSec", 30).coerceAtLeast(0)
        )
    }

    private fun parseThemeConfig(obj: JSONObject?): RemoteThemeConfig? {
        if (obj == null) return null
        val lightObj = obj.optJSONObject("light")
        val darkObj = obj.optJSONObject("dark")
        val defaultLight = RemoteThemePalette(
            primaryColor = "#0f172a",
            backgroundColor = "#ffffff",
            surfaceColor = "#f8fafc",
            textColor = "#0f172a",
            secondaryTextColor = "#64748b",
            borderColor = "#e2e8f0",
            screenGradientEnd = "#f1f5f9"
        )
        val defaultDark = RemoteThemePalette(
            primaryColor = "#6366f1",
            backgroundColor = "#09090b",
            surfaceColor = "#18181b",
            textColor = "#f4f4f5",
            secondaryTextColor = "#a1a1aa",
            borderColor = "#27272a",
            screenGradientEnd = "#1e1b4b"
        )
        return RemoteThemeConfig(
            enabled = obj.optBoolean("enabled", false),
            defaultTheme = obj.optString("defaultTheme", "system").ifBlank { "system" },
            light = parsePalette(lightObj, defaultLight),
            dark = parsePalette(darkObj, defaultDark)
        )
    }

    private fun parsePalette(obj: JSONObject?, fallback: RemoteThemePalette): RemoteThemePalette {
        if (obj == null) return fallback
        return RemoteThemePalette(
            primaryColor = obj.optString("primaryColor", fallback.primaryColor).ifBlank { fallback.primaryColor },
            backgroundColor = obj.optString("backgroundColor", fallback.backgroundColor).ifBlank { fallback.backgroundColor },
            surfaceColor = obj.optString("surfaceColor", fallback.surfaceColor).ifBlank { fallback.surfaceColor },
            textColor = obj.optString("textColor", fallback.textColor).ifBlank { fallback.textColor },
            secondaryTextColor = obj.optString("secondaryTextColor", fallback.secondaryTextColor).ifBlank { fallback.secondaryTextColor },
            borderColor = obj.optString("borderColor", fallback.borderColor).ifBlank { fallback.borderColor },
            screenGradientEnd = obj.optString("screenGradientEnd", fallback.screenGradientEnd).ifBlank { fallback.screenGradientEnd }
        )
    }

    private fun parseScreens(obj: JSONObject?, fallbackPrimaryColor: String = "#0f172a"): Map<String, RemoteScreenData> {
        if (obj == null) return emptyMap()
        val result = mutableMapOf<String, RemoteScreenData>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val screenObj = obj.optJSONObject(key) ?: continue
            val gradEnabled = screenObj.optBoolean("screenGradientEnabled", false)
            val defaultBgType = if (gradEnabled) "gradient" else "solid"
            result[key] = RemoteScreenData(
                enabled = screenObj.optBoolean("enabled", true),
                backgroundColor = screenObj.optString("backgroundColor", "#ffffff"),
                screenGradientEnabled = gradEnabled,
                screenGradientEnd = screenObj.optString("screenGradientEnd", "#e2e8f0"),
                gradientAngle = screenObj.optInt("gradientAngle", 160),
                backgroundType = screenObj.optString("backgroundType", defaultBgType).ifBlank { defaultBgType },
                customBackgroundId = screenObj.optString("customBackgroundId", ""),
                backgroundImageUrl = screenObj.optString("backgroundImageUrl", ""),
                backgroundImageScale = screenObj.optString("backgroundImageScale", "cover"),
                backgroundVectorPreset = screenObj.optString("backgroundVectorPreset", "none"),
                backgroundVectorColor = screenObj.optString("backgroundVectorColor", fallbackPrimaryColor).ifBlank { fallbackPrimaryColor },
                backgroundVectorOpacity = screenObj.optDouble("backgroundVectorOpacity", 0.16),
                backgroundOverlayColor = screenObj.optString("backgroundOverlayColor", "#000000"),
                backgroundOverlayOpacity = screenObj.optDouble("backgroundOverlayOpacity", 0.0),
                verticalAlign = screenObj.optString("verticalAlign", "center"),
                contentMaxWidth = screenObj.optInt("contentMaxWidth", 0),
                cardStyleEnabled = screenObj.optBoolean("cardStyleEnabled", false),
                cardBackgroundColor = screenObj.optString("cardBackgroundColor", "#ffffff"),
                cardCornerRadius = screenObj.optInt("cardCornerRadius", 18),
                cardPadding = screenObj.optInt("cardPadding", 18),
                allowSystemBack = screenObj.optBoolean("allowSystemBack", true),
                screenPadding = screenObj.optInt("screenPadding", 20),
                widgetGap = screenObj.optInt("widgetGap", 10),
                textColor = screenObj.optString("textColor", "#0f172a"),
                widgets = parseWidgets(screenObj.optJSONArray("widgets"), depth = 0)
            )
        }
        return result
    }

    private fun parseWidgets(arr: JSONArray?, depth: Int = 0): List<RemoteCanvasWidget> {
        if (arr == null || depth > 8) return emptyList()
        val list = mutableListOf<RemoteCanvasWidget>()
        for (i in 0 until arr.length()) {
            val w = arr.optJSONObject(i) ?: continue
            list += RemoteCanvasWidget(
                id = w.optString("id", "w_$i"),
                type = w.optString("type", ""),
                text = w.optString("text", ""),
                placeholder = w.optString("placeholder", ""),
                prefixIcon = w.optString("prefixIcon", "none"),
                suffixIcon = w.optString("suffixIcon", "none"),
                bgColor = w.optString("bgColor", "#0f172a"),
                useGradient = w.optBoolean("useGradient", false),
                gradientEnd = w.optString("gradientEnd", "#334155"),
                gradientAngle = w.optInt("gradientAngle", 135),
                textColor = w.optString("textColor", "#0f172a"),
                borderColor = w.optString("borderColor", "#e2e8f0"),
                borderWidth = w.optInt("borderWidth", 0),
                cornerRadius = w.optInt("cornerRadius", 12),
                shadow = w.optString("shadow", "none"),
                fontSize = w.optInt("fontSize", 14),
                fontWeight = w.optString("fontWeight", "semibold"),
                align = w.optString("align", "left"),
                paddingY = w.optInt("paddingY", 10),
                paddingX = w.optInt("paddingX", 14),
                fullWidth = w.optBoolean("fullWidth", true),
                widthPercent = w.optInt("widthPercent", 100),
                marginTop = w.optInt("marginTop", 0),
                marginBottom = w.optInt("marginBottom", 0),
                letterSpacing = w.optDouble("letterSpacing", 0.0),
                opacity = w.optDouble("opacity", 1.0),
                obscureText = w.optBoolean("obscureText", true),
                showPasswordToggle = w.optBoolean("showPasswordToggle", true),
                showToggleText = w.optString("showToggleText", "Show").ifBlank { "Show" },
                hideToggleText = w.optString("hideToggleText", "Hide").ifBlank { "Hide" },
                action = w.optString("action", ""),
                lineHeight = w.optDouble("lineHeight", 1.35),
                fontStyle = w.optString("fontStyle", "normal"),
                underline = w.optBoolean("underline", false),
                fontFamily = w.optString("fontFamily", "default"),
                imageUrl = w.optString("imageUrl", ""),
                imageScale = w.optString("imageScale", "cover"),
                vectorName = w.optString("vectorName", "shield_lock"),
                width = w.optInt("width", 0),
                height = w.optInt("height", 0),
                logoSize = w.optInt("logoSize", 0),
                keyboardType = w.optString("keyboardType", "email"),
                fieldRole = w.optString("fieldRole", ""),
                fieldKey = w.optString("fieldKey", ""),
                showLabel = w.optBoolean("showLabel", false),
                required = w.optBoolean("required", false),
                requiredErrorMessage = w.optString("requiredErrorMessage", ""),
                children = parseWidgets(w.optJSONArray("children"), depth + 1),
                gap = w.optInt("gap", 8),
                mainAxisAlign = w.optString("mainAxisAlign", "space_between"),
                crossAxisAlign = w.optString("crossAxisAlign", "center"),
                stackAlign = w.optString("stackAlign", "center"),
                flexWeight = w.optDouble("flexWeight", 0.0),
                clipContent = w.optBoolean("clipContent", true),
                passwordToggleStyle = w.optString("passwordToggleStyle", "text").ifBlank { "text" },
                customAssetId = w.optString("customAssetId", ""),
                validationPreset = w.optString("validationPreset", "none").ifBlank { "none" },
                validationRegex = w.optString("validationRegex", ""),
                validationMinLength = w.optInt("validationMinLength", 6),
                validationErrorMessage = w.optString("validationErrorMessage", ""),
                matchWidgetId = w.optString("matchWidgetId", ""),
                targetWidgetId = w.optString("targetWidgetId", ""),
                strengthStyle = w.optString("strengthStyle", "bar_with_text").ifBlank { "bar_with_text" },
                strengthRules = parseStringList(w.optJSONArray("strengthRules")),
                strengthPassColor = w.optString("strengthPassColor", ""),
                strengthFailColor = w.optString("strengthFailColor", ""),
                focusBorderColor = w.optJSONObject("interactionStates")?.optString("focusBorderColor", "") ?: "",
                errorBorderColor = w.optJSONObject("interactionStates")?.optString("errorBorderColor", "") ?: "",
                loadingText = w.optJSONObject("interactionStates")?.optString("loadingText", "") ?: "",
                termsLinks = parseTermsLinks(w.optJSONArray("termsLinks"))
            )
        }
        return list
    }

    private fun parseTermsLinks(arr: JSONArray?): List<RemoteTermsLink> {
        if (arr == null) return emptyList()
        val out = mutableListOf<RemoteTermsLink>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val label = o.optString("label", "")
            if (label.isBlank()) continue
            out += RemoteTermsLink(
                id = o.optString("id", "tl_$i"),
                label = label,
                url = o.optString("url", ""),
                color = o.optString("color", "#2563eb").ifBlank { "#2563eb" },
                underline = o.optBoolean("underline", true),
                italic = o.optBoolean("italic", false),
                bold = o.optBoolean("bold", false)
            )
        }
        return out
    }

    private fun parseStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val v = arr.optString(i, "")
            if (v.isNotBlank()) out += v
        }
        return out
    }

    private fun parseCustomBackgrounds(arr: JSONArray?): List<RemoteCustomBackgroundItem> {
        if (arr == null) return emptyList()
        val out = mutableListOf<RemoteCustomBackgroundItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val shapesArr = o.optJSONArray("shapes")
            val shapes = mutableListOf<RemoteCustomBgShape>()
            if (shapesArr != null) {
                for (j in 0 until shapesArr.length()) {
                    val s = shapesArr.optJSONObject(j) ?: continue
                    shapes += RemoteCustomBgShape(
                        id = s.optString("id", "s_$j"),
                        kind = s.optString("kind", "circle"),
                        x = s.optDouble("x", 50.0).toFloat(),
                        y = s.optDouble("y", 50.0).toFloat(),
                        width = s.optDouble("width", 50.0).toFloat(),
                        height = s.optDouble("height", 30.0).toFloat(),
                        rotation = s.optDouble("rotation", 0.0).toFloat(),
                        color = s.optString("color", "#6366f1"),
                        colorEnd = s.optString("colorEnd", ""),
                        useGradient = s.optBoolean("useGradient", false),
                        opacity = s.optDouble("opacity", 0.45).toFloat(),
                        blur = s.optDouble("blur", 0.0).toFloat(),
                        borderRadius = s.optDouble("borderRadius", 16.0).toFloat()
                    )
                }
            }
            out += RemoteCustomBackgroundItem(
                id = o.optString("id", ""),
                name = o.optString("name", ""),
                baseColor = o.optString("baseColor", "#0f172a"),
                gradientEnabled = o.optBoolean("gradientEnabled", false),
                gradientType = o.optString("gradientType", "linear"),
                gradientEnd = o.optString("gradientEnd", "#1e293b"),
                gradientAngle = o.optInt("gradientAngle", 160),
                pattern = o.optString("pattern", "none"),
                patternOpacity = o.optDouble("patternOpacity", 0.14).toFloat(),
                shapes = shapes
            )
        }
        return out
    }

    private fun parseCustomAssets(arr: JSONArray?): List<RemoteCustomVectorAsset> {
        if (arr == null) return emptyList()
        val out = mutableListOf<RemoteCustomVectorAsset>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val layersArr = o.optJSONArray("layers")
            val layers = mutableListOf<RemoteCustomVectorLayer>()
            if (layersArr != null) {
                for (j in 0 until layersArr.length()) {
                    val l = layersArr.optJSONObject(j) ?: continue
                    layers += RemoteCustomVectorLayer(
                        id = l.optString("id", "l_$j"),
                        kind = l.optString("kind", "circle"),
                        x = l.optDouble("x", 50.0).toFloat(),
                        y = l.optDouble("y", 50.0).toFloat(),
                        size = l.optDouble("size", 50.0).toFloat(),
                        rotation = l.optDouble("rotation", 0.0).toFloat(),
                        fill = l.optString("fill", "#6366f1"),
                        paletteBinding = l.optString("paletteBinding", "none"),
                        strokeColor = l.optString("strokeColor", ""),
                        strokeWidth = l.optDouble("strokeWidth", 0.0).toFloat(),
                        opacity = l.optDouble("opacity", 1.0).toFloat()
                    )
                }
            }
            out += RemoteCustomVectorAsset(
                id = o.optString("id", ""),
                name = o.optString("name", ""),
                viewBoxSize = o.optDouble("viewBoxSize", 100.0).toFloat(),
                layers = layers
            )
        }
        return out
    }
}

internal fun RemoteScreenData.withThemePalette(palette: RemoteThemePalette): RemoteScreenData {
    return copy(
        backgroundColor = palette.backgroundColor,
        screenGradientEnd = palette.screenGradientEnd.ifBlank { palette.surfaceColor },
        textColor = palette.textColor,
        cardBackgroundColor = palette.surfaceColor,
        widgets = widgets.map { it.withThemePalette(palette) }
    )
}

private fun RemoteCanvasWidget.withThemePalette(palette: RemoteThemePalette): RemoteCanvasWidget {
    val updated = when (type) {
        "title" -> copy(textColor = palette.textColor)
        "subtitle" -> copy(textColor = palette.secondaryTextColor)
        "action_link" -> copy(textColor = palette.primaryColor)
        "terms_checkbox", "password_strength" -> copy(textColor = palette.secondaryTextColor)
        "identifier_input",
        "password_input",
        "full_name_input",
        "phone_input",
        "otp_input",
        "secondary_button",
        "social_row" -> copy(
            bgColor = palette.surfaceColor,
            textColor = palette.textColor,
            borderColor = palette.borderColor
        )
        "primary_button", "logo" -> copy(bgColor = palette.primaryColor)
        "divider" -> copy(borderColor = palette.borderColor, textColor = palette.secondaryTextColor)
        else -> this
    }
    return if (updated.children.isNotEmpty()) {
        updated.copy(children = updated.children.map { it.withThemePalette(palette) })
    } else {
        updated
    }
}
