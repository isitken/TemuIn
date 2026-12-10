package com.pampam.temuin.ui.petunjuk

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pampam.temuin.data.model.Petunjuk
import com.pampam.temuin.data.repository.PetunjukRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PetunjukUiState(
    val daftar: List<Petunjuk> = emptyList(),
    val isLoading: Boolean = false,
    /** Gagal memuat daftar. */
    val errorMessage: String? = null,
    /** Teks di kolom input. */
    val isiBaru: String = "",
    val isMengirim: Boolean = false,
    /** Gagal mengirim petunjuk. */
    val errorKirim: String? = null
)

class PetunjukViewModel(private val laporanId: Long) : ViewModel() {
    private val repository = PetunjukRepository()

    private val _uiState = MutableStateFlow(PetunjukUiState())
    val uiState: StateFlow<PetunjukUiState> = _uiState.asStateFlow()

    init {
        muatPetunjuk()
    }

    fun muatPetunjuk() {
        viewModelScope.launch { ambilDaftar() }
    }

    fun ubahIsi(isi: String) {
        _uiState.update { it.copy(isiBaru = isi) }
    }

    fun kirim() {
        val isi = _uiState.value.isiBaru.trim()
        if (isi.isEmpty() || _uiState.value.isMengirim) return
        _uiState.update { it.copy(isMengirim = true, errorKirim = null) }
        viewModelScope.launch {
            try {
                repository.tambahPetunjuk(laporanId, isi)
                _uiState.update { it.copy(isMengirim = false, isiBaru = "") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal mengirim petunjuk", e)
                _uiState.update {
                    it.copy(isMengirim = false, errorKirim = "Gagal mengirim petunjuk, coba lagi")
                }
                return@launch
            }
            ambilDaftar() // muat ulang hanya jika pengiriman berhasil
        }
    }

    private suspend fun ambilDaftar() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        try {
            val daftar = repository.getPetunjuk(laporanId)
            _uiState.update { it.copy(isLoading = false, daftar = daftar) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gagal memuat petunjuk", e)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Gagal memuat petunjuk, periksa koneksi internet"
                )
            }
        }
    }

    private companion object {
        const val TAG = "PetunjukViewModel"
    }
}
