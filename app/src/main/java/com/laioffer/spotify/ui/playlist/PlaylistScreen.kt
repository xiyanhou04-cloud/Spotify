package com.laioffer.spotify.ui.playlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.laioffer.spotify.R
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.datamodel.Song
import com.laioffer.spotify.player.PlayerUiState
import com.laioffer.spotify.player.PlayerViewModel
import com.laioffer.spotify.ui.AlbumArtwork

@Composable
fun PlaylistScreen(viewModel: PlaylistViewModel, playerViewModel: PlayerViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val playerUiState by playerViewModel.uiState.collectAsState()
    PlaylistScreenContent(
        uiState,
        onTapFavorite = viewModel::toggleFavorite,
        playerUiState = playerUiState,
        onTapSong = { song ->
            val album = uiState.album ?: return@PlaylistScreenContent
            playerViewModel.load(song, album)
            playerViewModel.play()
        }
    )
}

@Composable
fun PlaylistScreenContent(
    uiState: PlaylistUiState,
    onTapFavorite: (Boolean) -> Unit,
    playerUiState: PlayerUiState = PlayerUiState(),
    onTapSong: (Song) -> Unit = {}
) {
    val album = uiState.album ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PlaylistCover(album, uiState.isFavorite, uiState.canToggleFavorite, onTapFavorite)
        }
        item { PlaylistHeader(album) }
        if (uiState.hasFavoriteError) {
            item {
                Text(stringResource(R.string.favorite_error), style = MaterialTheme.typography.body2)
            }
        }
        when {
            uiState.isLoading -> item {
                Text(stringResource(R.string.screen_loading), style = MaterialTheme.typography.body2)
            }
            uiState.hasError -> item {
                Text(stringResource(R.string.playlist_load_error), style = MaterialTheme.typography.body2)
            }
            else -> items(uiState.playlist) { song ->
                PlaylistSongRow(song, playerUiState.song == song, onTapSong)
            }
        }
    }
}

@Composable
private fun PlaylistCover(
    album: Album,
    isFavorite: Boolean,
    canToggleFavorite: Boolean,
    onTapFavorite: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.fillMaxWidth(0.6f).aspectRatio(1f).align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.vinyl_background),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
                AlbumArtwork(
                    cover = album.cover,
                    modifier = Modifier.fillMaxWidth(0.6f).aspectRatio(1f).clip(CircleShape)
                )
            }
            IconButton(
                onClick = { onTapFavorite(!isFavorite) },
                enabled = canToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    painter = painterResource(
                        if (isFavorite) R.drawable.ic_favorite_24 else R.drawable.ic_unfavorite_24
                    ),
                    contentDescription = stringResource(
                        if (isFavorite) R.string.album_favorited else R.string.album_not_favorited
                    ),
                    modifier = Modifier.size(28.dp),
                    tint = if (isFavorite) Color.Green else Color.Gray
                )
            }
        }
        Text(
            text = album.description,
            color = MaterialTheme.colors.onSurface.copy(alpha = 0.68f),
            style = MaterialTheme.typography.caption
        )
    }
}

@Composable
private fun PlaylistHeader(album: Album) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(album.name, style = MaterialTheme.typography.h5, fontWeight = FontWeight.Bold)
        Text(
            text = stringResource(R.string.album_info, album.artists, album.year),
            color = MaterialTheme.colors.onSurface.copy(alpha = 0.75f),
            style = MaterialTheme.typography.body2
        )
    }
}

@Composable
private fun PlaylistSongRow(song: Song, isSelected: Boolean, onTapSong: (Song) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onTapSong(song) },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.name,
                style = MaterialTheme.typography.body2,
                color = if (isSelected) Color.Green else MaterialTheme.colors.onSurface
            )
            Text(
                text = song.lyric,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.68f),
                style = MaterialTheme.typography.caption
            )
        }
        Text(
            text = song.length,
            color = MaterialTheme.colors.onSurface.copy(alpha = 0.75f),
            style = MaterialTheme.typography.body2
        )
    }
}
