package com.techvisiondz.techyplayer.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Techy Player brand palette.
 *
 * The palette intentionally avoids relying on dynamic color so the app keeps a
 * recognisable identity across devices. Indigo is the primary action color,
 * teal is used for supporting accents, and amber is reserved for favourites.
 */

private val Indigo10 = Color(0xFF17143A)
private val Indigo20 = Color(0xFF241F5E)
private val Indigo30 = Color(0xFF3730A3)
private val Indigo40 = Color(0xFF4F46E5)
private val Indigo80 = Color(0xFFA5B4FC)
private val Indigo90 = Color(0xFFE0E7FF)

private val Teal10 = Color(0xFF042F2E)
private val Teal20 = Color(0xFF0B4A47)
private val Teal30 = Color(0xFF115E59)
private val Teal40 = Color(0xFF0F766E)
private val Teal80 = Color(0xFF5EEAD4)
private val Teal90 = Color(0xFFCCFBF1)

private val Amber20 = Color(0xFF451A03)
private val Amber30 = Color(0xFF78350F)
private val Amber40 = Color(0xFFB45309)
private val Amber80 = Color(0xFFFCD34D)
private val Amber90 = Color(0xFFFEF3C7)

private val Neutral0 = Color(0xFF000000)
private val Neutral6 = Color(0xFF0B0B10)
private val Neutral10 = Color(0xFF111114)
private val Neutral12 = Color(0xFF15151B)
private val Neutral17 = Color(0xFF1B1B23)
private val Neutral20 = Color(0xFF22222B)
private val Neutral24 = Color(0xFF2A2833)
private val Neutral30 = Color(0xFF383641)
private val Neutral50 = Color(0xFF78767F)
private val Neutral70 = Color(0xFFC9C6D0)
private val Neutral80 = Color(0xFFCAC5D4)
private val Neutral90 = Color(0xFFE7E5EE)
private val Neutral95 = Color(0xFFF1EFF7)
private val Neutral97 = Color(0xFFF7F7FB)
private val PureWhite = Color(0xFFFFFFFF)

val TechyLightColorScheme = lightColorScheme(
    primary = Indigo40,
    onPrimary = PureWhite,
    primaryContainer = Indigo90,
    onPrimaryContainer = Indigo10,
    inversePrimary = Indigo80,
    secondary = Teal40,
    onSecondary = PureWhite,
    secondaryContainer = Teal90,
    onSecondaryContainer = Teal10,
    tertiary = Amber40,
    onTertiary = PureWhite,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Amber20,
    background = Neutral97,
    onBackground = Neutral10,
    surface = PureWhite,
    onSurface = Neutral10,
    surfaceVariant = Color(0xFFE9E7F0),
    onSurfaceVariant = Color(0xFF47454F),
    surfaceTint = Indigo40,
    inverseSurface = Neutral20,
    inverseOnSurface = Neutral95,
    error = Color(0xFFB3261E),
    onError = PureWhite,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Neutral50,
    outlineVariant = Neutral70,
    scrim = Neutral0,
    surfaceBright = PureWhite,
    surfaceDim = Color(0xFFDEDBE5),
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Color(0xFFFBFAFE),
    surfaceContainer = Neutral95,
    surfaceContainerHigh = Color(0xFFEBE9F1),
    surfaceContainerHighest = Color(0xFFE4E2EA)
)

val TechyDarkColorScheme = darkColorScheme(
    primary = Indigo80,
    onPrimary = Indigo10,
    primaryContainer = Indigo30,
    onPrimaryContainer = Indigo90,
    inversePrimary = Indigo40,
    secondary = Teal80,
    onSecondary = Teal10,
    secondaryContainer = Teal30,
    onSecondaryContainer = Teal90,
    tertiary = Amber80,
    onTertiary = Amber20,
    tertiaryContainer = Amber30,
    onTertiaryContainer = Amber90,
    background = Neutral6,
    onBackground = Neutral90,
    surface = Neutral12,
    onSurface = Neutral90,
    surfaceVariant = Neutral24,
    onSurfaceVariant = Neutral80,
    surfaceTint = Indigo80,
    inverseSurface = Neutral90,
    inverseOnSurface = Neutral17,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF948F9F),
    outlineVariant = Color(0xFF474450),
    scrim = Neutral0,
    surfaceBright = Neutral20,
    surfaceDim = Neutral6,
    surfaceContainerLowest = Color(0xFF0D0D12),
    surfaceContainerLow = Neutral10,
    surfaceContainer = Neutral17,
    surfaceContainerHigh = Neutral20,
    surfaceContainerHighest = Neutral24
)

/** Pure-black theme for OLED displays. */
val TechyAmoledColorScheme = darkColorScheme(
    primary = Indigo80,
    onPrimary = Indigo10,
    primaryContainer = Indigo30,
    onPrimaryContainer = Indigo90,
    inversePrimary = Indigo40,
    secondary = Teal80,
    onSecondary = Teal10,
    secondaryContainer = Teal30,
    onSecondaryContainer = Teal90,
    tertiary = Amber80,
    onTertiary = Amber20,
    tertiaryContainer = Amber30,
    onTertiaryContainer = Amber90,
    background = Neutral0,
    onBackground = Neutral90,
    surface = Neutral0,
    onSurface = Neutral90,
    surfaceVariant = Neutral12,
    onSurfaceVariant = Neutral80,
    surfaceTint = Indigo80,
    inverseSurface = Neutral90,
    inverseOnSurface = Neutral10,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF8D8996),
    outlineVariant = Color(0xFF383641),
    scrim = Neutral0,
    surfaceBright = Neutral10,
    surfaceDim = Neutral0,
    surfaceContainerLowest = Neutral0,
    surfaceContainerLow = Color(0xFF050507),
    surfaceContainer = Neutral6,
    surfaceContainerHigh = Neutral10,
    surfaceContainerHighest = Neutral12
)

/** Deep teal theme with the same indigo/amber accents as the brand palette. */
val TechyOceanColorScheme = darkColorScheme(
    primary = Teal80,
    onPrimary = Teal10,
    primaryContainer = Teal30,
    onPrimaryContainer = Teal90,
    inversePrimary = Teal40,
    secondary = Indigo80,
    onSecondary = Indigo10,
    secondaryContainer = Indigo30,
    onSecondaryContainer = Indigo90,
    tertiary = Amber80,
    onTertiary = Amber20,
    tertiaryContainer = Amber30,
    onTertiaryContainer = Amber90,
    background = Color(0xFF04120F),
    onBackground = Color(0xFFE2F3EF),
    surface = Color(0xFF071A16),
    onSurface = Color(0xFFE2F3EF),
    surfaceVariant = Color(0xFF12312B),
    onSurfaceVariant = Color(0xFFA9C9C2),
    surfaceTint = Teal80,
    inverseSurface = Color(0xFFE2F3EF),
    inverseOnSurface = Color(0xFF071A16),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF7E9E97),
    outlineVariant = Color(0xFF2A4741),
    scrim = Neutral0,
    surfaceBright = Color(0xFF12312B),
    surfaceDim = Color(0xFF04120F),
    surfaceContainerLowest = Color(0xFF020B09),
    surfaceContainerLow = Color(0xFF071A16),
    surfaceContainer = Color(0xFF0B241F),
    surfaceContainerHigh = Color(0xFF12312B),
    surfaceContainerHighest = Color(0xFF1A3D36)
)

/** Warm, low-glare light theme for daytime listening. */
val TechySunsetColorScheme = lightColorScheme(
    primary = Color(0xFF9A3E12),
    onPrimary = PureWhite,
    primaryContainer = Amber90,
    onPrimaryContainer = Amber20,
    inversePrimary = Color(0xFFF0A06A),
    secondary = Teal40,
    onSecondary = PureWhite,
    secondaryContainer = Teal90,
    onSecondaryContainer = Teal10,
    tertiary = Indigo40,
    onTertiary = PureWhite,
    tertiaryContainer = Indigo90,
    onTertiaryContainer = Indigo10,
    background = Color(0xFFFFF8F3),
    onBackground = Color(0xFF2B1A10),
    surface = Color(0xFFFFFBF8),
    onSurface = Color(0xFF2B1A10),
    surfaceVariant = Color(0xFFF3E3D7),
    onSurfaceVariant = Color(0xFF5C4638),
    surfaceTint = Color(0xFF9A3E12),
    inverseSurface = Color(0xFF3B2A1F),
    inverseOnSurface = Color(0xFFFFF1E7),
    error = Color(0xFFB3261E),
    onError = PureWhite,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF8C7464),
    outlineVariant = Color(0xFFD9C4B4),
    scrim = Neutral0,
    surfaceBright = Color(0xFFFFFBF8),
    surfaceDim = Color(0xFFEAD8C9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF4EC),
    surfaceContainer = Color(0xFFF9EADF),
    surfaceContainerHigh = Color(0xFFF3E0D2),
    surfaceContainerHighest = Color(0xFFEDD6C6)
)
