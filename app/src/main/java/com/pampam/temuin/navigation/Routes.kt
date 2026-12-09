package com.pampam.temuin.navigation

/** Satu tempat untuk semua nama route. Untuk route berparameter, panggil fungsinya saat navigate. */
object Routes {
    // Fondasi
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    // Tab di Beranda
    const val HILANG = "hilang"
    const val TEMUAN = "temuan"
    const val KLAIM_SAYA = "klaim_saya"
    const val PROFIL = "profil"

    // Nama parameter
    const val ARG_LAPORAN_ID = "laporanId"
    const val ARG_TEMUAN_ID = "temuanId"

    // Barang hilang (Dafa)
    const val FORM_HILANG = "form_hilang"
    const val DETAIL_HILANG = "detail_hilang/{$ARG_LAPORAN_ID}"
    fun detailHilang(laporanId: Long) = "detail_hilang/$laporanId"

    // Barang temuan (Rafi)
    const val FORM_TEMUAN = "form_temuan"
    const val DETAIL_TEMUAN = "detail_temuan/{$ARG_TEMUAN_ID}"
    fun detailTemuan(temuanId: Long) = "detail_temuan/$temuanId"

    // Klaim (Dzikri)
    const val FORM_KLAIM = "form_klaim/{$ARG_TEMUAN_ID}"
    fun formKlaim(temuanId: Long) = "form_klaim/$temuanId"
}
