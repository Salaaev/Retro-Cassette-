package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Track
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RetroCassetteTape(
    track: Track?,
    isPlaying: Boolean,
    progress: Float, // 0.0f to 1.0f
    isFast: Boolean = false, // FF or REW speed
    isBackwards: Boolean = false, // is Rewinding
    modifier: Modifier = Modifier
) {
    // Colors of cassette
    val baseShellColorHex = track?.shellColor ?: "#37474F" // Dark slate grey default
    val baseLabelColorHex = track?.labelColor ?: "#ECEFF1" // Light paper default

    val shellColor = remember(baseShellColorHex) {
        try { Color(android.graphics.Color.parseColor(baseShellColorHex)) }
        catch (e: Exception) { Color(0xFF37474F) }
    }

    val labelColor = remember(baseLabelColorHex) {
        try { Color(android.graphics.Color.parseColor(baseLabelColorHex)) }
        catch (e: Exception) { Color(0xFFECEFF1) }
    }

    // Spin animation: drives rotation angle of reels
    val infiniteTransition = rememberInfiniteTransition(label = "tapeRotation")
    
    // Choose rotation duration speed (2000ms normal, 400ms for fast-forward/rewind)
    val duration = when {
        isFast -> 400
        isPlaying -> 2000
        else -> 0
    }

    val rotationAngle by if (duration > 0) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = if (isBackwards) -360f else 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spinAngle"
        )
    } else {
        remember { androidx.compose.runtime.mutableStateOf(0f) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.6f) // Cassette ratio roughly 1.6:1
            .background(Color(0xFF0F0F0F), shape = RoundedCornerShape(12.dp))
            .border(2.dp, Color(0xFF4A4A4A), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("compact_cassette_tape"),
        contentAlignment = Alignment.Center
    ) {
        val width = maxWidth
        val height = maxHeight

        // 1. Massive Cassette Shell Plastic Case
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(shellColor, shape = RoundedCornerShape(8.dp))
                .border(2.dp, Color(0x66FFFFFF), shape = RoundedCornerShape(8.dp))
        ) {
            // Draw cassette 3D screw details and notches
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sc = size.width
                val sh = size.height

                // Draw tiny screws in 4 corners
                val screwRadius = 6f
                val screwColor = Color(0xFF90A4AE)
                drawCircle(screwColor, screwRadius, Offset(16f, 16f))
                drawCircle(screwColor, screwRadius, Offset(sc - 16f, 16f))
                drawCircle(screwColor, screwRadius, Offset(16f, sh - 16f))
                drawCircle(screwColor, screwRadius, Offset(sc - 16f, sh - 16f))

                // Screw horizontal lines
                drawLine(Color(0xFF546E7A), Offset(12f, 16f), Offset(20f, 16f), 2f)
                drawLine(Color(0xFF546E7A), Offset(sc - 20f, 16f), Offset(sc - 12f, 16f), 2f)

                // Draw bottom angled base cutout (trapezoidal typical of compact cassettes)
                val cutoutPath = Path().apply {
                    moveTo(sc * 0.22f, sh)
                    lineTo(sc * 0.26f, sh - sh * 0.12f)
                    lineTo(sc * 0.74f, sh - sh * 0.12f)
                    lineTo(sc * 0.78f, sh)
                    close()
                }
                drawPath(cutoutPath, Color(0x33000000))
                drawPath(cutoutPath, Color(0xAA212121), style = Stroke(width = 3f))
            }

            // 2. Central Paper Label Sticker with scribbled text
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .fillMaxHeight(0.72f)
                    .align(Alignment.Center)
                    .padding(bottom = 6.dp)
                    .background(labelColor, shape = RoundedCornerShape(4.dp))
                    .border(1.dp, Color(0x55000000), shape = RoundedCornerShape(4.dp))
            ) {
                // Background paper lines/stripes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val lh = size.height
                    val lw = size.width

                    // Red accent stripe representing Side A or vintage brand
                    drawRect(
                        color = Color(0xFFD32F2F),
                        topLeft = Offset(0f, lh * 0.12f),
                        size = Size(lw, lh * 0.08f)
                    )
                    // Blue accent stripe
                    drawRect(
                        color = Color(0xFF1976D2),
                        topLeft = Offset(0f, lh * 0.20f),
                        size = Size(lw, lh * 0.04f)
                    )

                    // Write marker lines for title/artist
                    drawLine(Color(0x22000000), Offset(lw * 0.1f, lh * 0.45f), Offset(lw * 0.9f, lh * 0.45f), 1.5f)
                    drawLine(Color(0x22000000), Offset(lw * 0.1f, lh * 0.58f), Offset(lw * 0.9f, lh * 0.58f), 1.5f)
                }

                // Handwritten title representation
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 12.dp, end = 12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "A" Side sign
                        Text(
                            text = "A",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF3E2723),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        
                        Column {
                            // Manual Metadata: Title
                            Text(
                                text = track?.title?.uppercase() ?: "NO TAPE EJECTED",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Cursive, // marker look
                                fontStyle = FontStyle.Italic,
                                color = Color(0xFF263238),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            
                            // Manual Metadata: Artist
                            Text(
                                text = track?.artist?.uppercase() ?: "TAP EJECT / ADD METADATA",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF455A64),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 3. Central Window cut-out revealing tape roll reels
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .fillMaxWidth(0.55f)
                        .fillMaxHeight(0.42f)
                        .background(Color(0xFF0A0A0A), shape = RoundedCornerShape(4.dp))
                        .border(1.5.dp, Color(0xFF455A64), shape = RoundedCornerShape(4.dp))
                ) {
                    // Draw Reel spools inside window
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cw = size.width
                        val ch = size.height

                        // Centers of Left & Right spools
                        val leftSpoolCenterX = cw * 0.28f
                        val rightSpoolCenterX = cw * 0.72f
                        val spoolCenterY = ch * 0.5f

                        val baseSpoolRadius = ch * 0.35f

                        // Physical brown magnetic tape roll around spools!
                        // As track progress moves, tape goes from left spool to right spool!
                        // Left spool tape volume decreases, right spool tape volume increases.
                        val leftProgressVolume = (1f - progress).coerceIn(0f, 1f)
                        val rightProgressVolume = progress.coerceIn(0f, 1f)

                        val maxAddedTapeRadius = baseSpoolRadius * 0.8f
                        val leftTapeRadius = baseSpoolRadius + (maxAddedTapeRadius * leftProgressVolume)
                        val rightTapeRadius = baseSpoolRadius + (maxAddedTapeRadius * rightProgressVolume)

                        // Draw Magnetic Tape (Brown cylinders)
                        val tapeColor = Color(0xFF5D4037)
                        drawCircle(tapeColor, leftTapeRadius, Offset(leftSpoolCenterX, spoolCenterY))
                        drawCircle(tapeColor, rightTapeRadius, Offset(rightSpoolCenterX, spoolCenterY))

                        // Draw white plastic gear hubs
                        val hubColor = Color(0xFFECEFF1)
                        drawCircle(hubColor, baseSpoolRadius, Offset(leftSpoolCenterX, spoolCenterY))
                        drawCircle(hubColor, baseSpoolRadius, Offset(rightSpoolCenterX, spoolCenterY))

                        // Draw sprocket teeth inside spools
                        val teethCount = 6
                        val teethInnerRadius = baseSpoolRadius * 0.4f
                        val teethOuterRadius = baseSpoolRadius * 0.65f

                        // Rotation transform for spin animation!
                        withTransform({
                            rotate(rotationAngle, pivot = Offset(leftSpoolCenterX, spoolCenterY))
                        }) {
                            // Left Hub teeth
                            for (t in 0 until teethCount) {
                                val angleRad = Math.toRadians((t * 360f / teethCount).toDouble())
                                drawLine(
                                    color = Color(0xFF78909C),
                                    start = Offset(
                                        leftSpoolCenterX + (teethInnerRadius * cos(angleRad)).toFloat(),
                                        spoolCenterY + (teethInnerRadius * sin(angleRad)).toFloat()
                                    ),
                                    end = Offset(
                                        leftSpoolCenterX + (teethOuterRadius * cos(angleRad)).toFloat(),
                                        spoolCenterY + (teethOuterRadius * sin(angleRad)).toFloat()
                                    ),
                                    strokeWidth = 4f
                                )
                            }
                            // Inner cut circle
                            drawCircle(Color(0xFF0A0A0A), teethInnerRadius, Offset(leftSpoolCenterX, spoolCenterY))
                        }

                        withTransform({
                            rotate(rotationAngle, pivot = Offset(rightSpoolCenterX, spoolCenterY))
                        }) {
                            // Right Hub teeth
                            for (t in 0 until teethCount) {
                                val angleRad = Math.toRadians((t * 360f / teethCount).toDouble())
                                drawLine(
                                    color = Color(0xFF78909C),
                                    start = Offset(
                                        rightSpoolCenterX + (teethInnerRadius * cos(angleRad)).toFloat(),
                                        spoolCenterY + (teethInnerRadius * sin(angleRad)).toFloat()
                                    ),
                                    end = Offset(
                                        rightSpoolCenterX + (teethOuterRadius * cos(angleRad)).toFloat(),
                                        spoolCenterY + (teethOuterRadius * sin(angleRad)).toFloat()
                                    ),
                                    strokeWidth = 4f
                                )
                            }
                            // Inner cut circle
                            drawCircle(Color(0xFF0A0A0A), teethInnerRadius, Offset(rightSpoolCenterX, spoolCenterY))
                        }

                        // Transparent plastic protective sheen highlight lines diagonally
                        drawLine(
                            color = Color(0x22FFFFFF),
                            start = Offset(0f, 0f),
                            end = Offset(cw, ch),
                            strokeWidth = 10f
                        )
                        drawLine(
                            color = Color(0x33FFFFFF),
                            start = Offset(cw * 0.2f, 0f),
                            end = Offset(cw * 0.5f, ch),
                            strokeWidth = 3f
                        )
                    }
                }
            }

            // Draw compact logo text
            Text(
                text = "STEREO TAPE / METADATA LOG",
                fontSize = 7.sp,
                color = Color(0xAAFFFFFF),
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }
    }
}
