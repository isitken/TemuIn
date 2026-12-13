package com.pampam.temuin.data.repository

import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.model.Klaim
import com.pampam.temuin.data.model.KlaimBaru
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class KlaimRepository {
    private val client = SupabaseProvider.client

    /** Menyimpan klaim baru; database mengisi `user_id`, aplikasi mengirim status awal. */
    suspend fun insert(temuanId: Long, ciriCiri: String, kontak: String) {
        client.auth.currentUserOrNull() ?: error("Silakan login untuk mengirim klaim")
        client.from("klaim").insert(
            KlaimBaru(
                temuanId = temuanId,
                ciriCiri = ciriCiri,
                kontak = kontak,
                status = "menunggu"
            )
        )
    }

    /**
     * Mengambil klaim milik pengguna yang sedang login, beserta nama dan foto barangnya.
     * `barang:barang_temuan(...)` adalah embed relasi Supabase lewat foreign key `temuan_id`.
     */
    suspend fun selectSaya(): List<Klaim> {
        val userId = client.auth.currentUserOrNull()?.id ?: error("Silakan login untuk melihat klaim")
        return client.from("klaim")
            .select(
                Columns.raw(
                    "id, created_at, temuan_id, user_id, ciri_ciri, kontak, status, " +
                        "barang:barang_temuan(nama_barang, foto_url)"
                )
            ) { filter { eq("user_id", userId) } }
            .decodeList<Klaim>()
    }
}
