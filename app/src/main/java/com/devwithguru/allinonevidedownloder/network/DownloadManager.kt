package com.devwithguru.allinonevidedownloder.network

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object DownloadManager {
    // Shared client if needed by other components, though platforms handle their own now
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // List of registered platform downloaders
    private val downloaders = listOf(
        TikTokDownloader,
        FacebookDownloader,
        InstagramDownloader,
        PinterestDownloader
    )

    /**
     * Finds the correct downloader for the given URL and fetches the video data.
     */
    suspend fun analyzeUrl(url: String): SocialVideoModel {
        val downloader = downloaders.find { it.canHandleUrl(url) }
            ?: throw IllegalArgumentException("Unsupported URL or platform not yet supported")

        return downloader.fetchVideoData(url)
    }
}
