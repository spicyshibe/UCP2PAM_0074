package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.UnauthorizedException
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

fun filterHewanList(
    items: List<Hewan>,
    query: String,
    statusFilter: String?
): List<Hewan> {
    val normalizedQuery = query.trim()
    return items.filter { hewan ->
        val matchesStatus = statusFilter.isNullOrBlank() ||
            hewan.status.equals(statusFilter, ignoreCase = true)
        val matchesQuery = normalizedQuery.isEmpty() ||
            hewan.nama.contains(normalizedQuery, ignoreCase = true) ||
            hewan.jenis.contains(normalizedQuery, ignoreCase = true)
        matchesStatus && matchesQuery
    }
}

fun validateTanggalLahir(
    tanggalLahir: String,
    today: LocalDate = LocalDate.now()
): String? {
    val cleanDate = tanggalLahir.trim()
    if (cleanDate.isEmpty()) {
        return "Tanggal lahir wajib diisi."
    }

    val parsedDate = runCatching {
        LocalDate.parse(
            cleanDate,
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT)
        )
    }.getOrNull() ?: return "Format tanggal lahir harus YYYY-MM-DD."

    if (parsedDate.isAfter(today)) {
        return "Tanggal lahir tidak boleh melebihi hari ini."
    }

    return null
}

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _allHewan = MutableStateFlow<List<Hewan>>(emptyList())

    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)
    val listState: StateFlow<UiState<List<Hewan>>> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    private val _mutationState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val mutationState: StateFlow<UiState<String>> = _mutationState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow<String?>(null)
    val selectedStatusFilter: StateFlow<String?> = _selectedStatusFilter.asStateFlow()

    val filteredHewan: StateFlow<List<Hewan>> = combine(
        _allHewan,
        _searchQuery,
        _selectedStatusFilter
    ) { items, query, status ->
        filterHewanList(items, query, status)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _sessionExpiredMessage = MutableStateFlow<String?>(null)
    val sessionExpiredMessage: StateFlow<String?> = _sessionExpiredMessage.asStateFlow()

    fun loadHewanList() {
        _listState.value = UiState.Loading
        viewModelScope.launch {
            val result = hewanRepository.getAllHewan()
            result.fold(
                onSuccess = { list ->
                    _allHewan.value = list
                    _listState.value = UiState.Success(list)
                },
                onFailure = { error ->
                    if (handleAuthFailure(error)) return@fold
                    _listState.value = UiState.Error(
                        error.message ?: "Gagal memuat daftar katalog hewan."
                    )
                }
            )
        }
    }

    fun loadHewanDetail(id: Int) {
        _detailState.value = UiState.Loading
        viewModelScope.launch {
            val result = hewanRepository.getHewanById(id)
            result.fold(
                onSuccess = { hewan ->
                    _detailState.value = UiState.Success(hewan)
                },
                onFailure = { error ->
                    if (handleAuthFailure(error)) return@fold
                    _detailState.value = UiState.Error(
                        error.message ?: "Gagal memuat detail hewan."
                    )
                }
            )
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validated = buildValidatedRequest(nama, jenis, tanggalLahir, hargaText, status)
        if (validated.isFailure) {
            _mutationState.value = UiState.Error(
                validated.exceptionOrNull()?.message ?: "Input tidak valid."
            )
            return
        }

        _mutationState.value = UiState.Loading
        viewModelScope.launch {
            val result = hewanRepository.createHewan(validated.getOrThrow())
            result.fold(
                onSuccess = {
                    _mutationState.value = UiState.Success("Data hewan berhasil ditambahkan!")
                    loadHewanList()
                },
                onFailure = { error ->
                    if (handleAuthFailure(error)) return@fold
                    _mutationState.value = UiState.Error(
                        error.message ?: "Gagal menambahkan data hewan."
                    )
                }
            )
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validated = buildValidatedRequest(nama, jenis, tanggalLahir, hargaText, status)
        if (validated.isFailure) {
            _mutationState.value = UiState.Error(
                validated.exceptionOrNull()?.message ?: "Input tidak valid."
            )
            return
        }

        _mutationState.value = UiState.Loading
        viewModelScope.launch {
            val result = hewanRepository.updateHewan(id, validated.getOrThrow())
            result.fold(
                onSuccess = { updated ->
                    _detailState.value = UiState.Success(updated)
                    _mutationState.value = UiState.Success("Data hewan berhasil diperbarui!")
                    loadHewanList()
                },
                onFailure = { error ->
                    if (handleAuthFailure(error)) return@fold
                    _mutationState.value = UiState.Error(
                        error.message ?: "Gagal memperbarui data hewan."
                    )
                }
            )
        }
    }

    fun deleteHewan(id: Int) {
        _mutationState.value = UiState.Loading
        viewModelScope.launch {
            val result = hewanRepository.deleteHewan(id)
            result.fold(
                onSuccess = { msg ->
                    _mutationState.value = UiState.Success(msg)
                    loadHewanList()
                },
                onFailure = { error ->
                    if (handleAuthFailure(error)) return@fold
                    _mutationState.value = UiState.Error(
                        error.message ?: "Gagal menghapus data hewan."
                    )
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(status: String?) {
        _selectedStatusFilter.value = status
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedStatusFilter.value = null
    }

    fun resetMutationState() {
        _mutationState.value = UiState.Idle
    }

    fun clearDetailState() {
        _detailState.value = UiState.Idle
    }

    fun consumeSessionExpired() {
        _sessionExpiredMessage.value = null
    }

    fun resetAllState() {
        _allHewan.value = emptyList()
        _listState.value = UiState.Idle
        _detailState.value = UiState.Idle
        _mutationState.value = UiState.Idle
        _searchQuery.value = ""
        _selectedStatusFilter.value = null
    }

    private fun handleAuthFailure(error: Throwable): Boolean {
        if (error is UnauthorizedException) {
            _sessionExpiredMessage.value =
                error.message ?: "Sesi Anda telah berakhir. Silakan login kembali."
            return true
        }
        return false
    }

    private fun buildValidatedRequest(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ): Result<HewanRequest> {
        val cleanNama = nama.trim()
        val cleanJenis = jenis.trim()
        val cleanDate = tanggalLahir.trim()
        val cleanHarga = hargaText.trim()

        if (cleanNama.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nama hewan wajib diisi."))
        }
        if (cleanJenis.isEmpty()) {
            return Result.failure(IllegalArgumentException("Jenis hewan wajib diisi."))
        }

        val parsedHarga = cleanHarga.toLongOrNull()
            ?: return Result.failure(IllegalArgumentException("Harga harus berupa angka bulat."))
        if (parsedHarga <= 0L || parsedHarga > Int.MAX_VALUE.toLong()) {
            return Result.failure(
                IllegalArgumentException("Harga harus antara Rp 1 hingga Rp 2.147.483.647.")
            )
        }

        val dateError = validateTanggalLahir(cleanDate)
        if (dateError != null) {
            return Result.failure(IllegalArgumentException(dateError))
        }

        val normalizedStatus = if (status.equals("terjual", ignoreCase = true)) {
            "terjual"
        } else {
            "tersedia"
        }

        return Result.success(
            HewanRequest(
                nama = cleanNama,
                jenis = cleanJenis,
                tanggalLahir = cleanDate,
                harga = parsedHarga,
                status = normalizedStatus
            )
        )
    }

    class Factory(
        private val hewanRepository: HewanRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
                return HewanViewModel(hewanRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
