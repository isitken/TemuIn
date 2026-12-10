package com.pampam.temuin.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Membaca foto dari Photo Picker, mengecilkannya (sekitar [ukuranMaks] piksel), lalu mengubahnya
 * ke JPEG. Coil dipakai supaya orientasi foto kamera benar dan format seperti HEIC/PNG terbaca.
 */
suspend fun bacaFotoSebagaiJpeg(context: Context, uri: Uri, ukuranMaks: Int = 1080): ByteArray {
    val request = ImageRequest.Builder(context)
        .data(uri)
        .size(ukuranMaks)
        .allowHardware(false) // bitmap hardware tidak bisa dikompres di semua versi Android
        .memoryCachePolicy(CachePolicy.DISABLED)
        .build()
    return when (val hasil = SingletonImageLoader.get(context).execute(request)) {
        is ErrorResult -> throw hasil.throwable
        is SuccessResult -> withContext(Dispatchers.Default) {
            ByteArrayOutputStream().use { output ->
                check(hasil.image.toBitmap().compress(Bitmap.CompressFormat.JPEG, 85, output)) {
                    "Gagal mengubah foto ke JPEG"
                }
                output.toByteArray()
            }
        }
    }
}
