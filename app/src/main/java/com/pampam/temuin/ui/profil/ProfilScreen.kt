package com.pampam.temuin.ui.profil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.pampam.temuin.ui.auth.AuthUiState
import com.pampam.temuin.ui.components.IkonKamera
import com.pampam.temuin.ui.components.TemuinTopBar
import com.pampam.temuin.ui.theme.TemuInTheme

private val TINGGI_HEADER = 72.dp
private val UKURAN_AVATAR = 112.dp

@Composable
fun ProfilScreen(
    authUiState: AuthUiState,
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    // rememberSaveable supaya dialog tetap terbuka saat layar diputar
    var tampilKonfirmasi by rememberSaveable { mutableStateOf(false) }

    // Photo Picker tidak butuh izin storage. uri bernilai null jika user batal memilih.
    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) viewModel.gantiFoto(uri) }

    Scaffold(topBar = { TemuinTopBar(title = "Profil") }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header biru; avatar menumpang setengah di header, setengah di bawahnya
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(TINGGI_HEADER + UKURAN_AVATAR / 2)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TINGGI_HEADER)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    FotoProfil(
                        fotoUrl = uiState.profil?.fotoUrl,
                        isUploading = uiState.isUploading,
                        bisaGanti = uiState.profil != null && !uiState.isUploading && !authUiState.isLoading,
                        onGantiFoto = {
                            pemilihFoto.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = TINGGI_HEADER - UKURAN_AVATAR / 2)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    uiState.errorUpload?.let { pesan ->
                        Text(pesan, color = MaterialTheme.colorScheme.error)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        uiState.profil?.let {
                            Text(
                                text = it.nama,
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center
                            )
                        }
                        uiState.email?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    uiState.errorMessage?.let { pesan ->
                        Text(pesan, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = viewModel::muatProfil) { Text("Coba lagi") }
                    }

                    KartuStatistik(statistik = uiState.statistik)

                    Spacer(Modifier.height(12.dp))

                    // Error dari proses logout
                    authUiState.errorMessage?.let { pesan ->
                        Text(pesan, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedButton(
                        onClick = { tampilKonfirmasi = true },
                        enabled = !authUiState.isLoading && !uiState.isUploading,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text("Logout")
                    }
                }
            }
            if (uiState.isLoading || authUiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }

    if (tampilKonfirmasi) {
        AlertDialog(
            onDismissRequest = { tampilKonfirmasi = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Kamu perlu login lagi untuk melapor, memposting, atau mengklaim barang.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilKonfirmasi = false
                        onLogout()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Keluar") }
            },
            dismissButton = {
                TextButton(onClick = { tampilKonfirmasi = false }) { Text("Batal") }
            }
        )
    }
}

/**
 * Foto bulat 112dp dengan border putih dan tombol kamera kecil di pojok kanan bawah.
 * Ikon orang terlihat jika foto kosong, masih dimuat, atau gagal dimuat.
 */
@Composable
private fun FotoProfil(
    fotoUrl: String?,
    isUploading: Boolean,
    bisaGanti: Boolean,
    onGantiFoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(UKURAN_AVATAR)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = if (fotoUrl.isNullOrBlank()) "Belum ada foto profil" else null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!fotoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = fotoUrl,
                    contentDescription = "Foto profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .padding(4.dp) // supaya border putih tidak tertutup foto
                        .clip(CircleShape)
                )
            }
            if (isUploading) CircularProgressIndicator()
        }
        Surface(
            onClick = onGantiFoto,
            enabled = bisaGanti,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = IkonKamera,
                    contentDescription = "Ganti foto profil",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/** Kartu tiga kolom: jumlah laporan hilang, barang temuan, dan klaim milik user. */
@Composable
private fun KartuStatistik(statistik: StatistikProfil, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(vertical = 16.dp)
        ) {
            KolomStatistik(statistik.laporanHilang, "Laporan hilang", Modifier.weight(1f))
            VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
            KolomStatistik(statistik.barangTemuan, "Barang temuan", Modifier.weight(1f))
            VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
            KolomStatistik(statistik.klaim, "Klaim", Modifier.weight(1f))
        }
    }
}

@Composable
private fun KolomStatistik(jumlah: Long, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = jumlah.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FotoProfilPreview() {
    TemuInTheme {
        FotoProfil(
            fotoUrl = null,
            isUploading = false,
            bisaGanti = true,
            onGantiFoto = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun KartuStatistikPreview() {
    TemuInTheme {
        KartuStatistik(
            statistik = StatistikProfil(laporanHilang = 3, barangTemuan = 5, klaim = 1),
            modifier = Modifier.padding(16.dp)
        )
    }
}
