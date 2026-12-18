package com.devwithguru.allinonevidedownloder.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.devwithguru.allinonevidedownloder.LocalThemeController
import com.devwithguru.allinonevidedownloder.ui.theme.VortexDarkPinkBg

private val SPink      = Color(0xFFEC1C63)
private val SPinkLight = Color(0xFFFFF0F5)

// ─────────────────────────────────────────────
// Customer Support Screen
// ─────────────────────────────────────────────
@Composable
fun CustomerSupportScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current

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
                imageVector        = Icons.Outlined.ArrowBack,
                contentDescription = "Back",
                tint               = MaterialTheme.colorScheme.onBackground,
                modifier           = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Text(
                text       = "Customer Support",
                fontSize   = 20.sp,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onBackground,
                modifier   = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(36.dp))

            // ── Hero Icon ─────────────────────────────────────────
            Box(
                modifier           = Modifier
                    .size(100.dp)
                    .background(if (isDark) VortexDarkPinkBg else SPinkLight, shape = CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentAlignment   = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Outlined.HeadsetMic,
                    contentDescription = "Support",
                    tint               = SPink,
                    modifier           = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Hero Text ─────────────────────────────────────────
            Text(
                text      = "We're here to help!",
                fontSize  = 20.sp,
                fontWeight = FontWeight.Bold,
                color     = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text      = "If you face any issues or have any questions, feel free to contact us.",
                fontSize  = 14.sp,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier  = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Support Options Card ──────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape = RoundedCornerShape(16.dp))
            ) {
                // Email Support
                SupportRow(
                    icon        = Icons.Outlined.Email,
                    title       = "Email Support",
                    subtitle    = "savemate@devwithguru.site",
                    onClick     = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data    = Uri.parse("mailto:savemate@devwithguru.site")
                            putExtra(Intent.EXTRA_SUBJECT, "SaveMate Support Request")
                        }
                        context.startActivity(Intent.createChooser(intent, "Send Email"))
                    }
                )


                // Feedback
                SupportRow(
                    icon        = Icons.Outlined.Edit,
                    title       = "Feedback",
                    subtitle    = "Send your suggestions",
                    onClick     = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data    = Uri.parse("mailto:savemate@devwithguru.site")
                            putExtra(Intent.EXTRA_SUBJECT, "SaveMate Feedback")
                        }
                        context.startActivity(Intent.createChooser(intent, "Send Feedback"))
                    }
                )

                SupportDivider()

                // FAQ
                SupportRow(
                    icon        = Icons.Outlined.HelpOutline,
                    title       = "FAQ",
                    subtitle    = "Find answers to common questions",
                    onClick     = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://savemate.devwithguru.site/#faq"))
                        context.startActivity(intent)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── Reusable Row ──────────────────────────────────────────────────────────────

@Composable
private fun SupportRow(
    icon     : ImageVector,
    title    : String,
    subtitle : String,
    onClick  : () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Pink icon
        Icon(
            imageVector        = icon,
            contentDescription = title,
            tint               = SPink,
            modifier           = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Text
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = title,
                fontSize   = 15.sp,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text     = subtitle,
                fontSize = 13.sp,
                color    = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SupportDivider() {
    HorizontalDivider(
        modifier  = Modifier.padding(horizontal = 20.dp),
        color     = MaterialTheme.colorScheme.outlineVariant,
        thickness = 1.dp
    )
}
