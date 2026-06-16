package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogVUMeter(
    leftValue: Float, // 0 to 1
    rightValue: Float, // 0 to 1
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Left Channel
        VUDial(value = leftValue, label = "CH - L", modifier = Modifier.weight(1f).height(75.dp))
        Spacer(modifier = Modifier.width(8.dp))
        // Right Channel
        VUDial(value = rightValue, label = "CH - R", modifier = Modifier.weight(1f).height(75.dp))
    }
}

@Composable
fun VUDial(
    value: Float, // 0 to 1
    label: String,
    modifier: Modifier = Modifier
) {
    // Vintage backlit yellow-orange glow background
    val amberBacklight = Color(0xFFFFD180)
    val darkBezel = Color(0xFF1E1E1E)
    val redNeedle = Color(0xFFFF1744)

    Box(
        modifier = modifier
            .border(width = 2.dp, color = Color(0xFF555555), shape = RoundedCornerShape(4.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF3E0), // Sunlit amber paper
                        Color(0xFFFFCC80)
                    )
                ),
                shape = RoundedCornerShape(4.dp)
            )
            .clip(RoundedCornerShape(4.dp))
            .testTag("vu_meter_${label.lowercase().replace(" ", "")}")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Calculate anchor point of the needle (bottom middle of the meter)
            val pivotX = width / 2f
            val pivotY = height * 1.05f
            val maxNeedleLength = height * 0.95f

            // 1. Draw dial scale divisions
            val numTicks = 9
            val startAngle = 210.0 // left side in degrees
            val endAngle = 330.0 // right side in degrees
            val totalAngleRange = endAngle - startAngle

            // Ticks arc
            drawArc(
                color = Color(0xFF424242),
                startAngle = startAngle.toFloat(),
                sweepAngle = totalAngleRange.toFloat(),
                useCenter = false,
                style = Stroke(width = 1.5f),
                topLeft = Offset(width * 0.1f, height * 0.15f),
                size = Size(width * 0.8f, height * 1.2f)
            )

            // Dynamic color tick marks (black for quiet, red for clipping)
            for (i in 0 until numTicks) {
                val fraction = i.toFloat() / (numTicks - 1)
                val angle = startAngle + (fraction * totalAngleRange)
                val angleRad = Math.toRadians(angle)
                
                val innerRadius = height * 0.72f
                val outerRadius = height * 0.82f
                
                val startX = pivotX + (innerRadius * cos(angleRad)).toFloat()
                val startY = pivotY + (innerRadius * sin(angleRad)).toFloat()
                val endX = pivotX + (outerRadius * cos(angleRad)).toFloat()
                val endY = pivotY + (outerRadius * sin(angleRad)).toFloat()

                // High DB is red (fraction exceeds 0.7, e.g. above 0dB is in the redzone)
                val color = if (fraction > 0.75f) redNeedle else Color(0xFF212121)
                val thickness = if (fraction > 0.75f) 4f else 2.5f

                drawLine(
                    color = color,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = thickness,
                    cap = StrokeCap.Round
                )
            }

            // High volume danger overload arc (Red Zone)
            drawArc(
                color = redNeedle,
                startAngle = (startAngle + 0.75f * totalAngleRange).toFloat(),
                sweepAngle = (0.25f * totalAngleRange).toFloat(),
                useCenter = false,
                style = Stroke(width = 4f),
                topLeft = Offset(width * 0.1f, height * 0.15f),
                size = Size(width * 0.8f, height * 1.2f)
            )

            // 2. Draw static labels like dB scale markings
            // Standard VU scale: -20, -10, -5, -3, 0, +3
            // Since drawIntoCanvas / text layout in Compose Canvas is complex, we layout standard pointers
            
            // 3. Draw Needle position based on value, adding some physics inertia
            // Angle range
            val targetAngle = startAngle + (value * totalAngleRange)
            val targetRad = Math.toRadians(targetAngle)

            val needleEndX = pivotX + (maxNeedleLength * cos(targetRad)).toFloat()
            val needleEndY = pivotY + (maxNeedleLength * sin(targetRad)).toFloat()

            drawLine(
                color = redNeedle,
                start = Offset(pivotX, pivotY - 4f), // Offset pivot hub slightly
                end = Offset(needleEndX, needleEndY),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )

            // 4. Draw central black needle hub/pivot cap
            drawCircle(
                color = darkBezel,
                radius = 12f,
                center = Offset(pivotX, pivotY)
            )
            drawCircle(
                color = Color(0xFFECEFF1),
                radius = 5f,
                center = Offset(pivotX, pivotY)
            )
        }

        // Subtitle labels centered inside Dial (e.g., "dB" and "CH - L")
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "dB",
                color = Color(0x66000000),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = label,
                color = Color(0xFF4E342E),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp
            )
        }
    }
}
