package com.v.music.presentation.permission

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment

@Composable
fun PermissionScreen(
    onGrantPermission: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Storage permission is required to access your music")

        Button(
            onClick = onGrantPermission
        ) {
            Text("Grant Permission")
        }
    }
}