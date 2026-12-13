package com.pampam.temuin.ui.temuan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.repository.BarangTemuanRepository
import com.pampam.temuin.ui.components.BarangCard
import com.pampam.temuin.ui.components.DialogPilihTanggal
import com.pampam.temuin.ui.components.FieldTanggal
import com.pampam.temuin.ui.components.IkonLabel
import com.pampam.temuin.ui.components.KotakPilihFoto
import com.pampam.temuin.ui.components.TombolSimpanBawah
import com.pampam.temuin.ui.components.FotoBarang
import com.pampam.temuin.ui.components.TemuinFab
import com.pampam.temuin.ui.components.formatTanggal
import com.pampam.temuin.ui.components.StatusBadge
import com.pampam.temuin.ui.components.TemuinTopBar

@Composable
fun DaftarTemuanScreen(
    onTambah: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    muatUlang: Boolean,
    onSelesaiMuatUlang: () -> Unit,
    viewModel: BarangTemuanViewModel = defaultTemuanViewModel(),
) {
    val vm = viewModel
    val state by vm.uiState.collectAsState()
    LaunchedEffect(muatUlang) {
        if (muatUlang) {
            vm.muatDaftar(force = true)
            onSelesaiMuatUlang()
        }
    }
    Scaffold(
        topBar = {
            TemuinTopBar(title = "Barang Temuan") {
                IconButton(onClick = { vm.muatDaftar(force = true) }, enabled = !state.loading) {
                    Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                }
            }
        },
        floatingActionButton = { TemuinFab(onClick = onTambah, contentDescription = "Posting barang temuan") },
    ) { padding ->
        Column(Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize().padding(16.dp)) {
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            when {
                state.loading && state.items.isEmpty() -> LoadingTemuan()
                state.items.isEmpty() -> Text(if (state.error == null) "Belum ada barang temuan." else "Daftar belum tersedia.")
                else -> {
                    if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(state.items, key = { it.id }) { item ->
                            BarangCard(
                                namaBarang = item.namaBarang,
                                lokasi = item.lokasiDitemukan.orEmpty(),
                                tanggal = formatTanggal(item.tanggalDitemukan),
                                status = item.status,
                                fotoUrl = item.fotoUrl,
                                onClick = { onBukaDetail(item.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FormTemuanScreen(
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: BarangTemuanViewModel = defaultTemuanViewModel(),
) {
    val vm = viewModel
    val state by vm.uiState.collectAsState()
    val form = state.form
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.ubahForm(vm.uiState.value.form.copy(foto = uri))
    }
    LaunchedEffect(state.saved) {
        if (state.saved) { vm.selesaiSimpan(); onTersimpan() }
    }
    var tampilkanKalender by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        topBar = { TemuinTopBar(title = "Posting Barang Temuan", onBack = { if (!state.saving) onKembali() }) },
        // Tombol simpan menempel di bawah layar
        bottomBar = {
            TombolSimpanBawah(
                teks = "Simpan posting",
                menyimpan = state.saving,
                enabled = !state.loading,
                onClick = vm::simpan,
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize().imePadding()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Pemilih foto di paling atas; setelah dipilih, kotak menampilkan preview
            KotakPilihFoto(
                foto = form.foto,
                enabled = !state.saving,
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            )
            OutlinedTextField(form.nama, { vm.ubahForm(form.copy(nama = it)) }, label = { Text("Nama barang *") },
                leadingIcon = { Icon(IkonLabel, contentDescription = null) },
                singleLine = true, enabled = !state.saving, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(form.deskripsi, { vm.ubahForm(form.copy(deskripsi = it)) }, label = { Text("Deskripsi") },
                minLines = 3, enabled = !state.saving, modifier = Modifier.fillMaxWidth())
            Text("Hindari menampilkan semua ciri khusus agar pemilik dapat membuktikan kepemilikannya.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(form.lokasi, { vm.ubahForm(form.copy(lokasi = it)) }, label = { Text("Lokasi ditemukan *") },
                leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                singleLine = true, enabled = !state.saving, modifier = Modifier.fillMaxWidth())
            FieldTanggal(
                tanggal = form.tanggal,
                label = "Tanggal ditemukan *",
                enabled = !state.saving,
                onClick = { tampilkanKalender = true },
            )
            state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }
    if (tampilkanKalender) {
        DialogPilihTanggal(
            tanggalAwal = form.tanggal,
            // Hasil berformat YYYY-MM-DD, sama seperti yang divalidasi dan disimpan ViewModel
            onPilih = { vm.ubahForm(vm.uiState.value.form.copy(tanggal = it)) },
            onTutup = { tampilkanKalender = false },
        )
    }
}

@Composable
fun DetailTemuanScreen(
    temuanId: Long,
    onKembali: () -> Unit,
    onKlaim: () -> Unit,
    viewModel: BarangTemuanViewModel = defaultTemuanViewModel(),
) {
    val vm = viewModel
    val id = temuanId
    val state by vm.uiState.collectAsState()
    LaunchedEffect(id) { vm.muatDetail(id) }
    Scaffold(topBar = { TemuinTopBar(title = "Detail Temuan", onBack = onKembali) }) { padding ->
        Column(Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when {
                state.detailId != id || state.detailLoading -> LoadingTemuan()
                state.detailError != null -> {
                    Text(state.detailError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.muatDetail(id, force = true) }) { Text("Coba lagi") }
                }
                else -> state.detail?.let { item ->
                    FotoBarang(
                        fotoUrl = item.fotoUrl,
                        contentDescription = "Foto ${item.namaBarang}",
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)),
                        ukuranIkon = 64.dp,
                    )
                    Text(item.namaBarang, style = MaterialTheme.typography.headlineSmall)
                    StatusBadge(item.status)
                    Text("Lokasi: ${item.lokasiDitemukan.orEmpty()}")
                    Text("Tanggal ditemukan: ${formatTanggal(item.tanggalDitemukan)}")
                    Text(item.deskripsi?.takeIf { it.isNotBlank() } ?: "Tidak ada deskripsi.")
                    val sendiri = item.userId == vm.currentUserId
                    Button(onClick = onKlaim, enabled = !sendiri && item.status == "tersedia",
                        modifier = Modifier.fillMaxWidth()) { Text("Klaim barang ini") }
                    if (sendiri) Text("Ini postinganmu sendiri.")
                    else if (item.status != "tersedia") Text("Barang ini sudah diklaim.")
                } ?: run {
                    Text("Detail tidak tersedia.")
                    Button(onClick = { vm.muatDetail(id, force = true) }) { Text("Coba lagi") }
                }
            }
        }
    }
}

@Composable
private fun LoadingTemuan() {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

// Owner default mengikuti destination Navigation Compose: form dan daftar terpisah.
@Composable
internal fun defaultTemuanViewModel(): BarangTemuanViewModel {
    val app = LocalContext.current.applicationContext
    val factory = remember(app) {
        BarangTemuanViewModel.Factory(BarangTemuanRepository(SupabaseProvider.client, app))
    }
    return viewModel(factory = factory)
}
