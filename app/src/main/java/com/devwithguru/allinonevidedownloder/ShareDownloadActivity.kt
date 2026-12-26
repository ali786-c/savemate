package com.devwithguru.allinonevidedownloder

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devwithguru.allinonevidedownloder.screens.HomeViewModel
import com.devwithguru.allinonevidedownloder.screens.VideoFoundSheet
import com.devwithguru.allinonevidedownloder.ui.theme.AllinonevidedownloderTheme

/**
 * Share target activity.
 *
 * When a user shares a link to SaveMate from another app (for example
 * Instagram), only the download sheet is shown on top of that app. The full
 * SaveMate app is not opened. Closing the sheet, or starting the download,
 * finishes this activity and returns the user to the app they came from.
 * The download itself keeps running in the foreground download service.
 */
class ShareDownloadActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedUrl = extractSharedUrl(intent)
        if (sharedUrl.isEmpty()) {
            Toast.makeText(this, "No video link found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContent {
            val settingsManager = remember { SettingsManager(this) }
            val systemIsDark = isSystemInDarkTheme()
            val isDarkTheme = when (settingsManager.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM_DEFAULT -> systemIsDark
            }

            AllinonevidedownloderTheme(darkTheme = isDarkTheme) {
                val viewModel: HomeViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsState()

                LaunchedEffect(sharedUrl) {
                    viewModel.updateUrl(sharedUrl)
                    viewModel.analyzeAndDownloadUrl()
                }

                LaunchedEffect(uiState.errorMessage) {
                    uiState.errorMessage?.let { message ->
                        Toast.makeText(this@ShareDownloadActivity, message, Toast.LENGTH_LONG).show()
                        viewModel.clearError()
                        finish()
                    }
                }

                if (uiState.showDownloadSheet) {
                    VideoFoundSheet(
                        isAnalyzing = uiState.isAnalyzing,
                        videoData = uiState.videoData,
                        onDismiss = { finish() },
                        onDownload = { selectedUrl ->
                            uiState.videoData?.let { video ->
                                viewModel.startDownload(video, selectedUrl)
                                Toast.makeText(
                                    this@ShareDownloadActivity,
                                    "Download started",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            finish()
                        }
                    )
                }
            }
        }
    }

    private fun extractSharedUrl(intent: Intent?): String {
        if (intent == null) return ""
        if (intent.action != Intent.ACTION_SEND || intent.type != "text/plain") return ""
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return ""
        val pattern = java.util.regex.Pattern.compile(
            "https?://[a-zA-Z0-9.\\-_]+(?:/[a-zA-Z0-9.\\-_/?#&=]*)?",
            java.util.regex.Pattern.CASE_INSENSITIVE
        )
        val matcher = pattern.matcher(sharedText)
        return if (matcher.find()) matcher.group(0) ?: "" else ""
    }
}
