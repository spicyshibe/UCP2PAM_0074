package com.example.ternakku.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.ConfirmDeleteDialog
import com.example.ternakku.ui.components.ErrorStateView
import com.example.ternakku.ui.components.LoadingStateView
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggalDisplay
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    hewanId: Int,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onDeleteSuccess: () -> Unit
) {
    val detailState by hewanViewModel.detailState.collectAsState()
    val mutationState by hewanViewModel.mutationState.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isDeletingFromDetail by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        hewanViewModel.loadHewanDetail(hewanId)
    }

    LaunchedEffect(mutationState, isDeletingFromDetail) {
        if (!isDeletingFromDetail) return@LaunchedEffect
        when (val state = mutationState) {
            is UiState.Success -> {
                showDeleteDialog = false
                isDeletingFromDetail = false
                hewanViewModel.resetMutationState()
                onDeleteSuccess()
            }
            is UiState.Error -> {
                showDeleteDialog = false
                isDeletingFromDetail = false
                hewanViewModel.resetMutationState()
                snackbarHostState.showSnackbar(state.message)
            }
            else -> Unit
        }
    }

    val currentHewan = (detailState as? UiState.Success)?.data?.takeIf { it.id == hewanId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    if (currentHewan != null) {
                        IconButton(onClick = { onNavigateToEdit(hewanId) }) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit"
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Hapus",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = detailState) {
                is UiState.Idle, is UiState.Loading -> {
                    LoadingStateView(message = "Memuat detail hewan...")
                }

                is UiState.Error -> {
                    ErrorStateView(
                        message = state.message,
                        onRetry = { hewanViewModel.loadHewanDetail(hewanId) }
                    )
                }

                is UiState.Success -> {
                    if (state.data.id != hewanId) {
                        LoadingStateView(message = "Memuat detail hewan...")
                    } else {
                        val hewan = state.data
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ElevatedCard(
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = hewan.nama,
                                            style = MaterialTheme.typography.headlineMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        StatusBadge(status = hewan.status)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = formatRupiah(hewan.harga),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            ElevatedCard(
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Informasi Katalog",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    DetailRow(label = "ID Katalog", value = "#${hewan.id}")
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                    DetailRow(label = "Jenis Hewan", value = hewan.jenis)
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                    DetailRow(
                                        label = "Tanggal Lahir",
                                        value = formatTanggalDisplay(hewan.tanggalLahir)
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                    DetailRow(
                                        label = "Status",
                                        value = if (hewan.status.equals("terjual", ignoreCase = true)) {
                                            "Terjual"
                                        } else {
                                            "Tersedia"
                                        }
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                    DetailRow(
                                        label = "Dibuat pada",
                                        value = formatTanggalDisplay(hewan.createdAt)
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                    DetailRow(
                                        label = "Terakhir diubah",
                                        value = formatTanggalDisplay(hewan.updatedAt)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { onNavigateToEdit(hewanId) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Edit Data")
                                }

                                Button(
                                    onClick = { showDeleteDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && currentHewan != null) {
        ConfirmDeleteDialog(
            hewanNama = currentHewan.nama,
            isLoading = isDeletingFromDetail && mutationState is UiState.Loading,
            onConfirm = {
                isDeletingFromDetail = true
                hewanViewModel.deleteHewan(hewanId)
            },
            onDismiss = {
                if (!(isDeletingFromDetail && mutationState is UiState.Loading)) {
                    showDeleteDialog = false
                }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
