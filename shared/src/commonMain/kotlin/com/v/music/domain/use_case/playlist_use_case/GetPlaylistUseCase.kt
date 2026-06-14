package com.v.music.domain.use_case.playlist_use_case

import com.v.music.domain.model.Playlist
import com.v.music.domain.repository.MusicRepository
import com.v.music.utils.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetPlaylistUseCase (
    private val repository: MusicRepository
){
    operator fun invoke(id: Long): Flow<Resources<Playlist>> = flow {
        emit(Resources.Loading())
        try {
            val playlist = repository.getPlaylist(id)
            if (playlist != null) emit(Resources.Success(playlist))
            else emit(Resources.Error("Playlist not found"))
        } catch (e: Exception) {
            emit(Resources.Error(e.message ?: "Unknown error"))
        }
    }
}