package com.devwithguru.allinonevidedownloder.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devwithguru.allinonevidedownloder.LocalThemeController
import com.devwithguru.allinonevidedownloder.LocalSettingsManager
import com.devwithguru.allinonevidedownloder.database.AppDatabase
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────
// Actual Settings Screen  (bottom-nav "Settings" tab)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val themeController = LocalThemeController.current
    val settingsManager = LocalSettingsManager.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }

    // Toggle states
    var autoPasteClipboard by remember { mutableStateOf(settingsManager.autoPasteClipboard) }
    var autoDetectLinks   by remember { mutableStateOf(settingsManager.autoDetectLinks) }
    var notifications     by remember { mutableStateOf(settingsManager.notifications) }
    var downloadFolder    by remember { mutableStateOf(settingsManager.downloadFolder) }
    var cacheSize         by remember { mutableStateOf("0.0 MB") }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cacheSize = getCacheSize(context)
    }

    val versionName = remember {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // ── Section: General ──────────────────────────────────────
        SettingsSectionHeader(title = "General")

        Column(modifier = Modifier.fillMaxWidth()) {

            // App Theme
            val themeDisplayName = when (themeController.themeMode) {
                com.devwithguru.allinonevidedownloder.ThemeMode.LIGHT -> "Light"
                com.devwithguru.allinonevidedownloder.ThemeMode.DARK -> "Dark"
                com.devwithguru.allinonevidedownloder.ThemeMode.SYSTEM_DEFAULT -> "System Default"
            }
            SValueRow(
                icon = Icons.Outlined.DarkMode,
                label = "App Theme",
                value = themeDisplayName,
                onClick = { showThemeDialog = true }
            )

            SDivider()

            // Download Folder (arrow + subtitle)
            SArrowRowWithSubtitle(
                icon = Icons.Outlined.FolderOpen,
                label = "Download Folder",
                subtitle = downloadFolder,
                onClick = {
                    try {
                        val intent = Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Opening downloads folder...", Toast.LENGTH_SHORT).show()
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "*/*"
                        }
                        context.startActivity(intent)
                    }
                }
            )

            SDivider()

            // Auto Paste Clipboard (toggle on/pink)
            SToggleRow(
                icon = Icons.Outlined.ContentPaste,
                label = "Auto Paste Clipboard",
                checked = autoPasteClipboard,
                onCheckedChange = {
                    autoPasteClipboard = it
                    settingsManager.autoPasteClipboard = it
                }
            )

            SDivider()

            // Auto Detect Links (toggle on/pink)
            SToggleRow(
                icon = Icons.Outlined.Link,
                label = "Auto Detect Links",
                checked = autoDetectLinks,
                onCheckedChange = {
                    autoDetectLinks = it
                    settingsManager.autoDetectLinks = it
                }
            )

            SDivider()

            // Notifications (toggle on/pink)
            SToggleRow(
                icon = Icons.Outlined.Notifications,
                label = "Notifications",
                checked = notifications,
                onCheckedChange = {
                    notifications = it
                    settingsManager.notifications = it
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Section: More ─────────────────────────────────────────
        SettingsSectionHeader(title = "More")

        Column(modifier = Modifier.fillMaxWidth()) {

            // Clear Cache
            SValueRow(
                icon = Icons.Outlined.DeleteSweep,
                label = "Clear Cache",
                value = cacheSize,
                onClick = { showClearCacheDialog = true }
            )

            SDivider()

            // Clear History
            SPlainRow(
                icon = Icons.Outlined.HistoryToggleOff,
                label = "Clear History",
                onClick = { showClearHistoryDialog = true }
            )

            SDivider()

            // Privacy Policy
            SPlainRow(
                icon = Icons.Outlined.Policy,
                label = "Privacy Policy",
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://savemate.devwithguru.site/privacy.html"))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Cannot open browser", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            SDivider()

            // Rate App
            SPlainRow(
                icon = Icons.Outlined.StarBorder,
                label = "Rate App",
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}"))
                        context.startActivity(webIntent)
                    }
                }
            )

            SDivider()

            // About SaveMate  (version on the right)
            SValueRow(
                icon = Icons.Outlined.Info,
                label = "About SaveMate",
                value = "v$versionName",
                onClick = {
                    Toast.makeText(context, "SaveMate - Video Downloader v$versionName", Toast.LENGTH_LONG).show()
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Disclaimer: This app is not affiliated with, endorsed by, or sponsored by TikTok, Instagram, Facebook, Pinterest, or any other platform. All trademarks belong to their respective owners. Please download only content you own or have permission to save, and respect copyright laws.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("App Theme", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column {
                    val options = listOf(
                        com.devwithguru.allinonevidedownloder.ThemeMode.LIGHT to "Light",
                        com.devwithguru.allinonevidedownloder.ThemeMode.DARK to "Dark",
                        com.devwithguru.allinonevidedownloder.ThemeMode.SYSTEM_DEFAULT to "System Default"
                    )
                    options.forEach { (mode, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    themeController.setThemeMode(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeController.themeMode == mode,
                                onClick = {
                                    themeController.setThemeMode(mode)
                                    showThemeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFEC1C63))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = name, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text("Clear Cache", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = { Text("Are you sure you want to clear the app cache? This will delete temporary files to free up space.", fontSize = 15.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        clearCache(context)
                        cacheSize = "0.0 MB"
                        showClearCacheDialog = false
                        Toast.makeText(context, "Cache cleared successfully!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Clear", color = Color(0xFFEC1C63), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear History", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = { Text("Are you sure you want to clear all download history? This will delete list entries but keep downloaded files.", fontSize = 15.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                db.appDao().clearDownloads()
                            }
                            showClearHistoryDialog = false
                            Toast.makeText(context, "Download history cleared!", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Clear", color = Color(0xFFEC1C63), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// ─────────────────────────────────────────────
// Section Header
// ─────────────────────────────────────────────
@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
    )
}

// ─────────────────────────────────────────────
// Row variants
// ─────────────────────────────────────────────

@Composable
private fun SToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor   = Color.White,
                checkedTrackColor   = Color(0xFFEC1C63),
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
private fun SArrowRowWithSubtitle(
    icon: ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SPlainRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun SValueRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(text = value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 1.dp
    )
}

private fun getCacheSize(context: Context): String {
    var size = 0L
    context.cacheDir?.let { size += getFolderSize(it) }
    context.externalCacheDir?.let { size += getFolderSize(it) }
    
    val mb = size / (1024.0 * 1024.0)
    return if (mb < 0.1) "0.0 MB" else String.format("%.1f MB", mb)
}

private fun getFolderSize(file: java.io.File): Long {
    var size = 0L
    if (file.isDirectory) {
        val files = file.listFiles()
        if (files != null) {
            for (f in files) {
                size += getFolderSize(f)
            }
        }
    } else {
        size += file.length()
    }
    return size
}

private fun clearCache(context: Context) {
    try {
        context.cacheDir?.deleteRecursively()
        context.externalCacheDir?.deleteRecursively()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
