package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class Track(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String,
    val album: String,
    val year: String,
    val genre: String,
    val shellColor: String = "#37474F", // Dark slate grey default
    val labelColor: String = "#ECEFF1", // Light paper default
    val notes: String = "",
    val presetId: Int = 1, // 1 to 4 for our custom synthesized tracks
    val durationSeconds: Int = 180
)
