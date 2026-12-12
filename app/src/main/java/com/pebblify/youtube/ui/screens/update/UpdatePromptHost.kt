package com.pebblify.youtube.ui.screens.update

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pebblify.youtube.data.update.AppRelease
import com.pebblify.youtube.data.update.UpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class UpdatePromptViewModel
    @Inject
    constructor(
        updates: UpdateRepository,
    ) : ViewModel() {
        /** The release to offer, or null when there is nothing to install. */
        val latest: StateFlow<AppRelease?> = updates.latest
    }

/**
 * Shows the update panel over whatever is on screen, once per launch.
 *
 * "Remind me" is remembered for the session only: the update check already spaces itself out, so the
 * next launch is the natural place to ask again.
 */
@Composable
internal fun UpdatePromptHost(
    onChangelog: () -> Unit,
    onInstall: () -> Unit,
) {
    val viewModel: UpdatePromptViewModel = hiltViewModel()
    val release by viewModel.latest.collectAsStateWithLifecycle()
    var reminded by rememberSaveable { mutableStateOf(false) }

    val offer = release?.takeIf { !reminded }
    if (offer != null) {
        UpdatePromptSheet(
            release = offer,
            onChangelog = {
                reminded = true
                onChangelog()
            },
            onInstall = {
                reminded = true
                onInstall()
            },
            onRemind = { reminded = true },
        )
    }
}
