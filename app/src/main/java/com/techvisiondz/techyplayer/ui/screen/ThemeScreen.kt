package com.techvisiondz.techyplayer.ui.screen

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.ThemeMode

private data class ThemeOption(
    val mode: ThemeMode,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    val colors: List<Color>  // small palette preview swatches
)

private val themeOptions = listOf(
    ThemeOption(
        ThemeMode.SYSTEM,
        R.string.settings_theme_system,
        R.string.settings_theme_system_description,
        listOf(Color(0xFF8B5CF6), Color(0xFF60A5FA), Color(0xFF0D0D16), Color(0xFFF8F7FF))
    ),
    ThemeOption(
        ThemeMode.DARK,
        R.string.settings_theme_dark,
        R.string.settings_theme_dark_description,
        listOf(Color(0xFF8B5CF6), Color(0xFF60A5FA), Color(0xFF0D0D16), Color(0xFF12121E))
    ),
    ThemeOption(
        ThemeMode.LIGHT,
        R.string.settings_theme_light,
        R.string.settings_theme_light_description,
        listOf(Color(0xFF7C3AED), Color(0xFF2563EB), Color(0xFFF8F7FF), Color(0xFFFFFFFF))
    ),
    ThemeOption(
        ThemeMode.AMOLED,
        R.string.settings_theme_amoled,
        R.string.settings_theme_amoled_description,
        listOf(Color(0xFFA78BFA), Color(0xFF60A5FA), Color(0xFF000000), Color(0xFF0A0A14))
    ),
    ThemeOption(
        ThemeMode.OCEAN,
        R.string.settings_theme_ocean,
        R.string.settings_theme_ocean_description,
        listOf(Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFF020C18), Color(0xFF081525))
    ),
    ThemeOption(
        ThemeMode.SUNSET,
        R.string.settings_theme_sunset,
        R.string.settings_theme_sunset_description,
        listOf(Color(0xFFB45309), Color(0xFFE11D48), Color(0xFFFFFBF6), Color(0xFFFFFFFF))
    ),
    ThemeOption(
        ThemeMode.DYNAMIC,
        R.string.settings_theme_dynamic,
        R.string.settings_theme_dynamic_description,
        listOf(Color(0xFF6750A4), Color(0xFF7D5260), Color(0xFFFFFBFE), Color(0xFF1C1B1F))
    )
)

@Composable
fun ThemeScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // ── Top bar ──────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
            Text(
                text = stringResource(R.string.settings_themes),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_themes_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(themeOptions.size) { index ->
                val option = themeOptions[index]
                ThemeCard(
                    option = option,
                    selected = themeMode == option.mode,
                    onClick = { onThemeModeChange(option.mode) }
                )
            }
        }
    }
}

@Composable
private fun ThemeCard(
    option: ThemeOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outlineVariant

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.large
            ),
        shape = MaterialTheme.shapes.large,
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        tonalElevation = if (selected) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Palette swatch preview ────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(option.colors.getOrElse(2) { Color.DarkGray })
            ) {
                // Top bar = primary
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(option.colors.getOrElse(0) { Color.Gray })
                )
                // Two swatches in the lower half
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .background(option.colors.getOrElse(1) { Color.LightGray })
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .background(option.colors.getOrElse(3) { Color.White })
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(option.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(option.descriptionRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
