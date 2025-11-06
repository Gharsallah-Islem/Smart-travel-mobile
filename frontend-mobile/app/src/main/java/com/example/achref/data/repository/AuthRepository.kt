package com.example.achref.data.repository

import com.example.achref.data.api.ApiService
import com.example.achref.data.local.TokenManager
import com.example.achref.data.model.LoginRequest
import com.example.achref.data.model.LoginResponse
import com.example.achref.data.model.SignupRequest
import com.example.achref.data.model.SignupResponse
import com.example.achref.util.Resource
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Response
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    
    fun login(username: String, password: String): Flow<Resource<LoginResponse>> = flow {
        try {
            emit(Resource.Loading())
            
            val response = apiService.login(LoginRequest(username, password))
            
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                
                if (loginResponse.jwt != null) {
                    // Save token and username
                    tokenManager.saveToken(loginResponse.jwt)
                    tokenManager.saveUsername(loginResponse.username ?: "")
                    emit(Resource.Success(loginResponse))
                } else {
                    emit(Resource.Error(loginResponse.errorMessage ?: "Login failed"))
                }
            } else {
                val errorMessage = try {
                    val errorBody = response.errorBody()?.string()
                    val gson = Gson()
                    val errorResponse = gson.fromJson(errorBody, com.example.achref.data.model.ErrorResponse::class.java)
                    errorResponse.message
                } catch (e: Exception) {
                    "Login failed: ${response.message()}"
                }
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "An unexpected error occurred"))
        }
    }
    
    fun signup(
        username: String,
        email: String,
        password: String,
        firstName: String,
        lastName: String
    ): Flow<Resource<SignupResponse>> = flow {
        try {
            emit(Resource.Loading())
            
            val response = apiService.signup(
                SignupRequest(username, email, password, firstName, lastName)
            )
            
            if (response.isSuccessful && response.body() != null) {
                val signupResponse = response.body()!!
                emit(Resource.Success(signupResponse))
            } else {
                val errorMessage = try {
                    val errorBody = response.errorBody()?.string()
                    val gson = Gson()
                    val errorResponse = gson.fromJson(errorBody, com.example.achref.data.model.ErrorResponse::class.java)
                    errorResponse.message
                } catch (e: Exception) {
                    "Registration failed: ${response.message()}"
                }
                emit(Resource.Error(errorMessage))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "An unexpected error occurred"))
        }
    }
    
    suspend fun logout() {
        tokenManager.clearToken()
    }
    
    fun getToken(): Flow<String?> = tokenManager.getToken()
    
    fun getUsername(): Flow<String?> = tokenManager.getUsername()
}
