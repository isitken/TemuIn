package com.pampam.temuin.data.repository

import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.model.Profile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID

class ProfileRepository {
    private val client = SupabaseProvider.client

    /** Email tersimpan di Supabase Auth, bukan di tabel `profiles`. */
    fun getEmailSaya(): String? = client.auth.currentUserOrNull()?.email

    /** Mengambil profil milik user yang sedang login, atau null jika barisnya tidak ada. */
    suspend fun getProfilSaya(): Profile? {
        val userId = getUserId()
        return client.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
    }

    /** Mengunggah foto ke Storage, menyimpan URL-nya di `profiles`, lalu mengembalikan profil terbaru. */
    suspend fun gantiFoto(foto: ByteArray): Profile {
        val userId = getUserId()
        // Nama file selalu baru karena policy Storage hanya mengizinkan insert
        val path = "profil/$userId-${UUID.randomUUID()}.jpg"
        val bucket = client.storage.from("foto")
        bucket.upload(path, foto) {
            upsert = false
            contentType = ContentType.Image.JPEG
        }

        return client.from("profiles")
            .update({ set("foto_url", bucket.publicUrl(path)) }) {
                select() // minta baris hasil update, supaya ketahuan jika tidak ada yang berubah
                filter { eq("id", userId) }
            }
            .decodeSingle<Profile>()
    }

    /**
     * Menghitung jumlah baris milik user yang login di [tabel] (laporan_hilang, barang_temuan, klaim).
     * head = true: hanya jumlahnya yang diminta, isi barisnya tidak ikut diunduh.
     */
    suspend fun hitungMilikSaya(tabel: String): Long {
        val userId = getUserId()
        return client.from(tabel)
            .select {
                head = true
                count(Count.EXACT)
                filter { eq("user_id", userId) }
            }
            .countOrNull() ?: 0L
    }

    private fun getUserId(): String = client.auth.currentUserOrNull()?.id ?: error("Belum login")
}
