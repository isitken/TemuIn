package com.pampam.temuin.ui.hilang

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pampam.temuin.data.model.LaporanHilang
import com.pampam.temuin.data.model.LaporanHilangBaru
import com.pampam.temuin.data.repository.LaporanHilangRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

data class LaporanHilangUiState(
    // Layar daftar
    val daftar: List<LaporanHilang> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    // Layar detail
    val detail: LaporanHilang? = null,
    val errorDetail: String? = null,
    // Layar form
    val isMenyimpan: Boolean = false,
    val errorSimpan: String? = null,
    val tersimpan: Boolean = false
)

/**
 * ViewModel fitur barang hilang, dipakai layar daftar, form, dan detail.
 * Memakai AndroidViewModel karena butuh ContentResolver untuk membaca foto dari Photo Picker.
 */
class LaporanHilangViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LaporanHilangRepository()

    private val _uiState = MutableStateFlow(LaporanHilangUiState())
    val uiState: StateFlow<LaporanHilangUiState> = _uiState.asStateFlow()

    init {
        muatLaporan()
    }

    /** Mengambil daftar laporan dari Supabase. Dipanggil di init dan saat ada laporan baru. */
    fun muatLaporan() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val daftar = repository.getSemua()
                _uiState.update { it.copy(daftar = daftar, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memuat laporan", e)
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Gagal memuat laporan, periksa koneksi internet")
                }
            }
        }
    }

    /** Mengambil satu laporan untuk layar detail. Tidak mengambil ulang jika sudah ada (misalnya saat layar diputar). */
    fun muatDetail(laporanId: Long) {
        if (_uiState.value.detail?.id == laporanId) return
        _uiState.update { it.copy(detail = null, errorDetail = null) }
        viewModelScope.launch {
            try {
                val laporan = repository.getById(laporanId)
                _uiState.update {
                    it.copy(
                        detail = laporan,
                        errorDetail = if (laporan == null) "Laporan tidak ditemukan" else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memuat detail laporan", e)
                _uiState.update { it.copy(errorDetail = "Gagal memuat laporan, periksa koneksi internet") }
            }
        }
    }

    /** Validasi input, upload foto (jika ada), lalu insert laporan. [tersimpan] menjadi true jika berhasil. */
    fun simpan(
        namaBarang: String,
        deskripsi: String,
        lokasiTerakhir: String,
        tanggalHilang: String,
        fotoUri: Uri?
    ) {
        if (_uiState.value.isMenyimpan) return
        if (namaBarang.isBlank() || deskripsi.isBlank() || lokasiTerakhir.isBlank()) {
            _uiState.update { it.copy(errorSimpan = "Nama barang, deskripsi, dan lokasi wajib diisi") }
            return
        }
        _uiState.update { it.copy(isMenyimpan = true, errorSimpan = null) }
        viewModelScope.launch {
            try {
                val fotoUrl = fotoUri?.let { repository.uploadFoto(bacaFotoJpeg(it)) }
                repository.insert(
                    LaporanHilangBaru(
                        namaBarang = namaBarang.trim(),
                        deskripsi = deskripsi.trim(),
                        lokasiTerakhir = lokasiTerakhir.trim(),
                        tanggalHilang = tanggalHilang,
                        fotoUrl = fotoUrl
                    )
                )
                _uiState.update { it.copy(isMenyimpan = false, tersimpan = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal menyimpan laporan", e)
                _uiState.update { it.copy(isMenyimpan = false, errorSimpan = "Gagal menyimpan laporan") }
            }
        }
    }

    /**
     * Membaca foto dari Photo Picker, mengecilkannya (sisi terpanjang maks. ~1600 px),
     * memutar sesuai EXIF, lalu mengubahnya jadi JPEG. Dijalankan di thread IO.
     */
    private suspend fun bacaFotoJpeg(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        val resolver = getApplication<Application>().contentResolver

        // 1. Baca ukuran asli saja, untuk menentukan seberapa besar foto dikecilkan
        val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, ukuran) }
        var skala = 1
        while (maxOf(ukuran.outWidth, ukuran.outHeight) / (skala * 2) >= UKURAN_MAKS_FOTO) skala *= 2

        // 2. Baca foto dengan ukuran yang sudah dikecilkan
        val opsi = BitmapFactory.Options().apply { inSampleSize = skala }
        var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opsi) }
            ?: error("Foto tidak bisa dibaca")

        // 3. Putar foto jika EXIF menyatakan foto diambil miring
        val derajat = resolver.openInputStream(uri)?.use { stream ->
            when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        if (derajat != 0f) {
            val matrix = Matrix().apply { postRotate(derajat) }
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }

        // 4. Kompres ke JPEG
        ByteArrayOutputStream().use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
            output.toByteArray()
        }
    }

    private companion object {
        const val TAG = "LaporanHilangViewModel"
        const val UKURAN_MAKS_FOTO = 1600
    }
}
