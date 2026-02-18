package com.example.githubuserrepos.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubuserrepos.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _action = MutableStateFlow<AuthAction?>(null)
    val action: StateFlow<AuthAction?> = _action.asStateFlow()

    fun onSignButtonPressed(token: String) {
        if (token.isBlank()) {
            _state.value = AuthState.InvalidInput("Token cannot be empty")
            return
        }

        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val isValid = repository.signIn(token)
                if (isValid) {
                    _action.value = AuthAction.RouteToMain
                }
            } catch (e: Exception) {
                _state.value = AuthState.InvalidInput(e.message ?: "Invalid token")
                _action.value = AuthAction.ShowError("Authentication failed")
            }
        }
    }

    fun clearAction() {
        _action.value = null
    }
}

sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    data class InvalidInput(val reason: String) : AuthState
}

sealed interface AuthAction {
    data class ShowError(val message: String) : AuthAction
    object RouteToMain : AuthAction
}