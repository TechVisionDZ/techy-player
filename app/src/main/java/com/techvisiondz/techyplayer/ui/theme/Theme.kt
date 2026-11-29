package com.techvisiondz.techyplayer.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.techvisiondz.techyplayer.data.ThemeMode

/**
 * A consistent corner-radius system used across cards, artwork, sheets and
 * controls. The scale progresses predictably for a cohesive premium look.
 */
private val TechyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small      = RoundedCornerShape(10.dp),
    medium     = RoundedCornerShape(14.dp),
    large      = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TechyPlayerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()

    // Determine whether this is a dark-background theme
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM  -> systemDark
        ThemeMode.LIGHT, ThemeMode.SUNSET -> false
        ThemeMode.DARK, ThemeMode.AMOLED, ThemeMode.OCEAN -> true
        ThemeMode.DYNAMIC -> systemDark
    }

    val context = LocalContext.current
    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when {
        themeMode == ThemeMode.DYNAMIC && supportsDynamicColor && systemDark ->
            dynamicDarkColorScheme(context)
        themeMode == ThemeMode.DYNAMIC && supportsDynamicColor ->
            dynamicLightColorScheme(context)
        themeMode == ThemeMode.AMOLED  -> TechyAmoledColorScheme
        themeMode == ThemeMode.OCEAN   -> TechyOceanColorScheme
        themeMode == ThemeMode.SUNSET  -> TechySunsetColorScheme
        darkTheme                      -> TechyDarkColorScheme
        else                           -> TechyLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars     = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = TechyTypography,
        shapes      = TechyShapes,
        content     = content
    )
}
