package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val loginState: StateFlow<UiState<String>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    private val _sessionNotice = MutableStateFlow<String?>(null)
    val sessionNotice: StateFlow<String?> = _sessionNotice.asStateFlow()

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        val validationError = validateLoginInput(trimmedEmail, password)
        if (validationError != null) {
            _loginState.value = UiState.Error(validationError)
            return
        }

        _loginState.value = UiState.Loading
        viewModelScope.launch {
            val result = authRepository.login(trimmedEmail, password)
            _loginState.value = result.fold(
                onSuccess = { response ->
                    _sessionNotice.value = null
                    UiState.Success(response.message)
                },
                onFailure = { error ->
                    UiState.Error(error.message ?: "Login gagal. Silakan coba lagi.")
                }
            )
        }
    }

    fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        val trimmedUsername = username.trim()
        val trimmedEmail = email.trim()
        val validationError = validateRegisterInput(
            username = trimmedUsername,
            email = trimmedEmail,
            password = password,
            confirmPassword = confirmPassword
        )
        if (validationError != null) {
            _registerState.value = UiState.Error(validationError)
            return
        }

        _registerState.value = UiState.Loading
        viewModelScope.launch {
            val result = authRepository.register(trimmedUsername, trimmedEmail, password)
            _registerState.value = result.fold(
                onSuccess = {
                    UiState.Success("Registrasi berhasil! Silakan login dengan akun Anda.")
                },
                onFailure = { error ->
                    UiState.Error(error.message ?: "Registrasi gagal. Silakan coba lagi.")
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
        _loginState.value = UiState.Idle
        _registerState.value = UiState.Idle
    }

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun getCurrentUsername(): String = authRepository.getCurrentUsername()

    fun resetLoginState() {
        _loginState.value = UiState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = UiState.Idle
    }

    fun setSessionNotice(message: String?) {
        _sessionNotice.value = message
    }

    fun clearSessionNotice() {
        _sessionNotice.value = null
    }

    private fun validateLoginInput(email: String, password: String): String? {
        if (email.isBlank()) return "Email wajib diisi."
        if (!EMAIL_REGEX.matches(email)) return "Format email tidak valid."
        if (password.isBlank()) return "Password wajib diisi."
        return null
    }

    private fun validateRegisterInput(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? {
        if (username.isBlank()) return "Username wajib diisi."
        if (username.length < 3) return "Username minimal 3 karakter."
        if (username.any { it.isWhitespace() }) return "Username tidak boleh mengandung spasi."
        if (email.isBlank()) return "Email wajib diisi."
        if (!EMAIL_REGEX.matches(email)) return "Format email tidak valid."
        if (password.length < 8) return "Password minimal 8 karakter."
        if (password != confirmPassword) return "Konfirmasi password tidak cocok."
        return null
    }

    class Factory(
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(authRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
