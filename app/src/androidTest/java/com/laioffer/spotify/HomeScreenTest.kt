package com.laioffer.spotify

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.laioffer.spotify.datamodel.Album
import com.laioffer.spotify.datamodel.Section
import com.laioffer.spotify.ui.home.HomeScreenContent
import com.laioffer.spotify.ui.home.HomeUiState
import com.laioffer.spotify.ui.theme.SpotifyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loadingMessageIsReplacedByAlbumSections() {
        val loadingMessage = InstrumentationRegistry.getInstrumentation()
            .targetContext.getString(R.string.screen_loading)
        val state = mutableStateOf(HomeUiState(feed = emptyList(), isLoading = true))
        val album = Album.empty().copy(id = 1, name = "Test album", artists = "Test artist")
        val section = Section(sectionTitle = "Test section", albums = listOf(album))
        var tappedAlbum: Album? = null

        composeRule.setContent {
            SpotifyTheme {
                HomeScreenContent(state.value, onTap = { tappedAlbum = it })
            }
        }

        composeRule.onNodeWithText(loadingMessage).assertIsDisplayed()
        composeRule.onNodeWithText(section.sectionTitle).assertDoesNotExist()

        composeRule.runOnIdle {
            state.value = HomeUiState(feed = listOf(section), isLoading = false)
        }

        composeRule.onNodeWithText(loadingMessage).assertDoesNotExist()
        composeRule.onNodeWithText(section.sectionTitle).assertIsDisplayed()
        composeRule.onNodeWithText(album.name).assertIsDisplayed()
        composeRule.onNodeWithText(album.artists).assertIsDisplayed()
        composeRule.onNodeWithText(album.name).performClick()
        composeRule.runOnIdle { assertEquals(album, tappedAlbum) }
    }
}
