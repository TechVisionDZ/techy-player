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
