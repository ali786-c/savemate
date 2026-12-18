package com.devwithguru.allinonevidedownloder.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class VideoRepository(private val appDao: AppDao) {
    val allHistory: Flow<List<HistoryItem>> = appDao.getAllHistory()
    val allDownloads: Flow<List<DownloadedVideo>> = appDao.getAllDownloads()
    val failedDownloads: Flow<List<DownloadedVideo>> = appDao.getFailedDownloads()
    val activeDownloads: Flow<List<DownloadedVideo>> = appDao.getActiveDownloads()

    suspend fun insertHistory(item: HistoryItem) {
        withContext(Dispatchers.IO) { appDao.insertHistory(item) }
    }

    suspend fun clearHistory() {
        withContext(Dispatchers.IO) { appDao.clearHistory() }
    }

    suspend fun insertDownload(video: DownloadedVideo) {
        withContext(Dispatchers.IO) { appDao.insertDownload(video) }
    }

    suspend fun clearDownloads() {
        withContext(Dispatchers.IO) { appDao.clearDownloads() }
    }

    suspend fun deleteDownloadById(id: Int) {
        withContext(Dispatchers.IO) { appDao.deleteDownloadById(id) }
    }

    suspend fun updateDownloadStatus(downloadId: Long, status: String) {
        withContext(Dispatchers.IO) { appDao.updateDownloadStatus(downloadId, status) }
    }

    suspend fun updateDownloadComplete(downloadId: Long, status: String, fileSize: String, filePath: String) {
        withContext(Dispatchers.IO) { appDao.updateDownloadComplete(downloadId, status, fileSize, filePath) }
    }

    suspend fun getDownloadById(downloadId: Long): DownloadedVideo? =
        withContext(Dispatchers.IO) { appDao.getDownloadById(downloadId) }
}
