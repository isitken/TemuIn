package com.pampam.temuin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pampam.temuin.ui.theme.TemuInTheme
import com.pampam.temuin.ui.theme.onSuksesContainer
import com.pampam.temuin.ui.theme.suksesContainer

/** Bar atas semua layar. Tombol kembali hanya muncul jika [onBack] diisi. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemuinTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/**
 * Label status. [status] memakai nilai asli dari database, misalnya "hilang" atau "tersedia".
 * Status klaim diberi warna dan ikon: menunggu (amber, jam), diterima (hijau, centang),
 * ditolak (merah, silang).
 */
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (background, content, ikon) = when (status) {
        "menunggu" -> Triple(colors.tertiaryContainer, colors.onTertiaryContainer, IkonJam)
        "diterima" -> Triple(colors.suksesContainer, colors.onSuksesContainer, Icons.Default.Check)
        "ditolak" -> Triple(colors.errorContainer, colors.onErrorContainer, Icons.Default.Close)
        "ketemu", "tersedia" -> Triple(colors.primary, colors.onPrimary, null)
        "hilang" -> Triple(colors.errorContainer, colors.onErrorContainer, null)
        else -> Triple(colors.surfaceVariant, colors.onSurfaceVariant, null) // diklaim
    }
    Surface(
        modifier = modifier,
        color = background,
        contentColor = content,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (ikon != null) {
                Icon(ikon, contentDescription = null, modifier = Modifier.size(14.dp))
            }
            Text(
                text = status.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatusBadgePreview() {
    TemuInTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge("menunggu")
            StatusBadge("diterima")
            StatusBadge("ditolak")
        }
    }
}

/** Ikon gambar (bentuk Material "Image"), dibuat di sini karena material-icons-core tidak memilikinya. */
val IkonGambar: ImageVector by lazy {
    materialIcon(name = "Temuin.Gambar") {
        materialPath {
            moveTo(21f, 19f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineTo(5f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            close()
            moveTo(8.5f, 13.5f)
            lineToRelative(2.5f, 3.01f)
            lineTo(14.5f, 12f)
            lineToRelative(4.5f, 6f)
            horizontalLineTo(5f)
            lineToRelative(3.5f, -4.5f)
            close()
        }
    }
}

/**
 * Area foto barang rasio 4:3. Jika [fotoUrl] kosong, tampil ikon gambar abu di tengah
 * sehingga tidak ada area kosong. Dipakai di BarangCard, Detail Hilang, dan Detail Temuan.
 */
@Composable
fun FotoBarang(
    fotoUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    ukuranIkon: Dp = 48.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = IkonGambar,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(ukuranIkon)
        )
        if (!fotoUrl.isNullOrBlank()) {
            // Ikon di belakang tetap terlihat selama foto masih dimuat
            AsyncImage(
                model = fotoUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

/** Thumbnail foto persegi bersudut (kartu horizontal). Ikon gambar jika foto kosong. */
@Composable
fun ThumbnailFoto(
    fotoUrl: String?,
    contentDescription: String,
    ukuran: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(ukuran)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = IkonGambar,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(ukuran * 0.42f)
        )
        if (!fotoUrl.isNullOrBlank()) {
            AsyncImage(
                model = fotoUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

/** Tombol tambah data dengan warna aksen amber dari tema. */
@Composable
fun TemuinFab(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Icon(Icons.Default.Add, contentDescription = contentDescription)
    }
}

/**
 * Kartu barang, dipakai di LazyColumn (barang hilang) dan LazyVerticalGrid (barang temuan).
 * [tanggal] sudah diformat, misalnya dengan [formatTanggal].
 */
@Composable
fun BarangCard(
    namaBarang: String,
    lokasi: String,
    tanggal: String,
    status: String,
    fotoUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        FotoBarang(fotoUrl = fotoUrl, contentDescription = "Foto $namaBarang")
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = namaBarang,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lokasi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tanggal,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            StatusBadge(status, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 220)
@Composable
private fun BarangCardPreview() {
    TemuInTheme {
        BarangCard(
            namaBarang = "Dompet Kulit Cokelat",
            lokasi = "Perpustakaan Lantai 2",
            tanggal = formatTanggal("2026-12-01"),
            status = "hilang",
            fotoUrl = null,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
