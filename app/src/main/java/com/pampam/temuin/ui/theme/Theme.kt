package com.pampam.temuin.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

/**
 * Skema warna lengkap supaya tidak ada warna ungu bawaan Material yang tersisa.
 * tertiary/tertiaryContainer = aksen amber, dipakai untuk FAB.
 */
private val LightColorScheme = lightColorScheme(
    primary = BiruTua,
    onPrimary = Putih,
    primaryContainer = Biru90,
    onPrimaryContainer = Biru10,
    inversePrimary = Biru80,
    secondary = BiruAbu40,
    onSecondary = Putih,
    secondaryContainer = BiruAbu90,
    onSecondaryContainer = BiruAbu10,
    tertiary = Amber40,
    onTertiary = Putih,
    tertiaryContainer = AmberAksen,
    onTertiaryContainer = Amber10,
    error = Merah40,
    onError = Putih,
    errorContainer = Merah90,
    onErrorContainer = Merah10,
    background = LatarTerang,
    onBackground = TeksGelap,
    surface = Putih,
    onSurface = TeksGelap,
    surfaceVariant = AbuBiru,
    onSurfaceVariant = TeksAbu,
    surfaceTint = BiruTua,
    inverseSurface = Color(0xFF2F3036),
    inverseOnSurface = Color(0xFFF1F0F7),
    outline = Garis,
    outlineVariant = GarisTipis,
    scrim = Color.Black,
    surfaceBright = Putih,
    surfaceDim = Container4,
    surfaceContainerLowest = Putih,
    surfaceContainerLow = Container1,
    surfaceContainer = Container2,
    surfaceContainerHigh = Container3,
    surfaceContainerHighest = Container4
)

private val DarkColorScheme = darkColorScheme(
    primary = Biru80,
    onPrimary = Biru20,
    primaryContainer = Biru30,
    onPrimaryContainer = Biru90,
    inversePrimary = BiruTua,
    secondary = BiruAbu80,
    onSecondary = BiruAbu10,
    secondaryContainer = BiruAbu30,
    onSecondaryContainer = BiruAbu90,
    tertiary = Amber80,
    onTertiary = Amber10,
    tertiaryContainer = AmberAksen,
    onTertiaryContainer = Amber10,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Merah90,
    background = LatarGelap,
    onBackground = TeksTerang,
    surface = SurfaceGelap,
    onSurface = TeksTerang,
    surfaceVariant = SurfaceVariantGelap,
    onSurfaceVariant = TeksAbuTerang,
    surfaceTint = Biru80,
    inverseSurface = TeksTerang,
    inverseOnSurface = Color(0xFF2F3036),
    outline = Color(0xFF8E9099),
    outlineVariant = SurfaceVariantGelap,
    scrim = Color.Black,
    surfaceBright = Color(0xFF37393E),
    surfaceDim = LatarGelap,
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = SurfaceGelap,
    surfaceContainer = Color(0xFF1E2025),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A)
)

/** Warna latar status sukses (hijau), mengikuti tema terang/gelap. */
val ColorScheme.suksesContainer: Color
    get() = if (background.luminance() > 0.5f) Hijau90 else Hijau30

/** Warna teks/ikon di atas [suksesContainer]. */
val ColorScheme.onSuksesContainer: Color
    get() = if (background.luminance() > 0.5f) Hijau10 else Hijau90

@Composable
fun TemuInTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
