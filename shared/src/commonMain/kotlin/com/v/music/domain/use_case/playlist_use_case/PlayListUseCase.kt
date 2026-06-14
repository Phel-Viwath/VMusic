package com.v.music.domain.use_case.playlist_use_case

data class PlayListUseCase(
    val newPlaylistUseCase: NewPlaylistUseCase,
    val deletePlaylistUseCase: DeletePlaylistUseCase,
    val getPlaylistUseCase: GetPlaylistUseCase,
    val getPlaylistsUseCase: GetPlaylistsUseCase
)
