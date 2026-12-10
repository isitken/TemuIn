package com.pampam.temuin.data.repository

import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.model.LaporanHilang
import com.pampam.temuin.data.model.LaporanHilangBaru
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID

/** Semua akses Supabase untuk fitur barang hilang: tabel `laporan_hilang` dan foto di bucket `foto`. */
class LaporanHilangRepository {
    private val client = SupabaseProvider.client
    private val tabel = "laporan_hilang"

    /** Mengambil semua laporan, yang terbaru di atas. */
    suspend fun getSemua(): List<LaporanHilang> {
        return client.from(tabel)
            .select { order("created_at", Order.DESCENDING) }
            .decodeList<LaporanHilang>()
    }

    /** Mengambil satu laporan berdasarkan id, atau null jika tidak ada. */
    suspend fun getById(id: Long): LaporanHilang? {
        return client.from(tabel)
            .select { filter { eq("id", id) } }
            .decodeSingleOrNull<LaporanHilang>()
    }

    /** Menyimpan laporan baru. user_id diisi otomatis oleh Supabase. */
    suspend fun insert(laporan: LaporanHilangBaru) {
        client.from(tabel).insert(laporan)
    }

    /**
     * Mengunggah foto (JPEG) ke bucket `foto` folder `hilang/` dengan nama acak,
     * lalu mengembalikan URL publiknya untuk disimpan di kolom foto_url.
     */
    suspend fun uploadFoto(fotoJpeg: ByteArray): String {
        val bucket = client.storage.from("foto")
        val path = "hilang/${UUID.randomUUID()}.jpg"
        bucket.upload(path, fotoJpeg) {
            upsert = false
            contentType = ContentType.Image.JPEG
        }
        return bucket.publicUrl(path)
    }
}
