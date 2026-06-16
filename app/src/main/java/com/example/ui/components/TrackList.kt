package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Track

@Composable
fun TrackList(
    tracks: List<Track>,
    activeIndex: Int,
    isPlaying: Boolean,
    onTrackSelect: (Int) -> Unit,
    onTrackEdit: (Track) -> Unit,
    onTrackDelete: (Track) -> Unit,
    onAddTrackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        // Shelf Header & Add Track Button (Manually add metadata database records)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween, // Just custom space-between style
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CASSETTE SHELF",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC8C8C8),
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${tracks.size} Virtual Tapes Stored",
                    fontSize = 10.sp,
                    color = Color(0x99FFFFFF)
                )
            }

            // The absolute highest-priority manual button to add metadata manually
            Button(
                onClick = onAddTrackClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFB300), // Nostalgic Yellow-Amber Accent
                    contentColor = Color(0xFF1E1E1E)
                ),
                shape = RoundedCornerShape(6.dp),
                elevation = ButtonDefaults.buttonElevation(6.dp),
                modifier = Modifier
                    .testTag("add_track_metadata_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Track",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "MANUAL ADD METADATA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Nostalgic Wooden/Plastic library slot holder
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF161616), shape = RoundedCornerShape(8.dp))
                .border(2.dp, Color(0xFF292929), shape = RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            itemsIndexed(tracks) { index, track ->
                val isActive = index == activeIndex
                val shellColorHex = track.shellColor
                
                // Real color parsing
                val baseShellColor = remember(shellColorHex) {
                    try { Color(android.graphics.Color.parseColor(shellColorHex)) }
                    catch (e: Exception) { Color(0xFF37474F) }
                }

                val baseLabelColor = remember(track.labelColor) {
                    try { Color(android.graphics.Color.parseColor(track.labelColor)) }
                    catch (e: Exception) { Color(0xFFECEFF1) }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(if (isActive) 3.dp else 1.dp, RoundedCornerShape(6.dp))
                        .background(
                            color = if (isActive) Color(0xFF2C2C2C) else Color(0xFF212121),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .border(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) Color(0xFFFFB300) else Color(0x33FFFFFF),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onTrackSelect(index) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mini tape representation icon coloring
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 24.dp)
                            .background(baseShellColor, shape = RoundedCornerShape(3.dp))
                            .border(1.dp, Color(0x44FFFFFF), shape = RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ribbon window representation
                        Box(
                            modifier = Modifier
                                .size(width = 16.dp, height = 8.dp)
                                .background(baseLabelColor, shape = RoundedCornerShape(1.dp))
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Title / info
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = track.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) Color(0xFFFFB300) else Color(0xFFE2E2E2),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.artist} • ${track.genre}",
                            fontSize = 10.sp,
                            color = Color(0x99FFFFFF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Status pill
                    if (isActive && isPlaying) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Playing",
                            tint = Color(0xFF00FF66),
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Music",
                            tint = Color(0x33FFFFFF),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Raw action toolbar: Edit Metadata and Delete cassette logs!
                    IconButton(
                        onClick = { onTrackEdit(track) },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("edit_track_icon_${track.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Metadata",
                            tint = Color(0xFFB0BEC5),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = { onTrackDelete(track) },
                        enabled = tracks.size > 1, // Require at least 1 track in DB to maintain integrity
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("delete_track_icon_${track.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = if (tracks.size > 1) Color(0xFFEF5350) else Color(0xFF555555),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
