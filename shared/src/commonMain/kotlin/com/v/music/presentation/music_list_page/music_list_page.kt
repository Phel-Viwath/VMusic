package com.v.music.presentation.music_list_page

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v.music.domain.model.Music
import com.v.music.domain.model.PlaybackStates
import com.v.music.domain.model.PlayerState
import com.v.music.domain.model.PlayingMode
import com.v.music.presentation.permission.PermissionsViewModel
import com.v.music.presentation.ui.component.MusicList
import com.v.music.presentation.ui.dialog.AppDialog
import com.v.music.utils.ResourceHandler
import com.v.music.utils.Resources
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.compose.BindEffect
import dev.icerock.moko.permissions.compose.rememberPermissionsControllerFactory
import dev.icerock.moko.permissions.gallery.GALLERY
import dev.icerock.moko.permissions.microphone.RECORD_AUDIO
import dev.icerock.moko.permissions.notifications.REMOTE_NOTIFICATION
import dev.icerock.moko.permissions.storage.STORAGE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun MusicListPage(
    viewModel: MusicViewModel = koinViewModel()
) {
    val factory = rememberPermissionsControllerFactory()
    val controller = remember(factory) { factory.createPermissionsController() }

    BindEffect(controller)

    val permissionsViewModel = remember(controller) {
        PermissionsViewModel(controller)
    }

    val permissionState = permissionsViewModel.state

    val requiredPermissions = remember {
        listOf(
            Permission.STORAGE,
            Permission.GALLERY,
            Permission.RECORD_AUDIO,
            Permission.REMOTE_NOTIFICATION
        )
    }

    // Single source of truth for checking/requesting permissions on launch
    LaunchedEffect(Unit) {
        requiredPermissions.forEach { permissionsViewModel.checkPermission(it) }
    }

    val allGranted = requiredPermissions.all {
        permissionState[it] == PermissionState.Granted
    }

    val anyDeniedAlways = requiredPermissions.any {
        permissionState[it] == PermissionState.DeniedAlways
    }

    val anyDenied = requiredPermissions.any {
        permissionState[it] == PermissionState.Denied
    }

    // Check if we have loaded the status for all required permissions yet
    val allCalculated = requiredPermissions.all { permissionState.containsKey(it) }

    when {
        !allCalculated -> {
            // Wait until Moko finishes checking the initial local states
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        allGranted -> {
            LocalProvider(controller = viewModel) {
                MusicListScreen(
                    onMusicSelected = {},
                    onMenuClick = {}
                )
            }
        }

        anyDeniedAlways -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Required permissions are permanently denied.")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { permissionsViewModel.openSettings() }) {
                        Text("Open Settings")
                    }
                }
            }
        }

        anyDenied -> {
            // Provide an explicit action button instead of an auto-triggering loop!
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("The app needs permissions to access your music library.")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        permissionsViewModel.requestPermission(*requiredPermissions.toTypedArray())
                    }) {
                        Text("Grant Permissions")
                    }
                }
            }
        }

        else -> {
            // Initial state where keys exist but are "NotDetermined"
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Permissions are required to proceed.")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        permissionsViewModel.requestPermission(*requiredPermissions.toTypedArray())
                    }) {
                        Text("Request Access")
                    }
                }
            }
        }
    }
}

@Composable
private fun MusicListScreen(
    modifier: Modifier = Modifier,
    onMusicSelected: (Music) -> Unit = {},
    onMenuClick: (Music) -> Unit
) {
    val controller = LocalMusicListIntentional.current
    val state by controller.state.collectAsStateWithLifecycle()
    val playbackState by controller.playbackState.collectAsStateWithLifecycle()

    val currentMusic = playbackState.currentMusic
    val isPaused = playbackState.isPaused
    val musicList = state.music

    val showDialog = remember { mutableStateOf(false) }
    val errorMessage = remember { mutableStateOf("") }

    Box(
        modifier = modifier
    ) {

        ResourceHandler(
            state = musicList,

            onSuccess = { musicList ->

                MusicList(
                    modifier = Modifier,
                    musicList = musicList,
                    currentMusic = currentMusic,
                    isPaused = isPaused,
                    onMusicSelected = { selectedMusic ->

                        val isPlaying = currentMusic?.id == selectedMusic.id

                        if (!isPlaying) {
                            controller.onHandleIntent(
                                MusicListPageIntent.Intent.OnPlay(
                                    selectedMusic,
                                    musicList
                                )
                            )
                        }

                        onMusicSelected(selectedMusic)
                    },
                    onMenuClick = onMenuClick
                )
            },

            onError = { error ->
                errorMessage.value = error
                showDialog.value = true
            },

            onLoading = {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        )

        AppDialog(
            showDialog = showDialog.value,
            message = errorMessage.value,
            confirmText = "OK",
            onDismiss = { showDialog.value = false },
        )
    }

}

@Composable
private fun LocalProvider(
    controller: MusicListPageIntent,
    content: @Composable () -> Unit
) {
    return CompositionLocalProvider(
        value = LocalMusicListIntentional provides controller,
        content = content
    )
}

@Preview
@Composable
fun MusicListScreenPreview() {

    val controller = remember {
        object : MusicListPageIntent {
            private val curentMusic = Music(
                id = 1001,
                title = "Bohemian Rhapsody",
                artist = "Queen",
                album = "A Night at the Opera",
                albumId = 5001,
                duration = 354000,
                imagePath = null,
                uri = "content://sample/1",
                addDate = Clock.System.now().toEpochMilliseconds(),
            )

            override val state: StateFlow<MusicListState>
                field = MutableStateFlow(
                    MusicListState(
                        music = Resources.Success(
                            listOf(
                                Music(
                                    id = 1001,
                                    title = "Bohemian Rhapsody",
                                    artist = "Queen",
                                    album = "A Night at the Opera",
                                    albumId = 5001,
                                    duration = 354000,
                                    imagePath = null,
                                    uri = "content://sample/1",
                                    addDate = Clock.System.now().toEpochMilliseconds(),
                                    isFavorite = true
                                ),
                                Music(
                                    id = 1002,
                                    title = "Shape of You",
                                    artist = "Ed Sheeran",
                                    album = "÷ (Divide)",
                                    albumId = 5002,
                                    duration = 233000,
                                    imagePath = null,
                                    uri = "content://sample/2",
                                    addDate = Clock.System.now().toEpochMilliseconds(),
                                    isFavorite = false
                                ),
                                Music(
                                    id = 1003,
                                    title = "Blinding Lights",
                                    artist = "The Weeknd",
                                    album = "After Hours",
                                    albumId = 5003,
                                    duration = 200000,
                                    imagePath = null,
                                    uri = "content://sample/3",
                                    addDate = Clock.System.now().toEpochMilliseconds(),
                                    isFavorite = true
                                ),
                                Music(
                                    id = 1004,
                                    title = "Someone Like You",
                                    artist = "Adele",
                                    album = "21",
                                    albumId = 5004,
                                    duration = 285000,
                                    imagePath = null,
                                    uri = "content://sample/4",
                                    addDate = Clock.System.now().toEpochMilliseconds(),
                                    isFavorite = false
                                ),
                                Music(
                                    id = 1005,
                                    title = "Rolling in the Deep",
                                    artist = "Adele",
                                    album = "21",
                                    albumId = 5004,
                                    duration = 228000,
                                    imagePath = null,
                                    uri = "content://sample/5",
                                    addDate = Clock.System.now().toEpochMilliseconds(),
                                    isFavorite = false
                                )
                            )
                        )
                    )
                )
            override val playbackState: StateFlow<PlaybackStates>
                field = MutableStateFlow(
                    PlaybackStates(
                        isPlaying = true,
                        isPaused = false,
                        isLoading = false,
                        currentPosition = 125000L,
                        duration = 354000L,
                        currentMusic = curentMusic,
                        currentIndex = 0,
                        playlist = emptyList(),
                        playingMode = PlayingMode.REPEAT_ALL,
                        playerState = PlayerState.READY,
                        error = null
                    ),
                )

            override fun onHandleIntent(intent: MusicListPageIntent.Intent) {}

        }
    }

    LocalProvider(
        controller = controller
    ) {
        MusicListScreen(
            onMusicSelected = {},
            onMenuClick = {}
        )
    }
}