package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MechanicalButton(
    label: String,
    icon: ImageVector?,
    isActive: Boolean = false,
    color: Color = Color(0xFFE0E0E0),
    activeColor: Color = Color(0xFFFFB300), // Amber-orange glow when active (e.g., play button)
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState()

    // Determine tactile mechanical depth displacement
    val yOffset = if (isPressed.value || isActive) 3.dp else 0.dp
    val shadowDepth = if (isPressed.value || isActive) 1.dp else 4.dp
    
    val buttonColor = if (isActive) activeColor else color
    val labelColor = if (isActive) Color(0xFF1A1A1A) else Color(0xFF424242)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Physical Button body
        Box(
            modifier = Modifier
                .size(width = 54.dp, height = 50.dp)
                .testTag("mech_btn_${label.lowercase()}")
                .shadow(
                    elevation = shadowDepth,
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                    clip = false
                )
                .offset(y = yOffset)
                .background(
                    color = buttonColor,
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (isActive) Color(0xFFFF8F00) else Color(0x999E9E9E),
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
                )
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null, // Disable default ripple to keep custom physical feel
                    onClick = onClick
                )
                // Draw cool mechanical plastic ridge lines
                .drawBehind {
                    val gripHeight = 8f
                    // Draw a couple of horizontal grooves to give mechanical grip texture
                    drawLine(
                        color = Color(0x33000000),
                        start = Offset(4f, size.height - 24f),
                        end = Offset(size.width - 4f, size.height - 24f),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = Color(0x33000000),
                        start = Offset(4f, size.height - 16f),
                        end = Offset(size.width - 4f, size.height - 16f),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = Color(0x33000000),
                        start = Offset(4f, size.height - 8f),
                        end = Offset(size.width - 4f, size.height - 8f),
                        strokeWidth = 2f
                    )
                    
                    // Highlight on the top edge
                    drawLine(
                        color = Color(0x55FFFFFF),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 3f
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 6.dp), // bias content upwards like physical tape keys
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = labelColor,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    // Back up unicode label if icon is missing
                    Text(
                        text = label,
                        color = labelColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Print text label under physical buttons like "PLAY", "STOP"
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFC8C8C8),
            letterSpacing = 0.5.sp
        )
    }
}
