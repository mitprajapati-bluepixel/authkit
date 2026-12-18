package com.authkit.sdk.internal.network

import com.authkit.sdk.api.model.AuthKitConfig
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.OtpPurpose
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
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
    }

    override suspend fun signUp(data: SignUpData): AuthResult<AuthSession?> {
        val body = JSONObject().apply {
            if (data.fullName != null) put(req.fullNameKey, data.fullName)
            put(req.identifierKey, data.identifier)
            put("channel", data.channel.name.lowercase())
            put(req.passwordKey, data.password)
            put("acceptedTerms", data.acceptedTerms)
        }
        return when (val res = postJson(config.endpoints.signUpPath, body)) {
            is HttpOutcome.Success -> {
                AuthResult.Success(AuthJsonMapper.parseSession(res.json, resMap, data.identifier))
            }
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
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
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put(req.otpKey, otp)
            put("purpose", purpose.name.lowercase())
        }
        return when (val res = postJson(config.endpoints.verifyOtpPath, body)) {
            is HttpOutcome.Success -> {
                AuthResult.Success(AuthJsonMapper.parseSession(res.json, resMap, identifier))
            }
            is HttpOutcome.Failure -> AuthResult.Error(otpError = res.message)
        }
    }

    override suspend fun resendOtp(identifier: String, purpose: OtpPurpose): AuthResult<Unit> {
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put("purpose", purpose.name.lowercase())
        }
        return postForUnit(config.endpoints.resendOtpPath, body)
    }

    override suspend fun resetPassword(identifier: String, newPassword: String): AuthResult<Unit> {
        val body = JSONObject().apply {
            put(req.identifierKey, identifier)
            put(req.newPasswordKey, newPassword)
        }
        return postForUnit(config.endpoints.resetPasswordPath, body)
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
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
    }

    override suspend fun logout(accessToken: String?) {
        if (baseUrl.isBlank()) return
        val body = JSONObject()
        val headers = if (accessToken != null) mapOf("Authorization" to "Bearer $accessToken") else emptyMap()
        postJson(config.endpoints.logoutPath, body, extraHeaders = headers)
    }

    private suspend fun postForUnit(path: String, body: JSONObject): AuthResult<Unit> {
        return when (val res = postJson(path, body)) {
            is HttpOutcome.Success -> AuthResult.Success(Unit)
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
    }

    private sealed interface HttpOutcome {
        data class Success(val json: JSONObject) : HttpOutcome
        data class Failure(val message: String) : HttpOutcome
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
                HttpOutcome.Failure(AuthJsonMapper.parseErrorMessage(json, resMap, code))
            }
        } catch (e: Exception) {
            HttpOutcome.Failure(e.message ?: "Network request failed")
        } finally {
            connection?.disconnect()
        }
    }
}
