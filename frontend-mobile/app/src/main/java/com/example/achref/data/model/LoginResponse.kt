package com.example.achref.data.model

data class LoginResponse(
    val jwt: String?,
    val username: String?,
    val errorMessage: String?
)
