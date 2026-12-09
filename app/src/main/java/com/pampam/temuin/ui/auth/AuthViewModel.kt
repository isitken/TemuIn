package com.pampam.temuin.ui.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pampam.temuin.data.repository.AuthRepository
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    /** null = sesi masih diperiksa, true = login/register berhasil, false = belum login. */
    val sudahLogin: Boolean? = null
)

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val sudahLogin = try {
                repository.sudahLogin()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memeriksa sesi", e)
                false
            }
            _uiState.update { it.copy(sudahLogin = sudahLogin) }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            tampilkanError("Email dan password wajib diisi")
            return
        }
        jalankan(sudahLoginSetelahnya = true) { repository.login(email.trim(), password) }
    }

    fun register(nama: String, email: String, password: String) {
        if (nama.isBlank() || email.isBlank() || password.isBlank()) {
            tampilkanError("Nama, email, dan password wajib diisi")
            return
        }
        if (password.length < 6) {
            tampilkanError("Password minimal 6 karakter")
            return
        }
        jalankan(sudahLoginSetelahnya = true) {
            repository.register(nama.trim(), email.trim(), password)
        }
    }

    fun logout() {
        jalankan(sudahLoginSetelahnya = false) { repository.logout() }
    }

    fun hapusError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun tampilkanError(pesan: String) {
        _uiState.update { it.copy(errorMessage = pesan) }
    }

    /** Pola yang sama untuk login, register, dan logout: loading, panggil Supabase, lalu hasilnya. */
    private fun jalankan(sudahLoginSetelahnya: Boolean, aksi: suspend () -> Unit) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                aksi()
                _uiState.update { it.copy(isLoading = false, sudahLogin = sudahLoginSetelahnya) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Autentikasi gagal", e)
                _uiState.update { it.copy(isLoading = false, errorMessage = pesanError(e)) }
            }
        }
    }

    private fun pesanError(e: Exception): String = when (e) {
        is AuthRestException -> when (e.errorCode) {
            AuthErrorCode.InvalidCredentials -> "Email atau password salah"
            AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists -> "Email sudah terdaftar"
            AuthErrorCode.WeakPassword -> "Password terlalu lemah"
            AuthErrorCode.ValidationFailed, AuthErrorCode.EmailAddressInvalid -> "Format email tidak valid"
            AuthErrorCode.OverRequestRateLimit -> "Terlalu banyak percobaan, coba lagi nanti"
            else -> "Autentikasi gagal, coba lagi"
        }
        is HttpRequestException, is HttpRequestTimeoutException ->
            "Tidak bisa terhubung ke server, periksa koneksi internet"
        else -> "Terjadi kesalahan, coba lagi"
    }

    private companion object {
        const val TAG = "AuthViewModel"
    }
}
