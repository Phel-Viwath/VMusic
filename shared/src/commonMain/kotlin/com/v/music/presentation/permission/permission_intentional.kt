package com.v.music.presentation.permission

import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.StateFlow

sealed interface PermissionUiState{
    data object Idle : PermissionUiState
    data object Granted : PermissionUiState
    data object Denied : PermissionUiState
    data object DeniedAlways : PermissionUiState
    data object NotDetermined : PermissionUiState
}

sealed interface PermissionIntent {

    val state: StateFlow<PermissionUiState>

    fun onHandleIntent(intent: Intent)

    sealed class Intent {
        data object CheckPermissions : Intent()
        data object RequestPermissions : Intent()
        data object OpenSettings : Intent()
    }
}

val LocalPermissionIntentional = compositionLocalOf<PermissionIntent> {
    error("No permission local provide")
}