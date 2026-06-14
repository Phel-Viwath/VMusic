package com.v.music.presentation.bottom_sheet_menu

import androidx.compose.runtime.compositionLocalOf
import com.v.music.domain.model.Music
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface BottomSheetMenuIntentional {

    val state: StateFlow<BottomSheetMenuState>

    val effect: Flow<BottomSheetMenuEffect>

    fun onHandleIntent(intent: Intent)

    sealed class Intent {
        data class CheckFavorite(val music: Music) : Intent()
        data class ToggleFavorite(val music: Music) : Intent()
        data class PlayNext(val music: Music, val currentQueue: List<Music>) : Intent()
        data class PlayLast(val music: Music) : Intent()
        data class Share(val music: Music) : Intent()
        data class AddToPlaylist(val music: Music) : Intent()
        data class ShowInfo(val music: Music) : Intent()
        data class Delete(val music: Music) : Intent()
        object DismissPlaylist : Intent()
        object DismissInfo : Intent()
    }

}

val LocalBottomSheetMenuIntentional =
    compositionLocalOf<BottomSheetMenuIntentional> { error("No BottomSheetMenuIntentional provided") }