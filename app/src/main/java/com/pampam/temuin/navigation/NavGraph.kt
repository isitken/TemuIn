package com.pampam.temuin.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pampam.temuin.ui.auth.AuthUiState
import com.pampam.temuin.ui.auth.AuthViewModel
import com.pampam.temuin.ui.auth.LoginScreen
import com.pampam.temuin.ui.auth.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
}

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
        composable(Routes.HOME) {
            HomeSementara(uiState = uiState, onLogout = authViewModel::logout)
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

/** Pengganti sementara sampai ui/home dibuat. */
@Composable
private fun HomeSementara(uiState: AuthUiState, onLogout: () -> Unit) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Beranda")
            uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = onLogout,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout")
            }
        }
    }
}
