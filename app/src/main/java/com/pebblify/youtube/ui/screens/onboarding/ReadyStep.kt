package com.pebblify.youtube.ui.screens.onboarding

import com.pebblify.youtube.ui.pebble.PebblifyIcons

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.pebble
import com.pebblify.youtube.ui.screens.settings.about.TelegramChannelCard
import com.pebblify.youtube.ui.screens.settings.about.TELEGRAM_CHANNEL_URL
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.R
import com.pebblify.youtube.ui.components.shared.PebbleMorphingPortrait

private val PortraitSize = 56.dp
private val ChipSpacing = 8.dp
private const val PORTRAIT_DELAY = 2

/** Where subscribed channels land around the hero, in the order they were added. */
private val PortraitOrbit =
    listOf(
        DpOffset((-114).dp, (-78).dp),
        DpOffset(116.dp, (-92).dp),
        DpOffset((-120).dp, 70.dp),
        DpOffset(120.dp, 58.dp),
        DpOffset(0.dp, (-124).dp),
    )

@Composable
internal fun ReadyStep(
    state: OnboardingUiState,
    artistCount: Int,
    hero: HeroSlot,
    onEdit: (OnboardingStep) -> Unit,
    contentPadding: PaddingValues,
) {
    BookendLayout(
        contentPadding = contentPadding,
        stage = {
            hero(HeroReady)
            state.subscribed.take(PortraitOrbit.size).forEachIndexed { index, channel ->
                val offset = PortraitOrbit[index]
                PebbleMorphingPortrait(
                    imageUrl = channel.thumbnailUrl,
                    fallback = channel.name,
                    diameter = PortraitSize,
                    accent = MaterialTheme.colorScheme.secondaryContainer,
                    onAccent = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.offset(offset.x, offset.y),
                    delayIndex = index + PORTRAIT_DELAY,
                )
            }
        },
    ) {
        Text(
            text = stringResource(R.string.onboarding_ready_title),
            style = MaterialTheme.typography.displaySmallEmphasized,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.onboarding_ready_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(ChipSpacing)) {
            SummaryChip(
                text = pluralStringResource(R.plurals.onboarding_ready_interests, state.topics.size, state.topics.size),
                icon = Icons.Filled.Interests,
            ) { onEdit(OnboardingStep.INTERESTS) }
            SummaryChip(
                text = pluralStringResource(R.plurals.onboarding_ready_channels, state.subscribed.size, state.subscribed.size),
                icon = PebblifyIcons.Podcast,
            ) { onEdit(OnboardingStep.CHANNELS) }
            if (artistCount > 0) {
                SummaryChip(
                    text = pluralStringResource(R.plurals.onboarding_ready_artists, artistCount, artistCount),
                    icon = PebblifyIcons.Library,
                ) { onEdit(OnboardingStep.ARTISTS) }
            }
            if (state.importedSources.isNotEmpty()) {
                SummaryChip(
                    text = pluralStringResource(R.plurals.onboarding_ready_imports, state.importedSources.size, state.importedSources.size),
                    icon = Icons.Filled.MoveToInbox,
                ) { onEdit(OnboardingStep.IMPORT) }
            }
        }

        // Who made it, and how to reach them. The last thing on the last step, where someone who has
        // just finished setting up is most likely to read it.
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.onboarding_made_by),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        DeveloperCard()
        Spacer(Modifier.height(8.dp))
        val uri = LocalUriHandler.current
        TelegramChannelCard(onJoin = { runCatching { uri.openUri(TELEGRAM_CHANNEL_URL) } })
    }
}

/** The developer: portrait, name, and what they did. */
@Composable
private fun DeveloperCard() {
    val pal = pebble
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(PebbleDim.card))
                .background(pal.card)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.dev_avatar),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(CircleShape),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.about_creator_name),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = pal.ink,
            )
            Text(
                text = stringResource(R.string.settings_creator_role),
                style = MaterialTheme.typography.bodySmall,
                color = pal.muted,
            )
        }
    }
}

@Composable
private fun SummaryChip(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    SuggestionChip(
        onClick = onClick,
        label = { Text(text) },
        icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(SuggestionChipDefaults.IconSize)) },
        colors =
            SuggestionChipDefaults.suggestionChipColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
        border = null,
    )
}
