package com.v.music

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.v.music.presentation.navigation.AppNavigation
import com.v.music.presentation.permission.PermissionGate
import com.v.music.presentation.ui.theme.VMusicTheme

@Composable
@Preview
fun App() {
    VMusicTheme (
        darkTheme = isSystemInDarkTheme()
    ){
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .fillMaxSize(),
        ) {
            PermissionGate {
                AppNavigation()
            }
        }
    }
}