package com.pampam.temuin.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Satu baris tabel `laporan_hilang`, dipakai saat membaca data (select). */
@Serializable
data class LaporanHilang(
    val id: Long,
    @SerialName("user_id") val userId: String,
    @SerialName("nama_barang") val namaBarang: String,
    val deskripsi: String,
    @SerialName("lokasi_terakhir") val lokasiTerakhir: String,
    @SerialName("tanggal_hilang") val tanggalHilang: String, // format yyyy-MM-dd
    @SerialName("foto_url") val fotoUrl: String? = null,
    val status: String = "hilang", // "hilang" atau "ketemu"
    @SerialName("created_at") val createdAt: String? = null
)

/**
 * Data yang dikirim saat insert. Kolom id, user_id, dan created_at sengaja tidak ada,
 * karena Supabase mengisinya otomatis (user_id = auth.uid()).
 */
@Serializable
data class LaporanHilangBaru(
    @SerialName("nama_barang") val namaBarang: String,
    val deskripsi: String,
    @SerialName("lokasi_terakhir") val lokasiTerakhir: String,
    @SerialName("tanggal_hilang") val tanggalHilang: String,
    @SerialName("foto_url") val fotoUrl: String? = null,
    val status: String = "hilang"
)
