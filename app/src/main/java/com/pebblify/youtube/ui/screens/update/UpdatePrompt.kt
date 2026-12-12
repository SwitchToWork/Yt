package com.pebblify.youtube.ui.screens.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pebblify.youtube.data.update.AppRelease
import com.pebblify.youtube.data.update.NoteSpan
import com.pebblify.youtube.data.update.parseReleaseNotes
import com.pebblify.youtube.ui.pebble.PebbleDim
import com.pebblify.youtube.ui.pebble.PebbleType
import com.pebblify.youtube.ui.pebble.pebble

/** The words of a note, without its styling: the sheet shows a preview, not the page. */
private fun NoteSpan.plainText(): String =
    when (this) {
        is NoteSpan.Plain -> text
        is NoteSpan.Strong -> text
        is NoteSpan.Link -> text
    }

/**
 * The panel that says an update has arrived.
 *
 * A sheet rather than a dialog: the feed stays behind it, so the interruption is one swipe away from
 * gone. Three answers, and only one of them is filled — the accent is spent on the action the reader
 * most likely wants, which is the rule the whole design follows.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UpdatePromptSheet(
    release: AppRelease,
    onChangelog: () -> Unit,
    onInstall: () -> Unit,
    onRemind: () -> Unit,
) {
    val pal = pebble
    val notes = parseReleaseNotes(release.notes)
    // Three lines is the promise of the changelog, not the changelog: enough to decide on, and the
    // rest is one tap away.
    val preview = notes.sections.flatMap { section -> section.items.take(3).map { section.title to it } }.take(3)

    ModalBottomSheet(
        onDismissRequest = onRemind,
        containerColor = pal.card,
        shape = RoundedCornerShape(topStart = PebbleDim.card, topEnd = PebbleDim.card),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "NEW VERSION",
                style = PebbleType.tab,
                color = pal.accentDeep,
                modifier =
                    Modifier
                        .background(pal.soft, RoundedCornerShape(percent = 50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
            )
            Text(
                text = "PebbleTube ${release.version}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = pal.ink,
            )
            Text(
                text = "A new build is ready to install.",
                style = MaterialTheme.typography.bodyMedium,
                color = pal.muted,
            )
            if (preview.isNotEmpty()) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(pal.panel, RoundedCornerShape(PebbleDim.tile))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("WHAT'S NEW", style = PebbleType.tab, color = pal.muted)
                    preview.forEach { (title, item) ->
                        Text(
                            text = item.spans.joinToString("") { span -> span.plainText() },
                            style = MaterialTheme.typography.bodySmall,
                            color = pal.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onChangelog,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(percent = 50),
                ) {
                    Text("What's new", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onRemind,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(percent = 50),
                ) {
                    Text("Remind me", fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(2.dp))
            Button(
                onClick = onInstall,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(percent = 50),
                colors = ButtonDefaults.buttonColors(containerColor = pal.accent, contentColor = pal.onAccent),
            ) {
                Text("Download and install", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
