package com.authkit.sdk.internal.session

import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.provider.AuthProvider
import com.authkit.sdk.internal.storage.SessionStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Thread-safe manager for the active [AuthSession] and automatic token refresh.
 */
internal class SessionManager(
    private var storage: SessionStorage? = null,
    private var provider: AuthProvider? = null
) {
    private val refreshMutex = Mutex()
    private val _session = MutableStateFlow<AuthSession?>(null)
    val session: StateFlow<AuthSession?> = _session.asStateFlow()

    fun configure(storage: SessionStorage, provider: AuthProvider) {
        this.storage = storage
        this.provider = provider
        _session.value = storage.loadSession()
    }

    fun updateSession(session: AuthSession) {
        storage?.saveSession(session)
        _session.value = session
    }

    suspend fun getValidAccessToken(forceRefresh: Boolean = false): String? {
        val current = _session.value ?: return null
        if (!forceRefresh && !current.tokens.isExpired()) {
            return current.tokens.accessToken
        }

        val refreshToken = current.tokens.refreshToken ?: return current.tokens.accessToken
        val activeProvider = provider ?: return current.tokens.accessToken

        return refreshMutex.withLock {
            val latest = _session.value ?: return@withLock null
            if (!forceRefresh && !latest.tokens.isExpired()) {
                return@withLock latest.tokens.accessToken
            }
            when (val result = activeProvider.refreshSession(refreshToken)) {
                is AuthResult.Success -> {
                    val updated = latest.copy(tokens = result.data)
                    updateSession(updated)
                    result.data.accessToken
                }
                is AuthResult.Error -> {
                    clearSession()
                    null
                }
            }
        }
    }

    suspend fun logout() {
        val token = _session.value?.tokens?.accessToken
        runCatching { provider?.logout(token) }
        clearSession()
    }

    fun clearSession() {
        storage?.clearSession()
        _session.value = null
    }
}
