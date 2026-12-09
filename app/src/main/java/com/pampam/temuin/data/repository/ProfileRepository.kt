package com.pampam.temuin.data.repository

import com.pampam.temuin.data.SupabaseProvider
import com.pampam.temuin.data.model.Profile
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from

class ProfileRepository {
    private val client = SupabaseProvider.client

    /** Mengambil profil milik user yang sedang login, atau null jika barisnya tidak ada. */
    suspend fun getProfilSaya(): Profile? {
        val userId = client.auth.currentUserOrNull()?.id ?: error("Belum login")
        return client.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
    }
}
