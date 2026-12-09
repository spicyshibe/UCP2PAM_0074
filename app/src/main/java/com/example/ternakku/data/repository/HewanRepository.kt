package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiErrorParser
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.UnauthorizedException
import retrofit2.Response

class HewanRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun getAllHewan(): Result<List<Hewan>> =
        executeProtected(
            call = { apiService.getAllHewan() },
            extract = { it.data }
        )

    suspend fun getHewanById(id: Int): Result<Hewan> =
        executeProtected(
            call = { apiService.getHewanById(id) },
            extract = { it.data }
        )

    suspend fun createHewan(request: HewanRequest): Result<Hewan> =
        executeProtected(
            call = { apiService.createHewan(request) },
            extract = { it.data }
        )

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> =
        executeProtected(
            call = { apiService.updateHewan(id, request) },
            extract = { it.data }
        )

    suspend fun deleteHewan(id: Int): Result<String> =
        executeProtected(
            call = { apiService.deleteHewan(id) },
            extract = { it.message }
        )

    private suspend fun <T, R> executeProtected(
        call: suspend () -> Response<T>,
        extract: (T) -> R?
    ): Result<R> {
        return try {
            val response = call()
            handleProtectedResponse(response, extract)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parseException(e)))
        }
    }

    private fun <T, R> handleProtectedResponse(
        response: Response<T>,
        extract: (T) -> R?
    ): Result<R> {
        if (response.isSuccessful) {
            val body = response.body()
            val value = if (body != null) extract(body) else null
            return if (value != null) {
                Result.success(value)
            } else {
                Result.failure(Exception("Respons server kosong."))
            }
        }

        val errorMessage = ApiErrorParser.parseHttpError(
            response.code(),
            response.errorBody()?.string()
        )

        if (response.code() == 401 || response.code() == 403) {
            tokenManager.clearSession()
            return Result.failure(UnauthorizedException(errorMessage))
        }

        return Result.failure(Exception(errorMessage))
    }
}
