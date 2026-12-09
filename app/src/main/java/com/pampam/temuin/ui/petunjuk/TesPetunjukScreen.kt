package com.pampam.temuin.ui.petunjuk

import android.util.Log
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.ui.components.TemuinTopBar
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// TODO: hapus seluruh file ini setelah DetailHilangScreen jadi.
// Hanya untuk mengetes PetunjukSection, jadi query-nya sengaja ditaruh langsung di ViewModel.

private const val NAMA_BARANG_TES = "Dompet hitam"

@Serializable
private data class IdLaporan(val id: Long)

class TesPetunjukViewModel : ViewModel() {
    val laporanId = MutableStateFlow<Long?>(null)
    val pesan = MutableStateFlow("Mencari laporan \"$NAMA_BARANG_TES\"...")

    init {
        viewModelScope.launch {
            try {
                val laporan = SupabaseProvider.client.from("laporan_hilang")
                    .select(Columns.list("id")) {
                        filter { ilike("nama_barang", NAMA_BARANG_TES) }
                        limit(1)
                    }
                    .decodeList<IdLaporan>()
                    .firstOrNull()
                laporanId.value = laporan?.id
                if (laporan == null) pesan.value = "Laporan \"$NAMA_BARANG_TES\" tidak ditemukan"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TesPetunjuk", "Gagal mencari laporan", e)
                pesan.value = "Gagal mencari laporan, periksa koneksi internet"
            }
        }
    }
}

@Composable
fun TesPetunjukScreen(viewModel: TesPetunjukViewModel = viewModel()) {
    val laporanId by viewModel.laporanId.collectAsState()
    val pesan by viewModel.pesan.collectAsState()

    Scaffold(topBar = { TemuinTopBar(title = "Hilang") }) { innerPadding ->
        val id = laporanId
        if (id == null) {
            Text(pesan, modifier = Modifier.padding(innerPadding).padding(16.dp))
        } else {
            PetunjukSection(
                laporanId = id,
                modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
            ) {
                Text("$NAMA_BARANG_TES (tes)", style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}
