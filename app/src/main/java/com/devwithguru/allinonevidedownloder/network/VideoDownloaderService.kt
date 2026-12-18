package com.devwithguru.allinonevidedownloder.network

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment

object VideoDownloaderService {
    fun downloadVideo(context: Context, videoUrl: String, title: String): Pair<String, Long> {
        try {
            // Ensure the notification channel exists
            NotificationHelper.createChannel(context)

            // Generate a unique ID
            val downloadId = System.currentTimeMillis()
            
            // Clean up title for filename
            val safeTitle = title.replace("[^a-zA-Z0-9.-]".toRegex(), "_").take(30)
            val fileName = "SaveMate_${safeTitle}_${downloadId}.mp4"

            // Start the powerful OkHttp Foreground Service
            DownloadService.startDownload(context, videoUrl, title, downloadId)

            // Show our own "Started" notification immediately
            NotificationHelper.showDownloadStartNotification(context, title, downloadId)

            return Pair(fileName, downloadId)
        } catch (e: Exception) {
            e.printStackTrace()
            return Pair("", -1L)
        }
    }
}
