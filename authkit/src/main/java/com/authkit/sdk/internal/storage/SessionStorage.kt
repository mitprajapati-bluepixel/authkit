package com.authkit.sdk.internal.storage

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.AuthUser
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal interface SessionStorage {
    fun saveSession(session: AuthSession)
    fun loadSession(): AuthSession?
    fun clearSession()
}

internal class InMemorySessionStorage : SessionStorage {
    private var cached: AuthSession? = null
    override fun saveSession(session: AuthSession) {
        cached = session
    }
    override fun loadSession(): AuthSession? = cached
    override fun clearSession() {
        cached = null
    }
}

/**
 * Stores [AuthSession] in SharedPreferences encrypted with an AES-256-GCM key managed by
 * Android Keystore.
 */
internal class KeystoreSessionStorage(context: Context) : SessionStorage {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveSession(session: AuthSession) {
        val json = serializeSession(session)
        val encrypted = encrypt(json)
        prefs.edit().putString(KEY_SESSION, encrypted).apply()
    }

    override fun loadSession(): AuthSession? {
        val stored = prefs.getString(KEY_SESSION, null) ?: return null
        return runCatching {
            val decrypted = decrypt(stored)
            deserializeSession(decrypted)
        }.getOrNull()
    }

    override fun clearSession() {
        prefs.edit().remove(KEY_SESSION).apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
        return "$ivB64:$dataB64"
    }

    private fun decrypt(payload: String): String {
        val parts = payload.split(":")
        require(parts.size == 2) { "Invalid encrypted session payload" }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val cipherBytes = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
    }

    private fun serializeSession(session: AuthSession): String {
        val obj = JSONObject()
        obj.put("userId", session.user.id)
        obj.put("identifier", session.user.identifier)
        if (session.user.displayName != null) obj.put("displayName", session.user.displayName)
        obj.put("accessToken", session.tokens.accessToken)
        if (session.tokens.refreshToken != null) obj.put("refreshToken", session.tokens.refreshToken)
        if (session.tokens.expiresAtEpochMs != null) obj.put("expiresAtEpochMs", session.tokens.expiresAtEpochMs)
        return obj.toString()
    }

    private fun deserializeSession(raw: String): AuthSession {
        val obj = JSONObject(raw)
        val user = AuthUser(
            id = obj.getString("userId"),
            identifier = obj.getString("identifier"),
            displayName = obj.optString("displayName").takeIf { it.isNotEmpty() }
        )
        val tokens = AuthTokens(
            accessToken = obj.getString("accessToken"),
            refreshToken = obj.optString("refreshToken").takeIf { it.isNotEmpty() },
            expiresAtEpochMs = if (obj.has("expiresAtEpochMs")) obj.getLong("expiresAtEpochMs") else null
        )
        return AuthSession(user = user, tokens = tokens)
    }

    private companion object {
        const val PREFS_NAME = "authkit_secure_session"
        const val KEY_SESSION = "encrypted_session"
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val KEY_ALIAS = "authkit_session_aes_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
