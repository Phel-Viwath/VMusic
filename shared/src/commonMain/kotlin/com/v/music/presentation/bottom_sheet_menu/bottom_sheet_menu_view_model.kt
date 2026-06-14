package com.v.music.presentation.bottom_sheet_menu

import androidx.lifecycle.viewModelScope
import com.v.music.domain.model.Music
import com.v.music.domain.service.MusicServiceConnection
import com.v.music.domain.use_case.favorite_use_case.FavoriteUseCase
import com.v.music.core.BaseViewModel
import com.v.music.utils.Resources
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class BottomSheetMenuState(
    val isFavorite: Boolean = false,
    val showPlaylist: Boolean = false,
    val showInfo: Boolean = false,
)

sealed interface BottomSheetMenuEffect {
    data class ShowMessage(val message: String) : BottomSheetMenuEffect
    data class ShareMusic(val uri: String) : BottomSheetMenuEffect
    data class DeleteMusic(val music: Music) : BottomSheetMenuEffect
}

class BottomSheetMenuViewModel(
    private val favoriteUseCase: FavoriteUseCase,
    private val connection: MusicServiceConnection,
): BaseViewModel<BottomSheetMenuState>(), BottomSheetMenuIntentional {
    // ── One-shot messages ──────────────────────────────────────────────────
    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    private val _effect = Channel<BottomSheetMenuEffect>(Channel.BUFFERED)

    fun emitMessage(message: String) {
        viewModelScope.launch {
            _message.emit(message)
        }
    }

    private val player get() = connection.player

    override fun initialState(): BottomSheetMenuState = BottomSheetMenuState()

    override val effect: Flow<BottomSheetMenuEffect>
        get() = _effect.receiveAsFlow()

    override fun onHandleIntent(intent: BottomSheetMenuIntentional.Intent) {
        when (intent) {

            is BottomSheetMenuIntentional.Intent.CheckFavorite ->
                checkFavorite(intent.music)

            is BottomSheetMenuIntentional.Intent.ToggleFavorite ->
                toggleFavorite(intent.music)

            is BottomSheetMenuIntentional.Intent.PlayNext -> {
                if (intent.currentQueue.isNotEmpty())
                    player.value?.setPlaylist(intent.currentQueue)
                player.value?.addToPlayNext(intent.music)
            }

            is BottomSheetMenuIntentional.Intent.PlayLast ->
                player.value?.playLast(intent.music)

            is BottomSheetMenuIntentional.Intent.Share ->
                emitMessage("share:${intent.music.uri}")   // consumed by UI via message flow

            is BottomSheetMenuIntentional.Intent.AddToPlaylist ->
                setState { copy(showPlaylist = true) }

            is BottomSheetMenuIntentional.Intent.ShowInfo ->
                setState { copy(showInfo = true) }

            is BottomSheetMenuIntentional.Intent.Delete ->
                deleteMusic(intent.music)

            is BottomSheetMenuIntentional.Intent.DismissPlaylist ->
                setState { copy(showPlaylist = false) }

            is BottomSheetMenuIntentional.Intent.DismissInfo ->
                setState { copy(showInfo = false) }
        }
    }

    // ── Private helpers ────────────────────────────────────────────────────


    private fun checkFavorite(music: Music) {
        viewModelScope.launch {
            val favorite = favoriteUseCase.getFavorByIdUseCase(music.id)
            setState { copy(isFavorite = favorite != null) }
        }
    }

    private fun toggleFavorite(music: Music) {
        viewModelScope.launch {
            if (state.value.isFavorite) {
                favoriteUseCase.removeFavorUseCase(music).collect { resource: Resources<Int> ->
                    handleFavoriteResult(resource, music)
                }
            } else {
                favoriteUseCase.addFavorUseCase(music).collect { resource: Resources<Long> ->
                    handleFavoriteResult(resource, music)
                }
            }
        }
    }

    private fun deleteMusic(music: Music) {
        viewModelScope.launch {
            // Delegate to MusicViewModel via shared use-case so delete
            // permission / result flow is handled in one place.
            emitMessage("delete:${music.id}")
        }
    }

    private fun handleFavoriteResult(resource: Resources<out Any>, music: Music) {
        when (resource) {
            is Resources.Loading -> Unit
            is Resources.Success -> checkFavorite(music)
            is Resources.Error -> {
                setState { copy(isFavorite = !isFavorite) } // revert optimistic update
                emitMessage(resource.message)
            }
        }
    }

}