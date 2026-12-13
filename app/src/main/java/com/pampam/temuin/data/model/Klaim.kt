package com.pampam.temuin.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Satu baris pada tabel `klaim`. */
@Serializable
data class Klaim(
    val id: Long,
    @SerialName("created_at") val createdAt: String,
    @SerialName("temuan_id") val temuanId: Long,
    @SerialName("user_id") val userId: String,
    @SerialName("ciri_ciri") val ciriCiri: String,
    val kontak: String,
    val status: String,
    /** Nama dan foto barang dari tabel `barang_temuan`, diambil lewat relasi `temuan_id`. */
    val barang: BarangKlaim? = null
)

/** Kolom `barang_temuan` yang ikut diambil saat membaca klaim. */
@Serializable
data class BarangKlaim(
    @SerialName("nama_barang") val namaBarang: String,
    @SerialName("foto_url") val fotoUrl: String? = null
)

/** Payload insert; database mengisi id, waktu, dan user, aplikasi mengirim status awal. */
@Serializable
data class KlaimBaru(
    @SerialName("temuan_id") val temuanId: Long,
    @SerialName("ciri_ciri") val ciriCiri: String,
    val kontak: String,
    val status: String
)
