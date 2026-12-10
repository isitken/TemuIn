package com.pampam.temuin.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BarangTemuan(
    val id: Long,
    @SerialName("user_id") val userId: String,
    @SerialName("nama_barang") val namaBarang: String,
    val deskripsi: String? = null,
    @SerialName("lokasi_ditemukan") val lokasiDitemukan: String? = null,
    @SerialName("tanggal_ditemukan") val tanggalDitemukan: String? = null,
    @SerialName("foto_url") val fotoUrl: String? = null,
    val status: String = "tersedia",
    @SerialName("created_at") val createdAt: String? = null,
)

// ID, user_id, status, dan created_at memakai default database.
@Serializable
data class BarangTemuanInsert(
    @SerialName("nama_barang") val namaBarang: String,
    val deskripsi: String,
    @SerialName("lokasi_ditemukan") val lokasiDitemukan: String,
    @SerialName("tanggal_ditemukan") val tanggalDitemukan: String,
    @SerialName("foto_url") val fotoUrl: String,
)
