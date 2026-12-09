package com.techvisiondz.techyplayer.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/*
 * Techy Player — "Techy Blue" brand identity (v1.2.0)
 *
 * The palette is derived from the application logo: a glossy electric-blue
 * squircle with a white play/waveform glyph. There is exactly one identity —
 * light and dark appearances share the same blue accent, typography and
 * component geometry, so the app never changes personality.
 */

// ── Core brand colours ──────────────────────────────────────────────────────
val BrandBlue = Color(0xFF0A6CFF)
val BrandBlueBright = Color(0xFF3D8BFF)
val BrandSky = Color(0xFF38BDF8)
val BrandCyan = Color(0xFF22D3EE)
val BrandDeep = Color(0xFF001A4D)
val BrandInk = Color(0xFF04070E)

// ── Light appearance ────────────────────────────────────────────────────────
val TechyLightColorScheme = lightColorScheme(
    primary = Color(0xFF0A63E8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE9FF),
    onPrimaryContainer = Color(0xFF001A47),
    inversePrimary = Color(0xFF9CC4FF),
    secondary = Color(0xFF0086C9),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6F0FF),
    onSecondaryContainer = Color(0xFF001E2E),
    tertiary = Color(0xFF3F5BD9),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE1E5FF),
    onTertiaryContainer = Color(0xFF00105C),
    background = Color(0xFFF3F6FC),
    onBackground = Color(0xFF0A0F18),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0A0F18),
    surfaceVariant = Color(0xFFE7EDF7),
    onSurfaceVariant = Color(0xFF5B6678),
    surfaceTint = Color(0xFF0A6CFF),
    inverseSurface = Color(0xFF111823),
    inverseOnSurface = Color(0xFFF6F8FC),
    error = Color(0xFFD7263D),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF410007),
    outline = Color(0xFFC9D3E3),
    outlineVariant = Color(0xFFE2E8F2),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE9EEF7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFE),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF1F4FB),
    surfaceContainerHighest = Color(0xFFEAEFF8)
)

// ── Dark appearance ─────────────────────────────────────────────────────────
val TechyDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4A93FF),
    onPrimary = Color(0xFF00143D),
    primaryContainer = Color(0xFF0B3E96),
    onPrimaryContainer = Color(0xFFDCE9FF),
    inversePrimary = Color(0xFF0A63E8),
    secondary = Color(0xFF4BC7F2),
    onSecondary = Color(0xFF00131C),
    secondaryContainer = Color(0xFF0C3A4D),
    onSecondaryContainer = Color(0xFFC8EEFF),
    tertiary = Color(0xFF9DB2FF),
    onTertiary = Color(0xFF00174D),
    tertiaryContainer = Color(0xFF2A3D8F),
    onTertiaryContainer = Color(0xFFE0E5FF),
    background = Color(0xFF05080F),
    onBackground = Color(0xFFF1F5FB),
    surface = Color(0xFF0B0F18),
    onSurface = Color(0xFFF1F5FB),
    surfaceVariant = Color(0xFF161D2A),
    onSurfaceVariant = Color(0xFF9AA6BA),
    surfaceTint = Color(0xFF4A93FF),
    inverseSurface = Color(0xFFF1F5FB),
    inverseOnSurface = Color(0xFF0B0F18),
    error = Color(0xFFFF6B7A),
    onError = Color(0xFF3A0009),
    errorContainer = Color(0xFF5C1220),
    onErrorContainer = Color(0xFFFFDAD9),
    outline = Color(0xFF2C3648),
    outlineVariant = Color(0xFF1B2331),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF1B2433),
    surfaceDim = Color(0xFF070A11),
    surfaceContainerLowest = Color(0xFF060910),
    surfaceContainerLow = Color(0xFF0A0E17),
    surfaceContainer = Color(0xFF0F141F),
    surfaceContainerHigh = Color(0xFF141A26),
    surfaceContainerHighest = Color(0xFF1A2130)
)

/**
 * Ambient artwork backdrop used by the player surfaces. It is intentionally
 * built from brand blues so the interface still reads as Techy Player when a
 * track has no artwork.
 */
val BrandBackdropLight = Brush.linearGradient(
    colors = listOf(
        Color(0xFFE8F1FF),
        Color(0xFFF3F6FC),
        Color(0xFFD9F0FF)
    )
)

val BrandBackdropDark = Brush.linearGradient(
    colors = listOf(
        Color(0xFF071A3D),
        Color(0xFF05080F),
        Color(0xFF07253A)
    )
)
