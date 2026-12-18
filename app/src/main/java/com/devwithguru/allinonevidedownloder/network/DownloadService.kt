package com.devwithguru.allinonevidedownloder.network

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import android.os.Environment

class DownloadService : Service() {

    companion object {
        const val ACTION_START_DOWNLOAD = "ACTION_START_DOWNLOAD"
        const val EXTRA_URL = "EXTRA_URL"
        const val EXTRA_TITLE = "EXTRA_TITLE"
        const val EXTRA_DOWNLOAD_ID = "EXTRA_DOWNLOAD_ID"

        data class DownloadProgressState(val progress: Int, val currentBytes: Long, val totalBytes: Long)

        // Global flow to track active download progress
        val downloadProgressFlow = MutableStateFlow<Map<Long, DownloadProgressState>>(emptyMap())
        
        fun startDownload(context: Context, url: String, title: String, downloadId: Long) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_START_DOWNLOAD
                putExtra(EXTRA_URL, url)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_DOWNLOAD_ID, downloadId)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val okHttpClient = OkHttpClient.Builder().build()
    private val activeJobs = mutableMapOf<Long, Job>()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_START_DOWNLOAD) {
            val url = intent.getStringExtra(EXTRA_URL) ?: return START_NOT_STICKY
            val title = intent.getStringExtra(EXTRA_TITLE) ?: "Video"
            val downloadId = intent.getLongExtra(EXTRA_DOWNLOAD_ID, -1L)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(1001, createNotification(title, 0), android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(1001, createNotification(title, 0))
            }
            startDownloadTask(url, title, downloadId)
        }
        return START_NOT_STICKY
    }

    private fun startDownloadTask(url: String, title: String, downloadId: Long) {
        val job = serviceScope.launch {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 13; SM-G991U) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/112.0.0.0 Mobile Safari/537.36")
                    .build()

                val response = okHttpClient.newCall(request).execute()
                if (!response.isSuccessful) throw Exception("Failed to download")

                val body = response.body ?: throw Exception("Empty body")
                val totalBytes = body.contentLength()
                val inputStream: InputStream = body.byteStream()

                val safeTitle = title.replace("[^a-zA-Z0-9.-]".toRegex(), "_").take(30)
                val fileName = "SaveMate_${safeTitle}_${System.currentTimeMillis()}.mp4"
                
                val resolver = applicationContext.contentResolver
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SaveMate")
                        put(android.provider.MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                }
                
                val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                } else {
                    val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val saveMateDir = File(dir, "SaveMate")
                    if (!saveMateDir.exists()) saveMateDir.mkdirs()
                    val file = File(saveMateDir, fileName)
                    contentValues.put(android.provider.MediaStore.MediaColumns.DATA, file.absolutePath)
                    resolver.insert(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)
                } ?: throw Exception("Failed to create MediaStore entry")
                
                val outputStream = resolver.openOutputStream(uri) ?: throw Exception("Failed to open output stream")

                val buffer = ByteArray(8 * 1024)
                var bytesCopied = 0L
                var bytes = inputStream.read(buffer)
                var lastProgress = 0

                while (bytes >= 0 && isActive) {
                    outputStream.write(buffer, 0, bytes)
                    bytesCopied += bytes

                    val progress = if (totalBytes > 0) ((bytesCopied * 100) / totalBytes).toInt() else 0
                    if (progress > lastProgress) {
                        lastProgress = progress
                        updateProgress(downloadId, progress, bytesCopied, totalBytes)
                        updateNotification(title, progress)
                    }
                    bytes = inputStream.read(buffer)
                }

                outputStream.flush()
                outputStream.close()
                inputStream.close()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(android.provider.MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                }
                
                // Update DB on Success
                val mb = totalBytes / (1024.0 * 1024.0)
                val formattedSize = if (totalBytes > 0) String.format("%.2f MB", mb) else "N/A"
                com.devwithguru.allinonevidedownloder.database.AppDatabase.getDatabase(this@DownloadService)
                    .appDao().updateDownloadComplete(downloadId, "COMPLETED", formattedSize, uri.toString())
                
                NotificationHelper.showDownloadCompleteNotification(this@DownloadService, title, downloadId)

            } catch (e: Exception) {
                e.printStackTrace()
                com.devwithguru.allinonevidedownloder.database.AppDatabase.getDatabase(this@DownloadService)
                    .appDao().updateDownloadStatus(downloadId, "FAILED")
                NotificationHelper.showDownloadFailedNotification(this@DownloadService, title, downloadId)
            } finally {
                activeJobs.remove(downloadId)
                if (activeJobs.isEmpty()) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
        activeJobs[downloadId] = job
    }

    private fun updateProgress(downloadId: Long, progress: Int, currentBytes: Long, totalBytes: Long) {
        val currentMap = downloadProgressFlow.value.toMutableMap()
        currentMap[downloadId] = DownloadProgressState(progress, currentBytes, totalBytes)
        downloadProgressFlow.value = currentMap
    }

    private fun createNotification(title: String, progress: Int): Notification {
        val channelId = "download_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Downloads", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Downloading: $title")
            .setContentText("$progress%")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setProgress(100, progress, progress == 0)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(title: String, progress: Int) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, createNotification(title, progress))
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
