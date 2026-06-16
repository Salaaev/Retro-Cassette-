package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Playlist
import com.example.data.Track

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistEditor(
    playlistToEdit: Playlist?,
    allTracks: List<Track>,
    onDismiss: () -> Unit,
    onSave: (name: String, trackIds: String) -> Unit
) {
    var name by remember { mutableStateOf(playlistToEdit?.name ?: "") }
    
    // Maintain a list of Track IDs to represent order
    var currentTrackIds by remember {
        mutableStateOf(playlistToEdit?.getTrackIdList()?.toMutableList() ?: mutableListOf<Int>())
    }

    var showAddTrackModal by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .border(2.dp, Color(0xFF1E88E5), RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (playlistToEdit == null) "NEW MIXTAPE" else "EDIT MIXTAPE",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E88E5),
                        fontFamily = FontFamily.Monospace
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "Close", tint = Color.White)
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Mixtape Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF1E88E5),
                        unfocusedBorderColor = Color(0x44FFFFFF),
                        focusedLabelColor = Color(0xFF1E88E5)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TRACKS IN MIX", color = Color(0xFF1E88E5), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { showAddTrackModal = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(Icons.Default.Add, "Add", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Track", fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFF121212), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(currentTrackIds.size) { index ->
                        val trackId = currentTrackIds[index]
                        val track = allTracks.find { it.id == trackId }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF222222), RoundedCornerShape(4.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}.",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                modifier = Modifier.width(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track?.title ?: "Unknown Track ($trackId)",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = track?.artist ?: "-",
                                    color = Color.Gray,
                                    fontSize = 10.sp
                                )
                            }

                            // Reorder Arrows
                            Column {
                                IconButton(
                                    onClick = {
                                        if (index > 0) {
                                            val t = currentTrackIds[index]
                                            currentTrackIds[index] = currentTrackIds[index - 1]
                                            currentTrackIds[index - 1] = t
                                            // Force recompose hack if list reference is same:
                                            currentTrackIds = currentTrackIds.toMutableList()
                                        }
                                    },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowUp, "Up", tint = Color.LightGray)
                                }
                                IconButton(
                                    onClick = {
                                        if (index < currentTrackIds.size - 1) {
                                            val t = currentTrackIds[index]
                                            currentTrackIds[index] = currentTrackIds[index + 1]
                                            currentTrackIds[index + 1] = t
                                            currentTrackIds = currentTrackIds.toMutableList()
                                        }
                                    },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(Icons.Default.KeyboardArrowDown, "Down", tint = Color.LightGray)
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    currentTrackIds.removeAt(index)
                                    currentTrackIds = currentTrackIds.toMutableList()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Close, "Remove", tint = Color.Red)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("CANCEL", color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(name.ifBlank { "Untitled Mix" }, currentTrackIds.joinToString(","))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
                    ) {
                        Text("SAVE MIXTAPE", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showAddTrackModal) {
        AlertDialog(
            onDismissRequest = { showAddTrackModal = false },
            title = { Text("Select Track to Add") },
            text = {
                LazyColumn {
                    items(allTracks) { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentTrackIds.add(track.id)
                                    currentTrackIds = currentTrackIds.toMutableList()
                                    showAddTrackModal = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        ) {
                            Text("${track.title} - ${track.artist}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddTrackModal = false }) {
                    Text("Close")
                }
            }
        )
    }
}
