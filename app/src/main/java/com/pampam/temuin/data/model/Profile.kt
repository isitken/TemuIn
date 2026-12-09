package com.pampam.temuin.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Satu baris tabel `profiles`. [id] sama dengan id user di Supabase Auth. */
@Serializable
data class Profile(
    val id: String,
    val nama: String,
    @SerialName("foto_url") val fotoUrl: String? = null
)
