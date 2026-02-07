package com.sachin.permissionlens.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sachin.permissionlens.ui.theme.CyanAccent
import com.sachin.permissionlens.ui.theme.RoyalBlue
import kotlinx.coroutines.delay

@Composable
fun ScanningScreen(
    onScanComplete: () -> Unit
) {
    // Simulation states
    var progress by remember { mutableStateOf(0f) }
    var scannedCount by remember { mutableIntStateOf(0) }
    val totalApps = 112 // Simulated total for now
    var statusText by remember { mutableStateOf("Initializing scan...") }

    // Animate progress smoothly
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 500, easing = LinearEasing),
        label = "progress"
    )

    LaunchedEffect(Unit) {
        val phases = listOf(
            "Scanning installed apps...",
            "Analyzing permissions...",
            "Checking for risks...",
            "Finalizing report..."
        )

        // Simulate scanning process
        // Phase 1: Rapid start
        statusText = phases[0]
        val startTime = System.currentTimeMillis()
        val duration = 4000L // 4 seconds total scan time

        while (System.currentTimeMillis() - startTime < duration) {
            val elapsedTime = System.currentTimeMillis() - startTime
            val fraction = elapsedTime / duration.toFloat()
            
            progress = fraction
            scannedCount = (fraction * totalApps).toInt()

            // Update status text based on progress
            statusText = when {
                fraction < 0.3f -> phases[0]
                fraction < 0.6f -> phases[1]
                fraction < 0.85f -> phases[2]
                else -> phases[3]
            }

            delay(50) // Update frequency
        }

        // Complete
        progress = 1f
        scannedCount = totalApps
        statusText = "Scan Complete"
        delay(500) // Brief pause at 100%
        onScanComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Circular Progress Indicator
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(250.dp)
            ) {
                ScanningProgressCircle(progress = animatedProgress)
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Status Text
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            // App Count
            Text(
                text = "$scannedCount of $totalApps apps scanned",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun ScanningProgressCircle(progress: Float) {
    Canvas(modifier = Modifier.size(200.dp)) {
        val strokeWidth = 15.dp.toPx()
        val radius = size.minDimension / 2 - strokeWidth / 2
        
        // Background track (subtle)
        drawCircle(
            color = RoyalBlue.copy(alpha = 0.1f),
            radius = radius,
            style = Stroke(width = strokeWidth)
        )

        // Progress arc
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(RoyalBlue, CyanAccent, RoyalBlue)
            ),
            startAngle = -90f,
            sweepAngle = 360 * progress,
            useCenter = false,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round
            )
        )
    }
}
