package com.pampam.temuin.ui.components

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val lokalIndonesia: Locale = Locale.forLanguageTag("id-ID")
private val formatHari = DateTimeFormatter.ofPattern("d MMM yyyy", lokalIndonesia)
private val formatHariJam = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", lokalIndonesia)

/**
 * Format tanggal bersama untuk semua daftar dan detail, contoh "9 Des 2026".
 * Menerima kolom date ("2026-12-09") maupun timestamp Supabase ("2026-12-09T08:00:00+00:00").
 * Jika kosong hasilnya "-", jika format tidak dikenali teks asli dikembalikan.
 */
fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    return try {
        LocalDate.parse(tanggal).format(formatHari)
    } catch (e: Exception) {
        try {
            OffsetDateTime.parse(tanggal).atZoneSameInstant(ZoneId.systemDefault()).format(formatHari)
        } catch (e: Exception) {
            tanggal
        }
    }
}

/** Seperti [formatTanggal] tetapi dengan jam di zona waktu HP, contoh "10 Des 2026, 14:30". */
fun formatWaktu(waktu: String?): String {
    if (waktu.isNullOrBlank()) return "-"
    return try {
        OffsetDateTime.parse(waktu).atZoneSameInstant(ZoneId.systemDefault()).format(formatHariJam)
    } catch (e: Exception) {
        formatTanggal(waktu)
    }
}
