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
    val hideToggleText: String = "Hide"
)

data class RemoteScreenData(
    val enabled: Boolean = true,
    val backgroundColor: String = "#ffffff",
    val screenGradientEnabled: Boolean = false,
    val screenGradientEnd: String = "#e2e8f0",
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
    val twoFactorMethod: String = "otp"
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
    val flow: RemoteGroupFlow? = null
) {
    fun toAuthTheme(): AuthTheme {
        val baseColors = if (isDark) AuthDefaults.darkColors() else AuthDefaults.lightColors()
        val primary = parseHexColor(primaryColor, baseColors.primary)
        val background = parseHexColor(backgroundColor, baseColors.background)
        val surface = parseHexColor(surfaceColor, baseColors.surface)
        val text = parseHexColor(textColor, baseColors.primaryText)
        val secondaryText = parseHexColor(secondaryTextColor, baseColors.secondaryText)
        val border = parseHexColor(borderColor, baseColors.border)

        val colors = baseColors.copy(
            primary = primary,
            background = background,
            surface = surface,
            primaryText = text,
            secondaryText = secondaryText,
            border = border,
            focusedBorder = primary
        )
        return if (isDark) {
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
        return runCatching {
            Color(android.graphics.Color.parseColor(hex))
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
                screens = parseScreens(it.optJSONObject("screens")),
                flow = parseFlow(it.optJSONObject("flow"))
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
            twoFactorMethod = obj.optString("twoFactorMethod", "otp")
        )
    }

    private fun parseScreens(obj: JSONObject?): Map<String, RemoteScreenData> {
        if (obj == null) return emptyMap()
        val result = mutableMapOf<String, RemoteScreenData>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val screenObj = obj.optJSONObject(key) ?: continue
            result[key] = RemoteScreenData(
                enabled = screenObj.optBoolean("enabled", true),
                backgroundColor = screenObj.optString("backgroundColor", "#ffffff"),
                screenGradientEnabled = screenObj.optBoolean("screenGradientEnabled", false),
                screenGradientEnd = screenObj.optString("screenGradientEnd", "#e2e8f0"),
                screenPadding = screenObj.optInt("screenPadding", 20),
                widgetGap = screenObj.optInt("widgetGap", 10),
                textColor = screenObj.optString("textColor", "#0f172a"),
                widgets = parseWidgets(screenObj.optJSONArray("widgets"))
            )
        }
        return result
    }

    private fun parseWidgets(arr: JSONArray?): List<RemoteCanvasWidget> {
        if (arr == null) return emptyList()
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
                hideToggleText = w.optString("hideToggleText", "Hide").ifBlank { "Hide" }
            )
        }
        return list
    }
}
