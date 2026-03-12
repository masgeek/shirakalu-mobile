package com.shirakalu.manager.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shirakalu.manager.data.network.ApiService
import com.shirakalu.manager.data.network.model.LoginRequest
import com.shirakalu.manager.data.store.AuthDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String?   = null,
)

class LoginViewModel(
    private val api: ApiService,
    private val authDataStore: AuthDataStore,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    fun onUsernameChange(v: String) = _state.emit { copy(username = v, error = null) }
    fun onPasswordChange(v: String) = _state.emit { copy(password = v, error = null) }

    fun login(onSuccess: () -> Unit) {
        val s = _state.value
        if (s.username.isBlank() || s.password.isBlank()) {
            _state.emit { copy(error = "Username and password are required.") }
            return
        }
        viewModelScope.launch {
            _state.emit { copy(loading = true, error = null) }
            try {
                val res = api.login(LoginRequest(s.username.trim(), s.password.trim()))
                authDataStore.save(res.token, res.user)
                onSuccess()
            } catch (e: Exception) {
                _state.emit { copy(error = e.message ?: "Login failed") }
            } finally {
                _state.emit { copy(loading = false) }
            }
        }
    }

    private fun MutableStateFlow<LoginUiState>.emit(block: LoginUiState.() -> LoginUiState) {
        value = value.block()
    }
}
