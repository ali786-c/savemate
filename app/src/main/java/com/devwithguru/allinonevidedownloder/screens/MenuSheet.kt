package com.devwithguru.allinonevidedownloder.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devwithguru.allinonevidedownloder.Screen
import com.devwithguru.allinonevidedownloder.LocalCustomToast
import com.devwithguru.allinonevidedownloder.LocalThemeController
import com.devwithguru.allinonevidedownloder.LocalSettingsManager

// ─────────────────────────────────────────────
// Menu Drawer Content  (slides in from left)
// ─────────────────────────────────────────────
@Composable
fun MenuDrawerContent(onClose: () -> Unit, onNavigate: (Screen) -> Unit = {}) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val showToast = LocalCustomToast.current
    val isDark = LocalThemeController.current.isDark
    val settingsManager = LocalSettingsManager.current

    var showHowTo              by remember { mutableStateOf(false) }
    var showSupport             by remember { mutableStateOf(false) }

    if (showHowTo) {
        HowToDownloadScreen(onBack = { showHowTo = false })
        return
    }
    if (showSupport) {
        CustomerSupportScreen(onBack = { showSupport = false })
        return
    }

    val drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.82f)
            .shadow(elevation = 8.dp, shape = drawerShape, spotColor = if (isDark) Color.Transparent else Color(0x22000000))
            .clip(drawerShape)
            .background(if (isDark) MaterialTheme.colorScheme.background else Color(0xFFF7F8FC))   // subtle cool off-white
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
    ) {

        // ── Top bar: close icon + title ───────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onClose() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Menu",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // ── App branding strip ────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFFFF5722), Color(0xFFEC1C63))
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                            append("Save")
                        }
                        withStyle(SpanStyle(color = Color(0xFFFFE0E8), fontWeight = FontWeight.ExtraBold)) {
                            append("Mate")
                        }
                    },
                    fontSize = 22.sp
                )
                Text(
                    text = "All Video Downloader",
                    color = Color(0xFFFFD6E0),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }


        // ── Section 2: Navigation ─────────────────────────────────
        DrawerSectionLabel("Navigate")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            DArrowRow(
                icon = Icons.Outlined.FileDownload, iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                label = "Downloads",
                onClick = { onNavigate(Screen.Downloads) }
            )
            DrawerDivider()
            DArrowRow(
                icon = Icons.Outlined.Settings, iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                label = "Settings",
                onClick = { onNavigate(Screen.Settings) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Section 3: Support / Info ─────────────────────────────
        DrawerSectionLabel("Support")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            DPlainRow(
                icon = Icons.Outlined.PlayCircle, label = "How to Download",
                onClick = { showHowTo = true }
            )
            DrawerDivider()
            DPlainRow(
                icon = Icons.Outlined.SupportAgent, label = "Customer Support",
                onClick = { showSupport = true }
            )
            DrawerDivider()
            DPlainRow(
                icon = Icons.Outlined.Share, label = "Share with Friends",
                onClick = {
                    try {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "SaveMate App")
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Hey! Check out SaveMate - the premium, fast video downloader app to download HD videos from TikTok, Pinterest, Instagram and more! Download it here: https://play.google.com/store/apps/details?id=${context.packageName}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share SaveMate"))
                    } catch (e: Exception) {
                        showToast("Cannot share app link")
                    }
                }
            )
            DrawerDivider()
            DPlainRow(
                icon = Icons.Outlined.StarBorder, label = "Rate Us",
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
            DrawerDivider()
            // About with version
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showToast("About SaveMate") }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "About",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "About SaveMate",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(text = "v1.0.0", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

@Composable
private fun DrawerSectionLabel(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun DArrowRow(
    icon: ImageVector, iconTint: Color,
    label: String, value: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label,
            tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f)
        )
        if (value.isNotEmpty()) {
            Text(text = value, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun DPlainRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun DrawerDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
}
