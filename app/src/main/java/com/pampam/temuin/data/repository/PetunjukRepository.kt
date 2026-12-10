package com.pampam.temuin.data.repository

import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.model.Petunjuk
import com.pampam.temuin.data.model.PetunjukBaru
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class PetunjukRepository {
    private val tabel get() = SupabaseProvider.client.from("petunjuk")

    /** Read: semua petunjuk untuk satu laporan, terbaru di atas. */
    suspend fun getPetunjuk(laporanId: Long): List<Petunjuk> =
        // penulis:profiles(nama) = ambil juga nama dari profiles lewat relasi user_id
        tabel.select(Columns.raw("id, laporan_id, user_id, isi, created_at, penulis:profiles(nama)")) {
            filter { eq("laporan_id", laporanId) }
            order("created_at", Order.DESCENDING)
        }.decodeList<Petunjuk>()

    /** Create: menambah satu petunjuk. */
    suspend fun tambahPetunjuk(laporanId: Long, isi: String) {
        tabel.insert(PetunjukBaru(laporanId = laporanId, isi = isi))
    }
}
