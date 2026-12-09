package com.pampam.temuin.ui.klaim

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.ui.components.TemuinTopBar

@Composable
fun FormKlaimScreen(
    temuanId: Long,
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: KlaimViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var ciriCiri by rememberSaveable { mutableStateOf("") }
    var kontak by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(uiState.tersimpan) {
        if (uiState.tersimpan) onTersimpan()
    }

    Scaffold(topBar = { TemuinTopBar(title = "Ajukan Klaim", onBack = onKembali) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Barang temuan #$temuanId", style = MaterialTheme.typography.titleMedium)
            Text(
                "Jelaskan ciri khusus barang yang dapat membuktikan bahwa barang tersebut milikmu.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = ciriCiri,
                onValueChange = { ciriCiri = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ciri-ciri barang") },
                supportingText = { Text("Contoh: isi, tanda khusus, atau kondisi barang") },
                minLines = 3
            )
            OutlinedTextField(
                value = kontak,
                onValueChange = { kontak = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kontak yang bisa dihubungi") },
                supportingText = { Text("Nomor telepon atau email") },
                singleLine = true
            )
            uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { viewModel.simpan(temuanId, ciriCiri, kontak) },
                enabled = ciriCiri.isNotBlank() && kontak.isNotBlank() && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isLoading) CircularProgressIndicator()
                else Text("Kirim Klaim")
            }
        }
    }
}
