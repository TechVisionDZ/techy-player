package com.techvisiondz.techyplayer.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.techvisiondz.techyplayer.data.ThemeMode

/**
 * Brand tokens that are not part of the Material colour scheme but are shared by
 * every redesigned surface. Exposed through a composition local so components
 * never hardcode a colour.
 */
data class TechyBrandColors(
    val accent: Color,
    val accentSoft: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val tabBar: Color,
    val tabBarBorder: Color,
    val hairline: Color,
    val playingGlow: Color,
    val destructive: Color
)

val LocalTechyBrand = staticCompositionLocalOf {
    TechyBrandColors(
        accent = BrandBlue,
        accentSoft = BrandBlue.copy(alpha = 0.14f),
        heroStart = BrandBlue,
        heroEnd = BrandSky,
        tabBar = Color.White,
        tabBarBorder = Color.Black.copy(alpha = 0.06f),
        hairline = Color.Black.copy(alpha = 0.07f),
        playingGlow = BrandBlue.copy(alpha = 0.25f),
        destructive = Color(0xFFD7263D)
    )
}

/**
 * Corner-radius ramp for the new design language. Cards and sheets are much
 * rounder than the previous system, while small controls stay compact.
 */
private val TechyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TechyPlayerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) TechyDarkColorScheme else TechyLightColorScheme

    val brand = if (darkTheme) {
        TechyBrandColors(
            accent = Color(0xFF4A93FF),
            accentSoft = Color(0xFF4A93FF).copy(alpha = 0.20f),
            heroStart = Color(0xFF12479F),
            heroEnd = Color(0xFF0A7BA8),
            tabBar = Color(0xFF111722),
            tabBarBorder = Color.White.copy(alpha = 0.10f),
            hairline = Color.White.copy(alpha = 0.09f),
            playingGlow = Color(0xFF4A93FF).copy(alpha = 0.35f),
            destructive = Color(0xFFFF6B7A)
        )
    } else {
        TechyBrandColors(
            accent = Color(0xFF0A63E8),
            accentSoft = Color(0xFF0A6CFF).copy(alpha = 0.10f),
            heroStart = Color(0xFF0A6CFF),
            heroEnd = Color(0xFF38BDF8),
            tabBar = Color(0xFFFFFFFF),
            tabBarBorder = Color(0xFF0A0F18).copy(alpha = 0.07f),
            hairline = Color(0xFF0A0F18).copy(alpha = 0.07f),
            playingGlow = Color(0xFF0A6CFF).copy(alpha = 0.18f),
            destructive = Color(0xFFD7263D)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalTechyBrand provides brand) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TechyTypography,
            shapes = TechyShapes,
            content = content
        )
    }
}
