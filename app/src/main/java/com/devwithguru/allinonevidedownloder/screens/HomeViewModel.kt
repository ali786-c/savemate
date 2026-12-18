package com.devwithguru.allinonevidedownloder.screens

import android.app.Application
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import com.devwithguru.allinonevidedownloder.database.AppDatabase
import com.devwithguru.allinonevidedownloder.database.DownloadedVideo
import com.devwithguru.allinonevidedownloder.database.HistoryItem
import com.devwithguru.allinonevidedownloder.database.VideoRepository
import com.devwithguru.allinonevidedownloder.network.DownloadManager
import com.devwithguru.allinonevidedownloder.network.SocialVideoModel
import com.devwithguru.allinonevidedownloder.network.VideoDownloaderService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val urlText: String = "",
    val isAnalyzing: Boolean = false,
    val showDownloadSheet: Boolean = false,
    val videoData: SocialVideoModel? = null,
    val errorMessage: String? = null
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: VideoRepository
    
    init {
        val dao = AppDatabase.getDatabase(application).appDao()
        repository = VideoRepository(dao)
    }

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun updateUrl(newUrl: String) {
        _uiState.value = _uiState.value.copy(urlText = newUrl)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun dismissDownloadSheet() {
        _uiState.value = _uiState.value.copy(showDownloadSheet = false)
    }

    fun analyzeAndDownloadUrl() {
        val currentUrl = _uiState.value.urlText
        if (currentUrl.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Please paste a video link first")
            return
        }

        _uiState.value = _uiState.value.copy(
            isAnalyzing = true,
            showDownloadSheet = true,
            errorMessage = null
        )

        viewModelScope.launch {
            try {
                val result = DownloadManager.analyzeUrl(currentUrl)
                _uiState.value = _uiState.value.copy(
                    isAnalyzing = false,
                    videoData = result
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAnalyzing = false,
                    showDownloadSheet = false,
                    errorMessage = e.message ?: "Failed to fetch video"
                )
            }
        }
    }

    fun startDownload(videoData: SocialVideoModel, selectedUrl: String) {
        val context = getApplication<Application>()
        
        val result = VideoDownloaderService.downloadVideo(context, selectedUrl.ifBlank { videoData.playUrl }, videoData.title)
        val fileName = result.first
        val downloadId = result.second
        
        // Build absolute path
        val fullPath = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SaveMate/$fileName").absolutePath
        
        // 2. Save to History Table
        viewModelScope.launch {
            repository.insertHistory(
                HistoryItem(
                    title = videoData.title,
                    sourceUrl = _uiState.value.urlText,
                    platform = "TikTok" // Hardcoded for now, can be extracted from URL analyzer
                )
            )
            
            // 3. Save to Downloads Table
            repository.insertDownload(
                DownloadedVideo(
                    title = videoData.title,
                    filePath = fullPath,
                    thumbnailUrl = videoData.coverUrl,
                    fileSize = "N/A",
                    duration = "N/A",
                    status = "DOWNLOADING",
                    downloadId = downloadId,
                    videoUrl = selectedUrl.ifBlank { videoData.playUrl }
                )
            )
        }
        
        dismissDownloadSheet()
        _uiState.value = _uiState.value.copy(urlText = "") // Clear input field
    }
}
