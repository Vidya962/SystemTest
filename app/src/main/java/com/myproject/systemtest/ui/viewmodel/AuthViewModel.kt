package com.myproject.systemtest.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myproject.systemtest.domain.repository.AuthRepository
import com.myproject.systemtest.ui.state.AuthUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableLiveData<AuthUiState>(AuthUiState.Idle)
    val uiState: LiveData<AuthUiState> = _uiState

    fun isLoggedInAndVerified(): Boolean {
        return authRepository.isUserLoggedIn() && authRepository.isEmailVerified()
    }

    fun login(email: String, password: String) {
        val error = validateLogin(email, password)
        if (error != null) {
            _uiState.value = AuthUiState.Error(error)
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.login(email.trim(), password)
            if (result.isSuccess) {
                _uiState.value = AuthUiState.LoggedIn(result.getOrDefault(false))
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    fun signup(email: String, password: String, confirmPassword: String) {
        val error = validateSignup(email, password, confirmPassword)
        if (error != null) {
            _uiState.value = AuthUiState.Error(error)
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.signup(email.trim(), password)
            if (result.isSuccess) {
                _uiState.value = AuthUiState.Success("Signup successful. Verification email sent.")
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Signup failed")
            }
        }
    }

    fun forgotPassword(email: String) {
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = AuthUiState.Error("Enter a valid email")
            return
        }

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = authRepository.sendPasswordReset(email.trim())
            if (result.isSuccess) {
                _uiState.value = AuthUiState.Success("Password reset email sent")
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Failed to send reset email")
            }
        }
    }

    fun logout() = authRepository.logout()

    private fun validateLogin(email: String, password: String): String? {
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) return "Enter a valid email"
        if (password.length < 6) return "Password must be at least 6 characters"
        return null
    }

    private fun validateSignup(email: String, password: String, confirmPassword: String): String? {
        validateLogin(email, password)?.let { return it }
        if (password != confirmPassword) return "Password and confirm password must match"
        return null
    }
}
