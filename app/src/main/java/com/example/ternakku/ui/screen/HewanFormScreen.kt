package com.example.ternakku.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.ErrorBanner
import com.example.ternakku.ui.components.ErrorStateView
import com.example.ternakku.ui.components.LoadingStateView
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.viewmodel.HewanViewModel
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onSaveSuccess: () -> Unit
) {
    val isEditMode = hewanId != null
    val detailState by hewanViewModel.detailState.collectAsState()
    val mutationState by hewanViewModel.mutationState.collectAsState()

    var nama by rememberSaveable(hewanId) { mutableStateOf("") }
    var jenis by rememberSaveable(hewanId) { mutableStateOf("") }
    var tanggalLahir by rememberSaveable(hewanId) { mutableStateOf("") }
    var hargaText by rememberSaveable(hewanId) { mutableStateOf("") }
    var status by rememberSaveable(hewanId) { mutableStateOf("tersedia") }

    var isPreFilled by rememberSaveable(hewanId) { mutableStateOf(false) }
    var hasSubmitted by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val quickJenisList = remember { listOf("Sapi", "Kambing", "Domba", "Ayam", "Kerbau") }
    val isSubmitting = hasSubmitted && mutationState is UiState.Loading

    LaunchedEffect(Unit) {
        hewanViewModel.resetMutationState()
    }

    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            hewanViewModel.loadHewanDetail(hewanId)
        }
    }

    LaunchedEffect(detailState, hewanId) {
        if (hewanId != null && !isPreFilled) {
            val state = detailState
            if (state is UiState.Success && state.data.id == hewanId) {
                val hewan = state.data
                nama = hewan.nama
                jenis = hewan.jenis
                tanggalLahir = hewan.tanggalLahir.orEmpty().take(10)
                hargaText = hewan.harga.toString()
                status = hewan.status
                isPreFilled = true
            }
        }
    }

    LaunchedEffect(mutationState, hasSubmitted) {
        if (hasSubmitted && mutationState is UiState.Success) {
            hasSubmitted = false
            hewanViewModel.resetMutationState()
            onSaveSuccess()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            hewanViewModel.resetMutationState()
                            onNavigateBack()
                        },
                        enabled = !isSubmitting
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isEditMode && !isPreFilled) {
                when (val state = detailState) {
                    is UiState.Idle, is UiState.Loading -> {
                        LoadingStateView(message = "Memuat data hewan...")
                        return@Scaffold
                    }
                    is UiState.Error -> {
                        ErrorStateView(
                            message = state.message,
                            onRetry = { hewanViewModel.loadHewanDetail(hewanId!!) }
                        )
                        return@Scaffold
                    }
                    is UiState.Success -> {
                        if (state.data.id != hewanId) {
                            LoadingStateView(message = "Memuat data hewan...")
                            return@Scaffold
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = if (isEditMode) "Perbarui Data Ternak" else "Data Ternak Baru",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = nama,
                            onValueChange = {
                                nama = it
                                if (hasSubmitted && mutationState is UiState.Error) {
                                    hewanViewModel.resetMutationState()
                                }
                            },
                            label = { Text("Nama Hewan *") },
                            placeholder = { Text("Contoh: Sapi Limousin Super") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Tag, contentDescription = null)
                            },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = jenis,
                            onValueChange = {
                                jenis = it
                                if (hasSubmitted && mutationState is UiState.Error) {
                                    hewanViewModel.resetMutationState()
                                }
                            },
                            label = { Text("Jenis Hewan *") },
                            placeholder = { Text("Contoh: Sapi, Kambing") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Pets, contentDescription = null)
                            },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickJenisList.forEach { preset ->
                                AssistChip(
                                    onClick = { if (!isSubmitting) jenis = preset },
                                    label = { Text(preset) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = tanggalLahir,
                            onValueChange = {
                                tanggalLahir = it
                                if (hasSubmitted && mutationState is UiState.Error) {
                                    hewanViewModel.resetMutationState()
                                }
                            },
                            label = { Text("Tanggal Lahir (Opsional)") },
                            placeholder = { Text("YYYY-MM-DD") },
                            supportingText = {
                                Text("Kosongkan jika tidak diketahui, atau pilih via kalender.")
                            },
                            leadingIcon = {
                                IconButton(
                                    onClick = { showDatePicker = true },
                                    enabled = !isSubmitting
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = "Pilih tanggal"
                                    )
                                }
                            },
                            trailingIcon = {
                                if (tanggalLahir.isNotEmpty()) {
                                    IconButton(
                                        onClick = { tanggalLahir = "" },
                                        enabled = !isSubmitting
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Hapus tanggal"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val parsedPreview = hargaText.trim().toLongOrNull()
                            ?.takeIf { it > 0L && it <= Int.MAX_VALUE.toLong() }
                        OutlinedTextField(
                            value = hargaText,
                            onValueChange = { input ->
                                hargaText = input.filter { it.isDigit() }
                                if (hasSubmitted && mutationState is UiState.Error) {
                                    hewanViewModel.resetMutationState()
                                }
                            },
                            label = { Text("Harga (Rp) *") },
                            placeholder = { Text("Contoh: 25000000") },
                            supportingText = {
                                Text(
                                    parsedPreview?.let { "Preview: ${formatRupiah(it)}" }
                                        ?: "Masukkan angka bulat lebih dari 0"
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.AttachMoney, contentDescription = null)
                            },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Status Ketersediaan",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = status == "tersedia",
                                onClick = { if (!isSubmitting) status = "tersedia" },
                                label = { Text("Tersedia") }
                            )
                            FilterChip(
                                selected = status == "terjual",
                                onClick = { if (!isSubmitting) status = "terjual" },
                                label = { Text("Terjual") }
                            )
                        }

                        if (hasSubmitted && mutationState is UiState.Error) {
                            Spacer(modifier = Modifier.height(16.dp))
                            ErrorBanner(message = (mutationState as UiState.Error).message)
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Button(
                            onClick = {
                                hasSubmitted = true
                                if (hewanId == null) {
                                    hewanViewModel.createHewan(
                                        nama = nama,
                                        jenis = jenis,
                                        tanggalLahir = tanggalLahir,
                                        hargaText = hargaText,
                                        status = status
                                    )
                                } else {
                                    hewanViewModel.updateHewan(
                                        id = hewanId,
                                        nama = nama,
                                        jenis = jenis,
                                        tanggalLahir = tanggalLahir,
                                        hargaText = hargaText,
                                        status = status
                                    )
                                }
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Menyimpan...")
                            } else {
                                Text(if (isEditMode) "Simpan Perubahan" else "Simpan Hewan")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            tanggalLahir = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
