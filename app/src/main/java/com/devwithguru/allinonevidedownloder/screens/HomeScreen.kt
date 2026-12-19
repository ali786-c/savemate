package com.devwithguru.allinonevidedownloder.screens

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devwithguru.allinonevidedownloder.R
import com.devwithguru.allinonevidedownloder.LocalCustomToast
import com.devwithguru.allinonevidedownloder.LocalThemeController
import com.devwithguru.allinonevidedownloder.LocalSettingsManager
import com.devwithguru.allinonevidedownloder.MainActivity
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource



data class PlatformItem(
    val name: String,
    val iconRes: Int
)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onOpenMenu: () -> Unit = {}
) {
    val context = LocalContext.current
    val showToast = LocalCustomToast.current
    val uiState by viewModel.uiState.collectAsState()
    
    // 0 = show storage dialog, 1 = show notification dialog, 2 = all done
    val isDark = LocalThemeController.current.isDark
    val settingsManager = LocalSettingsManager.current
    val scrollState = rememberScrollState()

    // Handle clipboard auto-paste on resume
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                if (settingsManager.autoPasteClipboard) {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    if (clipboard.hasPrimaryClip() && clipboard.primaryClipDescription?.hasMimeType(android.content.ClipDescription.MIMETYPE_TEXT_PLAIN) == true) {
                        val clipData = clipboard.primaryClip
                        if (clipData != null && clipData.itemCount > 0) {
                            val text = clipData.getItemAt(0).text?.toString() ?: ""
                            if (text.isNotBlank() && (text.contains("instagram.com") || text.contains("facebook.com") || text.contains("fb.watch") || text.contains("tiktok.com") || text.contains("pinterest.com") || text.contains("pin.it") || text.contains("vimeo.com") || text.contains("dailymotion.com"))) {
                                if (text != uiState.urlText) {
                                    viewModel.updateUrl(text)
                                    showToast("Link auto-pasted from clipboard!")
                                }
                            }
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle shared URL from other apps (share intent)
    val sharedUrl = MainActivity.sharedUrlToPaste
    LaunchedEffect(sharedUrl) {
        if (!sharedUrl.isNullOrBlank()) {
            viewModel.updateUrl(sharedUrl)
            MainActivity.sharedUrlToPaste = null
            viewModel.analyzeAndDownloadUrl()
        }
    }


    // Handle error toasts
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            showToast(it)
            viewModel.clearError()
        }
    }

    var showCopyrightNotice by remember { mutableStateOf(!settingsManager.copyrightNoticeShown) }
    if (showCopyrightNotice) {
        AlertDialog(
            onDismissRequest = {
                settingsManager.copyrightNoticeShown = true
                showCopyrightNotice = false
            },
            title = { Text("Copyright Notice") },
            text = { Text("Please download only videos you own or have permission to save. This app is not affiliated with any social media platform, and all trademarks belong to their respective owners.") },
            confirmButton = {
                TextButton(onClick = {
                    settingsManager.copyrightNoticeShown = true
                    showCopyrightNotice = false
                }) { Text("I Understand") }
            }
        )
    }

    val platforms = listOf(
        PlatformItem("Instagram", R.drawable.ic_platform_camera),
        PlatformItem("Facebook", R.drawable.ic_platform_social),
        PlatformItem("TikTok", R.drawable.ic_platform_music),
        PlatformItem("Pinterest", R.drawable.ic_platform_pin)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Menu,
                contentDescription = "Menu",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onOpenMenu() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title SaveMate & Subtitle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)) {
                        append("Save")
                    }
                    withStyle(style = SpanStyle(color = Color(0xFFEC1C63), fontWeight = FontWeight.ExtraBold)) {
                        append("Mate")
                    }
                },
                fontSize = 38.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "All Video Downloader",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Paste Video URL Field Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Link,
                contentDescription = "Link Icon",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (uiState.urlText.isEmpty()) {
                    Text(
                        text = "Paste video link here...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = uiState.urlText,
                    onValueChange = { viewModel.updateUrl(it) },
                    textStyle = LocalTextStyle.current.copy(color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = if (uiState.urlText.isNotEmpty()) 32.dp else 0.dp),
                    singleLine = true
                )
                if (uiState.urlText.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.updateUrl("") },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear Text",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            val pasteBg = if (isDark) Color(0xFF2C101B) else Color(0xFFFFF0F3)
            val pasteBorder = if (isDark) Color(0xFF3D1625) else Color(0xFFFCE7EC)

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(pasteBg, shape = RoundedCornerShape(12.dp))
                    .border(1.5.dp, pasteBorder, shape = RoundedCornerShape(12.dp))
                    .clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        if (clipboard.hasPrimaryClip()) {
                            val clipData = clipboard.primaryClip
                            if (clipData != null && clipData.itemCount > 0) {
                                val text = clipData.getItemAt(0).text
                                if (text != null) {
                                    viewModel.updateUrl(text.toString())
                                    showToast("Link pasted!")
                                }
                            }
                        } else {
                            showToast("Clipboard is empty")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentPaste,
                    contentDescription = "Paste Clipboard",
                    tint = Color(0xFFEC1C63),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Analyze & Download Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFF5722), Color(0xFFEC1C63))
                    ),
                    shape = RoundedCornerShape(30.dp)
                )
                .clickable {
                    viewModel.analyzeAndDownloadUrl()
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(24.dp))
                Text(
                    text = "Analyze & Download",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Icon(
                    imageVector = Icons.Outlined.FileDownload,
                    contentDescription = "Download Icon",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Supported Platforms Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Supported Platforms",
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            platforms.forEach { platform ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            showToast("Selected ${platform.name}")
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .shadow(2.dp, shape = RoundedCornerShape(16.dp), spotColor = if (isDark) Color.Transparent else Color.LightGray)
                            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape = RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = platform.iconRes),
                            contentDescription = platform.name,
                            modifier = Modifier.fillMaxSize(0.6f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = platform.name,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }

    // Add state for permission steps check
    var permissionStep by remember { mutableStateOf(0) }

    // ── Permission dialogs (shown on first launch) ───────────────
    if (permissionStep < 2) {
        AppPermissionsFlow(
            step           = permissionStep,
            onStepComplete = { permissionStep++ },
            onDismissAll   = { permissionStep = 2 }
        )
    }

    // ── Video Found / Downloading Bottom Sheet ───────────────────
    if (uiState.showDownloadSheet) {
        VideoFoundSheet(
            isAnalyzing = uiState.isAnalyzing,
            videoData = uiState.videoData,
            onDismiss = { viewModel.dismissDownloadSheet() },
            onDownload = { selectedUrl ->
                uiState.videoData?.let {
                    viewModel.startDownload(it, selectedUrl)
                    showToast("Download started...")
                }
            }
        )
    }
}
