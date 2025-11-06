package com.example.achref.ui.auth.login

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.achref.data.repository.AuthRepository
import com.example.achref.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class LoginState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _loginState = mutableStateOf(LoginState())
    val loginState: State<LoginState> = _loginState
    
    private val _username = mutableStateOf("")
    val username: State<String> = _username
    
    private val _password = mutableStateOf("")
    val password: State<String> = _password
    
    fun onUsernameChange(newUsername: String) {
        _username.value = newUsername
    }
    
    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }
    
    fun login() {
        if (_username.value.isBlank()) {
            _loginState.value = LoginState(error = "Username cannot be empty")
            return
        }
        
        if (_password.value.isBlank()) {
            _loginState.value = LoginState(error = "Password cannot be empty")
            return
        }
        
        authRepository.login(_username.value, _password.value).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _loginState.value = LoginState(isLoading = true)
                }
                is Resource.Success -> {
                    _loginState.value = LoginState(isSuccess = true)
                }
                is Resource.Error -> {
                    _loginState.value = LoginState(error = result.message ?: "Login failed")
                }
            }
        }.launchIn(viewModelScope)
    }
    
    fun clearError() {
        _loginState.value = _loginState.value.copy(error = null)
    }
}
