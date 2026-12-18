package com.devwithguru.allinonevidedownloder.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_table")
data class HistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val sourceUrl: String,
    val platform: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads_table")
data class DownloadedVideo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val filePath: String,
    val thumbnailUrl: String,
    val fileSize: String,
    val duration: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "COMPLETED",
    val downloadId: Long = -1L,
    val videoUrl: String = ""
)
