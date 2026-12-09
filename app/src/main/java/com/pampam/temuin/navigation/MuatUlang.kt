package com.pampam.temuin.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

/** Kunci penanda di savedStateHandle, satu untuk setiap list. */
object MuatUlang {
    const val HILANG = "muat_ulang_hilang"
    const val TEMUAN = "muat_ulang_temuan"
    const val KLAIM = "muat_ulang_klaim"
}

/** Kembali ke layar sebelumnya. Tidak melakukan apa-apa di layar paling bawah (misalnya jika tombol ditekan dua kali). */
fun NavController.kembali() {
    if (previousBackStackEntry != null) popBackStack()
}

/**
 * Dipanggil setelah form berhasil menyimpan: menandai list [kunci] agar dimuat ulang, lalu kembali.
 * Penanda dititipkan ke HOME karena semua list adalah tab di sana. Dengan begitu form klaim,
 * yang dibuka dari Detail temuan, tetap bisa memberi tahu tab Klaim Saya.
 */
fun NavController.selesaiSimpan(kunci: String) {
    getBackStackEntry(Routes.HOME).savedStateHandle[kunci] = true
    kembali()
}

/** Bernilai true jika list [kunci] perlu dimuat ulang. Dipanggil pada entry HOME. */
@Composable
fun NavBackStackEntry.perluMuatUlang(kunci: String): Boolean {
    val perlu by savedStateHandle.getStateFlow(kunci, false).collectAsState()
    return perlu
}

/** Menghapus penanda, supaya list tidak dimuat ulang lagi saat layar diputar. */
fun NavBackStackEntry.hapusMuatUlang(kunci: String) {
    savedStateHandle[kunci] = false
}
