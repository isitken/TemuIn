package com.pampam.temuin.ui.profil

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pampam.temuin.data.model.Profile
import com.pampam.temuin.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfilUiState(
    val isLoading: Boolean = false,
    val profil: Profile? = null,
    val errorMessage: String? = null
)

class ProfilViewModel : ViewModel() {
    private val repository = ProfileRepository()

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        muatProfil()
    }

    fun muatProfil() {
        _uiState.value = ProfilUiState(isLoading = true)
        viewModelScope.launch {
            _uiState.value = try {
                val profil = repository.getProfilSaya()
                ProfilUiState(
                    profil = profil,
                    errorMessage = if (profil == null) "Data profil tidak ditemukan" else null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ProfilViewModel", "Gagal memuat profil", e)
                ProfilUiState(errorMessage = "Gagal memuat profil, periksa koneksi internet")
            }
        }
    }
}
