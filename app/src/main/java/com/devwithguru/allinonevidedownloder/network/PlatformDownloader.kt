package com.devwithguru.allinonevidedownloder.network

data class SocialVideoModel(
    val title: String,
    val coverUrl: String,
    val playUrl: String,
    val hdPlayUrl: String,
    val wmPlayUrl: String = "",
    val musicUrl: String = "",
    val size: Long = 0,
    val hdSize: Long = 0,
    val wmSize: Long = 0,
    val duration: Int = 0
)

interface PlatformDownloader {
    /**
     * Checks if this downloader can handle the given URL.
     */
    fun canHandleUrl(url: String): Boolean

    /**
     * Fetches video metadata for the given URL.
     * Throws an Exception if fetching fails.
     */
    suspend fun fetchVideoData(url: String): SocialVideoModel
}
