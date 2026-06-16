package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CassetteCounter(
    seconds: Int,
    isActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    
    // Format digital counter (e.g., "02:45")
    val timeString = String.format("%02d:%02d", mins, secs)

    // Formatted Index Counter (popular on real cassette players as tape index, e.g. "042")
    val indexUnits = (seconds * 0.42f).toInt() % 1000
    val indexString = String.format("%03d", indexUnits)

    val ledActiveColor = Color(0xFF00FF66) // Glowing synth green
    val ledInactiveColor = Color(0xFF003311) // Dull background segment LCD
    val ledBg = Color(0xFF07140B) // Dark glowing green enclosure

    Row(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(4.dp))
            .border(1.5.dp, Color(0xFF333333), RoundedCornerShape(4.dp))
            .background(ledBg, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("digital_led_counter"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Index counter or digital clock
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = 12.dp)
        ) {
            Text(
                text = "INDEX",
                color = Color(0xFF78909C),
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = indexString,
                color = if (isActive) ledActiveColor else Color(0xFF1E523A),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
        }

        // Main Timer counter
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "COUNTER",
                color = Color(0xFF78909C),
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = timeString,
                color = if (isActive) ledActiveColor else ledInactiveColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
        }
    }
}
