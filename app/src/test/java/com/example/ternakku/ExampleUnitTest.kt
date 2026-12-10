package com.example.ternakku

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.ApiErrorParser
import com.example.ternakku.data.remote.UnauthorizedException
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggalDisplay
import com.example.ternakku.ui.viewmodel.filterHewanList
import com.example.ternakku.ui.viewmodel.validateTanggalLahir
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDate

class ExampleUnitTest {

    @Test
    fun parseHttpError_prefersServerMessage() {
        val body = """{"success":false,"message":"Email sudah digunakan"}"""
        val result = ApiErrorParser.parseHttpError(409, body)
        assertEquals("Email sudah digunakan", result)
    }

    @Test
    fun parseHttpError_extractsValidationErrorsArray() {
        val body = """{"success":false,"errors":[{"msg":"Password minimal 8 karakter","path":"password"}]}"""
        val result = ApiErrorParser.parseHttpError(400, body)
        assertEquals("Password minimal 8 karakter", result)
    }

    @Test
    fun parseHttpError_usesFallbackWhenBodyMissing() {
        assertTrue(ApiErrorParser.parseHttpError(400, null).isNotBlank())
        assertTrue(ApiErrorParser.parseHttpError(401, "").isNotBlank())
        assertTrue(ApiErrorParser.parseHttpError(403, null).isNotBlank())
        assertTrue(ApiErrorParser.parseHttpError(404, null).isNotBlank())
        assertTrue(ApiErrorParser.parseHttpError(409, null).isNotBlank())
        assertTrue(ApiErrorParser.parseHttpError(500, "{invalid-json").isNotBlank())
    }

    @Test
    fun parseException_mapsNetworkExceptionsFriendly() {
        val noHost = ApiErrorParser.parseException(UnknownHostException("10.0.2.2"))
        val refused = ApiErrorParser.parseException(ConnectException("Connection refused"))
        val timeout = ApiErrorParser.parseException(SocketTimeoutException("timeout"))
        val unauth = ApiErrorParser.parseException(UnauthorizedException("Token expired"))

        assertTrue(noHost.contains("terhubung ke server", ignoreCase = true))
        assertTrue(refused.contains("terhubung ke server", ignoreCase = true))
        assertTrue(timeout.contains("timeout", ignoreCase = true))
        assertEquals("Token expired", unauth)
    }

    @Test
    fun formatRupiah_andTanggalDisplay_formatCorrectly() {
        assertEquals("Rp 25.000.000", formatRupiah(25_000_000L))
        assertEquals("Rp 500", formatRupiah(500L))
        assertEquals("-", formatTanggalDisplay(null))
        assertEquals("-", formatTanggalDisplay("   "))
        assertEquals("2024-02-15", formatTanggalDisplay("2024-02-15T00:00:00.000Z"))
    }

    @Test
    fun filterHewanList_filtersByQueryAndStatus() {
        val sample = listOf(
            Hewan(1, "Sapi Limousin", "Sapi", "2024-01-10", 25_000_000, "tersedia"),
            Hewan(2, "Kambing Etawa", "Kambing", "2024-03-05", 4_500_000, "terjual"),
            Hewan(3, "Domba Garut", "Domba", null, 3_200_000, "tersedia")
        )

        assertEquals(3, filterHewanList(sample, "", null).size)
        assertEquals(listOf(sample[0]), filterHewanList(sample, "limo", null))
        assertEquals(listOf(sample[1]), filterHewanList(sample, "kambing", null))
        assertEquals(listOf(sample[0], sample[2]), filterHewanList(sample, "", "tersedia"))
        assertEquals(listOf(sample[2]), filterHewanList(sample, "domba", "tersedia"))
        assertTrue(filterHewanList(sample, "etawa", "tersedia").isEmpty())
    }

    @Test
    fun validateTanggalLahir_enforcesRequiredValidAndNonFutureDate() {
        val today = LocalDate.of(2026, 12, 10)

        assertEquals("Tanggal lahir wajib diisi.", validateTanggalLahir("", today))
        assertEquals("Tanggal lahir wajib diisi.", validateTanggalLahir("   ", today))
        assertEquals("Format tanggal lahir harus YYYY-MM-DD.", validateTanggalLahir("2026-02-30", today))
        assertEquals("Format tanggal lahir harus YYYY-MM-DD.", validateTanggalLahir("10-12-2026", today))
        assertEquals(
            "Tanggal lahir tidak boleh melebihi hari ini.",
            validateTanggalLahir(today.plusDays(1).toString(), today)
        )
        assertNull(validateTanggalLahir(today.toString(), today))
        assertNull(validateTanggalLahir(today.minusYears(1).toString(), today))
    }
}
