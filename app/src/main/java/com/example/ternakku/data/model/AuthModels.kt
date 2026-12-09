package com.example.ternakku.data.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RegisterUserData(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class RegisterResponse(
    val success: Boolean? = null,
    val message: String,
    val data: RegisterUserData? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginUserData(
    val id: String,
    val username: String
)

data class LoginResponse(
    val success: Boolean? = null,
    val message: String,
    val token: String? = null,
    val user: LoginUserData? = null
)
