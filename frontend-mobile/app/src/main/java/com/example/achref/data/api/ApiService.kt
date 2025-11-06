package com.example.achref.data.api

import com.example.achref.data.model.LoginRequest
import com.example.achref.data.model.LoginResponse
import com.example.achref.data.model.SignupRequest
import com.example.achref.data.model.SignupResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<SignupResponse>
}
