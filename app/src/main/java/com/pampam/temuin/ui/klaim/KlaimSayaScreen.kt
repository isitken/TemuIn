package com.pampam.temuin.ui.klaim

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.data.model.Klaim
import com.pampam.temuin.ui.components.StatusBadge
import com.pampam.temuin.ui.components.TemuinTopBar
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
                    Text(
                        "Belum ada klaim",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge
                    )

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

@Composable
fun KlaimListItem(klaim: Klaim, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Barang temuan #${klaim.temuanId}", style = MaterialTheme.typography.titleMedium)
            Text("Ciri-ciri: ${klaim.ciriCiri}", style = MaterialTheme.typography.bodyMedium)
            Text("Kontak: ${klaim.kontak}", style = MaterialTheme.typography.bodyMedium)
            StatusBadge(klaim.status)
            Text(
                "Dikirim: ${klaim.createdAt.take(10)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                status = "menunggu"
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
