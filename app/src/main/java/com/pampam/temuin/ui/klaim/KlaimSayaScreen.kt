package com.pampam.temuin.ui.klaim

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.data.model.BarangKlaim
import com.pampam.temuin.data.model.Klaim
import com.pampam.temuin.ui.components.IkonKotakMasuk
import com.pampam.temuin.ui.components.StatusBadge
import com.pampam.temuin.ui.components.ThumbnailFoto
import com.pampam.temuin.ui.components.TemuinTopBar
import com.pampam.temuin.ui.components.formatTanggal
import com.pampam.temuin.ui.theme.TemuInTheme

@Composable
fun KlaimSayaScreen(
    muatUlang: Boolean,
    onSelesaiMuatUlang: () -> Unit,
    viewModel: KlaimViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(muatUlang) {
        if (muatUlang) {
            viewModel.muatKlaim()
            onSelesaiMuatUlang()
        }
    }

    Scaffold(topBar = { TemuinTopBar(title = "Klaim Saya") }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && uiState.daftar.isEmpty() ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                uiState.errorMessage != null && uiState.daftar.isEmpty() ->
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::muatKlaim) { Text("Coba lagi") }
                    }

                uiState.daftar.isEmpty() ->
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = IkonKotakMasuk,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(72.dp)
                        )
                        Text(
                            "Belum ada klaim",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.daftar, key = { it.id }) { klaim ->
                        KlaimListItem(klaim)
                    }
                }
            }
            if (uiState.isLoading && uiState.daftar.isNotEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.TopCenter).padding(8.dp))
            }
        }
    }
}

/** Item list klaim: thumbnail barang di kiri, detail klaim di kanan. */
@Composable
fun KlaimListItem(klaim: Klaim, modifier: Modifier = Modifier) {
    val namaBarang = klaim.barang?.namaBarang ?: "Barang temuan #${klaim.temuanId}"
    Card(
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
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThumbnailFoto(fotoUrl = klaim.barang?.fotoUrl, contentDescription = "Foto $namaBarang", ukuran = 64.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = namaBarang,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = klaim.ciriCiri,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Kontak",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = klaim.kontak,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusBadge(klaim.status)
                    Text(
                        text = formatTanggal(klaim.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun KlaimListItemPreview() {
    TemuInTheme {
        KlaimListItem(
            Klaim(
                id = 1,
                createdAt = "2026-12-10T08:00:00Z",
                temuanId = 23,
                userId = "user-demo",
                ciriCiri = "Ada gantungan kunci warna biru di dalamnya",
                kontak = "dzikri@example.com",
                status = "menunggu",
                barang = BarangKlaim(namaBarang = "Botol minum biru")
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
