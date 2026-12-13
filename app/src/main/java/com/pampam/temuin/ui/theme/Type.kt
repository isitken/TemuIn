package com.pampam.temuin.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val dasar = Typography()

/** Judul dibuat lebih tebal; teks isi tetap normal supaya mudah dibaca. */
val Typography = Typography(
    displaySmall = dasar.displaySmall.copy(fontWeight = FontWeight.Bold),
    headlineLarge = dasar.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = dasar.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = dasar.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = dasar.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = dasar.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = dasar.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    labelLarge = dasar.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = dasar.labelMedium.copy(fontWeight = FontWeight.SemiBold)
)
