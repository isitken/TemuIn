package com.pampam.temuin.ui.hilang

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pampam.temuin.ui.components.TemuinTopBar
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHilangScreen(
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: LaporanHilangViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Isi form disimpan dengan rememberSaveable supaya tidak hilang saat layar diputar
    var namaBarang by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    var tanggal by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var fotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var tampilkanKalender by rememberSaveable { mutableStateOf(false) }

    // Photo Picker bawaan Android, tidak perlu izin storage
    val pilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) fotoUri = uri
    }

    // Insert berhasil: kembali ke daftar dan minta daftar dimuat ulang
    LaunchedEffect(uiState.tersimpan) {
        if (uiState.tersimpan) onTersimpan()
    }

    Scaffold(topBar = { TemuinTopBar(title = "Lapor Barang Hilang", onBack = onKembali) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pratinjau foto
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (fotoUri == null) {
                    Text(
                        text = "Belum ada foto",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    AsyncImage(
                        model = fotoUri,
                        contentDescription = "Foto barang",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    pilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                enabled = !uiState.isMenyimpan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (fotoUri == null) "Pilih Foto" else "Ganti Foto")
            }

            OutlinedTextField(
                value = namaBarang,
                onValueChange = { namaBarang = it },
                label = { Text("Nama barang") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi (warna, merek, ciri khusus)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = lokasi,
                onValueChange = { lokasi = it },
                label = { Text("Lokasi terakhir") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = formatTanggal(tanggal),
                onValueChange = {},
                label = { Text("Tanggal hilang") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { tampilkanKalender = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            uiState.errorSimpan?.let { pesan ->
                Text(pesan, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.simpan(namaBarang, deskripsi, lokasi, tanggal, fotoUri) },
                enabled = !uiState.isMenyimpan,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isMenyimpan) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Simpan Laporan")
                }
            }
        }
    }

    if (tampilkanKalender) {
        // DatePicker memakai milidetik UTC, jadi konversi ke/dari LocalDate juga memakai UTC
        val kalenderState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(tanggal)
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(onClick = {
                    kalenderState.selectedDateMillis?.let { millis ->
                        tanggal = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    tampilkanKalender = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = kalenderState)
        }
    }
}
