package com.pampam.temuin.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Satu baris tabel `petunjuk`, ditambah nama penulisnya dari tabel `profiles`. */
@Serializable
data class Petunjuk(
    val id: Long,
    @SerialName("laporan_id") val laporanId: Long,
    @SerialName("user_id") val userId: String,
    val isi: String,
    @SerialName("created_at") val createdAt: String,
    val penulis: PenulisPetunjuk? = null
)

/** Kolom `profiles` yang ikut diambil lewat relasi `user_id`. */
@Serializable
data class PenulisPetunjuk(val nama: String)

/** Data yang dikirim saat insert. Kolom lain (id, user_id, created_at) diisi otomatis oleh Supabase. */
@Serializable
data class PetunjukBaru(
    @SerialName("laporan_id") val laporanId: Long,
    val isi: String
)
