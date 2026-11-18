package com.techvisiondz.techyplayer.ui.screen

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import com.techvisiondz.techyplayer.ui.component.GlassCard

private data class ThemeOption(
    val mode: ThemeMode,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    val primary: Color,
    val secondary: Color,
    val background: Color
)

private val themeOptions = listOf(
    ThemeOption(
        ThemeMode.SYSTEM,
        R.string.settings_theme_system,
        R.string.settings_theme_system_description,
        Color(0xFF3B82F6),
        Color(0xFF06B6D4),
        Color(0xFF030712)
    ),
    ThemeOption(
        ThemeMode.LIGHT,
        R.string.settings_theme_light,
        R.string.settings_theme_light_description,
        Color(0xFF2563EB),
        Color(0xFF0891B2),
        Color(0xFFF0F6FF)
    ),
    ThemeOption(
        ThemeMode.DARK,
        R.string.settings_theme_dark,
        R.string.settings_theme_dark_description,
        Color(0xFF3B82F6),
        Color(0xFF06B6D4),
        Color(0xFF030712)
    ),
    ThemeOption(
        ThemeMode.AMOLED,
        R.string.settings_theme_amoled,
        R.string.settings_theme_amoled_description,
        Color(0xFF3B82F6),
        Color(0xFF06B6D4),
        Color(0xFF000000)
    ),
    ThemeOption(
        ThemeMode.OCEAN,
        R.string.settings_theme_ocean,
        R.string.settings_theme_ocean_description,
        Color(0xFF06B6D4),
        Color(0xFF3B82F6),
        Color(0xFF020817)
    ),
    ThemeOption(
        ThemeMode.SUNSET,
        R.string.settings_theme_sunset,
        R.string.settings_theme_sunset_description,
        Color(0xFFC2410C),
        Color(0xFF2563EB),
        Color(0xFFFFFBF7)
    ),
    ThemeOption(
        ThemeMode.DYNAMIC,
        R.string.settings_theme_dynamic,
        R.string.settings_theme_dynamic_description,
        Color(0xFF6750A4),
        Color(0xFF7D5260),
        Color(0xFFFFFBFE)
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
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
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_themes_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            items(themeOptions.size) { index ->
                val option = themeOptions[index]
                val selected = themeMode == option.mode
                ThemeCard(
                    option = option,
                    selected = selected,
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
    GlassCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        containerColor = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.9f)
        }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(option.background)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .background(option.primary)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .background(option.secondary)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .background(option.primary)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(option.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(option.descriptionRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            RadioButton(selected = selected, onClick = null)
        }
    }
}
