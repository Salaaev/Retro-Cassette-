package com.example.data

import kotlinx.coroutines.flow.Flow

class TrackRepository(private val trackDao: TrackDao, private val playlistDao: PlaylistDao) {
    val allTracks: Flow<List<Track>> = trackDao.getAllTracks()
    val allPlaylists: Flow<List<Playlist>> = playlistDao.getAllPlaylists()

    suspend fun getTrackById(id: Int): Track? = trackDao.getTrackById(id)

    suspend fun insert(track: Track): Long = trackDao.insertTrack(track)

    suspend fun update(track: Track) = trackDao.updateTrack(track)

    suspend fun delete(track: Track) = trackDao.deleteTrack(track)

    suspend fun getCount(): Int = trackDao.getCount()

    suspend fun insertPlaylist(playlist: Playlist) = playlistDao.insertPlaylist(playlist)
    suspend fun updatePlaylist(playlist: Playlist) = playlistDao.updatePlaylist(playlist)
    suspend fun deletePlaylist(playlist: Playlist) = playlistDao.deletePlaylist(playlist)
}
