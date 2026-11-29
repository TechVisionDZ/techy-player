package com.techvisiondz.techyplayer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Premium surface card for Techy Player.
 *
 * Uses selective elevation, a hairline top-highlight, and optional subtle
 * border to create depth without heavy glassmorphism. Applied only to
 * components that genuinely float above the background (mini-player, theme
 * preview cards, etc.). Regular list items use plain Surface instead.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
    elevation: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    // A very subtle vertical shimmer — bright at top-edge, transparent below.
    // This replaces heavy glassmorphism while still conveying lift.
    val isDark = MaterialTheme.colorScheme.background.red < 0.4f
    val shimmer = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
        )
    }

    Surface(
        modifier        = modifier,
        shape           = shape,
        color           = containerColor,
        tonalElevation  = elevation,
        shadowElevation = elevation
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .background(shimmer)
                .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        ) {
            content()
        }
    }
}
