package com.techvisiondz.techyplayer.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Techy Player — Premium Modern Violet Palette
 *
 * Design direction: Premium, modern, music-first aesthetic.
 * - Primary accent: Soft Violet (#8B5CF6 / #A78BFA)
 * - Secondary accent: Electric Blue (#60A5FA)
 * - Dark backgrounds: Deep near-black with subtle violet tint
 * - Surfaces: Elevated dark surfaces with tonal layering
 * - Light theme: Crisp, airy white/gray with violet accents
 */

// ── Violet family ───────────────────────────────────────────────────────────
private val Violet30  = Color(0xFF5B21B6)
private val Violet40  = Color(0xFF7C3AED)
private val Violet50  = Color(0xFF8B5CF6)
private val Violet60  = Color(0xFF9B72F7)
private val Violet80  = Color(0xFFA78BFA)
private val Violet90  = Color(0xFFDDD6FE)
private val Violet95  = Color(0xFFEDE9FE)
private val VioletContainer = Color(0xFF4C1D95)
private val VioletContainerDark = Color(0xFF3B1278)

// ── Electric Blue accent ─────────────────────────────────────────────────────
private val Blue40   = Color(0xFF2563EB)
private val Blue60   = Color(0xFF3B82F6)
private val Blue80   = Color(0xFF60A5FA)
private val Blue90   = Color(0xFFBFDBFE)
private val BlueContainer = Color(0xFF1E3A8A)

// ── Near-black dark backgrounds (violet-tinted) ───────────────────────────────
private val Dark0  = Color(0xFF000000)
private val Dark3  = Color(0xFF08080F)   // deepest background
private val Dark6  = Color(0xFF0D0D16)   // primary background
private val Dark10 = Color(0xFF12121E)   // surface
private val Dark14 = Color(0xFF161624)   // surfaceContainerLow
private val Dark18 = Color(0xFF1A1A2C)   // surfaceContainer
private val Dark24 = Color(0xFF20203A)   // surfaceContainerHigh
private val Dark30 = Color(0xFF282848)   // surfaceContainerHighest / surfaceBright

// ── Light theme surfaces ───────────────────────────────────────────────────
private val LightBg       = Color(0xFFF8F7FF)
private val LightSurface  = Color(0xFFFFFFFF)
private val LightVariant  = Color(0xFFF0EDFF)
private val LightContainer= Color(0xFFE8E0FF)

// ── Semantic ──────────────────────────────────────────────────────────────
private val ErrorDark  = Color(0xFFF87171)
private val ErrorLight = Color(0xFFDC2626)
private val Amber      = Color(0xFFF59E0B)

// ─────────────────────────────────────────────────────────────────────────────
//  DARK THEME  (Primary theme — Violet Modern Dark)
// ─────────────────────────────────────────────────────────────────────────────
val TechyDarkColorScheme = darkColorScheme(
    primary                = Violet80,
    onPrimary              = Color(0xFF1A0066),
    primaryContainer       = VioletContainer,
    onPrimaryContainer     = Violet90,
    inversePrimary         = Violet40,
    secondary              = Blue80,
    onSecondary            = Color(0xFF001E6E),
    secondaryContainer     = BlueContainer,
    onSecondaryContainer   = Blue90,
    tertiary               = Amber,
    onTertiary             = Color(0xFF3B1A00),
    tertiaryContainer      = Color(0xFF78350F),
    onTertiaryContainer    = Color(0xFFFEF3C7),
    background             = Dark6,
    onBackground           = Color(0xFFF1EDFF),
    surface                = Dark10,
    onSurface              = Color(0xFFECE8FF),
    surfaceVariant         = Dark14,
    onSurfaceVariant       = Color(0xFFA5A3B8),
    surfaceTint            = Violet80,
    inverseSurface         = Color(0xFFF1EDFF),
    inverseOnSurface       = Dark6,
    error                  = ErrorDark,
    onError                = Color(0xFF450A0A),
    errorContainer         = Color(0xFF7F1D1D),
    onErrorContainer       = Color(0xFFFEE2E2),
    outline                = Color(0xFF3D3B52),
    outlineVariant         = Color(0xFF2A2840),
    scrim                  = Dark0,
    surfaceBright          = Dark30,
    surfaceDim             = Dark3,
    surfaceContainerLowest = Dark3,
    surfaceContainerLow    = Dark14,
    surfaceContainer       = Dark18,
    surfaceContainerHigh   = Dark24,
    surfaceContainerHighest= Dark30
)

// ─────────────────────────────────────────────────────────────────────────────
//  LIGHT THEME
// ─────────────────────────────────────────────────────────────────────────────
val TechyLightColorScheme = lightColorScheme(
    primary                = Violet40,
    onPrimary              = Color.White,
    primaryContainer       = LightContainer,
    onPrimaryContainer     = Violet30,
    inversePrimary         = Violet80,
    secondary              = Blue40,
    onSecondary            = Color.White,
    secondaryContainer     = Blue90,
    onSecondaryContainer   = Color(0xFF1E3A8A),
    tertiary               = Color(0xFFD97706),
    onTertiary             = Color.White,
    tertiaryContainer      = Color(0xFFFEF3C7),
    onTertiaryContainer    = Color(0xFF78350F),
    background             = LightBg,
    onBackground           = Color(0xFF16113A),
    surface                = LightSurface,
    onSurface              = Color(0xFF16113A),
    surfaceVariant         = LightVariant,
    onSurfaceVariant       = Color(0xFF5A5680),
    surfaceTint            = Violet40,
    inverseSurface         = Color(0xFF16113A),
    inverseOnSurface       = LightBg,
    error                  = ErrorLight,
    onError                = Color.White,
    errorContainer         = Color(0xFFFEE2E2),
    onErrorContainer       = Color(0xFF7F1D1D),
    outline                = Color(0xFFB9B6D0),
    outlineVariant         = Color(0xFFE4E0F7),
    scrim                  = Dark0,
    surfaceBright          = LightSurface,
    surfaceDim             = Color(0xFFE8E5FF),
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow    = Color(0xFFF4F1FF),
    surfaceContainer       = LightVariant,
    surfaceContainerHigh   = LightContainer,
    surfaceContainerHighest= Color(0xFFE0DAFF)
)

// ─────────────────────────────────────────────────────────────────────────────
//  AMOLED BLACK — Pure OLED black with violet accents
// ─────────────────────────────────────────────────────────────────────────────
val TechyAmoledColorScheme = darkColorScheme(
    primary                = Violet80,
    onPrimary              = Dark0,
    primaryContainer       = VioletContainerDark,
    onPrimaryContainer     = Violet90,
    inversePrimary         = Violet40,
    secondary              = Blue80,
    onSecondary            = Dark0,
    secondaryContainer     = BlueContainer,
    onSecondaryContainer   = Blue90,
    tertiary               = Amber,
    onTertiary             = Dark0,
    tertiaryContainer      = Color(0xFF78350F),
    onTertiaryContainer    = Color(0xFFFEF3C7),
    background             = Dark0,
    onBackground           = Color(0xFFEDE9FE),
    surface                = Dark0,
    onSurface              = Color(0xFFEDE9FE),
    surfaceVariant         = Color(0xFF0E0E18),
    onSurfaceVariant       = Color(0xFFA5A3B8),
    surfaceTint            = Violet80,
    inverseSurface         = Color(0xFFEDE9FE),
    inverseOnSurface       = Dark0,
    error                  = ErrorDark,
    onError                = Color(0xFF450A0A),
    errorContainer         = Color(0xFF7F1D1D),
    onErrorContainer       = Color(0xFFFEE2E2),
    outline                = Color(0xFF2D2B44),
    outlineVariant         = Color(0xFF1C1A30),
    scrim                  = Dark0,
    surfaceBright          = Color(0xFF18182A),
    surfaceDim             = Dark0,
    surfaceContainerLowest = Dark0,
    surfaceContainerLow    = Color(0xFF0A0A14),
    surfaceContainer       = Color(0xFF0E0E18),
    surfaceContainerHigh   = Color(0xFF141424),
    surfaceContainerHighest= Color(0xFF1A1A2E)
)

// ─────────────────────────────────────────────────────────────────────────────
//  OCEAN — Deep teal + electric cyan
// ─────────────────────────────────────────────────────────────────────────────
val TechyOceanColorScheme = darkColorScheme(
    primary                = Color(0xFF22D3EE),
    onPrimary              = Color(0xFF002A36),
    primaryContainer       = Color(0xFF0E4A5E),
    onPrimaryContainer     = Color(0xFFA5F3FC),
    inversePrimary         = Color(0xFF0891B2),
    secondary              = Violet80,
    onSecondary            = Color(0xFF1A0066),
    secondaryContainer     = VioletContainer,
    onSecondaryContainer   = Violet90,
    tertiary               = Amber,
    onTertiary             = Color(0xFF3B1A00),
    tertiaryContainer      = Color(0xFF78350F),
    onTertiaryContainer    = Color(0xFFFEF3C7),
    background             = Color(0xFF020C18),
    onBackground           = Color(0xFFE0F4FF),
    surface                = Color(0xFF081525),
    onSurface              = Color(0xFFD6EFFF),
    surfaceVariant         = Color(0xFF0C1E32),
    onSurfaceVariant       = Color(0xFF90B4C8),
    surfaceTint            = Color(0xFF22D3EE),
    inverseSurface         = Color(0xFFE0F4FF),
    inverseOnSurface       = Color(0xFF020C18),
    error                  = ErrorDark,
    onError                = Color(0xFF450A0A),
    errorContainer         = Color(0xFF7F1D1D),
    onErrorContainer       = Color(0xFFFEE2E2),
    outline                = Color(0xFF1E3A50),
    outlineVariant         = Color(0xFF142030),
    scrim                  = Dark0,
    surfaceBright          = Color(0xFF142840),
    surfaceDim             = Color(0xFF020C18),
    surfaceContainerLowest = Color(0xFF010810),
    surfaceContainerLow    = Color(0xFF0C1E32),
    surfaceContainer       = Color(0xFF081525),
    surfaceContainerHigh   = Color(0xFF0E2038),
    surfaceContainerHighest= Color(0xFF142840)
)

// ─────────────────────────────────────────────────────────────────────────────
//  SUNSET — Warm amber + rose with clean white surfaces
// ─────────────────────────────────────────────────────────────────────────────
val TechySunsetColorScheme = lightColorScheme(
    primary                = Color(0xFFB45309),
    onPrimary              = Color.White,
    primaryContainer       = Color(0xFFFFEDD5),
    onPrimaryContainer     = Color(0xFF7C2D12),
    inversePrimary         = Color(0xFFFBBF24),
    secondary              = Color(0xFFE11D48),
    onSecondary            = Color.White,
    secondaryContainer     = Color(0xFFFFE4E6),
    onSecondaryContainer   = Color(0xFF9F1239),
    tertiary               = Violet40,
    onTertiary             = Color.White,
    tertiaryContainer      = Violet95,
    onTertiaryContainer    = Violet30,
    background             = Color(0xFFFFFBF6),
    onBackground           = Color(0xFF27160A),
    surface                = Color(0xFFFFFFFF),
    onSurface              = Color(0xFF27160A),
    surfaceVariant         = Color(0xFFFCF0E8),
    onSurfaceVariant       = Color(0xFF7A5742),
    surfaceTint            = Color(0xFFB45309),
    inverseSurface         = Color(0xFF27160A),
    inverseOnSurface       = Color(0xFFFFFBF6),
    error                  = ErrorLight,
    onError                = Color.White,
    errorContainer         = Color(0xFFFEE2E2),
    onErrorContainer       = Color(0xFF7F1D1D),
    outline                = Color(0xFFD4B9A6),
    outlineVariant         = Color(0xFFF5E6DC),
    scrim                  = Dark0,
    surfaceBright          = LightSurface,
    surfaceDim             = Color(0xFFF0E0D0),
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow    = Color(0xFFFFFAF7),
    surfaceContainer       = Color(0xFFF8EDE4),
    surfaceContainerHigh   = Color(0xFFF0E5DA),
    surfaceContainerHighest= Color(0xFFE8D8CC)
)

// ─────────────────────────────────────────────────────────────────────────────
//  Semantic accent color exposed for reuse across the app
// ─────────────────────────────────────────────────────────────────────────────
/** Violet that always contrasts nicely on dark AND light theme surfaces. */
val AccentViolet = Violet80
val AccentVioletLight = Violet50
val AccentBlue = Blue80
