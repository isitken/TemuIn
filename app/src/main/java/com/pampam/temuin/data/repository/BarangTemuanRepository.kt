package com.pampam.temuin.data.repository

import android.content.Context
import android.net.Uri
import com.pampam.temuin.data.model.BarangTemuan
import com.pampam.temuin.data.model.BarangTemuanInsert
import com.pampam.temuin.data.bacaFotoSebagaiJpeg
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID

class BarangTemuanRepository(
    private val client: SupabaseClient,
    private val context: Context,
) {
    suspend fun daftar(): List<BarangTemuan> = client.from("barang_temuan")
        .select { order("created_at", Order.DESCENDING); order("id", Order.DESCENDING) }
        .decodeList<BarangTemuan>()

    suspend fun detail(id: Long): BarangTemuan = client.from("barang_temuan")
        .select { filter { eq("id", id) } }.decodeSingle<BarangTemuan>()

    fun userId(): String? = client.auth.currentUserOrNull()?.id

    suspend fun posting(nama: String, deskripsi: String, lokasi: String, tanggal: String, foto: Uri): BarangTemuan {
        checkNotNull(userId()) { "Silakan login kembali." }
        val bytes = bacaFotoSebagaiJpeg(context, foto)
        val bucket = client.storage.from("foto")
        val path = "temuan/${UUID.randomUUID()}.jpg"
        bucket.upload(path, bytes) { upsert = false; contentType = ContentType.Image.JPEG }
        // Upload dan insert bukan satu transaksi. Tidak ada retry otomatis;
        // jika insert gagal, foto dapat tersisa di Storage (lihat README).
        return client.from("barang_temuan").insert(
            BarangTemuanInsert(
                namaBarang = nama,
                deskripsi = deskripsi,
                lokasiDitemukan = lokasi,
                tanggalDitemukan = tanggal,
                fotoUrl = bucket.publicUrl(path),
            )
        ) { select() }.decodeSingle<BarangTemuan>()
    }

}
