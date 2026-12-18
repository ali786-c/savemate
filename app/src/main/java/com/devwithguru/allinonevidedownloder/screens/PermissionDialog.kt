package com.devwithguru.allinonevidedownloder.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private val AppPink   = Color(0xFFEC1C63)
private val AppOrange = Color(0xFFFF5722)

// ─────────────────────────────────────────────────────────────
//  Reusable single-permission dialog card
// ─────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionDialog(
    icon        : ImageVector,
    title       : String,
    description : String,
    onAllow     : () -> Unit,
    onDismiss   : () -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val circleColors = if (isDark) listOf(Color(0xFF4A1025), Color(0xFF2C101B)) else listOf(Color(0xFFFFB6C8), Color(0xFFFFF0F3))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle       = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Top bar: title + close ─────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text       = "Permission Needed",
                    fontSize   = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector        = Icons.Outlined.Close,
                    contentDescription = "Dismiss",
                    tint               = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier           = Modifier
                        .size(22.dp)
                        .clickable { onDismiss() }
                )
            }
            
            HorizontalDivider(
                modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // ── Icon in gradient circle ────────────────────────
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        brush  = Brush.radialGradient(
                            colors = circleColors
                        ),
                        shape  = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = icon,
                    contentDescription = null,
                    tint               = AppPink,
                    modifier           = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Permission title ───────────────────────────────
            Text(
                text       = title,
                fontSize   = 17.sp,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onSurface,
                textAlign  = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Description ────────────────────────────────────
            Text(
                text       = description,
                fontSize   = 14.sp,
                color      = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign  = TextAlign.Center,
                lineHeight = 20.sp,
                modifier   = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── ALLOW button ───────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(AppOrange, AppPink)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onAllow() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "ALLOW",
                    color      = Color.White,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  Two-step permission flow composable
//  Step 1 → Storage   |   Step 2 → Notifications
// ─────────────────────────────────────────────────────────────
@Composable
fun AppPermissionsFlow(
    step          : Int,           // 0 = storage, 1 = notification, 2 = done
    onStepComplete: () -> Unit,
    onDismissAll  : () -> Unit
) {
    // Storage launcher
    val storagePermissions = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
            arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
        }
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        else -> {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    val storageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { onStepComplete() }

    // Notification launcher (Android 13+)
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onStepComplete() }

    val context = LocalContext.current

    when (step) {
        0 -> {
            val allStorageGranted = storagePermissions.all {
                ContextCompat.checkSelfPermission(context, it) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
            if (allStorageGranted) {
                LaunchedEffect(Unit) { onStepComplete() }
            } else {
                PermissionDialog(
                    icon        = Icons.Outlined.FolderOpen,
                    title       = "Enable Access to Storage",
                    description = "We need access to your storage to save and view downloaded videos.",
                    onAllow     = { storageLauncher.launch(storagePermissions) },
                    onDismiss   = onDismissAll
                )
            }
        }
        1 -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val notifGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                
                if (notifGranted) {
                    LaunchedEffect(Unit) { onStepComplete() }
                } else {
                    PermissionDialog(
                        icon        = Icons.Outlined.Notifications,
                        title       = "Enable Notifications",
                        description = "Allow SaveMate to send you download progress and completion alerts.",
                        onAllow     = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        onDismiss   = onDismissAll
                    )
                }
            } else {
                // Below Android 13 notifications don't need runtime permission → skip
                LaunchedEffect(Unit) { onStepComplete() }
            }
        }
        // step >= 2 → all done, nothing shown
    }
}
