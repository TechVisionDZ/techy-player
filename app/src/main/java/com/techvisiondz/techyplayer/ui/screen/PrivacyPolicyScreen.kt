package com.techvisiondz.techyplayer.ui.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.ui.component.TechyBackground
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyInlineBar
import com.techvisiondz.techyplayer.ui.component.TechySectionHeader

private const val APPODEAL_PRIVACY_URL = "https://www.appodeal.com/privacy-policy"

private data class PrivacySection(val titleRes: Int, val bodyRes: Int)

private val sections = listOf(
    PrivacySection(R.string.privacy_data_title, R.string.privacy_data_body),
    PrivacySection(R.string.privacy_permissions_title, R.string.privacy_permissions_body),
    PrivacySection(R.string.privacy_internet_title, R.string.privacy_internet_body),
    PrivacySection(R.string.privacy_advertising_title, R.string.privacy_advertising_body),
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
    val context = LocalContext.current
    val linkColor = MaterialTheme.colorScheme.primary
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
                            val body = stringResource(section.bodyRes)
                            val annotatedBody = remember(body, linkColor, context) {
                                linkifyPrivacyBody(body, linkColor, context)
                            }
                            Text(
                                text = annotatedBody,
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

private fun linkifyPrivacyBody(
    body: String,
    linkColor: Color,
    context: Context
): AnnotatedString {
    val start = body.indexOf(APPODEAL_PRIVACY_URL)
    if (start < 0) return AnnotatedString(body)
    val end = start + APPODEAL_PRIVACY_URL.length
    return buildAnnotatedString {
        append(body)
        addLink(
            LinkAnnotation.Url(
                url = APPODEAL_PRIVACY_URL,
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = linkColor,
                        textDecoration = TextDecoration.Underline
                    )
                ),
                linkInteractionListener = {
                    openUrlSafely(context, APPODEAL_PRIVACY_URL)
                }
            ),
            start,
            end
        )
    }
}

private fun openUrlSafely(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
