package com.authkit.sdk.internal.network

import com.authkit.sdk.api.model.AuthResponseMapping
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.AuthUser
import org.json.JSONObject

/**
 * Pure JSON dot-path traversal and mapping helper for [RestAuthProvider].
 */
internal object AuthJsonMapper {

    fun optString(json: JSONObject, paths: List<String>): String? {
        for (path in paths) {
            val value = resolvePath(json, path)
            if (value != null && value !== JSONObject.NULL &&
                value !is JSONObject && value !is org.json.JSONArray
            ) {
                val str = value.toString()
                if (str.isNotBlank() && str != "null") {
                    return str
                }
            }
        }
        return null
    }

    fun optLong(json: JSONObject, paths: List<String>): Long? {
        for (path in paths) {
            val value = resolvePath(json, path)
            when (value) {
                is Number -> return value.toLong()
                is String -> value.toLongOrNull()?.let { return it }
            }
        }
        return null
    }

    fun parseTokens(json: JSONObject, mapping: AuthResponseMapping): AuthTokens? {
        val accessToken = optString(json, mapping.accessTokenPaths) ?: return null
        val refreshToken = optString(json, mapping.refreshTokenPaths)
        val expiresAt = optLong(json, mapping.expiresAtEpochMsPaths)
            ?: optLong(json, mapping.expiresInSecondsPaths)?.let { seconds ->
                System.currentTimeMillis() + seconds * 1000L
            }
        return AuthTokens(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAtEpochMs = expiresAt
        )
    }

    fun parseSession(
        json: JSONObject,
        mapping: AuthResponseMapping,
        fallbackIdentifier: String
    ): AuthSession? {
        val tokens = parseTokens(json, mapping) ?: return null
        val identifier = optString(json, mapping.userIdentifierPaths) ?: fallbackIdentifier
        val userId = optString(json, mapping.userIdPaths) ?: identifier
        val displayName = optString(json, mapping.userDisplayNamePaths)
        val role = optString(json, listOf("user.role", "data.user.role", "role"))
        val userObj = json.optJSONObject("user") ?: json.optJSONObject("data")?.optJSONObject("user")
        val totpEnabled = userObj?.optBoolean("totpEnabled", false) ?: false
        return AuthSession(
            user = AuthUser(
                id = userId,
                identifier = identifier,
                displayName = displayName,
                role = role,
                totpEnabled = totpEnabled
            ),
            tokens = tokens
        )
    }

    fun parseErrorMessage(
        json: JSONObject,
        mapping: AuthResponseMapping,
        statusCode: Int
    ): String {
        val direct = optString(json, mapping.errorMessagePaths)
        if (!direct.isNullOrBlank()) return direct

        val detailArr = json.optJSONArray("detail")
        if (detailArr != null && detailArr.length() > 0) {
            val first = detailArr.optJSONObject(0)
            val msg = first?.optString("msg")?.takeIf { it.isNotBlank() }
            if (msg != null) return msg
        }
        return "Request failed with status $statusCode"
    }

    private fun resolvePath(root: JSONObject, dotPath: String): Any? {
        val segments = dotPath.split('.')
        var current: Any? = root
        for (segment in segments) {
            if (current !is JSONObject || !current.has(segment)) {
                return null
            }
            current = current.opt(segment)
        }
        return current
    }
}
