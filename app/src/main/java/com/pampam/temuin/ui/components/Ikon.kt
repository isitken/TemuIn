package com.pampam.temuin.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/*
 * Ikon tambahan berbentuk ikon Material. Proyek hanya memakai material-icons-core,
 * yang tidak memiliki ikon jam, kamera, dan kotak masuk, jadi dibuat dari path SVG-nya.
 */

private fun ikon(nama: String, vararg path: String): ImageVector =
    ImageVector.Builder(
        name = nama,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path.forEach { addPath(pathData = addPathNodes(it), fill = SolidColor(Color.Black)) }
    }.build()

/** Jam (Material "Schedule"), untuk status "menunggu". */
val IkonJam: ImageVector by lazy {
    ikon(
        "Temuin.Jam",
        "M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2zM12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8z",
        "M12.5,7H11v6l5.25,3.15 0.75,-1.23 -4.5,-2.67z"
    )
}

/** Kamera (Material "PhotoCamera"), untuk tombol ganti foto profil. */
val IkonKamera: ImageVector by lazy {
    ikon(
        "Temuin.Kamera",
        "M12,8.8a3.2,3.2 0,1 0,0 6.4a3.2,3.2 0,1 0,0 -6.4z",
        "M9,2L7.17,4H4c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V6c0,-1.1 -0.9,-2 -2,-2h-3.17L15,2H9zM12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5z"
    )
}

/** Kotak masuk (Material "Inbox"), untuk tampilan daftar kosong. */
val IkonKotakMasuk: ImageVector by lazy {
    ikon(
        "Temuin.KotakMasuk",
        "M19,3H4.99c-1.11,0 -1.98,0.89 -1.98,2L3,19c0,1.1 0.88,2 1.99,2H19c1.1,0 2,-0.9 2,-2V5c0,-1.11 -0.9,-2 -2,-2zM19,15h-4c0,1.66 -1.35,3 -3,3s-3,-1.34 -3,-3H4.99V5H19v10z"
    )
}

/** Label/tag (Material "Label"), untuk field nama barang. */
val IkonLabel: ImageVector by lazy {
    ikon(
        "Temuin.Label",
        "M17.63,5.84C17.27,5.33 16.67,5 16,5L5,5.01C3.9,5.01 3,5.9 3,7v10c0,1.1 0.9,1.99 2,1.99L16,19c0.67,0 1.27,-0.33 1.63,-0.84L22,12l-4.37,-6.16z"
    )
}

/** Kalender (Material "CalendarMonth"), untuk field tanggal. */
val IkonKalender: ImageVector by lazy {
    ikon(
        "Temuin.Kalender",
        "M19,4h-1V2h-2v2H8V2H6v2H5C3.89,4 3.01,4.9 3.01,6L3,20c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V6C21,4.9 20.1,4 19,4zM19,20H5V10h14V20zM9,14H7v-2h2V14zM13,14h-2v-2h2V14zM17,14h-2v-2h2V14zM9,18H7v-2h2V18zM13,18h-2v-2h2V18zM17,18h-2v-2h2V18z"
    )
}
