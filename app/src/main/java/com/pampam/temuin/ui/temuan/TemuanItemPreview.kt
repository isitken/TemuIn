package com.pampam.temuin.ui.temuan

import com.pampam.temuin.ui.theme.TemuInTheme
import com.pampam.temuin.ui.components.BarangCard
import com.pampam.temuin.ui.components.formatTanggal
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

// Data ini hanya contoh UI, bukan hasil laporan barang nyata.
@Preview(showBackground = true, widthDp = 180)
@Composable
fun TemuanItemPreview() {
    TemuInTheme {
        BarangCard(
            namaBarang = "Botol minum",
            lokasi = "Gedung F, lantai 1",
            tanggal = formatTanggal("2026-12-09"),
            status = "tersedia",
            fotoUrl = null,
            onClick = {},
        )
    }
}
