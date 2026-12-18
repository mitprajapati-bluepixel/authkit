package com.authkit.sdk.internal.network

import com.authkit.sdk.api.model.AuthKitConfig
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.AuthUser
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
 * Lightweight built-in REST [AuthProvider] backed by [HttpURLConnection] and [JSONObject].
 */
internal class RestAuthProvider(
    private val config: AuthKitConfig
) : AuthProvider {

    private val baseUrl: String = config.baseUrl?.trimEnd('/') ?: ""

    override suspend fun login(credentials: LoginCredentials): AuthResult<AuthSession> {
        val body = JSONObject().apply {
            put("identifier", credentials.identifier)
            put("password", credentials.password)
        }
        return postForSession(config.endpoints.loginPath, body, fallbackIdentifier = credentials.identifier)
    }

    override suspend fun signUp(data: SignUpData): AuthResult<AuthSession?> {
        val body = JSONObject().apply {
            if (data.fullName != null) put("fullName", data.fullName)
            put("identifier", data.identifier)
            put("channel", data.channel.name.lowercase())
            put("password", data.password)
            put("acceptedTerms", data.acceptedTerms)
        }
        return when (val res = postJson(config.endpoints.signUpPath, body)) {
            is HttpOutcome.Success -> {
                val accessToken = res.json.optString("accessToken")
                if (accessToken.isNotBlank()) {
                    AuthResult.Success(parseSession(res.json, data.identifier))
                } else {
                    AuthResult.Success(null)
                }
            }
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
    }

    override suspend fun requestForgotPassword(identifier: String, channel: SelectedChannel): AuthResult<Unit> {
        val body = JSONObject().apply {
            put("identifier", identifier)
            put("channel", channel.name.lowercase())
        }
        return postForUnit(config.endpoints.forgotPasswordPath, body)
    }

    override suspend fun verifyOtp(identifier: String, otp: String, purpose: OtpPurpose): AuthResult<AuthSession?> {
        val body = JSONObject().apply {
            put("identifier", identifier)
            put("otp", otp)
            put("purpose", purpose.name.lowercase())
        }
        return when (val res = postJson(config.endpoints.verifyOtpPath, body)) {
            is HttpOutcome.Success -> {
                val accessToken = res.json.optString("accessToken")
                if (accessToken.isNotBlank()) {
                    AuthResult.Success(parseSession(res.json, identifier))
                } else {
                    AuthResult.Success(null)
                }
            }
            is HttpOutcome.Failure -> AuthResult.Error(otpError = res.message)
        }
    }

    override suspend fun resendOtp(identifier: String, purpose: OtpPurpose): AuthResult<Unit> {
        val body = JSONObject().apply {
            put("identifier", identifier)
            put("purpose", purpose.name.lowercase())
        }
        return postForUnit(config.endpoints.resendOtpPath, body)
    }

    override suspend fun resetPassword(identifier: String, newPassword: String): AuthResult<Unit> {
        val body = JSONObject().apply {
            put("identifier", identifier)
            put("newPassword", newPassword)
        }
        return postForUnit(config.endpoints.resetPasswordPath, body)
    }

    override suspend fun resendLink(identifier: String, purpose: OtpPurpose): AuthResult<Unit> {
        val body = JSONObject().apply {
            put("identifier", identifier)
            put("purpose", purpose.name.lowercase())
        }
        return postForUnit(config.endpoints.resendLinkPath, body)
    }

    override suspend fun refreshSession(refreshToken: String): AuthResult<AuthTokens> {
        val body = JSONObject().apply {
            put("refreshToken", refreshToken)
        }
        return when (val res = postJson(config.endpoints.refreshTokenPath, body)) {
            is HttpOutcome.Success -> {
                val accessToken = res.json.optString("accessToken")
                if (accessToken.isBlank()) {
                    AuthResult.Error(message = "Missing accessToken in refresh response")
                } else {
                    AuthResult.Success(parseTokens(res.json))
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

    private suspend fun postForSession(
        path: String,
        body: JSONObject,
        fallbackIdentifier: String
    ): AuthResult<AuthSession> {
        return when (val res = postJson(path, body)) {
            is HttpOutcome.Success -> AuthResult.Success(parseSession(res.json, fallbackIdentifier))
            is HttpOutcome.Failure -> AuthResult.Error(message = res.message)
        }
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
                val msg = json.optString("message")
                    .ifBlank { json.optString("error") }
                    .ifBlank { "Request failed with status $code" }
                HttpOutcome.Failure(msg)
            }
        } catch (e: Exception) {
            HttpOutcome.Failure(e.message ?: "Network request failed")
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseSession(json: JSONObject, fallbackIdentifier: String): AuthSession {
        val userObj = json.optJSONObject("user") ?: JSONObject()
        val user = AuthUser(
            id = userObj.optString("id").ifBlank { fallbackIdentifier },
            identifier = userObj.optString("identifier").ifBlank { fallbackIdentifier },
            displayName = userObj.optString("displayName").takeIf { it.isNotBlank() }
        )
        return AuthSession(user = user, tokens = parseTokens(json))
    }

    private fun parseTokens(json: JSONObject): AuthTokens {
        val expiresAt = when {
            json.has("expiresAtEpochMs") -> json.getLong("expiresAtEpochMs")
            json.has("expiresInSeconds") -> System.currentTimeMillis() + json.getLong("expiresInSeconds") * 1000L
            else -> null
        }
        return AuthTokens(
            accessToken = json.optString("accessToken"),
            refreshToken = json.optString("refreshToken").takeIf { it.isNotBlank() },
            expiresAtEpochMs = expiresAt
        )
    }
}
