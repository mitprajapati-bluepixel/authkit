package com.authkit.sdk.internal.network

import com.authkit.sdk.api.model.AuthKitConfig
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.OtpPurpose
import com.authkit.sdk.api.model.RemoteAuthConfig
import com.authkit.sdk.api.model.RemoteConfigMapper
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData
import com.authkit.sdk.api.provider.AuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight built-in REST [AuthProvider] backed by [HttpURLConnection], [JSONObject],
 * [AuthKitConfig.requestMapping], and [AuthKitConfig.responseMapping].
 */
internal class RestAuthProvider(
    private val config: AuthKitConfig
) : AuthProvider {

    private val baseUrl: String = config.resolvedBaseUrl() ?: ""
    private val req = config.requestMapping
    private val resMap = config.responseMapping

    @Volatile
    private var pendingResetToken: String? = null

    override suspend fun login(credentials: LoginCredentials): AuthResult<AuthSession> {
        val body = JSONObject().apply {
            put(req.identifierKey, credentials.identifier)
            put(req.passwordKey, credentials.password)
        }
        return when (val res = postJson(config.endpoints.loginPath, body)) {
            is HttpOutcome.Success -> {
                val session = AuthJsonMapper.parseSession(res.json, resMap, credentials.identifier)
                if (session != null) {
                    AuthResult.Success(session)
                } else {
                    AuthResult.Error(message = "Missing access token in login response.")
                }
            }
            is HttpOutcome.Failure -> {
                val needsVerify = res.errorCode == "account_not_verified" ||
                    (res.statusCode == 403 && res.message.contains("not verified", ignoreCase = true))
                val needsTwoFactor = res.errorCode == "two_factor_required" ||
                    (res.statusCode == 403 && res.message.contains("two-factor", ignoreCase = true))
                AuthResult.Error(
                    message = res.message,
                    requiresVerification = needsVerify,
                    requiresTwoFactor = needsTwoFactor
                )
            }
        }
    }

    override suspend fun signUp(data: SignUpData): AuthResult<AuthSession?> {
        val body = JSONObject().apply {
            if (data.fullName != null) put(req.fullNameKey, data.fullName)
            put(req.identifierKey, data.identifier)
            put("channel", data.channel.name.lowercase())
            put(req.passwordKey, data.password)
            put("acceptedTerms", data.acceptedTerms)
            if (data.customFields.isNotEmpty()) {
                put("customFields", JSONObject(data.customFields))
            }
        }
        return when (val res = postJson(config.endpoints.signUpPath, body)) {
            is HttpOutcome.Success -> {
                AuthResult.Success(AuthJsonMapper.parseSession(res.json, resMap, data.identifier))
            }
            is HttpOutcome.Failure -> {
                val needsVerify = res.errorCode == "account_not_verified" ||
                    (res.statusCode == 403 && res.message.contains("not verified", ignoreCase = true))
                val needsTwoFactor = res.errorCode == "two_factor_required" ||
                    (res.statusCode == 403 && res.message.contains("two-factor", ignoreCase = true))
                AuthResult.Error(
                    message = res.message,
                    requiresVerification = needsVerify,
                    requiresTwoFactor = needsTwoFactor
                )
            }
        }
    }

    override suspend fun requestForgotPassword(identifier: String, channel: SelectedChannel): AuthResult<Unit> {
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put("channel", channel.name.lowercase())
        }
        return postForUnit(config.endpoints.forgotPasswordPath, body)
    }

    override suspend fun verifyOtp(identifier: String, otp: String, purpose: OtpPurpose): AuthResult<AuthSession?> {
        val purposeStr = when (purpose) {
            OtpPurpose.TwoFactor -> "2fa"
            else -> purpose.name.lowercase()
        }
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put(req.otpKey, otp)
            put("purpose", purposeStr)
        }
        return when (val res = postJson(config.endpoints.verifyOtpPath, body)) {
            is HttpOutcome.Success -> {
                if (purpose == OtpPurpose.ForgotPassword) {
                    val token = res.json.optString("resetToken").ifBlank { null }
                    if (token != null) pendingResetToken = token
                }
                AuthResult.Success(AuthJsonMapper.parseSession(res.json, resMap, identifier))
            }
            is HttpOutcome.Failure -> AuthResult.Error(otpError = res.message, message = res.message)
        }
    }

    override suspend fun resendOtp(identifier: String, purpose: OtpPurpose): AuthResult<Unit> {
        val purposeStr = when (purpose) {
            OtpPurpose.TwoFactor -> "2fa"
            else -> purpose.name.lowercase()
        }
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put("purpose", purposeStr)
        }
        return postForUnit(config.endpoints.resendOtpPath, body)
    }

    override suspend fun resetPassword(identifier: String, newPassword: String): AuthResult<Unit> {
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put(req.newPasswordKey, newPassword)
            pendingResetToken?.let { put("resetToken", it) }
        }
        return postForUnit(config.endpoints.resetPasswordPath, body).also {
            if (it is AuthResult.Success) pendingResetToken = null
        }
    }

    override suspend fun resendLink(identifier: String, purpose: OtpPurpose): AuthResult<Unit> {
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put("purpose", purpose.name.lowercase())
        }
        return postForUnit(config.endpoints.resendLinkPath, body)
    }

    override suspend fun refreshSession(refreshToken: String): AuthResult<AuthTokens> {
        val body = JSONObject().apply {
            put(req.refreshTokenKey, refreshToken)
        }
        return when (val res = postJson(config.endpoints.refreshTokenPath, body)) {
            is HttpOutcome.Success -> {
                val tokens = AuthJsonMapper.parseTokens(res.json, resMap)
                if (tokens == null) {
                    AuthResult.Error(message = "Missing access token in refresh response")
                } else {
                    AuthResult.Success(tokens)
                }
            }
            is HttpOutcome.Failure -> {
                val needsVerify = res.errorCode == "account_not_verified" ||
                    (res.statusCode == 403 && res.message.contains("not verified", ignoreCase = true))
                val needsTwoFactor = res.errorCode == "two_factor_required" ||
                    (res.statusCode == 403 && res.message.contains("two-factor", ignoreCase = true))
                AuthResult.Error(
                    message = res.message,
                    requiresVerification = needsVerify,
                    requiresTwoFactor = needsTwoFactor
                )
            }
        }
    }

    override suspend fun logout(accessToken: String?) {
        if (baseUrl.isBlank()) return
        val body = JSONObject()
        val headers = if (accessToken != null) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        postJson(config.endpoints.logoutPath, body, extraHeaders = headers)
    }

    suspend fun getActiveSessions(accessToken: String): List<com.authkit.sdk.api.model.ActiveSessionInfo> =
        withContext(Dispatchers.IO) {
            if (baseUrl.isBlank()) return@withContext emptyList()
            var connection: HttpURLConnection? = null
            try {
                val url = URL("$baseUrl/auth/sessions")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = config.connectTimeoutMs
                    readTimeout = config.readTimeoutMs
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    config.apiKey?.let { setRequestProperty(AuthKitConfig.HEADER_API_KEY, it) }
                }
                if (connection.responseCode in 200..299) {
                    val raw = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(raw)
                    val arr = json.optJSONArray("sessions") ?: return@withContext emptyList()
                    val list = mutableListOf<com.authkit.sdk.api.model.ActiveSessionInfo>()
                    for (i in 0 until arr.length()) {
                        val s = arr.optJSONObject(i) ?: continue
                        list += com.authkit.sdk.api.model.ActiveSessionInfo(
                            id = s.optString("id", ""),
                            deviceName = s.optString("device_name", s.optString("deviceName", "Unknown device")),
                            ipAddress = if (s.isNull("ip_address")) null else s.optString("ip_address").ifBlank { null },
                            lastActiveAtEpochSec = s.optLong("last_active_at", s.optLong("lastActiveAtEpochSec", 0L)),
                            expiresAtEpochSec = s.optLong("expires_at", s.optLong("expiresAtEpochSec", 0L))
                        )
                    }
                    list
                } else {
                    emptyList()
                }
            } catch (_: Exception) {
                emptyList()
            } finally {
                connection?.disconnect()
            }
        }

    suspend fun revokeSession(accessToken: String, sessionId: String): Boolean =
        withContext(Dispatchers.IO) {
            if (baseUrl.isBlank()) return@withContext false
            var connection: HttpURLConnection? = null
            try {
                val url = URL("$baseUrl/auth/sessions/$sessionId")
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "DELETE"
                    connectTimeout = config.connectTimeoutMs
                    readTimeout = config.readTimeoutMs
                    setRequestProperty("Authorization", "Bearer $accessToken")
                    config.apiKey?.let { setRequestProperty(AuthKitConfig.HEADER_API_KEY, it) }
                }
                connection.responseCode in 200..299
            } catch (_: Exception) {
                false
            } finally {
                connection?.disconnect()
            }
        }

    suspend fun signOutAllDevices(accessToken: String): Boolean {
        val headers = mapOf("Authorization" to "Bearer $accessToken")
        return postJson("/auth/logout-all", JSONObject(), extraHeaders = headers) is HttpOutcome.Success
    }

    suspend fun setupTotp(accessToken: String): AuthResult<com.authkit.sdk.api.model.TotpSetupInfo> {
        val headers = mapOf("Authorization" to "Bearer $accessToken")
        return when (val res = postJson("/auth/2fa/totp/setup", JSONObject(), extraHeaders = headers)) {
            is HttpOutcome.Success -> {
                val arr = res.json.optJSONArray("backupCodes")
                val codes = mutableListOf<String>()
                if (arr != null) {
                    for (i in 0 until arr.length()) codes += arr.optString(i, "")
                }
                AuthResult.Success(
                    com.authkit.sdk.api.model.TotpSetupInfo(
                        secret = res.json.optString("secret", ""),
                        otpauthUri = res.json.optString("otpauthUri", ""),
                        backupCodes = codes
                    )
                )
            }
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
    }

    suspend fun verifyTotpSetup(accessToken: String, code: String): AuthResult<Boolean> {
        val headers = mapOf("Authorization" to "Bearer $accessToken")
        val body = JSONObject().put("code", code)
        return when (val res = postJson("/auth/2fa/totp/verify", body, extraHeaders = headers)) {
            is HttpOutcome.Success -> AuthResult.Success(res.json.optBoolean("totpEnabled", true))
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
    }

    suspend fun disableTotp(accessToken: String): AuthResult<Boolean> {
        val headers = mapOf("Authorization" to "Bearer $accessToken")
        return when (val res = postJson("/auth/2fa/totp/disable", JSONObject(), extraHeaders = headers)) {
            is HttpOutcome.Success -> AuthResult.Success(res.json.optBoolean("totpEnabled", false))
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
    }

    suspend fun fetchRemoteConfigRaw(): JSONObject? = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank() || config.apiKey.isNullOrBlank()) return@withContext null
        var connection: HttpURLConnection? = null
        try {
            val url = URL("$baseUrl/auth/config")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = config.connectTimeoutMs
                readTimeout = config.readTimeoutMs
                setRequestProperty("Accept", "application/json")
                setRequestProperty(AuthKitConfig.HEADER_API_KEY, config.apiKey)
            }
            if (connection.responseCode in 200..299) {
                val raw = connection.inputStream.bufferedReader().use { it.readText() }
                if (raw.isNotBlank()) JSONObject(raw) else null
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private suspend fun postForUnit(path: String, body: JSONObject): AuthResult<Unit> {
        return when (val res = postJson(path, body)) {
            is HttpOutcome.Success -> AuthResult.Success(Unit)
            is HttpOutcome.Failure -> {
                val needsVerify = res.errorCode == "account_not_verified" ||
                    (res.statusCode == 403 && res.message.contains("not verified", ignoreCase = true))
                val needsTwoFactor = res.errorCode == "two_factor_required" ||
                    (res.statusCode == 403 && res.message.contains("two-factor", ignoreCase = true))
                AuthResult.Error(
                    message = res.message,
                    requiresVerification = needsVerify,
                    requiresTwoFactor = needsTwoFactor
                )
            }
        }
    }

    private sealed interface HttpOutcome {
        data class Success(val json: JSONObject) : HttpOutcome
        data class Failure(
            val message: String,
            val statusCode: Int = 0,
            val errorCode: String? = null
        ) : HttpOutcome
    }

    private suspend fun postJson(
        path: String,
        body: JSONObject,
        extraHeaders: Map<String, String> = emptyMap()
    ): HttpOutcome = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) {
            return@withContext HttpOutcome.Failure("AuthKit baseUrl is not configured.")
        }
        var connection: HttpURLConnection? = null
        try {
            val normalizedPath = if (path.startsWith("/")) path else "/$path"
            val url = URL("$baseUrl$normalizedPath")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = config.connectTimeoutMs
                readTimeout = config.readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                if (!config.apiKey.isNullOrBlank()) {
                    setRequestProperty(AuthKitConfig.HEADER_API_KEY, config.apiKey)
                }
                config.defaultHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
                extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = runCatching { if (raw.isNotBlank()) JSONObject(raw) else JSONObject() }.getOrDefault(JSONObject())

            if (code in 200..299) {
                HttpOutcome.Success(json)
            } else {
                val errCode = json.optString("code").ifBlank { null }
                HttpOutcome.Failure(
                    message = AuthJsonMapper.parseErrorMessage(json, resMap, code),
                    statusCode = code,
                    errorCode = errCode
                )
            }
        } catch (e: Exception) {
            HttpOutcome.Failure(e.message ?: "Network request failed")
        } finally {
            connection?.disconnect()
        }
    }
}
