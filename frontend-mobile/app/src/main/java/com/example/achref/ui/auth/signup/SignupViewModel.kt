package com.example.achref.ui.auth.signup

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

data class SignupState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class SignupViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _signupState = mutableStateOf(SignupState())
    val signupState: State<SignupState> = _signupState
    
    private val _username = mutableStateOf("")
    val username: State<String> = _username
    
    private val _email = mutableStateOf("")
    val email: State<String> = _email
    
    private val _password = mutableStateOf("")
    val password: State<String> = _password
    
    private val _confirmPassword = mutableStateOf("")
    val confirmPassword: State<String> = _confirmPassword
    
    private val _firstName = mutableStateOf("")
    val firstName: State<String> = _firstName
    
    private val _lastName = mutableStateOf("")
    val lastName: State<String> = _lastName
    
    fun onUsernameChange(newUsername: String) {
        _username.value = newUsername
    }
    
    fun onEmailChange(newEmail: String) {
        _email.value = newEmail
    }
    
    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }
    
    fun onConfirmPasswordChange(newConfirmPassword: String) {
        _confirmPassword.value = newConfirmPassword
    }
    
    fun onFirstNameChange(newFirstName: String) {
        _firstName.value = newFirstName
    }
    
    fun onLastNameChange(newLastName: String) {
        _lastName.value = newLastName
    }
    
    fun signup() {
        // Validation
        if (_username.value.isBlank()) {
            _signupState.value = SignupState(error = "Username cannot be empty")
            return
        }
        
        if (_email.value.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(_email.value).matches()) {
            _signupState.value = SignupState(error = "Please enter a valid email")
            return
        }
        
        if (_password.value.length < 6) {
            _signupState.value = SignupState(error = "Password must be at least 6 characters")
            return
        }
        
        if (_password.value != _confirmPassword.value) {
            _signupState.value = SignupState(error = "Passwords do not match")
            return
        }
        
        if (_firstName.value.isBlank()) {
            _signupState.value = SignupState(error = "First name cannot be empty")
            return
        }
        
        if (_lastName.value.isBlank()) {
            _signupState.value = SignupState(error = "Last name cannot be empty")
            return
        }
        
        authRepository.signup(
            _username.value,
            _email.value,
            _password.value,
            _firstName.value,
            _lastName.value
        ).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _signupState.value = SignupState(isLoading = true)
                }
                is Resource.Success -> {
                    _signupState.value = SignupState(
                        isSuccess = true,
                        successMessage = result.data?.message ?: "Registration successful!"
                    )
                }
                is Resource.Error -> {
                    _signupState.value = SignupState(error = result.message ?: "Registration failed")
                }
            }
        }.launchIn(viewModelScope)
    }
    
    fun clearError() {
        _signupState.value = _signupState.value.copy(error = null)
    }
}
