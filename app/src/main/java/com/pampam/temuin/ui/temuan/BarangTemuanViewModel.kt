package com.pampam.temuin.ui.temuan

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pampam.temuin.data.model.BarangTemuan
import com.pampam.temuin.data.repository.BarangTemuanRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TemuanForm(
    val nama: String = "",
    val deskripsi: String = "",
    val lokasi: String = "",
    val tanggal: String = "",
    val foto: Uri? = null,
)

data class TemuanUiState(
    val items: List<BarangTemuan> = emptyList(),
    val loaded: Boolean = false,
    val loading: Boolean = false,
    val detail: BarangTemuan? = null,
    val detailId: Long? = null,
    val detailLoading: Boolean = false,
    val detailError: String? = null,
    val form: TemuanForm = TemuanForm(),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
    val formError: String? = null,
)

class BarangTemuanViewModel(private val repository: BarangTemuanRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TemuanUiState())
    val uiState = _uiState.asStateFlow()
    val currentUserId get() = repository.userId()
    private var refreshMenunggu = false

    init { muatDaftar() }

    fun muatDaftar(force: Boolean = false) {
        if (_uiState.value.loading) {
            // Penanda refresh bisa datang saat select awal masih berjalan.
            if (force) refreshMenunggu = true
            return
        }
        if (_uiState.value.saving || (_uiState.value.loaded && !force)) return
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                val items = repository.daftar()
                _uiState.update { it.copy(items = items, loaded = true) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) { _uiState.update { it.copy(error = "Daftar gagal dimuat. Periksa koneksi lalu coba lagi.") }
            } finally {
                _uiState.update { it.copy(loading = false) }
                if (refreshMenunggu) {
                    refreshMenunggu = false
                    muatDaftar(force = true)
                }
            }
        }
    }

    fun muatDetail(id: Long, force: Boolean = false) {
        if (!force && _uiState.value.detailId == id && (_uiState.value.detailLoading || _uiState.value.detail != null)) return
        _uiState.update { it.copy(detailId = id, detail = null, detailLoading = true, detailError = null) }
        viewModelScope.launch {
            try {
                val item = repository.detail(id)
                if (_uiState.value.detailId == id) _uiState.update { it.copy(detail = item) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                if (_uiState.value.detailId == id) _uiState.update { it.copy(detailError = "Detail tidak tersedia. Coba lagi.") }
            } finally {
                if (_uiState.value.detailId == id) _uiState.update { it.copy(detailLoading = false) }
            }
        }
    }

    fun ubahForm(form: TemuanForm) {
        if (!_uiState.value.saving) _uiState.update { it.copy(form = form, formError = null) }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.saving || state.saved) return
        val f = state.form
        val error = when {
            state.loading -> "Tunggu daftar selesai dimuat, lalu simpan kembali."
            currentUserId == null -> "Silakan login kembali sebelum memposting."
            f.nama.isBlank() -> "Nama barang wajib diisi."
            f.lokasi.isBlank() -> "Lokasi ditemukan wajib diisi."
            !tanggalValid(f.tanggal) -> "Tanggal harus valid, berformat YYYY-MM-DD, dan tidak melebihi hari ini."
            f.foto == null -> "Pilih satu foto barang."
            else -> null
        }
        if (error != null) { _uiState.update { it.copy(formError = error) }; return }
        _uiState.update { it.copy(saving = true, formError = null) }
        viewModelScope.launch {
            try {
                val item = repository.posting(f.nama.trim(), f.deskripsi.trim(), f.lokasi.trim(), f.tanggal, requireNotNull(f.foto))
                _uiState.update { it.copy(items = listOf(item) + it.items.filterNot { old -> old.id == item.id }, saved = true) }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(formError = "Posting belum dapat dikonfirmasi. Periksa daftar sebelum mencoba lagi agar tidak membuat duplikat.") }
            } finally { _uiState.update { it.copy(saving = false) } }
        }
    }

    /** Dipanggil screen form setelah onTersimpan(), supaya LaunchedEffect tidak terpicu lagi. */
    fun selesaiSimpan() { _uiState.update { it.copy(saved = false, form = TemuanForm(), formError = null) } }

    private fun tanggalValid(value: String): Boolean {
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(value)) return false
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        return try { val date = format.parse(value); date != null && format.format(date) == value && value <= format.format(Date()) }
        catch (_: Exception) { false }
    }

    class Factory(private val repository: BarangTemuanRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(BarangTemuanViewModel::class.java))
            @Suppress("UNCHECKED_CAST")
            return BarangTemuanViewModel(repository) as T
        }
    }
}
