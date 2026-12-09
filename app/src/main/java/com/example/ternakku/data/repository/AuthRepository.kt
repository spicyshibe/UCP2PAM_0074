package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterUserData
import com.example.ternakku.data.remote.ApiErrorParser
import com.example.ternakku.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterUserData> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim().lowercase(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                val errorMessage = ApiErrorParser.parseHttpError(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseException(e)))
        }
    }

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val normalizedEmail = email.trim().lowercase()
            val response = apiService.login(
                LoginRequest(email = normalizedEmail, password = password)
            )
            val body = response.body()
            if (response.isSuccessful && body != null && !body.token.isNullOrBlank()) {
                tokenManager.saveSession(
                    token = body.token,
                    userId = body.user?.id.orEmpty(),
                    username = body.user?.username.orEmpty(),
                    email = normalizedEmail
                )
                Result.success(body)
            } else {
                val errorMessage = ApiErrorParser.parseHttpError(
                    response.code(),
                    response.errorBody()?.string()
                )
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseException(e)))
        }
    }

    fun logout() {
        tokenManager.clearSession()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getCurrentUsername(): String =
        tokenManager.getUsername()?.takeIf { it.isNotBlank() } ?: "Peternak"
}
