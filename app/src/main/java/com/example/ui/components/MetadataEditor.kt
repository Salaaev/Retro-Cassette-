package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Track

@Composable
fun MetadataEditor(
    trackToEdit: Track?, // Null means we are adding a brand new track manually
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        artist: String,
        album: String,
        year: String,
        genre: String,
        shellColor: String,
        labelColor: String,
        notes: String,
        presetId: Int,
        durationSeconds: Int
    ) -> Unit
) {
    // Standard Retro Colors Preset palettes (Shell & Label pairings)
    val colorPalettes = listOf(
        Pair("#D32F2F", "#E0F7FA"), // Red & Cyan (Retro Neon)
        Pair("#1A237E", "#FFF59D"), // Indigo & Yellow (Sunset Midnight)
        Pair("#212121", "#A5D6A7"), // Space Noir & Acid Green (Cyberpunk)
        Pair("#E65100", "#EDE7F6"), // Warm Orange & Lavender (Classic)
        Pair("#3E2723", "#FFD54F"), // Brown Wood & Amber Gold (70s Vintage)
        Pair("#006064", "#FFE082"), // Dark Teal & Soft Gold (Nostalgic Jazz)
        Pair("#FFFFFF", "#263238")  // Pure White & Dark Metal (Modern Slate)
    )

    // Synth Preset arrangements descriptions
    val presets = listOf(
        Triple(1, "Neon Horizon", "Pulse-width high BPM Synthwave"),
        Triple(2, "Midnight Drive", "Cozy, warm vinyl lo-fi beats"),
        Triple(3, "Cyberpunk Grid", "High-density sci-fi arpeggiator"),
        Triple(4, "Cassette Warmth", "Calm acoustic plucks + tape hiss")
    )

    // Interactive States holding fields values
    var title by remember { mutableStateOf(trackToEdit?.title ?: "") }
    var artist by remember { mutableStateOf(trackToEdit?.artist ?: "") }
    var album by remember { mutableStateOf(trackToEdit?.album ?: "") }
    var year by remember { mutableStateOf(trackToEdit?.year ?: "") }
    var genre by remember { mutableStateOf(trackToEdit?.genre ?: "") }
    var shellColor by remember { mutableStateOf(trackToEdit?.shellColor ?: "#37474F") }
    var labelColor by remember { mutableStateOf(trackToEdit?.labelColor ?: "#ECEFF1") }
    var notes by remember { mutableStateOf(trackToEdit?.notes ?: "") }
    var presetId by remember { mutableStateOf(trackToEdit?.presetId ?: 1) }
    var durationSeconds by remember { mutableStateOf(trackToEdit?.durationSeconds ?: 180) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .border(2.dp, Color(0xFFFFB300), RoundedCornerShape(12.dp))
                .testTag("metadata_editor_dialog"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Drawer Style
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (trackToEdit == null) "MANUAL METADATA LOG" else "EDIT CASSETTE LOGS",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFB300),
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Configure virtual tape tracks & physics",
                            fontSize = 9.sp,
                            color = Color(0xFFB0BEC5)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }

                Divider(color = Color(0x33FFFFFF), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                // Scrollable content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Title Input
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Song/Tape Title") },
                        placeholder = { Text("e.g. Neon Horizon") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB300),
                            unfocusedBorderColor = Color(0x44FFFFFF),
                            focusedLabelColor = Color(0xFFFFB300)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("metadata_input_title")
                    )

                    // Artist Input
                    OutlinedTextField(
                        value = artist,
                        onValueChange = { artist = it },
                        label = { Text("Artist Name") },
                        placeholder = { Text("e.g. Lumina Shift") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB300),
                            unfocusedBorderColor = Color(0x44FFFFFF),
                            focusedLabelColor = Color(0xFFFFB300)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("metadata_input_artist")
                    )

                    // Group Album, Year, Genre on a row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = album,
                            onValueChange = { album = it },
                            label = { Text("Album") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFFB300),
                                unfocusedBorderColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier.weight(1.2f)
                        )

                        OutlinedTextField(
                            value = year,
                            onValueChange = { year = it },
                            label = { Text("Year") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFFB300),
                                unfocusedBorderColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = genre,
                            onValueChange = { genre = it },
                            label = { Text("Genre") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFFB300),
                                unfocusedBorderColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = durationSeconds.toString(),
                            onValueChange = { durationSeconds = it.toIntOrNull() ?: 120 },
                            label = { Text("Tape duration SECs") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFFB300),
                                unfocusedBorderColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Cassette physical Tape Aesthetics
                    Text(
                        text = "SELECT CASSETTE SHELL & LABEL COLORS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB300)
                    )

                    // Preview Swatches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        colorPalettes.forEach { (sc, lc) ->
                            val sCol = Color(android.graphics.Color.parseColor(sc))
                            val lCol = Color(android.graphics.Color.parseColor(lc))
                            val isSelected = shellColor == sc && labelColor == lc

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(sCol)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color(0xFFFFB300) else Color(0x33FFFFFF),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .clickable {
                                        shellColor = sc
                                        labelColor = lc
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                // Miniature label center inside color palette selector
                                Box(
                                    modifier = Modifier
                                        .size(width = 16.dp, height = 8.dp)
                                        .background(lCol)
                                )
                            }
                        }
                    }

                    // Synth Sound Preset selection
                    Text(
                        text = "SELECT SYNTHESIZER PRESET ARRANGEMENT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB300)
                    )

                    presets.forEach { (pId, pName, pDesc) ->
                        val isSelected = presetId == pId

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isSelected) Color(0xFF333333) else Color(0xFF262626),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = Color(0xFFFFB300),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { presetId = pId }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { presetId = pId },
                                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFFFB300))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "PRESET $pId: $pName",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = pDesc,
                                    fontSize = 9.sp,
                                    color = Color(0xFF90A4AE)
                                )
                            }
                        }
                    }

                    // Scribbled insert card Notes / J-Card Scribble
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("J-Card / Sleeve Scribbled Notes") },
                        placeholder = { Text("Write some nostalgic diary notes about this mixtape...") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB300),
                            unfocusedBorderColor = Color(0x44FFFFFF)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "CANCEL", color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                title,
                                artist,
                                album,
                                year,
                                genre,
                                shellColor,
                                labelColor,
                                notes,
                                presetId,
                                durationSeconds
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFB300),
                            contentColor = Color(0xFF1E1E1E)
                        ),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = if (trackToEdit == null) "ADD MIXTAPE" else "SAVE CHANGES",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
