package com.pampam.temuin.ui.klaim

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pampam.temuin.data.model.Klaim
import com.pampam.temuin.data.repository.KlaimRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class KlaimUiState(
    val daftar: List<Klaim> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val tersimpan: Boolean = false
)

class KlaimViewModel : ViewModel() {
    private val repository = KlaimRepository()

    private val _uiState = MutableStateFlow(KlaimUiState())
    val uiState: StateFlow<KlaimUiState> = _uiState.asStateFlow()

    init {
        muatKlaim()
    }

    fun muatKlaim() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val daftar = repository.selectSaya()
                _uiState.value = _uiState.value.copy(
                    daftar = daftar,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("KlaimViewModel", "Gagal memuat klaim", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal memuat klaim, periksa koneksi internet"
                )
            }
        }
    }

    fun simpan(temuanId: Long, ciriCiri: String, kontak: String) {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null,
            tersimpan = false
        )
        viewModelScope.launch {
            try {
                repository.insert(temuanId, ciriCiri.trim(), kontak.trim())
                _uiState.value = _uiState.value.copy(isLoading = false, tersimpan = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("KlaimViewModel", "Gagal menyimpan klaim", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal mengirim klaim, periksa data dan koneksi internet"
                )
            }
        }
    }
}
