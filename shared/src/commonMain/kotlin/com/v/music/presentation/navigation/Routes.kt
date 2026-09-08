package com.v.music.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.v.music.domain.model.Music
import com.v.music.presentation.music_list_page.MusicListScreenRoot
import com.v.music.presentation.ui.component.TabBar
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
sealed interface Route: NavKey

@Serializable data object HomeRoute: Route
@Serializable data class PlaylistMusicRoute(val playlistId: String): Route
@Serializable data object MusicPickerRoute: Route
@Serializable data class AlbumDetailRoute(val albumId: String): Route
@Serializable data object SearchRoute: Route

@OptIn(ExperimentalSerializationApi::class)
private val config = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class){
            subclassesOfSealed<Route>()
        }
    }
}

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(config, HomeRoute)

    NavDisplay(
        modifier = Modifier.systemBarsPadding(),
        backStack = backStack,
        entryProvider = entryProvider {
            entry<HomeRoute> { AppPager() }
            entry<PlaylistMusicRoute> {  }
            entry<MusicPickerRoute> {  }
            entry<AlbumDetailRoute> {  }
            entry<SearchRoute> {  }
        }
    )
}