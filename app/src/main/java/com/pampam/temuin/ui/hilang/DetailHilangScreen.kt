package com.pampam.temuin.ui.hilang

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pampam.temuin.data.model.LaporanHilang
import com.pampam.temuin.ui.components.StatusBadge
import com.pampam.temuin.ui.components.TemuinTopBar
import com.pampam.temuin.ui.petunjuk.PetunjukSection

@Composable
fun DetailHilangScreen(
    laporanId: Long,
    onKembali: () -> Unit,
    viewModel: LaporanHilangViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // ViewModel mengabaikan panggilan ini jika laporan yang sama sudah dimuat (misalnya setelah rotasi)
    LaunchedEffect(laporanId) {
        viewModel.muatDetail(laporanId)
    }

    Scaffold(topBar = { TemuinTopBar(title = "Detail Barang Hilang", onBack = onKembali) }) { innerPadding ->
        val laporan = uiState.detail
        when {
            // PetunjukSection sudah berisi LazyColumn: detail laporan masuk sebagai header,
            // jadi detail dan daftar petunjuk ter-scroll bersama dalam satu area scroll
            laporan != null -> PetunjukSection(
                laporanId = laporanId,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                IsiDetail(laporan)
            }
            uiState.errorDetail != null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.errorDetail.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun IsiDetail(laporan: LaporanHilang) {
    // Tanpa verticalScroll dan padding: keduanya sudah diurus PetunjukSection
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (laporan.fotoUrl.isNullOrBlank()) {
                Text(
                    text = "Tidak ada foto",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                AsyncImage(
                    model = laporan.fotoUrl,
                    contentDescription = "Foto ${laporan.namaBarang}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
        }

        Text(laporan.namaBarang, style = MaterialTheme.typography.headlineSmall)
        StatusBadge(laporan.status)

        InfoBaris(label = "Lokasi terakhir", isi = laporan.lokasiTerakhir)
        InfoBaris(label = "Tanggal hilang", isi = formatTanggal(laporan.tanggalHilang))
        InfoBaris(label = "Deskripsi", isi = laporan.deskripsi)

        HorizontalDivider()
    }
}

@Composable
private fun InfoBaris(label: String, isi: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(isi, style = MaterialTheme.typography.bodyLarge)
    }
}
