package com.example.ternakku.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.ConfirmDeleteDialog
import com.example.ternakku.ui.components.EmptyStateView
import com.example.ternakku.ui.components.ErrorStateView
import com.example.ternakku.ui.components.LoadingStateView
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggalDisplay
import com.example.ternakku.ui.state.UiState
import com.example.ternakku.ui.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    username: String,
    hewanViewModel: HewanViewModel,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val listState by hewanViewModel.listState.collectAsState()
    val mutationState by hewanViewModel.mutationState.collectAsState()
    val searchQuery by hewanViewModel.searchQuery.collectAsState()
    val selectedStatusFilter by hewanViewModel.selectedStatusFilter.collectAsState()
    val filteredItems by hewanViewModel.filteredHewan.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }
    var isDeletingFromList by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (listState is UiState.Idle) {
            hewanViewModel.loadHewanList()
        }
    }

    LaunchedEffect(mutationState, isDeletingFromList) {
        if (!isDeletingFromList) return@LaunchedEffect
        when (val state = mutationState) {
            is UiState.Success -> {
                hewanToDelete = null
                isDeletingFromList = false
                hewanViewModel.resetMutationState()
                snackbarHostState.showSnackbar(state.data)
            }
            is UiState.Error -> {
                hewanToDelete = null
                isDeletingFromList = false
                hewanViewModel.resetMutationState()
                snackbarHostState.showSnackbar(state.message)
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TernakKU",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Halo, $username",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { hewanViewModel.loadHewanList() }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Muat ulang"
                        )
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreate,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Tambah") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = listState) {
                is UiState.Idle, is UiState.Loading -> {
                    LoadingStateView(message = "Memuat katalog ternak...")
                }

                is UiState.Error -> {
                    ErrorStateView(
                        message = state.message,
                        onRetry = { hewanViewModel.loadHewanList() }
                    )
                }

                is UiState.Success -> {
                    val items = state.data
                    if (items.isEmpty()) {
                        EmptyStateView(
                            title = "Belum Ada Data Ternak",
                            subtitle = "Tambahkan hewan ternak pertama ke katalog Anda sekarang.",
                            actionLabel = "Tambah Hewan",
                            onAction = onNavigateToCreate
                        )
                    } else {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { hewanViewModel.onSearchQueryChange(it) },
                            placeholder = { Text("Cari nama atau jenis hewan...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = { hewanViewModel.onSearchQueryChange("") }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Clear,
                                            contentDescription = "Hapus pencarian"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = selectedStatusFilter == null,
                                onClick = { hewanViewModel.onStatusFilterChange(null) },
                                label = { Text("Semua") }
                            )
                            FilterChip(
                                selected = selectedStatusFilter == "tersedia",
                                onClick = { hewanViewModel.onStatusFilterChange("tersedia") },
                                label = { Text("Tersedia") }
                            )
                            FilterChip(
                                selected = selectedStatusFilter == "terjual",
                                onClick = { hewanViewModel.onStatusFilterChange("terjual") },
                                label = { Text("Terjual") }
                            )
                        }

                        Text(
                            text = "Menampilkan ${filteredItems.size} dari ${items.size} hewan",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                        )

                        if (filteredItems.isEmpty()) {
                            val emptyMessage = if (searchQuery.isNotBlank()) {
                                "Tidak ada hasil untuk \"${searchQuery.trim()}\"."
                            } else {
                                "Tidak ada hewan dengan status yang dipilih."
                            }
                            EmptyStateView(
                                title = "Tidak Ada Hewan yang Cocok",
                                subtitle = emptyMessage,
                                actionLabel = "Reset Filter",
                                onAction = { hewanViewModel.resetFilters() }
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 6.dp,
                                    bottom = 88.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = filteredItems,
                                    key = { it.id }
                                ) { hewan ->
                                    HewanCatalogCard(
                                        hewan = hewan,
                                        onClick = { onNavigateToDetail(hewan.id) },
                                        onEdit = { onNavigateToEdit(hewan.id) },
                                        onDelete = { hewanToDelete = hewan }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    hewanToDelete?.let { target ->
        ConfirmDeleteDialog(
            hewanNama = target.nama,
            isLoading = isDeletingFromList && mutationState is UiState.Loading,
            onConfirm = {
                isDeletingFromList = true
                hewanViewModel.deleteHewan(target.id)
            },
            onDismiss = {
                if (!(isDeletingFromList && mutationState is UiState.Loading)) {
                    hewanToDelete = null
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout dari TernakKU?") },
            text = { Text("Anda harus login kembali untuk mengakses katalog hewan.") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun HewanCatalogCard(
    hewan: Hewan,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Pets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = hewan.jenis,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = hewan.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatRupiah(hewan.harga),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Lahir: ${formatTanggalDisplay(hewan.tanggalLahir)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit ${hewan.nama}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus ${hewan.nama}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
