package com.devwithguru.allinonevidedownloder.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // ── History ──
    @Query("SELECT * FROM history_table ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<HistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHistory(item: HistoryItem)

    @Query("DELETE FROM history_table")
    fun clearHistory()

    @Query("SELECT * FROM downloads_table WHERE status = 'COMPLETED' ORDER BY timestamp DESC")
    fun getAllDownloads(): Flow<List<DownloadedVideo>>

    @Query("SELECT * FROM downloads_table WHERE status = 'FAILED' ORDER BY timestamp DESC")
    fun getFailedDownloads(): Flow<List<DownloadedVideo>>

    @Query("SELECT * FROM downloads_table WHERE status = 'DOWNLOADING' ORDER BY timestamp DESC")
    fun getActiveDownloads(): Flow<List<DownloadedVideo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertDownload(video: DownloadedVideo)

    @Query("DELETE FROM downloads_table")
    fun clearDownloads()

    @Query("DELETE FROM downloads_table WHERE id = :id")
    fun deleteDownloadById(id: Int)

    @Query("UPDATE downloads_table SET status = :status WHERE downloadId = :downloadId")
    fun updateDownloadStatus(downloadId: Long, status: String)

    @Query("UPDATE downloads_table SET status = :status, fileSize = :fileSize, filePath = :filePath WHERE downloadId = :downloadId")
    fun updateDownloadComplete(downloadId: Long, status: String, fileSize: String, filePath: String)

    @Query("SELECT * FROM downloads_table WHERE downloadId = :downloadId LIMIT 1")
    fun getDownloadById(downloadId: Long): DownloadedVideo?
}
