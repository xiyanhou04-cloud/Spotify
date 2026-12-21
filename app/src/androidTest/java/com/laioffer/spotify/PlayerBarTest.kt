package com.laioffer.spotify

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.datamodel.Song
import com.laioffer.spotify.player.PlayerBarContent
import com.laioffer.spotify.player.PlayerUiState
import com.laioffer.spotify.ui.theme.SpotifyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerBarTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val song = Song("Track", "Lyrics", "track.mp3", "1:40")
    private val loaded = PlayerUiState(album = Album.empty(), song = song)

    @Test
    fun showsControlsOnlyAfterLoadingAndKeepsThemWhenPaused() {
        val state = mutableStateOf(PlayerUiState())
        val play = context.getString(R.string.player_play)
        val pause = context.getString(R.string.player_pause)
        compose.setContent {
            SpotifyTheme {
                PlayerBarContent(
                    state = state.value,
                    togglePlay = { state.value = state.value.copy(isPlaying = !state.value.isPlaying) },
                    seekTo = {}
                )
            }
        }
        compose.onNodeWithContentDescription(play).assertDoesNotExist()
        compose.runOnIdle { state.value = loaded }
        compose.onNodeWithText(song.name).assertIsDisplayed()
        compose.onNodeWithText(song.lyric).assertIsDisplayed()
        compose.onNodeWithContentDescription(context.getString(R.string.player_progress))
            .assertIsNotEnabled()
        compose.onNodeWithContentDescription(play).performClick()
        compose.onNodeWithContentDescription(pause).performClick()
        compose.onNodeWithContentDescription(play).assertIsDisplayed()
    }

    @Test
    fun dragCommitsOneSeekInMilliseconds() {
        val seeks = mutableListOf<Long>()
        compose.setContent {
            SpotifyTheme {
                PlayerBarContent(loaded.copy(durationMs = 100_000), {}, { seeks.add(it) })
            }
        }
        compose.onNodeWithContentDescription(context.getString(R.string.player_progress))
            .performTouchInput { swipe(centerLeft, center, durationMillis = 500) }
        compose.runOnIdle {
            assertEquals(1, seeks.size)
            assertTrue("Unexpected seek: $seeks", seeks.single() in 45_000L..55_000L)
        }
    }
}
