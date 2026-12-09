package com.pampam.temuin.ui.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pampam.temuin.ui.auth.AuthUiState
import com.pampam.temuin.ui.components.TemuinTopBar

@Composable
fun ProfilScreen(
    authUiState: AuthUiState,
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                uiState.profil?.let {
                    Text(it.nama, style = MaterialTheme.typography.headlineSmall)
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
                    enabled = !authUiState.isLoading,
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
