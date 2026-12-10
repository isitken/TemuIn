package com.pampam.temuin.ui.petunjuk

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.data.model.PenulisPetunjuk
import com.pampam.temuin.data.model.Petunjuk
import com.pampam.temuin.ui.theme.TemuInTheme
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * Daftar dan form petunjuk untuk satu laporan, sekaligus area scroll untuk DetailHilangScreen.
 *
 * Detail laporan dimasukkan lewat [header], yang menjadi item pertama LazyColumn. Jadi hanya ada
 * satu area scroll dan tidak ada LazyColumn bersarang.
 * JANGAN letakkan di dalam Column(verticalScroll) atau LazyColumn lain karena akan crash.
 */
@Composable
fun PetunjukSection(
    laporanId: Long,
    modifier: Modifier = Modifier,
    // key membuat setiap laporan punya ViewModel sendiri
    viewModel: PetunjukViewModel = viewModel(key = "petunjuk-$laporanId") {
        PetunjukViewModel(laporanId)
    },
    header: @Composable () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") { header() }
            item(key = "judul") {
                Text("Petunjuk", style = MaterialTheme.typography.titleMedium)
            }
            uiState.errorMessage?.let { pesan ->
                item(key = "error") {
                    Column {
                        Text(pesan, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::muatPetunjuk) { Text("Coba lagi") }
                    }
                }
            }
            if (uiState.daftar.isEmpty()) {
                if (uiState.isLoading) {
                    item(key = "loading") {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (uiState.errorMessage == null) {
                    item(key = "kosong") {
                        Text("Belum ada petunjuk", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            items(uiState.daftar, key = { it.id }) { petunjuk -> PetunjukItem(petunjuk) }
        }
        FormPetunjuk(
            uiState = uiState,
            onIsiBerubah = viewModel::ubahIsi,
            onKirim = viewModel::kirim
        )
    }
}

@Composable
private fun FormPetunjuk(
    uiState: PetunjukUiState,
    onIsiBerubah: (String) -> Unit,
    onKirim: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        uiState.errorKirim?.let { pesan ->
            Text(pesan, color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(
            value = uiState.isiBaru,
            onValueChange = onIsiBerubah,
            label = { Text("Tulis petunjuk") },
            enabled = !uiState.isMengirim,
            maxLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onKirim,
            enabled = uiState.isiBaru.isNotBlank() && !uiState.isMengirim,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (uiState.isMengirim) "Mengirim..." else "Kirim")
        }
    }
}

/** Item view untuk satu petunjuk. */
@Composable
fun PetunjukItem(petunjuk: Petunjuk, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = petunjuk.penulis?.nama ?: "Pengguna",
                style = MaterialTheme.typography.titleSmall
            )
            Text(text = petunjuk.isi, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = formatWaktu(petunjuk.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private val formatTampilan =
    DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

/** Mengubah waktu UTC dari Supabase ke zona waktu HP, misalnya "10 Des 2026, 14:30". */
private fun formatWaktu(createdAt: String): String = try {
    OffsetDateTime.parse(createdAt)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(formatTampilan)
} catch (e: DateTimeParseException) {
    createdAt
}

@Preview(showBackground = true)
@Composable
private fun PetunjukItemPreview() {
    TemuInTheme {
        PetunjukItem(
            petunjuk = Petunjuk(
                id = 1,
                laporanId = 1,
                userId = "",
                isi = "Saya lihat dompet hitam di meja dekat jendela perpustakaan.",
                createdAt = "2026-12-10T07:30:00+00:00",
                penulis = PenulisPetunjuk("Budi Santoso")
            ),
            modifier = Modifier.padding(16.dp)
        )
    }
}
