package com.pampam.temuin.data.repository

import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.model.Profile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from

class AuthRepository {
    private val client = SupabaseProvider.client

    /** Membuat akun, lalu menyimpan nama user ke tabel `profiles`. */
    suspend fun register(nama: String, email: String, password: String) {
        // Jika percobaan sebelumnya sudah membuat akun tetapi gagal menyimpan profil,
        // sesinya masih ada, jadi akun tidak perlu dibuat lagi.
        val akunSudahDibuat = client.auth.currentUserOrNull()?.email.equals(email, ignoreCase = true)
        if (!akunSudahDibuat) {
            client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
        }

        val userId = client.auth.currentUserOrNull()?.id
            ?: error("Tidak ada sesi setelah register, cek pengaturan Confirm email di Supabase")

        // upsert = insert, atau update jika baris dengan id ini sudah ada
        client.from("profiles").upsert(Profile(id = userId, nama = nama))
    }

    suspend fun login(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun logout() {
        client.auth.signOut()
    }

    /** Menunggu sesi tersimpan selesai dimuat, lalu mengecek apakah user sudah login. */
    suspend fun sudahLogin(): Boolean {
        client.auth.awaitInitialization()
        return client.auth.currentSessionOrNull() != null
    }
}
