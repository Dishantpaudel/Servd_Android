package com.example.servd.data

import com.example.servd.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Access key is injected from local.properties via BuildConfig — never hardcoded in source/VCS.
// Set it in local.properties: unsplash.access.key=YOUR_KEY
val UNSPLASH_ACCESS_KEY: String = BuildConfig.UNSPLASH_ACCESS_KEY

data class UnsplashPhoto(
    val id: String,
    val urls: UnsplashUrls,
    val alt_description: String?
)

data class UnsplashUrls(
    val raw: String,
    val full: String,
    val regular: String,   // 1080px — use this for hero
    val small: String,     // 400px — use this for cards/avatars
    val thumb: String
)

interface UnsplashService {
    @GET("photos/random")
    suspend fun randomPhoto(
        @Query("query") query: String,
        @Query("orientation") orientation: String = "landscape",
        @Query("client_id") clientId: String = UNSPLASH_ACCESS_KEY
    ): UnsplashPhoto

    @GET("photos/random")
    suspend fun randomPhotos(
        @Query("query") query: String,
        @Query("count") count: Int,
        @Query("client_id") clientId: String = UNSPLASH_ACCESS_KEY
    ): List<UnsplashPhoto>
}

object UnsplashClient {
    val service: UnsplashService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.unsplash.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UnsplashService::class.java)
    }
}
