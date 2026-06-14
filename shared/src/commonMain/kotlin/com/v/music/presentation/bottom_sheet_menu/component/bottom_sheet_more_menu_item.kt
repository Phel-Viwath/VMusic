package com.v.music.presentation.bottom_sheet_menu.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v.music.domain.model.BottomSheetMenuItem

@Composable
fun BottomSheetMoreMenuItem(
    menuItem: BottomSheetMenuItem,
    onClick: () -> Unit
){
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ){
        Row(
            modifier = Modifier.fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ){
            Icon(
                imageVector = menuItem.icon,
                contentDescription = menuItem.title,
                tint = if (menuItem.enable) menuItem.iconTint else Color.Gray,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = menuItem.title,
                fontSize = 16.sp,
                color = if (menuItem.enable) Color.White else Color.Gray,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Preview
@Composable
private fun BottomSheetMoreMenuItemPreview(){
    val item =  BottomSheetMenuItem(
        id = "favorite",
        title = "Favorite",
        icon = Icons.Default.FavoriteBorder,
        iconTint = Color.Green,
        action = {}
    )
    BottomSheetMoreMenuItem(
        menuItem = item,
        onClick = {}
    )
}