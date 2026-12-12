package com.laioffer.spotify

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.laioffer.spotify.database.AppDatabase
import com.laioffer.spotify.datamodel.Album
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseDaoTest {
    @Test
    fun addingAndRemovingFavoritesOnlyAffectsTheSelectedAlbum() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = database.databaseDao()
            val first = Album.empty().copy(id = 1, name = "First album")
            val second = Album.empty().copy(id = 2, name = "Second album")

            assertFalse(dao.isFavoriteAlbum(first.id).first())
            dao.favoriteAlbum(first)
            dao.favoriteAlbum(first.copy(name = "Updated first album"))
            assertTrue(dao.isFavoriteAlbum(first.id).first())
            assertFalse(dao.isFavoriteAlbum(second.id).first())

            dao.favoriteAlbum(second)
            dao.unFavoriteAlbum(first)
            assertFalse(dao.isFavoriteAlbum(first.id).first())
            assertTrue(dao.isFavoriteAlbum(second.id).first())
        } finally {
            database.close()
        }
    }
}
