package com.authkit.sdk.internal.network

import com.authkit.sdk.api.model.AuthResponseMapping
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthJsonMapperTest {

    @Test
    fun `parses flat auth_token and snake_case fields with default mapping`() {
        val json = JSONObject(
            """
            {
              "auth_token": "jwt_123",
              "refresh_token": "ref_456",
              "expires_in": 3600,
              "user_id": "u_1",
              "email": "riya@shop.com",
              "name": "Riya"
            }
            """.trimIndent()
        )

        val session = AuthJsonMapper.parseSession(json, AuthResponseMapping(), "fallback@shop.com")
        assertNotNull(session)
        assertEquals("jwt_123", session?.tokens?.accessToken)
        assertEquals("ref_456", session?.tokens?.refreshToken)
        assertNotNull(session?.tokens?.expiresAtEpochMs)
        assertEquals("u_1", session?.user?.id)
        assertEquals("riya@shop.com", session?.user?.identifier)
        assertEquals("Riya", session?.user?.displayName)
    }

    @Test
    fun `parses deeply nested custom dot-path mapping`() {
        val json = JSONObject(
            """
            {
              "data": {
                "tokens": {
                  "jwt": "nested_jwt_999",
                  "refresh": "nested_ref_888"
                },
                "profile": {
                  "uid": "usr_77",
                  "mail": "dev@acme.com"
                }
              }
            }
            """.trimIndent()
        )

        val mapping = AuthResponseMapping(
            accessTokenPaths = listOf("data.tokens.jwt"),
            refreshTokenPaths = listOf("data.tokens.refresh"),
            userIdPaths = listOf("data.profile.uid"),
            userIdentifierPaths = listOf("data.profile.mail")
        )

        val session = AuthJsonMapper.parseSession(json, mapping, "fallback@acme.com")
        assertNotNull(session)
        assertEquals("nested_jwt_999", session?.tokens?.accessToken)
        assertEquals("nested_ref_888", session?.tokens?.refreshToken)
        assertEquals("usr_77", session?.user?.id)
        assertEquals("dev@acme.com", session?.user?.identifier)
    }

    @Test
    fun `returns null session when access token is absent`() {
        val json = JSONObject("""{"status": "otp_required"}""")
        val session = AuthJsonMapper.parseSession(json, AuthResponseMapping(), "user@example.com")
        assertNull(session)
    }

    @Test
    fun `extracts nested error message or falls back to HTTP status`() {
        val nestedError = JSONObject("""{"error": {"message": "Invalid credentials"}}""")
        assertEquals(
            "Invalid credentials",
            AuthJsonMapper.parseErrorMessage(nestedError, AuthResponseMapping(), 401)
        )

        val emptyJson = JSONObject()
        assertEquals(
            "Request failed with status 500",
            AuthJsonMapper.parseErrorMessage(emptyJson, AuthResponseMapping(), 500)
        )
    }

    @Test
    fun `AuthKitConfig resolves cloud baseUrl when apiKey is set and redacts toString`() {
        val cloudConfig = com.authkit.sdk.api.model.AuthKitConfig(apiKey = "ak_pro_secret_123")
        assertEquals(
            com.authkit.sdk.api.model.AuthKitConfig.DEFAULT_CLOUD_BASE_URL,
            cloudConfig.resolvedBaseUrl()
        )
        assertEquals(false, cloudConfig.toString().contains("ak_pro_secret_123"))

        val localCloudConfig = com.authkit.sdk.api.model.AuthKitConfig(
            apiKey = "ak_free_123",
            baseUrl = "http://10.0.2.2:8080/"
        )
        assertEquals("http://10.0.2.2:8080", localCloudConfig.resolvedBaseUrl())
    }
}
