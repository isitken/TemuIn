package com.pampam.temuin.ui.temuan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.repository.BarangTemuanRepository
import com.pampam.temuin.ui.components.BarangCard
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
        topBar = { TemuinTopBar(title = "Barang Temuan") },
        floatingActionButton = { FloatingActionButton(onClick = onTambah) { Text("+") } },
    ) { padding ->
        Column(Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize().padding(16.dp)) {
            TextButton(onClick = { vm.muatDaftar(force = true) }, enabled = !state.loading) { Text("Muat ulang") }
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
                                tanggal = item.tanggalDitemukan.orEmpty(),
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
    Scaffold(topBar = { TemuinTopBar(title = "Posting Barang Temuan", onBack = { if (!state.saving) onKembali() }) }) { padding ->
        Column(
            Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(16.dp).imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(form.nama, { vm.ubahForm(form.copy(nama = it)) }, label = { Text("Nama barang *") },
                singleLine = true, enabled = !state.saving, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(form.deskripsi, { vm.ubahForm(form.copy(deskripsi = it)) }, label = { Text("Deskripsi") },
                minLines = 3, enabled = !state.saving, modifier = Modifier.fillMaxWidth())
            Text("Hindari menampilkan semua ciri khusus agar pemilik dapat membuktikan kepemilikannya.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(form.lokasi, { vm.ubahForm(form.copy(lokasi = it)) }, label = { Text("Lokasi ditemukan *") },
                singleLine = true, enabled = !state.saving, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(form.tanggal, { vm.ubahForm(form.copy(tanggal = it)) }, label = { Text("Tanggal ditemukan *") },
                placeholder = { Text("YYYY-MM-DD") }, singleLine = true, enabled = !state.saving, modifier = Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                enabled = !state.saving,
            ) { Text(if (form.foto == null) "Pilih foto *" else "Ganti foto") }
            form.foto?.let { AsyncImage(it, "Foto yang dipilih", Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Fit) }
            state.formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = vm::simpan, enabled = !state.saving && !state.loading, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.saving) "Menyimpan…" else "Simpan posting")
            }
            if (state.saving) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
        }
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
                    AsyncImage(item.fotoUrl, item.namaBarang, Modifier.fillMaxWidth().aspectRatio(4f / 3f), contentScale = ContentScale.Fit)
                    Text(item.namaBarang, style = MaterialTheme.typography.headlineSmall)
                    StatusBadge(item.status)
                    Text("Lokasi: ${item.lokasiDitemukan.orEmpty()}")
                    Text("Tanggal ditemukan: ${item.tanggalDitemukan.orEmpty()}")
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
