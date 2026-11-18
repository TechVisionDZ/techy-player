package com.techvisiondz.techyplayer.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Techy Player - Modern Blue Liquid Glass Palette.
 *
 * Designed with a sophisticated glassmorphism aesthetic:
 * - Primary: Electric Glass Blue (#3B82F6 / #2563EB)
 * - Secondary/Accent: Deep Ocean Blue, Ice Blue, and subtle Cyan (#06B6D4, #38BDF8, #7DD3FC)
 * - Background: Deep midnight blue with elegant tonal gradients (#030712)
 * - Glass Surfaces: Translucent blue-tinted glass with realistic depth and highlights.
 */

private val Midnight0 = Color(0xFF000000)
private val Midnight3 = Color(0xFF030712)
private val Midnight6 = Color(0xFF070F22)
private val Midnight10 = Color(0xFF0B162C)
private val Midnight16 = Color(0xFF132247)
private val Midnight24 = Color(0xFF1E3365)

private val ElectricBlue40 = Color(0xFF2563EB)
private val ElectricBlue80 = Color(0xFF3B82F6)
private val ElectricBlue90 = Color(0xFF93C5FD)
private val ElectricBlueContainer = Color(0xFF1E3A8A)

private val Cyan40 = Color(0xFF0891B2)
private val Cyan80 = Color(0xFF06B6D4)
private val Cyan90 = Color(0xFF67E8F9)
private val CyanContainer = Color(0xFF083344)

private val IceBlueLightBg = Color(0xFFF0F6FF)
private val IceBlueSurface = Color(0xFFFFFFFF)
private val IceBlueVariant = Color(0xFFE2E8F0)
private val IceBlueContainer = Color(0xFFDBEAFE)

private val Amber40 = Color(0xFFD97706)
private val Amber80 = Color(0xFFF59E0B)
private val Amber90 = Color(0xFFFEF3C7)

val TechyLightColorScheme = lightColorScheme(
    primary = ElectricBlue40,
    onPrimary = Color.White,
    primaryContainer = IceBlueContainer,
    onPrimaryContainer = Color(0xFF1E40AF),
    inversePrimary = ElectricBlue80,
    secondary = Cyan40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF155E75),
    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Color(0xFF78350F),
    background = IceBlueLightBg,
    onBackground = Color(0xFF0F172A),
    surface = IceBlueSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = IceBlueVariant,
    onSurfaceVariant = Color(0xFF475569),
    surfaceTint = ElectricBlue40,
    inverseSurface = Color(0xFF1E293B),
    inverseOnSurface = Color(0xFFF8FAFC),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    scrim = Color.Black,
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFE2E8F0),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFE8F1FC),
    surfaceContainerHigh = Color(0xFFDEECFF),
    surfaceContainerHighest = Color(0xFFD3E4FF)
)

val TechyDarkColorScheme = darkColorScheme(
    primary = ElectricBlue80,
    onPrimary = Midnight3,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlue90,
    inversePrimary = ElectricBlue40,
    secondary = Cyan80,
    onSecondary = Midnight3,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = Cyan90,
    tertiary = Amber80,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Amber90,
    background = Midnight3,
    onBackground = Color(0xFFF8FAFC),
    surface = Midnight10,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Midnight16,
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceTint = ElectricBlue80,
    inverseSurface = Color(0xFFF1F5F9),
    inverseOnSurface = Color(0xFF0F172A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B),
    scrim = Color.Black,
    surfaceBright = Midnight24,
    surfaceDim = Midnight3,
    surfaceContainerLowest = Color(0xFF020617),
    surfaceContainerLow = Midnight6,
    surfaceContainer = Midnight10,
    surfaceContainerHigh = Midnight16,
    surfaceContainerHighest = Midnight24
)

/** Pure-black liquid glass theme for OLED displays. */
val TechyAmoledColorScheme = darkColorScheme(
    primary = ElectricBlue80,
    onPrimary = Midnight0,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlue90,
    inversePrimary = ElectricBlue40,
    secondary = Cyan80,
    onSecondary = Midnight0,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = Cyan90,
    tertiary = Amber80,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Amber90,
    background = Midnight0,
    onBackground = Color(0xFFF8FAFC),
    surface = Midnight0,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Midnight10,
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceTint = ElectricBlue80,
    inverseSurface = Color(0xFFF1F5F9),
    inverseOnSurface = Midnight0,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B),
    scrim = Color.Black,
    surfaceBright = Midnight10,
    surfaceDim = Midnight0,
    surfaceContainerLowest = Midnight0,
    surfaceContainerLow = Color(0xFF02040A),
    surfaceContainer = Midnight6,
    surfaceContainerHigh = Midnight10,
    surfaceContainerHighest = Midnight16
)

/** Deep ocean blue liquid glass theme. */
val TechyOceanColorScheme = darkColorScheme(
    primary = Cyan80,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF083344),
    onPrimaryContainer = Cyan90,
    inversePrimary = Cyan40,
    secondary = ElectricBlue80,
    onSecondary = Midnight3,
    secondaryContainer = ElectricBlueContainer,
    onSecondaryContainer = ElectricBlue90,
    tertiary = Amber80,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Amber90,
    background = Color(0xFF020817),
    onBackground = Color(0xFFE2E8F0),
    surface = Color(0xFF0B192C),
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceTint = Cyan80,
    inverseSurface = Color(0xFFE2E8F0),
    inverseOnSurface = Color(0xFF0B192C),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF1E293B),
    scrim = Color.Black,
    surfaceBright = Color(0xFF1E293B),
    surfaceDim = Color(0xFF020817),
    surfaceContainerLowest = Color(0xFF010409),
    surfaceContainerLow = Color(0xFF071120),
    surfaceContainer = Color(0xFF0B192C),
    surfaceContainerHigh = Color(0xFF132742),
    surfaceContainerHighest = Color(0xFF1E3A5F)
)

/** Warm sunset liquid glass theme. */
val TechySunsetColorScheme = lightColorScheme(
    primary = Color(0xFFC2410C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7C2D12),
    inversePrimary = Color(0xFFFB923C),
    secondary = ElectricBlue40,
    onSecondary = Color.White,
    secondaryContainer = IceBlueContainer,
    onSecondaryContainer = Color(0xFF1E40AF),
    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFFFFBF7),
    onBackground = Color(0xFF291811),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF291811),
    surfaceVariant = Color(0xFFFCEFE9),
    onSurfaceVariant = Color(0xFF7C5E50),
    surfaceTint = Color(0xFFC2410C),
    inverseSurface = Color(0xFF291811),
    inverseOnSurface = Color(0xFFFFFBF7),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
    outline = Color(0xFFD4B8AC),
    outlineVariant = Color(0xFFFCEFE9),
    scrim = Color.Black,
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFF5E6DC),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFAFA),
    surfaceContainer = Color(0xFFF7EBE5),
    surfaceContainerHigh = Color(0xFFEFE2DB),
    surfaceContainerHighest = Color(0xFFE8D8D0)
)
