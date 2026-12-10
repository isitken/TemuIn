package com.pampam.temuin.ui.hilang

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.data.model.LaporanHilang
import com.pampam.temuin.ui.components.BarangCard
import com.pampam.temuin.ui.components.TemuinTopBar
import com.pampam.temuin.ui.theme.TemuInTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DaftarHilangScreen(
    onTambah: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    muatUlang: Boolean,
    onSelesaiMuatUlang: () -> Unit,
    viewModel: LaporanHilangViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    // Jika laporan teratas berganti (ada laporan baru), scroll ke atas supaya laporan baru terlihat.
    // idTeratas disimpan dengan rememberSaveable, jadi rotasi layar tidak memicu scroll.
    val idTeratasSekarang = uiState.daftar.firstOrNull()?.id
    var idTeratas by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(idTeratasSekarang) {
        if (idTeratas != null && idTeratasSekarang != idTeratas) listState.scrollToItem(0)
        idTeratas = idTeratasSekarang
    }

    // Ada laporan baru dari form: muat ulang list, lalu hapus penandanya
    LaunchedEffect(muatUlang) {
        if (muatUlang) {
            viewModel.muatLaporan()
            onSelesaiMuatUlang()
        }
    }

    Scaffold(
        topBar = { TemuinTopBar(title = "Barang Hilang") },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambah) {
                Icon(Icons.Default.Add, contentDescription = "Lapor barang hilang")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && uiState.daftar.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.errorMessage != null && uiState.daftar.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.errorMessage.orEmpty(), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::muatLaporan) { Text("Coba lagi") }
                    }
                }
                uiState.daftar.isEmpty() -> {
                    Text(
                        text = "Belum ada laporan",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        // Jarak bawah lebih besar supaya kartu terakhir tidak tertutup FAB
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.daftar, key = { it.id }) { laporan ->
                            LaporanHilangItem(
                                laporan = laporan,
                                onClick = { onBukaDetail(laporan.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Item list barang hilang, memakai komponen bersama BarangCard. */
@Composable
fun LaporanHilangItem(
    laporan: LaporanHilang,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BarangCard(
        namaBarang = laporan.namaBarang,
        lokasi = laporan.lokasiTerakhir,
        tanggal = formatTanggal(laporan.tanggalHilang),
        status = laporan.status,
        fotoUrl = laporan.fotoUrl,
        onClick = onClick,
        modifier = modifier
    )
}

/** Mengubah "2026-12-01" menjadi "1 Des 2026". Jika format tidak dikenali, teks asli dikembalikan. */
internal fun formatTanggal(tanggal: String): String {
    return try {
        LocalDate.parse(tanggal).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID")))
    } catch (e: Exception) {
        tanggal
    }
}

@Preview(showBackground = true)
@Composable
private fun LaporanHilangItemPreview() {
    TemuInTheme {
        LaporanHilangItem(
            laporan = LaporanHilang(
                id = 1,
                userId = "contoh",
                namaBarang = "Dompet Kulit Cokelat",
                deskripsi = "Berisi KTM dan kartu ATM",
                lokasiTerakhir = "Perpustakaan Lantai 2",
                tanggalHilang = "2026-12-01",
                status = "hilang"
            ),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
