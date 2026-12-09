package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ApiErrorResponse
import com.google.gson.Gson
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class UnauthorizedException(message: String) : Exception(message)

object ApiErrorParser {

    private val gson = Gson()

    fun parseHttpError(code: Int, errorBody: String?): String {
        val parsed = runCatching {
            if (!errorBody.isNullOrBlank()) {
                gson.fromJson(errorBody, ApiErrorResponse::class.java)
            } else {
                null
            }
        }.getOrNull()

        val serverMessage = parsed?.message?.takeIf { it.isNotBlank() }
            ?: parsed?.errors?.firstOrNull()?.msg?.takeIf { it.isNotBlank() }

        if (serverMessage != null) {
            return serverMessage
        }

        return when (code) {
            400 -> "Data yang dikirim tidak valid. Periksa kembali isian Anda."
            401 -> "Sesi tidak ditemukan atau kredensial salah. Silakan login ulang."
            403 -> "Sesi telah berakhir atau tidak valid. Silakan login kembali."
            404 -> "Data tidak ditemukan."
            409 -> "Data sudah terdaftar sebelumnya."
            in 500..599 -> "Server sedang mengalami gangguan. Coba beberapa saat lagi."
            else -> "Terjadi kesalahan pada permintaan (kode $code)."
        }
    }

    fun parseException(throwable: Throwable): String {
        return when (throwable) {
            is UnauthorizedException -> throwable.message ?: "Sesi berakhir. Silakan login ulang."
            is UnknownHostException, is ConnectException ->
                "Tidak dapat terhubung ke server. Pastikan backend aktif dan koneksi tersedia."
            is SocketTimeoutException ->
                "Koneksi ke server melebihi batas waktu (timeout). Silakan coba lagi."
            is IOException ->
                "Gangguan jaringan saat menghubungi server. Periksa koneksi Anda."
            else -> throwable.message?.takeIf { it.isNotBlank() }
                ?: "Terjadi kesalahan yang tidak terduga."
        }
    }
}
