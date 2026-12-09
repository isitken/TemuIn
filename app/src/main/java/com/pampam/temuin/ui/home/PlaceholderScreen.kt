package com.pampam.temuin.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pampam.temuin.ui.components.TemuinTopBar

/** Layar sementara untuk fitur yang belum dibuat. Hapus setelah semua fitur selesai. */
@Composable
fun PlaceholderScreen(judul: String, onKembali: (() -> Unit)? = null) {
    Scaffold(topBar = { TemuinTopBar(title = judul, onBack = onKembali) }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
        }
    }
}
