package com.devwithguru.allinonevidedownloder.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devwithguru.allinonevidedownloder.database.AppDatabase
import com.devwithguru.allinonevidedownloder.database.DownloadedVideo
import com.devwithguru.allinonevidedownloder.database.VideoRepository
import com.devwithguru.allinonevidedownloder.network.NotificationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import android.app.DownloadManager
import android.content.Context
import android.database.Cursor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest

data class DownloadProgressInfo(
    val video: DownloadedVideo,
    val bytesDownloaded: Long,
    val totalBytes: Long,
    val progress: Float,
    val status: Int
)

class DownloadsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: VideoRepository
    
    val allDownloads: StateFlow<List<DownloadedVideo>>
    val failedDownloads: StateFlow<List<DownloadedVideo>>

    init {
        val dao = AppDatabase.getDatabase(application).appDao()
        repository = VideoRepository(dao)
        
        allDownloads = repository.allDownloads.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        failedDownloads = repository.failedDownloads.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        startProgressPolling(application)
    }

    private val _activeDownloadsWithProgress = MutableStateFlow<List<DownloadProgressInfo>>(emptyList())
    val activeDownloadsWithProgress = _activeDownloadsWithProgress.asStateFlow()

    // Track which downloadIds have already been notified to avoid duplicate notifications
    private fun startProgressPolling(context: Context) {
        viewModelScope.launch {
            repository.activeDownloads.collectLatest { activeList ->
                com.devwithguru.allinonevidedownloder.network.DownloadService.downloadProgressFlow.collect { progressMap ->
                    val progressList = mutableListOf<DownloadProgressInfo>()
                    for (video in activeList) {
                        if (video.status == "DOWNLOADING") {
                            val state = progressMap[video.downloadId]
                            if (state != null) {
                                val progress = state.progress.toFloat() / 100f
                                progressList.add(DownloadProgressInfo(video, state.currentBytes, state.totalBytes, progress, 1))
                            } else {
                                progressList.add(DownloadProgressInfo(video, 0L, 0L, 0f, 1))
                            }
                        }
                    }
                    _activeDownloadsWithProgress.value = progressList
                }
            }
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            repository.clearDownloads()
        }
    }

    fun deleteDownload(item: DownloadedVideo) {
        viewModelScope.launch {
            // Delete from database
            repository.deleteDownloadById(item.id)
            // Delete file from disk
            try {
                val file = java.io.File(item.filePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
