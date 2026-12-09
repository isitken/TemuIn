package com.pampam.temuin.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pampam.temuin.ui.auth.AuthViewModel
import com.pampam.temuin.ui.auth.LoginScreen
import com.pampam.temuin.ui.auth.RegisterScreen
import com.pampam.temuin.ui.home.HomeScreen
import com.pampam.temuin.ui.home.PlaceholderScreen
import com.pampam.temuin.ui.petunjuk.TesPetunjukScreen
import com.pampam.temuin.ui.profil.ProfilScreen

@Composable
fun NavGraph(authViewModel: AuthViewModel = viewModel()) {
    val uiState by authViewModel.uiState.collectAsState()
    val sudahLogin = uiState.sudahLogin

    // Sesi masih diperiksa, jadi layar awal belum bisa ditentukan
    if (sudahLogin == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    // Layar awal ditentukan sekali saja, supaya graph tidak dibuat ulang saat login/logout
    val layarAwal = rememberSaveable { if (sudahLogin) Routes.HOME else Routes.LOGIN }

    val kembali: () -> Unit = { navController.kembali() }

    NavHost(navController = navController, startDestination = layarAwal) {
        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = uiState,
                onLogin = authViewModel::login,
                onKeRegister = {
                    authViewModel.hapusError()
                    navController.navigate(Routes.REGISTER) { launchSingleTop = true }
                }
            )
        }
        composable(Routes.REGISTER) {
            val keLogin: () -> Unit = {
                authViewModel.hapusError()
                navController.popBackStack(Routes.LOGIN, inclusive = false)
            }
            BackHandler(onBack = keLogin)
            RegisterScreen(
                uiState = uiState,
                onRegister = authViewModel::register,
                onKeLogin = keLogin
            )
        }
        composable(Routes.HOME) { homeEntry ->
            HomeScreen {
                composable(Routes.HILANG) {
                    // Ganti dengan (dibuat Dafa):
                    // DaftarHilangScreen(
                    //     onTambah = { navController.navigate(Routes.FORM_HILANG) },
                    //     onBukaDetail = { navController.navigate(Routes.detailHilang(it)) },
                    //     muatUlang = homeEntry.perluMuatUlang(MuatUlang.HILANG),
                    //     onSelesaiMuatUlang = { homeEntry.hapusMuatUlang(MuatUlang.HILANG) }
                    // )
                    // TODO: hapus TesPetunjukScreen setelah DetailHilangScreen jadi
                    TesPetunjukScreen()
                }
                composable(Routes.TEMUAN) {
                    // Ganti dengan (dibuat Rafi):
                    // DaftarTemuanScreen(
                    //     onTambah = { navController.navigate(Routes.FORM_TEMUAN) },
                    //     onBukaDetail = { navController.navigate(Routes.detailTemuan(it)) },
                    //     muatUlang = homeEntry.perluMuatUlang(MuatUlang.TEMUAN),
                    //     onSelesaiMuatUlang = { homeEntry.hapusMuatUlang(MuatUlang.TEMUAN) }
                    // )
                    PlaceholderScreen("Temuan")
                }
                composable(Routes.KLAIM_SAYA) {
                    // Ganti dengan (dibuat Dzikri):
                    // KlaimSayaScreen(
                    //     muatUlang = homeEntry.perluMuatUlang(MuatUlang.KLAIM),
                    //     onSelesaiMuatUlang = { homeEntry.hapusMuatUlang(MuatUlang.KLAIM) }
                    // )
                    PlaceholderScreen("Klaim Saya")
                }
                composable(Routes.PROFIL) {
                    ProfilScreen(authUiState = uiState, onLogout = authViewModel::logout)
                }
            }
        }

        // Barang hilang (Dafa)
        composable(Routes.FORM_HILANG) {
            // Ganti dengan (dibuat Dafa):
            // FormHilangScreen(
            //     onKembali = kembali,
            //     onTersimpan = { navController.selesaiSimpan(MuatUlang.HILANG) }
            // )
            PlaceholderScreen("Form Hilang", onKembali = kembali)
        }
        composable(
            route = Routes.DETAIL_HILANG,
            arguments = listOf(navArgument(Routes.ARG_LAPORAN_ID) { type = NavType.LongType })
        ) { entry ->
            val laporanId = entry.arguments?.getLong(Routes.ARG_LAPORAN_ID) ?: return@composable
            // Ganti dengan (dibuat Dafa):
            // DetailHilangScreen(laporanId = laporanId, onKembali = kembali)
            PlaceholderScreen("Detail Hilang #$laporanId", onKembali = kembali)
        }

        // Barang temuan (Rafi)
        composable(Routes.FORM_TEMUAN) {
            // Ganti dengan (dibuat Rafi):
            // FormTemuanScreen(
            //     onKembali = kembali,
            //     onTersimpan = { navController.selesaiSimpan(MuatUlang.TEMUAN) }
            // )
            PlaceholderScreen("Form Temuan", onKembali = kembali)
        }
        composable(
            route = Routes.DETAIL_TEMUAN,
            arguments = listOf(navArgument(Routes.ARG_TEMUAN_ID) { type = NavType.LongType })
        ) { entry ->
            val temuanId = entry.arguments?.getLong(Routes.ARG_TEMUAN_ID) ?: return@composable
            // Ganti dengan (dibuat Rafi):
            // DetailTemuanScreen(
            //     temuanId = temuanId,
            //     onKembali = kembali,
            //     onKlaim = { navController.navigate(Routes.formKlaim(temuanId)) }
            // )
            PlaceholderScreen("Detail Temuan #$temuanId", onKembali = kembali)
        }

        // Klaim (Dzikri)
        composable(
            route = Routes.FORM_KLAIM,
            arguments = listOf(navArgument(Routes.ARG_TEMUAN_ID) { type = NavType.LongType })
        ) { entry ->
            val temuanId = entry.arguments?.getLong(Routes.ARG_TEMUAN_ID) ?: return@composable
            // Ganti dengan (dibuat Dzikri):
            // FormKlaimScreen(
            //     temuanId = temuanId,
            //     onKembali = kembali,
            //     onTersimpan = { navController.selesaiSimpan(MuatUlang.KLAIM) }
            // )
            PlaceholderScreen("Form Klaim untuk temuan #$temuanId", onKembali = kembali)
        }
    }

    // Pindah layar saat status login berubah. popUpTo(0) mengosongkan riwayat layar,
    // jadi tombol kembali tidak membawa user balik ke Login (atau ke Home setelah logout).
    LaunchedEffect(sudahLogin) {
        val diLayarAuth = navController.currentDestination?.route in listOf(Routes.LOGIN, Routes.REGISTER)
        if (sudahLogin && diLayarAuth) {
            navController.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } }
        } else if (!sudahLogin && !diLayarAuth) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }
}
