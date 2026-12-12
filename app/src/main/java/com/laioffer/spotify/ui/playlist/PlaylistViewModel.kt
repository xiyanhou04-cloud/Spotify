package com.laioffer.spotify.ui.playlist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.datamodel.Song
import com.laioffer.spotify.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(private val repository: PlaylistRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PlaylistUiState())
    val uiState = _uiState.asStateFlow()
    private var fetchJob: Job? = null

    fun fetchPlaylist(album: Album) {
        val state = _uiState.value
        if (state.album?.id == album.id && !state.hasError) return

        fetchJob?.cancel()
        _uiState.value = PlaylistUiState(album = album, isLoading = true)
        fetchJob = viewModelScope.launch {
            try {
                val playlist = repository.getPlaylist(album.id)
                _uiState.value = _uiState.value.copy(playlist = playlist.songs, isLoading = false)
                Log.d("PlaylistViewModel", "Loaded playlist ${playlist.albumId}: ${playlist.songs.size} tracks")
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, hasError = true)
                Log.e("PlaylistViewModel", "Failed to load playlist ${album.id}", exception)
            }
        }
    }
}

data class PlaylistUiState(
    val album: Album? = null,
    val isFavorite: Boolean = false,
    val playlist: List<Song> = emptyList(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false
)
