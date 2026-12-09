package com.pampam.temuin.ui.petunjuk

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Daftar petunjuk untuk satu laporan, dipanggil di DetailHilangScreen.
 * Masih sementara. Saat diisi, LazyColumn di sini wajib diberi batas tinggi
 * (misalnya heightIn(max = ...)) karena layar detail bisa di-scroll.
 */
@Suppress("UNUSED_PARAMETER") // laporanId dipakai saat fitur petunjuk dibuat
@Composable
fun PetunjukSection(laporanId: Long, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Petunjuk", style = MaterialTheme.typography.titleMedium)
        Text("Belum ada petunjuk", style = MaterialTheme.typography.bodyMedium)
    }
}
