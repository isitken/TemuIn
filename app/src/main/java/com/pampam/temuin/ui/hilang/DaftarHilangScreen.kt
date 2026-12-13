package com.pampam.temuin.ui.hilang

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.data.model.LaporanHilang
import com.pampam.temuin.ui.components.StatusBadge
import com.pampam.temuin.ui.components.ThumbnailFoto
import com.pampam.temuin.ui.components.TemuinFab
import com.pampam.temuin.ui.components.TemuinTopBar
import com.pampam.temuin.ui.components.formatTanggal
import com.pampam.temuin.ui.theme.TemuInTheme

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
            TemuinFab(onClick = onTambah, contentDescription = "Lapor barang hilang")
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

/**
 * Item list barang hilang: kartu horizontal khusus layar ini, thumbnail 88dp di kiri
 * dan detail di kanan. (Grid barang temuan tetap memakai BarangCard.)
 */
@Composable
fun LaporanHilangItem(
    laporan: LaporanHilang,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThumbnailFoto(
                fotoUrl = laporan.fotoUrl,
                contentDescription = "Foto ${laporan.namaBarang}",
                ukuran = 88.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = laporan.namaBarang,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Lokasi",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = laporan.lokasiTerakhir,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = formatTanggal(laporan.tanggalHilang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusBadge(laporan.status, modifier = Modifier.padding(top = 2.dp))
            }
        }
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
