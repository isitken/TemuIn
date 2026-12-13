package com.pampam.temuin.ui.hilang

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.ui.components.DialogPilihTanggal
import com.pampam.temuin.ui.components.FieldTanggal
import com.pampam.temuin.ui.components.IkonLabel
import com.pampam.temuin.ui.components.KotakPilihFoto
import com.pampam.temuin.ui.components.TemuinTopBar
import com.pampam.temuin.ui.components.TombolSimpanBawah
import java.time.LocalDate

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

    Scaffold(
        topBar = { TemuinTopBar(title = "Lapor Barang Hilang", onBack = onKembali) },
        // Tombol simpan menempel di bawah layar
        bottomBar = {
            TombolSimpanBawah(
                teks = "Simpan Laporan",
                menyimpan = uiState.isMenyimpan,
                onClick = { viewModel.simpan(namaBarang, deskripsi, lokasi, tanggal, fotoUri) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pemilih foto di paling atas; setelah dipilih, kotak menampilkan preview
            KotakPilihFoto(
                foto = fotoUri,
                enabled = !uiState.isMenyimpan,
                onClick = {
                    pilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            OutlinedTextField(
                value = namaBarang,
                onValueChange = { namaBarang = it },
                label = { Text("Nama barang") },
                leadingIcon = { Icon(IkonLabel, contentDescription = null) },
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
                leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            FieldTanggal(
                tanggal = tanggal,
                label = "Tanggal hilang",
                onClick = { tampilkanKalender = true }
            )

            uiState.errorSimpan?.let { pesan ->
                Text(pesan, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (tampilkanKalender) {
        DialogPilihTanggal(
            tanggalAwal = tanggal,
            onPilih = { tanggal = it }, // format yyyy-MM-dd, sama seperti sebelumnya
            onTutup = { tampilkanKalender = false }
        )
    }
}
