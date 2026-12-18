package com.devwithguru.allinonevidedownloder.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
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

import com.devwithguru.allinonevidedownloder.LocalThemeController
import com.devwithguru.allinonevidedownloder.ui.theme.VortexDarkPinkBg

private val Pink = Color(0xFFEC1C63)
private val PinkLight = Color(0xFFFFF0F5)

data class HowToStep(
    val number: Int,
    val icon: ImageVector,
    val title: String,
    val description: String
)

@Composable
fun HowToDownloadScreen(onBack: () -> Unit = {}) {

    val steps = listOf(
        HowToStep(
            number = 1,
            icon = Icons.Outlined.ContentCopy,
            title = "Copy Link",
            description = "Copy the video link from the app or website."
        ),
        HowToStep(
            number = 2,
            icon = Icons.Outlined.ContentPaste,
            title = "Paste Link",
            description = "Paste the link in SaveMate."
        ),
        HowToStep(
            number = 3,
            icon = Icons.Outlined.DownloadDone,
            title = "Analyze",
            description = "Tap on Analyze & Download button."
        ),
        HowToStep(
            number = 4,
            icon = Icons.Outlined.Tune,
            title = "Choose Quality",
            description = "Select your preferred quality and format."
        ),
        HowToStep(
            number = 5,
            icon = Icons.Outlined.FileDownload,
            title = "Download",
            description = "Your video will be downloaded to your device."
        )
    )

    val isDark = LocalThemeController.current.isDark

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        // ── Header ────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Text(
                text = "How to Download",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
        }

        // ── Steps List ────────────────────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            steps.forEach { step ->
                HowToStepRow(step = step)
            }
        }

        // ── Got it Button ─────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFF5722), Pink)
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Got it",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ── Step Row ──────────────────────────────────────────────────────────────────

@Composable
private fun HowToStepRow(step: HowToStep) {
    val isDark = LocalThemeController.current.isDark
    val iconBgColor = if (isDark) VortexDarkPinkBg else PinkLight

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Pink circle with step number
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Pink, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step.number.toString(),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Pink outlined icon box
        Box(
            modifier = Modifier
                .size(48.dp)
                .border(1.5.dp, Pink, shape = RoundedCornerShape(14.dp))
                .background(iconBgColor, shape = RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = step.icon,
                contentDescription = step.title,
                tint = Pink,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Title + Description
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = step.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}
