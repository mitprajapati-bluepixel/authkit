package com.authkit.demo.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.authkit.demo.data.FakeAuthRepository
import com.authkit.demo.data.FakeAuthResult
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.LoginRequestState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AuthSimulationEvent {
    data class NavigateToSuccess(val identifier: String) : AuthSimulationEvent
}

class AuthSimulationViewModel(
    private val repository: FakeAuthRepository = FakeAuthRepository()
) : ViewModel() {

    private val _requestState = MutableStateFlow(LoginRequestState())
    val requestState: StateFlow<LoginRequestState> = _requestState.asStateFlow()

    private val _events = Channel<AuthSimulationEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun login(credentials: LoginCredentials) {
        if (_requestState.value.isLoading) return

        viewModelScope.launch {
            _requestState.value = LoginRequestState(isLoading = true)
            when (val result = repository.login(credentials.identifier, credentials.password)) {
                is FakeAuthResult.Success -> {
                    _requestState.value = LoginRequestState(isLoading = false)
                    _events.send(AuthSimulationEvent.NavigateToSuccess(result.userDisplayName))
                }
                is FakeAuthResult.Failure -> {
                    _requestState.value = LoginRequestState(
                        isLoading = false,
                        errorMessage = result.generalError,
                        identifierError = result.identifierError,
                        passwordError = result.passwordError
                    )
                }
            }
        }
    }

    fun onIdentifierChanged() {
        _requestState.update { current ->
            if (current.identifierError != null || current.errorMessage != null) {
                current.copy(identifierError = null, errorMessage = null)
            } else {
                current
            }
        }
    }

    fun onPasswordChanged() {
        _requestState.update { current ->
            if (current.passwordError != null || current.errorMessage != null) {
                current.copy(passwordError = null, errorMessage = null)
            } else {
                current
            }
        }
    }
}
