package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val trackIds: String = "" // Comma-separated list of track IDs
) {
    fun getTrackIdList(): List<Int> {
        if (trackIds.isEmpty()) return emptyList()
        return trackIds.split(",").mapNotNull { it.toIntOrNull() }
    }
}
