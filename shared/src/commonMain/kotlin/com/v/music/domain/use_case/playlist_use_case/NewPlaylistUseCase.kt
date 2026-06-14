package com.v.music.domain.use_case.playlist_use_case

import com.v.music.domain.model.Playlist
import com.v.music.domain.repository.MusicRepository
import com.v.music.utils.Resources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class NewPlaylistUseCase (
    private val repository: MusicRepository
) {
    operator fun invoke(playlist: Playlist): Flow<Resources<Boolean>> = flow {
        emit(Resources.Loading())
        try {
            repository.newPlayList(playlist)
            emit(Resources.Success(true))
        }catch (e: Exception) {
            emit(Resources.Error(e.message ?: "Failed to create playlist"))
        }
    }
}