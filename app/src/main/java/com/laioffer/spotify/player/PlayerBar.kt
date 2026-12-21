package com.laioffer.spotify.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Slider
import androidx.compose.material.SliderDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.laioffer.spotify.R
import com.laioffer.spotify.ui.AlbumArtwork
import com.laioffer.spotify.ui.theme.TransparentBlack

@Composable
fun PlayerBar(viewModel: PlayerViewModel) {
    val state by viewModel.uiState.collectAsState()
    AnimatedVisibility(visible = state.album != null && state.song != null) {
        PlayerBarContent(
            state = state,
            togglePlay = { if (state.isPlaying) viewModel.pause() else viewModel.play() },
            seekTo = viewModel::seekTo
        )
    }
}

@Composable
internal fun PlayerBarContent(
    state: PlayerUiState,
    togglePlay: () -> Unit,
    seekTo: (Long) -> Unit
) {
    val album = state.album ?: return
    val song = state.song ?: return
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            .clip(shape).background(TransparentBlack)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(album.cover, Modifier.size(60.dp).clip(shape))
            Column(Modifier.weight(1f)) {
                Text(
                    text = song.name,
                    style = MaterialTheme.typography.body2,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.lyric,
                    style = MaterialTheme.typography.caption,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = togglePlay) {
                Icon(
                    painter = painterResource(
                        if (state.isPlaying) R.drawable.ic_pause_24 else R.drawable.ic_play_arrow_24
                    ),
                    contentDescription = stringResource(
                        if (state.isPlaying) R.string.player_pause else R.string.player_play
                    ),
                    modifier = Modifier.size(40.dp),
                    tint = Color.White
                )
            }
        }
        key(song.src) {
            SeekBar(state.currentMs, state.durationMs, seekTo)
        }
    }
}

@Composable
private fun SeekBar(currentMs: Long, durationMs: Long, seekTo: (Long) -> Unit) {
    // During a drag, ignore the player's periodic position updates.
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    val description = stringResource(R.string.player_progress)
    Slider(
        modifier = Modifier.height(24.dp).semantics { contentDescription = description },
        enabled = durationMs > 0,
        value = dragPosition ?: currentMs.toFloat(),
        valueRange = 0f..durationMs.coerceAtLeast(1).toFloat(),
        onValueChange = { dragPosition = it },
        onValueChangeFinished = {
            dragPosition?.let { seekTo(it.toLong()) }
            dragPosition = null
        },
        colors = SliderDefaults.colors(
            thumbColor = Color.Transparent,
            activeTrackColor = Color.Green,
            inactiveTrackColor = Color.LightGray
        )
    )
}
