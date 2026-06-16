package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.ui.RetroPlayerViewModel
import com.example.ui.components.AnalogVUMeter
import com.example.ui.components.CassetteCounter
import com.example.ui.components.MechanicalButton
import com.example.ui.components.MetadataEditor
import com.example.ui.components.PlaylistEditor
import com.example.ui.components.PlaylistList
import com.example.ui.components.RetroCassetteTape
import com.example.ui.components.RetroVisualizer
import com.example.ui.components.TrackList
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: RetroPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    containerColor = Color(0xFF121212) // Noir backing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        RetroPlayerApp(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun RetroPlayerApp(viewModel: RetroPlayerViewModel) {
    // Collect StateFlow states from the centralized ViewModel
    val tracks by viewModel.allTracks.collectAsState()
    val playlists by viewModel.allPlaylists.collectAsState()
    val activeTrack by viewModel.activeTrack.collectAsState()
    val activeIndex by viewModel.currentTrackIndex.collectAsState()
    val activePlaylist by viewModel.activePlaylist.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val progress by viewModel.playbackProgress.collectAsState()
    val currentSeconds by viewModel.currentSeconds.collectAsState()
    val vuLeft by viewModel.vuLeft.collectAsState()
    val vuRight by viewModel.vuRight.collectAsState()
    val isEditing by viewModel.isEditing.collectAsState()
    val trackToEdit by viewModel.trackToEdit.collectAsState()
    val isEditingPlaylist by viewModel.isEditingPlaylist.collectAsState()
    val playlistToEdit by viewModel.playlistToEdit.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Tracks, 1 = Playlists
    
    // Determine fast speed states to drive tape graphics
    val isFF = isPlaying && progress > 0f && viewModel.vuLeft.value == 0f // simple approximation
    // We can also just read the speed or render based on progress

    // Retro wooden aluminum hi-fi cabinet theme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E)) // Dark cabinet
            .drawBehind {
                // Draw warm brown wood panel borders on the left and right edges for absolute nostalgic class!
                drawRoundRect(
                    color = Color(0xFF4E342E), // Rich mahogany wood grain color
                    topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                    size = androidx.compose.ui.geometry.Size(16f, size.height),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color(0xFF4E342E),
                    topLeft = androidx.compose.ui.geometry.Offset(size.width - 16f, 0f),
                    size = androidx.compose.ui.geometry.Size(16f, size.height),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Hi-Fi Decal Header Label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "VINTAGE CASSETTE DECK",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFFB300), // Nostalgic Gold
                    letterSpacing = 1.sp
                )
                Text(
                    text = "PROCEDURAL FM SYNTHESIS • MODEL RT-1980",
                    fontSize = 8.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF90A4AE),
                    letterSpacing = 0.5.sp
                )
            }
            
            // Retro circular metallic power button
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFEF5350), Color(0xFFB71C1C)) // Glowing ruby
                        ),
                        shape = androidx.compose.foundation.shape.CircleShape
                    )
                    .border(1.dp, Color(0x66FFFFFF), androidx.compose.foundation.shape.CircleShape)
            )
        }

        Divider(color = Color(0x33FFFFFF), thickness = 2.dp, modifier = Modifier.padding(bottom = 6.dp))

        // 2. Analog VU Meters & Digital Counter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF151515), shape = RoundedCornerShape(6.dp))
                .border(1.5.dp, Color(0xFF292929), shape = RoundedCornerShape(6.dp))
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Analog Bounce (bounces to sound if playing)
            AnalogVUMeter(
                leftValue = if (isPlaying) vuLeft else 0f,
                rightValue = if (isPlaying) vuRight else 0f,
                modifier = Modifier.weight(1.3f)
            )
            
            Spacer(modifier = Modifier.width(8.dp))

            // LED glow index counter
            CassetteCounter(
                seconds = currentSeconds,
                isActive = isPlaying,
                modifier = Modifier.weight(0.9f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3a. New Retro Music Visualizer
        RetroVisualizer(
            isPlaying = isPlaying,
            vuLeft = vuLeft,
            vuRight = vuRight
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3b. Compact Cassette Tape Bay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1F1F1F), Color(0xFF111111))
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                .border(2.dp, Color(0xFF2A2A2A), shape = RoundedCornerShape(10.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            // Cassette Tape View with actual dynamic metadata written on label
            RetroCassetteTape(
                track = activeTrack,
                isPlaying = isPlaying,
                progress = progress
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Analog Seek / Tuning Slider (Looks like vintage tuner radio scale!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111111), shape = RoundedCornerShape(4.dp))
                .border(1.dp, Color(0xFF2C2C2C), shape = RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TAPE RUNTIME PROGRESS",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "REEL BIAS: ${(progress * 100).toInt()}%",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFB300),
                    fontFamily = FontFamily.Monospace
                )
            }
            
            Slider(
                value = progress,
                onValueChange = {
                    val duration = activeTrack?.durationSeconds ?: 180
                    viewModel.seekPlaybackTo((it * duration).toInt())
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFFFB300), // Tuning marker
                    activeTrackColor = Color(0xFFFFB300),
                    inactiveTrackColor = Color(0xFF333333)
                ),
                modifier = Modifier.height(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 5. Tactical Transport Mechanical Tape Keys
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF2D2D2D), Color(0xFF1A1A1A))
                    ),
                    shape = RoundedCornerShape(6.dp)
                )
                .border(2.dp, Color(0xFF3A3A3A), shape = RoundedCornerShape(6.dp))
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // EJECT Key (opens manual metadata editor to add new tape records custom)
            MechanicalButton(
                label = "EJECT",
                icon = Icons.Default.KeyboardArrowUp,
                color = Color(0xFFD32F2F), // Red key matches classic Walkman eject button!
                onClick = { viewModel.openAddTrackDialog() }
            )

            // REW Key
            MechanicalButton(
                label = "REW",
                icon = Icons.Default.FastRewind,
                onClick = { viewModel.rewindPlayback() }
            )

            // PLAY Key
            MechanicalButton(
                label = "PLAY",
                icon = Icons.Default.PlayArrow,
                isActive = isPlaying && !isFF,
                activeColor = Color(0xFF00FF66), // Glowing green when playing
                onClick = { viewModel.togglePlay() }
            )

            // PAUSE Key
            MechanicalButton(
                label = "PAUSE",
                icon = Icons.Default.Pause,
                onClick = { viewModel.togglePlay() }
            )

            // STOP Key
            MechanicalButton(
                label = "STOP",
                icon = Icons.Default.Stop,
                onClick = { viewModel.stopPlayback() }
            )

            // FF Key
            MechanicalButton(
                label = "FF",
                icon = Icons.Default.FastForward,
                onClick = { viewModel.fastForwardPlayback() }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // J-Card Liner Notes scribbled info
        activeTrack?.notes?.let { noteStr ->
            if (noteStr.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFAEC), shape = RoundedCornerShape(4.dp)) // Warm paper slip
                        .border(1.dp, Color(0xFFD7CCC8), shape = RoundedCornerShape(4.dp))
                        .padding(6.dp)
                ) {
                    Text(
                        text = "Mixtape Liner Notes: \"$noteStr\"",
                        fontSize = 10.sp,
                        color = Color(0xFF5D4037),
                        fontFamily = FontFamily.Cursive,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 6. Cassette Shelf Slots Rack
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF161616),
            contentColor = Color(0xFFFFB300),
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = Color(0xFFFFB300),
                    height = 2.dp
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("ALL TRACKS", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                unselectedContentColor = Color.Gray
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("MIXTAPES", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                unselectedContentColor = Color.Gray
            )
        }
        
        if (selectedTab == 0) {
            TrackList(
                tracks = tracks,
                activeIndex = activeIndex,
                isPlaying = isPlaying,
                onTrackSelect = { index ->
                    viewModel.selectTrack(index)
                },
                onTrackEdit = { track ->
                    viewModel.openEditTrackDialog(track)
                },
                onTrackDelete = { track ->
                    viewModel.deleteTrack(track)
                },
                onAddTrackClick = {
                    viewModel.openAddTrackDialog()
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            PlaylistList(
                playlists = playlists,
                activePlaylist = activePlaylist,
                onPlaylistSelect = { playlist -> viewModel.setActivePlaylist(playlist) },
                onPlaylistEdit = { playlist -> viewModel.openEditPlaylistDialog(playlist) },
                onPlaylistDelete = { playlist -> viewModel.deletePlaylist(playlist) },
                onAddPlaylistClick = { viewModel.openAddPlaylistDialog() },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // 7. Manual Metadata Logger Full Dialogue Modal (popup when Adding/Editing tapes manually)
    if (isEditing) {
        MetadataEditor(
            trackToEdit = trackToEdit,
            onDismiss = { viewModel.closeDatabaseDialog() },
            onSave = { title, artist, album, year, genre, shellColor, labelColor, notes, presetId, duration ->
                viewModel.saveTrack(title, artist, album, year, genre, shellColor, labelColor, notes, presetId, duration)
            }
        )
    }
    
    // 8. Playlist Editor Modal
    if (isEditingPlaylist) {
        PlaylistEditor(
            playlistToEdit = playlistToEdit,
            allTracks = tracks,
            onDismiss = { viewModel.closePlaylistDialog() },
            onSave = { name, trackIds -> viewModel.savePlaylist(name, trackIds) }
        )
    }
}
