package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun RetroVisualizer(
    isPlaying: Boolean,
    vuLeft: Float,
    vuRight: Float,
    modifier: Modifier = Modifier
) {
    var time by remember { mutableStateOf(0f) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            time += 0.05f
            delay(32) // ~30 fps update
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color(0xFF0A0A0A), RoundedCornerShape(6.dp))
            .border(2.dp, Color(0xFF222222), RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(50.dp)) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f
            
            // Grid background
            for (i in 0..5) {
                drawLine(
                    color = Color(0x3300FF66),
                    start = Offset(0f, i * height / 5),
                    end = Offset(width, i * height / 5),
                    strokeWidth = 1f
                )
            }
            
            val path = Path()
            path.moveTo(0f, centerY)
            
            val points = 100
            val maxAmplitude = (height / 2f) * 0.8f
            
            // Generate oscilloscope-like wave based on VU meters
            val avgVu = (vuLeft + vuRight) / 2f
            val amplitude = if (isPlaying) (avgVu * maxAmplitude) + 4f else 1f
            
            for (i in 0..points) {
                val x = (i.toFloat() / points) * width
                val noise = if (isPlaying) Random.nextFloat() * 0.1f * amplitude else 0f
                val y = centerY + sin(time * 5f + i * 0.3f) * amplitude * sin(i * 0.08f) + noise
                path.lineTo(x, y)
            }
            
            drawPath(
                path = path,
                color = Color(0xFF00FF66), // Glowing retro phosphor green
                style = Stroke(width = 3f)
            )
        }
    }
}
