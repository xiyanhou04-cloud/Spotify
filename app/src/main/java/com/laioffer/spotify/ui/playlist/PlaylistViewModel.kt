package com.laioffer.spotify.ui.playlist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.datamodel.Song
import com.laioffer.spotify.repository.FavoriteAlbumRepository
import com.laioffer.spotify.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val repository: PlaylistRepository,
    private val favoriteAlbumRepository: FavoriteAlbumRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlaylistUiState())
    val uiState = _uiState.asStateFlow()
    private var fetchJob: Job? = null
    private var favoriteObserver: Job? = null

    fun fetchPlaylist(album: Album) {
        val state = _uiState.value
        if (state.album?.id == album.id) {
            if (!state.hasError) return
            _uiState.value = state.copy(isLoading = true, hasError = false)
        } else {
            _uiState.value = PlaylistUiState(album = album, isLoading = true)
            observeFavorite(album.id)
        }

        fetchJob?.cancel()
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

    private fun observeFavorite(albumId: Int) {
        favoriteObserver?.cancel()
        favoriteObserver = viewModelScope.launch {
            favoriteAlbumRepository.isFavoriteAlbum(albumId)
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(isFavoriteReady = false, hasFavoriteError = true)
                    Log.e("PlaylistViewModel", "Failed to read favorite for album $albumId", exception)
                }
                .collect { isFavorite ->
                    _uiState.value = _uiState.value.copy(isFavorite = isFavorite, isFavoriteReady = true)
                }
        }
    }

    fun toggleFavorite(isFavorite: Boolean) {
        val state = _uiState.value
        val album = state.album ?: return
        if (!state.canToggleFavorite || state.isFavorite == isFavorite) return

        _uiState.value = state.copy(isSavingFavorite = true, hasFavoriteError = false)
        Log.d("PlaylistViewModel", "Tap favorite for album ${album.id}: $isFavorite")
        viewModelScope.launch {
            val saved = try {
                if (isFavorite) {
                    favoriteAlbumRepository.favoriteAlbum(album)
                } else {
                    favoriteAlbumRepository.unFavoriteAlbum(album)
                }
                Log.d("PlaylistViewModel", "Saved favorite for album ${album.id}: $isFavorite")
                true
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("PlaylistViewModel", "Failed to save favorite for album ${album.id}", exception)
                false
            }

            val latestState = _uiState.value
            if (latestState.album?.id == album.id) {
                _uiState.value = latestState.copy(
                    isFavorite = if (saved) isFavorite else latestState.isFavorite,
                    isSavingFavorite = false,
                    hasFavoriteError = !saved
                )
            }
        }
    }
}

data class PlaylistUiState(
    val album: Album? = null,
    val isFavorite: Boolean = false,
    val playlist: List<Song> = emptyList(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
    val isFavoriteReady: Boolean = false,
    val isSavingFavorite: Boolean = false,
    val hasFavoriteError: Boolean = false
) {
    val canToggleFavorite: Boolean get() = isFavoriteReady && !isSavingFavorite
}
