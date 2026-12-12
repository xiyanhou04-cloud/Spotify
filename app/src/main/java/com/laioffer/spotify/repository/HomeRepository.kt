package com.laioffer.spotify.repository

import android.util.Log
import com.laioffer.spotify.datamodel.Section
import com.laioffer.spotify.network.NetworkApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class HomeRepository @Inject constructor(private val networkApi: NetworkApi) {
    suspend fun getHomeSections(): List<Section> = withContext(Dispatchers.IO) {
        val response = networkApi.getHomeFeed().execute()
        if (!response.isSuccessful) throw HttpException(response)

        val sections = response.body() ?: throw IOException("Home feed response has no body")
        Log.d("Network", "GET /feed: HTTP ${response.code()}, ${sections.size} sections")
        sections
    }
}
