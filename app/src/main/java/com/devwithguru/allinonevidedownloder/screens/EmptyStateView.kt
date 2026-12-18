package com.devwithguru.allinonevidedownloder.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EmptyStateView(
    message: String,
    iconColor: Color = Color(0xFFEC1C63),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(150.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.5f

            // Soft radial outer background glow matching the color theme
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(iconColor.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.45f
                )
            )

            // Custom cloud shape path definition
            val cloudPath = Path().apply {
                // Bottom-left start point
                moveTo(cx - w * 0.22f, cy + h * 0.12f)
                // Bottom flat line
                lineTo(cx + w * 0.22f, cy + h * 0.12f)
                // Right arc puff
                cubicTo(
                    cx + w * 0.32f, cy + h * 0.12f,
                    cx + w * 0.34f, cy - h * 0.04f,
                    cx + w * 0.24f, cy - h * 0.08f
                )
                // Top main cloud puff
                cubicTo(
                    cx + w * 0.20f, cy - h * 0.24f,
                    cx - w * 0.04f, cy - h * 0.24f,
                    cx - w * 0.08f, cy - h * 0.12f
                )
                // Left arc puff
                cubicTo(
                    cx - w * 0.22f, cy - h * 0.12f,
                    cx - w * 0.32f, cy - h * 0.02f,
                    cx - w * 0.22f, cy + h * 0.12f
                )
                close()
            }

            // Fill cloud with subtle dynamic linear gradient color
            drawPath(
                path = cloudPath,
                brush = Brush.linearGradient(
                    colors = listOf(iconColor.copy(alpha = 0.03f), iconColor.copy(alpha = 0.18f)),
                    start = Offset(cx - w * 0.25f, cy - h * 0.2f),
                    end = Offset(cx + w * 0.25f, cy + h * 0.12f)
                )
            )

            // Draw cloud outline stroke
            drawPath(
                path = cloudPath,
                color = iconColor.copy(alpha = 0.35f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw download arrow indicating file streams
            val arrowPath = Path().apply {
                // Arrow bottom head points
                moveTo(cx - w * 0.07f, cy + h * 0.03f)
                lineTo(cx, cy + h * 0.10f)
                lineTo(cx + w * 0.07f, cy + h * 0.03f)
                // Arrow central down line
                moveTo(cx, cy - h * 0.08f)
                lineTo(cx, cy + h * 0.09f)
            }

            drawPath(
                path = arrowPath,
                color = iconColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Sparkles/Dots around the cloud
            drawCircle(
                color = iconColor.copy(alpha = 0.5f),
                radius = 2.5.dp.toPx(),
                center = Offset(cx - w * 0.32f, cy - h * 0.15f)
            )
            drawCircle(
                color = iconColor.copy(alpha = 0.35f),
                radius = 1.8.dp.toPx(),
                center = Offset(cx + w * 0.35f, cy + h * 0.04f)
            )
            drawCircle(
                color = iconColor.copy(alpha = 0.45f),
                radius = 2.2.dp.toPx(),
                center = Offset(cx + w * 0.05f, cy - h * 0.26f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text       = message,
            fontSize   = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color      = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}
