package com.laioffer.spotify

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.datamodel.Song
import com.laioffer.spotify.ui.playlist.PlaylistScreenContent
import com.laioffer.spotify.ui.playlist.PlaylistUiState
import com.laioffer.spotify.ui.theme.SpotifyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaylistScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun displaysSelectedAlbumWhileLoadingAndShowsTrackWhenLoaded() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val album = Album.empty().copy(
            id = 2,
            name = "Test album",
            artists = "Test artist",
            year = "2001",
            description = "Test description"
        )
        val song = Song(name = "Test track", lyric = "Test credit", src = "", length = "3:47")
        val state = mutableStateOf(PlaylistUiState(album = album, isLoading = true))
        val loadingMessage = context.getString(R.string.screen_loading)

        composeRule.setContent {
            SpotifyTheme {
                PlaylistScreenContent(state.value, onTapFavorite = {})
            }
        }

        composeRule.onNodeWithText(album.name).assertIsDisplayed()
        composeRule.onNodeWithText(album.description).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.album_info, album.artists, album.year))
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.album_not_favorited))
            .assertIsDisplayed()
        composeRule.onNodeWithText(loadingMessage).assertIsDisplayed()
        composeRule.onNodeWithText(song.name).assertDoesNotExist()

        composeRule.runOnIdle {
            state.value = state.value.copy(playlist = listOf(song), isLoading = false)
        }

        composeRule.onNodeWithText(loadingMessage).assertDoesNotExist()
        composeRule.onNodeWithText(song.name).assertIsDisplayed()
        composeRule.onNodeWithText(song.lyric).assertIsDisplayed()
        composeRule.onNodeWithText(song.length).assertIsDisplayed()
    }

    @Test
    fun heartReportsFavoriteAndUnfavorite() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val album = Album.empty().copy(id = 1, name = "Test album")
        val state = mutableStateOf(PlaylistUiState(album = album, isFavoriteReady = true))
        val taps = mutableListOf<Boolean>()
        val favorited = context.getString(R.string.album_favorited)
        val unfavorited = context.getString(R.string.album_not_favorited)

        composeRule.setContent {
            SpotifyTheme {
                PlaylistScreenContent(state.value, onTapFavorite = { target ->
                    taps.add(target)
                    state.value = state.value.copy(isFavorite = target)
                })
            }
        }

        composeRule.onNodeWithContentDescription(unfavorited).performClick()
        composeRule.onNodeWithContentDescription(favorited).assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription(unfavorited).assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(listOf(true, false), taps) }
    }
}
