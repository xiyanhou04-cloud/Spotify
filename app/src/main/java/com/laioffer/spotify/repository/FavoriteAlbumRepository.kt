package com.laioffer.spotify.repository

import com.laioffer.spotify.database.DatabaseDao
import com.laioffer.spotify.datamodel.Album
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class FavoriteAlbumRepository @Inject constructor(private val databaseDao: DatabaseDao) {
    fun isFavoriteAlbum(id: Int) = databaseDao.isFavoriteAlbum(id).distinctUntilChanged()

    suspend fun favoriteAlbum(album: Album) = databaseDao.favoriteAlbum(album)

    suspend fun unFavoriteAlbum(album: Album) = databaseDao.unFavoriteAlbum(album)
}
