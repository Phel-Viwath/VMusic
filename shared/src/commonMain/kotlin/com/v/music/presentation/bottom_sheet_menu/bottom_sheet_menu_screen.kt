package com.v.music.presentation.bottom_sheet_menu

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.QueuePlayNext
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v.music.domain.model.BottomSheetMenuItem
import com.v.music.domain.model.Music
import com.v.music.presentation.bottom_sheet_menu.component.MoreBottomSheet
import com.v.music.presentation.ui.dialog.InfoDialog

@Composable
fun ShowBottomSheetMenu(
    isVisible: Boolean,
    music: Music,
    currentQueue: List<Music>,
    onDismiss: () -> Unit,
) {

    val controller = LocalBottomSheetMenuIntentional.current
    val state by controller.state.collectAsStateWithLifecycle()

    val showPlaylist = state.showPlaylist
    val showInfo = state.showInfo

    val isFavorite = state.isFavorite

    // Check favorite when open
    LaunchedEffect(isVisible, music.id) {
        controller.onHandleIntent(
            BottomSheetMenuIntentional.Intent.CheckFavorite(music)
        )
    }

    // Handle Effects
    LaunchedEffect(Unit) {
        controller.effect.collect { effect ->

            when (effect) {

                is BottomSheetMenuEffect.ShowMessage -> {
                    // Platform message handler
                }

                is BottomSheetMenuEffect.ShareMusic -> {
                    // Platform share handler
                }

                is BottomSheetMenuEffect.DeleteMusic -> {
                    // Platform delete handler
                }
            }
        }
    }

    MoreBottomSheet(
        isVisible = isVisible,
        onDismiss = onDismiss,
        music = music,
        menuItems = listOf(

            BottomSheetMenuItem(
                id = "favorite",
                title = "Favorite",
                icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                iconTint = if (isFavorite) Color.Green else Color.White,

                action = {
                    controller.onHandleIntent(
                        BottomSheetMenuIntentional.Intent.ToggleFavorite(music)
                    )
                }
            ),

            BottomSheetMenuItem(
                id = "play_next",
                title = "Play Next",
                icon = Icons.Default.QueuePlayNext,
                action = {
                    controller.onHandleIntent(
                        BottomSheetMenuIntentional.Intent.PlayNext(
                            music,
                            currentQueue
                        )
                    )
                    onDismiss()
                }
            ),

            BottomSheetMenuItem(
                id = "play_last",
                title = "Play Last",
                icon = Icons.Default.PlayCircleFilled,
                action = {
                    controller.onHandleIntent(
                        BottomSheetMenuIntentional.Intent.PlayLast(music)
                    )
                    onDismiss()
                }
            ),

            BottomSheetMenuItem(
                id = "share_song",
                title = "Share",
                icon = Icons.Default.Share,
                action = {
                    controller.onHandleIntent(
                        BottomSheetMenuIntentional.Intent.Share(music)
                    )
                }
            ),

            BottomSheetMenuItem(
                id = "add_to",
                title = "Add to",
                icon = Icons.Default.Add,
                action = {
                    controller.onHandleIntent(
                        BottomSheetMenuIntentional.Intent.AddToPlaylist(music)
                    )
                }
            ),

            BottomSheetMenuItem(
                id = "info",
                title = "Info",
                icon = Icons.Default.Info,
                action = {
                    controller.onHandleIntent(
                        BottomSheetMenuIntentional.Intent.ShowInfo(music)
                    )
                }
            ),

            BottomSheetMenuItem(
                id = "delete_song",
                title = "Delete",
                icon = Icons.Default.Delete,
                action = {
                    controller.onHandleIntent(
                        BottomSheetMenuIntentional.Intent.Delete(music)
                    )
                    onDismiss()
                }
            )
        )
    )

    BottomSheetPlaylist(
        isVisible = showPlaylist,
        music = music,
        onDismiss = {
            controller.onHandleIntent(
                BottomSheetMenuIntentional.Intent.DismissPlaylist
            )
        }
    )

    InfoDialog(
        isVisible = showInfo,
        music = music,
        onDismiss = {
            controller.onHandleIntent(
                BottomSheetMenuIntentional.Intent.DismissInfo
            )
        }
    )
}

@Composable
private fun LocalProvider(
    controller: BottomSheetMenuIntentional,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalBottomSheetMenuIntentional provides controller
    ){
        content()
    }
}