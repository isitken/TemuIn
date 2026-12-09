package com.pampam.temuin.ui.profil

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pampam.temuin.data.bacaFotoSebagaiJpeg
import com.pampam.temuin.data.model.Profile
import com.pampam.temuin.data.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val profil: Profile? = null,
    val email: String? = null,
    /** Gagal memuat profil. */
    val errorMessage: String? = null,
    /** Gagal mengganti foto. */
    val errorUpload: String? = null
)

/** AndroidViewModel dipakai karena membaca foto dari galeri membutuhkan Context aplikasi. */
class ProfilViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ProfileRepository()

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        muatProfil()
    }

    fun muatProfil() {
        _uiState.update {
            it.copy(isLoading = true, errorMessage = null, email = repository.getEmailSaya())
        }
        viewModelScope.launch {
            try {
                val profil = repository.getProfilSaya()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        profil = profil,
                        errorMessage = if (profil == null) "Data profil tidak ditemukan" else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memuat profil", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat profil, periksa koneksi internet"
                    )
                }
            }
        }
    }

    fun gantiFoto(uri: Uri) {
        if (_uiState.value.isUploading) return
        _uiState.update { it.copy(isUploading = true, errorUpload = null) }
        viewModelScope.launch {
            try {
                val foto = bacaFotoSebagaiJpeg(getApplication(), uri)
                val profil = repository.gantiFoto(foto)
                _uiState.update { it.copy(isUploading = false, profil = profil) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal mengganti foto", e)
                _uiState.update {
                    it.copy(isUploading = false, errorUpload = "Gagal mengganti foto, coba lagi")
                }
            }
        }
    }

    private companion object {
        const val TAG = "ProfilViewModel"
    }
}
