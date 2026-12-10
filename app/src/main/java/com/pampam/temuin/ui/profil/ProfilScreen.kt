package com.pampam.temuin.ui.profil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.pampam.temuin.ui.components.TemuinTopBar
import com.pampam.temuin.ui.theme.TemuInTheme

@Composable
fun ProfilScreen(
    authUiState: AuthUiState,
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FotoProfil(fotoUrl = uiState.profil?.fotoUrl, isUploading = uiState.isUploading)
                OutlinedButton(
                    onClick = {
                        pemilihFoto.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = uiState.profil != null && !uiState.isUploading && !authUiState.isLoading
                ) {
                    Text(if (uiState.isUploading) "Mengunggah..." else "Ganti foto")
                }
                uiState.errorUpload?.let { pesan ->
                    Text(pesan, color = MaterialTheme.colorScheme.error)
                }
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
                uiState.errorMessage?.let { pesan ->
                    Text(pesan, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::muatProfil) { Text("Coba lagi") }
                }
                // Error dari proses logout
                authUiState.errorMessage?.let { pesan ->
                    Text(pesan, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = onLogout,
                    enabled = !authUiState.isLoading && !uiState.isUploading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Logout")
                }
            }
            if (uiState.isLoading || authUiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

/** Foto bulat. Ikon orang terlihat jika foto kosong, masih dimuat, atau gagal dimuat. */
@Composable
private fun FotoProfil(fotoUrl: String?, isUploading: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(120.dp)
            .clip(CircleShape)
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
                modifier = Modifier.matchParentSize()
            )
        }
        if (isUploading) CircularProgressIndicator()
    }
}

@Preview(showBackground = true)
@Composable
private fun FotoProfilPreview() {
    TemuInTheme {
        FotoProfil(fotoUrl = null, isUploading = false, modifier = Modifier.padding(16.dp))
    }
}
