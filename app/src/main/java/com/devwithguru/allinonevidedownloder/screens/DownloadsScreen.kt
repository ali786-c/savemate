package com.devwithguru.allinonevidedownloder.screens

import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.compose.ui.platform.LocalContext
import java.io.File
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween

import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.devwithguru.allinonevidedownloder.database.DownloadedVideo
import com.devwithguru.allinonevidedownloder.LocalCustomToast
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.devwithguru.allinonevidedownloder.R
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.ErrorOutline

@Composable
fun DownloadsScreen(viewModel: DownloadsViewModel = viewModel()) {
    val context = LocalContext.current
    val showToast = LocalCustomToast.current
    var selectedTab by remember { mutableStateOf(0) } // Default to Downloading
    val tabs = listOf("Downloading", "Completed", "Failed")
    val allDownloads by viewModel.allDownloads.collectAsState()
    val activeDownloads by viewModel.activeDownloadsWithProgress.collectAsState()
    val failedDownloads by viewModel.failedDownloads.collectAsState()
    
    var videoToDelete by remember { mutableStateOf<DownloadedVideo?>(null) }
    var activePlayingVideoPath by remember { mutableStateOf<String?>(null) }
    var activePlayingVideoTitle by remember { mutableStateOf("") }

    if (videoToDelete != null) {
        AlertDialog(
            onDismissRequest = { videoToDelete = null },
            title = { 
                Text(
                    text = "Delete Video", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 20.sp
                ) 
            },
            text = { 
                Text(
                    text = "Are you sure you want to delete this video permanently?", 
                    fontSize = 15.sp
                ) 
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(24.dp),
            confirmButton = {
                TextButton(
                    onClick = {
                        videoToDelete?.let {
                            viewModel.deleteDownload(it)
                        }
                        videoToDelete = null
                    }
                ) {
                    Text("Delete", color = Color(0xFFE11D48), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { videoToDelete = null }) {
                    Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    var sortOrder by remember { mutableStateOf(SortOrder.DATE_NEWEST) }

    val sortedAllDownloads = remember(allDownloads, sortOrder) {
        when (sortOrder) {
            SortOrder.DATE_NEWEST -> allDownloads.sortedByDescending { it.timestamp }
            SortOrder.DATE_OLDEST -> allDownloads.sortedBy { it.timestamp }
            SortOrder.TITLE_ASC -> allDownloads.sortedBy { it.title.lowercase() }
            SortOrder.TITLE_DESC -> allDownloads.sortedByDescending { it.title.lowercase() }
            SortOrder.SIZE_DESC -> allDownloads.sortedByDescending { parseSizeToBytes(it.fileSize) }
            SortOrder.SIZE_ASC -> allDownloads.sortedBy { parseSizeToBytes(it.fileSize) }
        }
    }

    val sortedFailedDownloads = remember(failedDownloads, sortOrder) {
        when (sortOrder) {
            SortOrder.DATE_NEWEST -> failedDownloads.sortedByDescending { it.timestamp }
            SortOrder.DATE_OLDEST -> failedDownloads.sortedBy { it.timestamp }
            SortOrder.TITLE_ASC -> failedDownloads.sortedBy { it.title.lowercase() }
            SortOrder.TITLE_DESC -> failedDownloads.sortedByDescending { it.title.lowercase() }
            SortOrder.SIZE_DESC -> failedDownloads.sortedByDescending { parseSizeToBytes(it.fileSize) }
            SortOrder.SIZE_ASC -> failedDownloads.sortedBy { parseSizeToBytes(it.fileSize) }
        }
    }

    val hasItems = when (selectedTab) {
        0 -> activeDownloads.isNotEmpty()
        1 -> sortedAllDownloads.isNotEmpty()
        else -> sortedFailedDownloads.isNotEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
    ) {

        // Custom Light-weight TabRow with single line, no wrapping constraints
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp)
        ) {
            // Horizontal baseline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
                    .align(Alignment.BottomCenter)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tabTitle ->
                    val isSelected = selectedTab == index
                    val tabTextColor by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFFEC1C63) else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(250),
                        label = "tab_text"
                    )
                    val lineColor by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFFEC1C63) else Color(0xFFEC1C63).copy(alpha = 0f),
                        animationSpec = tween(250),
                        label = "tab_line"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedTab = index }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tabTitle,
                            color = tabTextColor,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Active tab line (centered and constant width)
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(3.dp)
                                .background(lineColor, shape = RoundedCornerShape(1.5.dp))
                        )
                    }
                }
            }
        }

        // Sort Bar
        if (selectedTab != 0 && hasItems) {
            var sortMenuExpanded by remember { mutableStateOf(false) }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sort by: ${sortOrder.displayName}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Box {
                    IconButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = "Sort Options",
                            tint = Color(0xFFEC1C63),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        SortOrder.values().forEach { order ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = order.displayName,
                                        color = if (sortOrder == order) Color(0xFFEC1C63) else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (sortOrder == order) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 14.sp
                                    )
                                },
                                onClick = {
                                    sortOrder = order
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // List
        if (!hasItems) {
            val emptyColor = when (selectedTab) {
                0 -> Color(0xFF29B6F6) // Light blue for active downloads
                1 -> Color(0xFFEC1C63) // Vortex pink for completed downloads
                else -> Color(0xFFEF5350) // Coral red for failed downloads
            }
            EmptyStateView(
                message  = "No record found",
                iconColor = emptyColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            if (selectedTab == 1) {
                // Completed Videos Grid Layout (matching user shared image)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedAllDownloads, key = { it.id }) { item ->
                        val context = LocalContext.current
                        GridDownloadItemRow(
                            item = item,
                            onOpen = {
                                val isContentUri = item.filePath.startsWith("content://")
                                val exists = if (isContentUri) {
                                    try {
                                        context.contentResolver.query(android.net.Uri.parse(item.filePath), null, null, null, null)?.use { it.moveToFirst() } == true
                                    } catch (e: Exception) { false }
                                } else {
                                    File(item.filePath).exists()
                                }
                                if (exists) {
                                    activePlayingVideoPath = item.filePath
                                    activePlayingVideoTitle = item.title
                                } else {
                                    showToast("File not found")
                                }
                            },
                            onDelete = {
                                videoToDelete = item
                            },
                            onShare = {
                                try {
                                    val isContentUri = item.filePath.startsWith("content://")
                                    val exists = if (isContentUri) {
                                        try {
                                            context.contentResolver.query(android.net.Uri.parse(item.filePath), null, null, null, null)?.use { it.moveToFirst() } == true
                                        } catch (e: Exception) { false }
                                    } else {
                                        File(item.filePath).exists()
                                    }
                                    
                                    if (exists) {
                                        val uri = if (isContentUri) {
                                            android.net.Uri.parse(item.filePath)
                                        } else {
                                            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(item.filePath))
                                        }
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "video/*"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Video"))
                                    } else {
                                        showToast("File not found")
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    showToast("Failed to share video")
                                }
                            }
                        )
                    }
                }
            } else {
                // Downloading (0) and Failed (2) List Layout
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (selectedTab == 0) {
                        items(activeDownloads, key = { it.video.id }) { progressInfo ->
                            ActiveDownloadItemRow(progressInfo)
                        }
                    } else {
                        items(sortedFailedDownloads, key = { it.id }) { item ->
                            val context = LocalContext.current
                            DownloadItemRow(
                                item = item,
                                onOpen = {
                                    showToast("Download failed, cannot open video")
                                },
                                onRetry = {
                                    com.devwithguru.allinonevidedownloder.network.DownloadService.startDownload(
                                        context,
                                        item.videoUrl,
                                        item.title,
                                        item.downloadId
                                    )
                                    showToast("Retrying download...")
                                },
                                onDelete = {
                                    videoToDelete = item
                                },
                                onShare = {
                                    showToast("Download failed, cannot share video")
                                }
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Video Player Dialog Overlay
        activePlayingVideoPath?.let { path ->
            LocalVideoPlayerDialog(
                filePath = path,
                title = activePlayingVideoTitle,
                onDismiss = { activePlayingVideoPath = null }
            )
        }
    }
}

@Composable
fun DownloadItemRow(
    item: DownloadedVideo,
    onOpen: () -> Unit = {},
    onTogglePause: () -> Unit = {},
    onRetry: () -> Unit = {},
    onDelete: () -> Unit = {},
    onShare: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()

    val formattedDate = remember(item.timestamp) {
        try {
            java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(item.timestamp))
        } catch (e: Exception) {
            ""
        }
    }

    val platformIcon = remember(item.thumbnailUrl) {
        when {
            item.thumbnailUrl.contains("tiktok", ignoreCase = true) -> R.drawable.ic_platform_music
            item.thumbnailUrl.contains("instagram", ignoreCase = true) || item.thumbnailUrl.contains("cdninstagram", ignoreCase = true) -> R.drawable.ic_platform_camera
            item.thumbnailUrl.contains("facebook", ignoreCase = true) || item.thumbnailUrl.contains("fbcdn", ignoreCase = true) -> R.drawable.ic_platform_social
            item.thumbnailUrl.contains("pinterest", ignoreCase = true) || item.thumbnailUrl.contains("pinimg", ignoreCase = true) -> R.drawable.ic_platform_pin
            else -> null
        }
    }

    val cardBgColor = if (isDark) Color(0xFF1E1E22) else Color.White
    val cardBorderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, cardBorderColor, shape = RoundedCornerShape(20.dp))
            .clickable { onOpen() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail Box
            Box(
                modifier = Modifier
                    .size(width = 110.dp, height = 76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.05f))
            ) {
                AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = "Thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Platform Icon Overlay (Top-Left)
                if (platformIcon != null) {
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .size(20.dp)
                            .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = platformIcon),
                            contentDescription = "Platform Logo",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Premium Play Overlay (Center)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color.White.copy(alpha = 0.85f), shape = CircleShape)
                        .align(Alignment.Center)
                        .shadow(elevation = 2.dp, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play Icon",
                        tint = Color(0xFFEC1C63), // VortexPink brand color
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Duration Overlay (Bottom-Right)
                if (item.duration.isNotBlank() && item.duration != "0:00") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .background(Color.Black.copy(alpha = 0.75f), shape = RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.duration,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Info Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.fileSize.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFEC1C63).copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.fileSize,
                                fontSize = 10.sp,
                                color = Color(0xFFEC1C63),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "•",
                            fontSize = 10.sp,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                    Text(
                        text = formattedDate,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Action Menu Button
            Box {
                IconButton(
                    onClick = { expanded = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    if (item.status != "FAILED") {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Open", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                }
                            },
                            onClick = {
                                expanded = false
                                onOpen()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Share", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                }
                            },
                            onClick = {
                                expanded = false
                                onShare()
                            }
                        )
                    }
                    
                    if (item.status == "FAILED") {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(androidx.compose.material.icons.Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Retry", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                }
                            },
                            onClick = {
                                expanded = false
                                onRetry()
                            }
                        )
                    }

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFFE11D48))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Delete", color = Color(0xFFE11D48), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            }
                        },
                        onClick = {
                            expanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveDownloadItemRow(info: DownloadProgressInfo) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 96.dp, height = 64.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = info.video.thumbnailUrl,
                    contentDescription = "Thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { info.progress },
                        modifier = Modifier.size(28.dp),
                        color = Color(0xFFEC1C63),
                        trackColor = Color.White.copy(alpha = 0.3f),
                        strokeWidth = 3.dp
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = info.video.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { info.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFFEC1C63),
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                val downloadedMb = info.bytesDownloaded / (1024.0 * 1024.0)
                val totalMb = if (info.totalBytes > 0) info.totalBytes / (1024.0 * 1024.0) else 0.0

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("%.1f MB / %.1f MB", downloadedMb, totalMb),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${(info.progress * 100).toInt()}%",
                        fontSize = 12.sp,
                        color = Color(0xFFEC1C63),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun GridDownloadItemRow(
    item: DownloadedVideo,
    onOpen: () -> Unit = {},
    onDelete: () -> Unit = {},
    onShare: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }

    val platformIcon = remember(item.thumbnailUrl) {
        when {
            item.thumbnailUrl.contains("tiktok", ignoreCase = true) -> R.drawable.ic_platform_music
            item.thumbnailUrl.contains("instagram", ignoreCase = true) || item.thumbnailUrl.contains("cdninstagram", ignoreCase = true) -> R.drawable.ic_platform_camera
            item.thumbnailUrl.contains("facebook", ignoreCase = true) || item.thumbnailUrl.contains("fbcdn", ignoreCase = true) -> R.drawable.ic_platform_social
            item.thumbnailUrl.contains("pinterest", ignoreCase = true) || item.thumbnailUrl.contains("pinimg", ignoreCase = true) -> R.drawable.ic_platform_pin
            else -> null
        }
    }

    val platformName = remember(item.thumbnailUrl) {
        when {
            item.thumbnailUrl.contains("tiktok", ignoreCase = true) -> "TikTok"
            item.thumbnailUrl.contains("instagram", ignoreCase = true) || item.thumbnailUrl.contains("cdninstagram", ignoreCase = true) -> "Instagram"
            item.thumbnailUrl.contains("facebook", ignoreCase = true) || item.thumbnailUrl.contains("fbcdn", ignoreCase = true) -> "Facebook"
            item.thumbnailUrl.contains("pinterest", ignoreCase = true) || item.thumbnailUrl.contains("pinimg", ignoreCase = true) -> "Pinterest"
            else -> "SaveMate"
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clickable { onOpen() },
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Video Thumbnail Image
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = "Video Thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Top and Bottom gradient shadows for readable icons/text
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.5f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )

            // ── TOP BAR (Platform Icon & Share Button) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Platform Icon Badge
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(Color.White, shape = CircleShape)
                        .padding(5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (platformIcon != null) {
                        Image(
                            painter = painterResource(id = platformIcon),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircle,
                            contentDescription = null,
                            tint = Color(0xFFEC1C63),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Share Button (Top Right)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onShare() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // ── BOTTOM BAR (Avatar, Title, and More Button) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular profile avatar (thumbnail of the video scaled)
                AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = "Creator Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Title/Creator Name
                Text(
                    text = item.title.ifBlank { platformName },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // More Options Menu (Bottom Right)
                Box {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More Options",
                        tint = Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Open", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            },
                            onClick = {
                                expanded = false
                                onOpen()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Share", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            },
                            onClick = {
                                expanded = false
                                onShare()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFFE11D48))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Delete", color = Color(0xFFE11D48), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            },
                            onClick = {
                                expanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

enum class SortOrder(val displayName: String) {
    DATE_NEWEST("Newest First"),
    DATE_OLDEST("Oldest First"),
    TITLE_ASC("Title (A-Z)"),
    TITLE_DESC("Title (Z-A)"),
    SIZE_DESC("Size (Largest)"),
    SIZE_ASC("Size (Smallest)")
}

private fun parseSizeToBytes(sizeStr: String): Long {
    try {
        if (sizeStr.isBlank() || sizeStr == "N/A") return -1L
        val parts = sizeStr.trim().split(" ")
        if (parts.size >= 2) {
            val number = parts[0].toDoubleOrNull() ?: return -1L
            val unit = parts[1].uppercase()
            return when {
                unit.contains("GB") -> (number * 1024 * 1024 * 1024).toLong()
                unit.contains("MB") -> (number * 1024 * 1024).toLong()
                unit.contains("KB") -> (number * 1024).toLong()
                else -> number.toLong()
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return -1L
}
