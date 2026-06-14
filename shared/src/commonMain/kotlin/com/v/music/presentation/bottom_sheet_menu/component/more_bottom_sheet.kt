package com.v.music.presentation.bottom_sheet_menu.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.v.music.domain.model.BottomSheetMenuItem
import com.v.music.domain.model.Music


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreBottomSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    music: Music,
    menuItems: List<BottomSheetMenuItem>,
    modifier: Modifier = Modifier
){

    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    LaunchedEffect(key1 = isVisible){
        if (isVisible)
            bottomSheetState.show()
        else
            bottomSheetState.hide()
    }

    if (isVisible){
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = bottomSheetState,
            modifier = modifier
        ){
            BottomSheetContent(
                trackTitle = music.title,
                menuItems = menuItems
            )
        }
    }

}

@Preview
@Composable
private fun MoreBottomSheetPreview(){
    val music = Music(
        id = 1001,
        title = "Bohemian Rhapsody",
        artist = "Queen",
        album = "A Night at the Opera",
        albumId = 5001,
        duration = 354000, // 5:54
        imagePath = null,
        uri = "content://sample",
        addDate = 1234567890L
    )
    val bottomSheetMenuItem = listOf(
        BottomSheetMenuItem(
            id = "favorite",
            title = "Favorite",
            icon = Icons.Default.FavoriteBorder,
            iconTint = Color.Green,
            action = {}
        ),
        BottomSheetMenuItem(
            id = "play_next",
            title = "Play Next",
            icon = Icons.Default.ArrowDownward,
            action = {}
        ),
        BottomSheetMenuItem(
            id = "play_last",
            title = "Play Last",
            icon = Icons.Default.Replay,
            action = {}
        ),
        BottomSheetMenuItem(
            id = "share_song",
            title = "Share",
            icon = Icons.Default.Share,
            action = {}
        ),
        BottomSheetMenuItem(
            id = "add_to",
            title = "Add to",
            icon = Icons.Default.Add,
            action = {}
        ),
        BottomSheetMenuItem(
            id = "info",
            title = "Info",
            icon = Icons.Default.Info,
            action = {}
        ),
        BottomSheetMenuItem(
            id = "delete_song",
            title = "Delete",
            icon = Icons.Default.Delete,
            action = {}
        )
    )
    MoreBottomSheet(
        isVisible = true,
        onDismiss = {},
        music = music,
        menuItems = bottomSheetMenuItem,
        modifier = Modifier.fillMaxWidth()
    )
}
