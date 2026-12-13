package com.pampam.temuin.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pampam.temuin.ui.theme.TemuInTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Kotak pemilih foto 16:9 bergaris putus-putus. Sebelum ada foto tampil ikon kamera dan
 * "Ketuk untuk tambah foto"; setelah memilih, kotak menampilkan preview [foto]
 * (Uri atau URL) dan bisa diketuk lagi untuk mengganti.
 */
@Composable
fun KotakPilihFoto(
    foto: Any?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val warnaGaris = MaterialTheme.colorScheme.outline
    val sudut = 16.dp
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(sudut))
            .drawBehind {
                drawRoundRect(
                    color = warnaGaris,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 6.dp.toPx()))
                    ),
                    cornerRadius = CornerRadius(sudut.toPx())
                )
            }
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (foto == null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = IkonKamera,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "Ketuk untuk tambah foto",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            AsyncImage(
                model = foto,
                contentDescription = "Foto barang, ketuk untuk mengganti",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // Petunjuk kecil bahwa foto bisa diganti
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.7f),
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = "Ketuk untuk ganti",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Field tanggal readOnly. Mengetuk di mana saja pada field memanggil [onClick]
 * (lapisan transparan di atas field, karena field readOnly tidak meneruskan klik).
 * [tanggal] berformat "yyyy-MM-dd" seperti di database; yang tampil memakai [formatTanggal].
 */
@Composable
fun FieldTanggal(
    tanggal: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = if (tanggal.isBlank()) "" else formatTanggal(tanggal),
            onValueChange = {},
            label = { Text(label) },
            placeholder = { Text("Pilih tanggal") },
            leadingIcon = { Icon(IkonKalender, contentDescription = null) },
            readOnly = true,
            enabled = enabled,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 8.dp) // area label di atas garis tidak ikut bisa diketuk
                .clickable(enabled = enabled, onClick = onClick)
        )
    }
}

/**
 * DatePickerDialog Material 3. Hasil dikirim ke [onPilih] berformat "yyyy-MM-dd"
 * (LocalDate.toString()), sama seperti yang disimpan ke database. Tanggal setelah hari ini
 * tidak bisa dipilih.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogPilihTanggal(
    tanggalAwal: String,
    onPilih: (String) -> Unit,
    onTutup: () -> Unit
) {
    // DatePicker memakai milidetik UTC, jadi konversi ke/dari LocalDate juga memakai UTC
    val awal = runCatching { LocalDate.parse(tanggalAwal) }.getOrNull()
    val batasAkhir = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = awal?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= batasAkhir
            override fun isSelectableYear(year: Int) = year <= LocalDate.now().year
        }
    )
    DatePickerDialog(
        onDismissRequest = onTutup,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onPilih(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    onTutup()
                },
                enabled = state.selectedDateMillis != null
            ) { Text("Pilih") }
        },
        dismissButton = { TextButton(onClick = onTutup) { Text("Batal") } }
    ) {
        DatePicker(state = state)
    }
}

/**
 * Tombol simpan yang menempel di bawah layar, dipakai sebagai bottomBar Scaffold.
 * Saat [menyimpan], tombol disabled dan menampilkan CircularProgressIndicator kecil.
 */
@Composable
fun TombolSimpanBawah(
    teks: String,
    menyimpan: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Button(
            onClick = onClick,
            enabled = enabled && !menyimpan,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            if (menyimpan) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Menyimpan...", modifier = Modifier.padding(start = 8.dp))
            } else {
                Text(teks)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun KotakPilihFotoPreview() {
    TemuInTheme {
        KotakPilihFoto(foto = null, onClick = {}, modifier = Modifier.padding(16.dp))
    }
}
