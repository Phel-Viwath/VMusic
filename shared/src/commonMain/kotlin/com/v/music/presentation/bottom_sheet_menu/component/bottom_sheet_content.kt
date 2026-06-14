package com.v.music.presentation.bottom_sheet_menu.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v.music.domain.model.BottomSheetMenuItem

@Composable
fun BottomSheetContent(
    trackTitle: String,
    menuItems: List<BottomSheetMenuItem>
){
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ){
        item {
            Text(
                text = trackTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(menuItems){ menuItem ->
            BottomSheetMoreMenuItem(
                menuItem = menuItem,
                onClick = {
                    menuItem.action()
                }
            )
        }
    }

}


@Preview
@Composable
private fun BottomSheetContentPreview(){
    val bottomSheetMenuItems = listOf(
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
    BottomSheetContent(
        trackTitle = "Bohemian Rhapsody",
        menuItems = bottomSheetMenuItems
    )
}