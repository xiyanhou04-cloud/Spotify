package com.laioffer.spotify.repository

import com.laioffer.spotify.datamodel.Playlist
import com.laioffer.spotify.network.NetworkApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PlaylistRepository @Inject constructor(private val networkApi: NetworkApi) {
    suspend fun getPlaylist(albumId: Int): Playlist = withContext(Dispatchers.IO) {
        val response = networkApi.getPlaylist(albumId).execute()
        if (!response.isSuccessful) throw HttpException(response)

        response.body() ?: throw IOException("Playlist $albumId response has no body")
    }
}
