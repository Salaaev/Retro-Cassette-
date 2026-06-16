package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroSynthEngine
import com.example.data.AppDatabase
import com.example.data.Playlist
import com.example.data.Track
import com.example.data.TrackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RetroPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TrackRepository
    private val synthEngine = RetroSynthEngine()

    // Database state
    val allTracks: StateFlow<List<Track>>
    val allPlaylists: StateFlow<List<Playlist>>

    // Audio Engine variables
    val isPlaying = synthEngine.isPlaying
    val playbackProgress = synthEngine.playbackProgress
    val currentSeconds = synthEngine.currentSeconds
    val vuLeft = synthEngine.vuLeft
    val vuRight = synthEngine.vuRight

    // Active track selection
    private val _currentTrackIndex = MutableStateFlow(0)
    val currentTrackIndex = _currentTrackIndex.asStateFlow()

    private val _activeTrack = MutableStateFlow<Track?>(null)
    val activeTrack = _activeTrack.asStateFlow()

    // Editor UI state
    private val _isEditing = MutableStateFlow(false)
    val isEditing = _isEditing.asStateFlow()

    private val _activePlaylist = MutableStateFlow<Playlist?>(null)
    val activePlaylist = _activePlaylist.asStateFlow()

    private val _isEditingPlaylist = MutableStateFlow(false)
    val isEditingPlaylist = _isEditingPlaylist.asStateFlow()
    
    private val _playlistToEdit = MutableStateFlow<Playlist?>(null)
    val playlistToEdit = _playlistToEdit.asStateFlow()

    private val _trackToEdit = MutableStateFlow<Track?>(null)
    val trackToEdit = _trackToEdit.asStateFlow()

    private val _currentFilterGenre = MutableStateFlow<String?>(null)
    val currentFilterGenre = _currentFilterGenre.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        val trackDao = db.trackDao()
        val playlistDao = db.playlistDao()
        repository = TrackRepository(trackDao, playlistDao)

        allTracks = repository.allTracks
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
            
        allPlaylists = repository.allPlaylists
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Initialize default presets if DB is empty, then select first track
        viewModelScope.launch {
            if (repository.getCount() == 0) {
                insertDefaultPresets()
            }
            
            // Listen to tracks flow and bind active track
            allTracks.collect { tracksList ->
                if (tracksList.isNotEmpty()) {
                    val index = _currentTrackIndex.value.coerceIn(0, tracksList.size - 1)
                    _currentTrackIndex.value = index
                    val track = tracksList[index]
                    _activeTrack.value = track
                    // Update synthesizer
                    synthEngine.setPreset(track.presetId, track.durationSeconds)
                }
            }
        }
    }

    private suspend fun insertDefaultPresets() {
        // Red Hot Synthwave cassette
        repository.insert(
            Track(
                title = "Neon Horizon",
                artist = "Lumina Shift",
                album = "Grid Runner",
                year = "1984",
                genre = "Synthwave",
                shellColor = "#D32F2F", // Red shell
                labelColor = "#E0F7FA", // Cyan labels
                notes = "Recorded directly from live hardware FM synths. Perfect for neon night cruises.",
                presetId = 1,
                durationSeconds = 180
            )
        )
        // Midnight Chill Lo-fi
        repository.insert(
            Track(
                title = "Midnight Drive",
                artist = "Retro Sunset",
                album = "Highway 101",
                year = "1988",
                genre = "Lo-Fi",
                shellColor = "#1A237E", // Dark indigo shell
                labelColor = "#FFF59D", // Soft yellow label
                notes = "Taped from vintage vinyl. Extra cozy warmth and gentle tape flutter.",
                presetId = 2,
                durationSeconds = 240
            )
        )
        // Cyberpunk industrial green
        repository.insert(
            Track(
                title = "Cyberpunk Grid",
                artist = "Matrix Pulse",
                album = "Netrunner V10",
                year = "1997",
                genre = "Industrial",
                shellColor = "#212121", // Jet black shell
                labelColor = "#A5D6A7", // Pastel acid green label
                notes = "Aggressive digital FM bass loops. Warning: high-density square waves.",
                presetId = 3,
                durationSeconds = 150
            )
        )
        // Cozy classic warmth
        repository.insert(
            Track(
                title = "Cassette Warmth",
                artist = "Tape Whispers",
                album = "Analog Diary",
                year = "1991",
                genre = "Cozy Lo-fi",
                shellColor = "#E65100", // Vintage orange shell
                labelColor = "#EDE7F6", // Light lavender label
                notes = "Scribbled notes: 'Warm acoustic plucks, tape hiss at +3dB.' Play near fireplaces.",
                presetId = 4,
                durationSeconds = 200
            )
        )
    }

    fun selectTrack(index: Int) {
        val list = allTracks.value
        if (index in list.indices) {
            val isAlreadyPlaying = isPlaying.value
            synthEngine.stop() // reset synth
            _currentTrackIndex.value = index
            val track = list[index]
            _activeTrack.value = track
            synthEngine.setPreset(track.presetId, track.durationSeconds)
            if (isAlreadyPlaying) {
                synthEngine.play()
            }
        }
    }

    fun nextTrack() {
        val list = allTracks.value
        val playlist = _activePlaylist.value
        if (list.isNotEmpty()) {
            if (playlist != null) {
                val trackIds = playlist.getTrackIdList()
                val currentTrackId = list[_currentTrackIndex.value].id
                val currentIndexInPlaylist = trackIds.indexOf(currentTrackId)
                if (currentIndexInPlaylist != -1) {
                    val nextTrackId = trackIds[(currentIndexInPlaylist + 1) % trackIds.size]
                    val nextIndexInList = list.indexOfFirst { it.id == nextTrackId }
                    if (nextIndexInList != -1) {
                        selectTrack(nextIndexInList)
                        return
                    }
                }
            }
            val nextIndex = (_currentTrackIndex.value + 1) % list.size
            selectTrack(nextIndex)
        }
    }

    fun previousTrack() {
        val list = allTracks.value
        val playlist = _activePlaylist.value
        if (list.isNotEmpty()) {
            if (playlist != null) {
                val trackIds = playlist.getTrackIdList()
                val currentTrackId = list[_currentTrackIndex.value].id
                val currentIndexInPlaylist = trackIds.indexOf(currentTrackId)
                if (currentIndexInPlaylist != -1) {
                    var prevIndexInPlaylist = currentIndexInPlaylist - 1
                    if (prevIndexInPlaylist < 0) prevIndexInPlaylist = trackIds.size - 1
                    val prevTrackId = trackIds[prevIndexInPlaylist]
                    val prevIndexInList = list.indexOfFirst { it.id == prevTrackId }
                    if (prevIndexInList != -1) {
                        selectTrack(prevIndexInList)
                        return
                    }
                }
            }
            var prevIndex = _currentTrackIndex.value - 1
            if (prevIndex < 0) prevIndex = list.size - 1
            selectTrack(prevIndex)
        }
    }

    // Audio Engine Passthroughs
    fun togglePlay() {
        synthEngine.playButtonClick()
        if (isPlaying.value) {
            synthEngine.pause()
        } else {
            synthEngine.play()
        }
    }

    fun stopPlayback() {
        synthEngine.playButtonClick()
        synthEngine.stop()
    }

    fun fastForwardPlayback() {
        synthEngine.playButtonClick()
        synthEngine.fastForward()
    }

    fun rewindPlayback() {
        synthEngine.playButtonClick()
        synthEngine.rewind()
    }

    fun seekPlaybackTo(seconds: Int) {
        synthEngine.seekTo(seconds)
    }

    // Interactive button audio click
    fun playClickSound() {
        synthEngine.playButtonClick()
    }

    // Metadata management
    fun openAddTrackDialog() {
        _trackToEdit.value = null
        _isEditing.value = true
    }

    fun openEditTrackDialog(track: Track) {
        _trackToEdit.value = track
        _isEditing.value = true
    }

    fun closeDatabaseDialog() {
        _isEditing.value = false
        _trackToEdit.value = null
    }

    fun saveTrack(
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
    ) {
        val existing = _trackToEdit.value
        viewModelScope.launch {
            if (existing != null) {
                // Edit existing track
                val updated = existing.copy(
                    title = title.ifBlank { "Untitled" },
                    artist = artist.ifBlank { "Unknown Artist" },
                    album = album.ifBlank { "Unknown Album" },
                    year = year.ifBlank { "198X" },
                    genre = genre.ifBlank { "Synth" },
                    shellColor = shellColor,
                    labelColor = labelColor,
                    notes = notes,
                    presetId = presetId,
                    durationSeconds = durationSeconds
                )
                repository.update(updated)
            } else {
                // Create new track manually
                val newTrack = Track(
                    title = title.ifBlank { "Untitled" },
                    artist = artist.ifBlank { "Unknown Artist" },
                    album = album.ifBlank { "Unknown Album" },
                    year = year.ifBlank { "198X" },
                    genre = genre.ifBlank { "Synth" },
                    shellColor = shellColor,
                    labelColor = labelColor,
                    notes = notes,
                    presetId = presetId,
                    durationSeconds = durationSeconds
                )
                repository.insert(newTrack)
            }

            // Clean up dialog states
            _isEditing.value = false
            _trackToEdit.value = null

            // Re-sync correct details
            val tracksList = repository.allTracks.stateIn(viewModelScope).value
            if (tracksList.isNotEmpty()) {
                val index = _currentTrackIndex.value.coerceIn(0, tracksList.size - 1)
                val track = tracksList[index]
                _activeTrack.value = track
                synthEngine.setPreset(track.presetId, track.durationSeconds)
            }
        }
    }

    fun deleteTrack(track: Track) {
        viewModelScope.launch {
            val list = allTracks.value
            if (list.size > 1) {
                repository.delete(track)
                // Go to previous track or first if deleting active
                if (_activeTrack.value?.id == track.id) {
                    _currentTrackIndex.value = 0
                }
            }
        }
    }

    fun openAddPlaylistDialog() {
        _playlistToEdit.value = null
        _isEditingPlaylist.value = true
    }

    fun openEditPlaylistDialog(playlist: Playlist) {
        _playlistToEdit.value = playlist
        _isEditingPlaylist.value = true
    }

    fun closePlaylistDialog() {
        _isEditingPlaylist.value = false
        _playlistToEdit.value = null
    }

    fun savePlaylist(name: String, trackIds: String) {
        val existing = _playlistToEdit.value
        viewModelScope.launch {
            if (existing != null) {
                repository.updatePlaylist(existing.copy(name = name, trackIds = trackIds))
            } else {
                repository.insertPlaylist(Playlist(name = name, trackIds = trackIds))
            }
            closePlaylistDialog()
        }
    }

    fun deletePlaylist(playlist: Playlist) {
        viewModelScope.launch {
            repository.deletePlaylist(playlist)
            if (_activePlaylist.value?.id == playlist.id) {
                _activePlaylist.value = null
            }
        }
    }

    fun setActivePlaylist(playlist: Playlist?) {
        _activePlaylist.value = playlist
        if (playlist != null) {
            val trackIds = playlist.getTrackIdList()
            if (trackIds.isNotEmpty()) {
                val list = allTracks.value
                val firstTrackIndex = list.indexOfFirst { it.id == trackIds.first() }
                if (firstTrackIndex != -1) {
                    selectTrack(firstTrackIndex)
                }
            }
        }
    }
}
