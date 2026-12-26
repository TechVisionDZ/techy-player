package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.ui.component.TechyBackground
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyInlineBar
import com.techvisiondz.techyplayer.ui.component.TechySectionHeader

private data class PrivacySection(val titleRes: Int, val bodyRes: Int)

private val sections = listOf(
    PrivacySection(R.string.privacy_data_title, R.string.privacy_data_body),
    PrivacySection(R.string.privacy_permissions_title, R.string.privacy_permissions_body),
    PrivacySection(R.string.privacy_internet_title, R.string.privacy_internet_body),
    PrivacySection(R.string.privacy_lyrics_title, R.string.privacy_lyrics_body),
    PrivacySection(R.string.privacy_notifications_title, R.string.privacy_notifications_body),
    PrivacySection(R.string.privacy_widgets_title, R.string.privacy_widgets_body),
    PrivacySection(R.string.privacy_third_party_title, R.string.privacy_third_party_body),
    PrivacySection(R.string.privacy_control_title, R.string.privacy_control_body),
    PrivacySection(R.string.privacy_changes_title, R.string.privacy_changes_body),
    PrivacySection(R.string.privacy_contact_title, R.string.privacy_contact_body)
)

/** Privacy policy presented as grouped cards in the new design language. */
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    TechyBackground(accentAlpha = 0.08f) {
        Column(modifier = Modifier.fillMaxSize()) {
            TechyInlineBar(
                title = stringResource(R.string.privacy_policy_title),
                leading = {
                    TechyIconButton(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                }
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
            ) {
                item {
                    TechyGroup(modifier = Modifier.padding(top = 4.dp)) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = stringResource(R.string.privacy_policy_summary),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.privacy_effective_date),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.privacy_intro),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                sections.forEach { section ->
                    item {
                        TechySectionHeader(
                            title = stringResource(section.titleRes),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        TechyGroup {
                            Text(
                                text = stringResource(section.bodyRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(26.dp))
                    Text(
                        text = stringResource(R.string.about_copyright),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
