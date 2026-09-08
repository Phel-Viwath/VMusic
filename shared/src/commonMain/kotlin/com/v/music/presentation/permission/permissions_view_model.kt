package com.v.music.presentation.permission

import androidx.lifecycle.viewModelScope
import com.v.music.core.BaseViewModel
import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.RequestCanceledException
import dev.icerock.moko.permissions.microphone.RECORD_AUDIO
import dev.icerock.moko.permissions.notifications.REMOTE_NOTIFICATION
import dev.icerock.moko.permissions.storage.STORAGE
import kotlinx.coroutines.launch

class PermissionsViewModel(
    private val controller: PermissionsController
) : BaseViewModel<PermissionUiState>(), PermissionIntent {

    private val requiredPermissions = listOf(
        Permission.STORAGE,
        Permission.RECORD_AUDIO,
        Permission.REMOTE_NOTIFICATION
    )

    override fun initialState(): PermissionUiState = PermissionUiState.Idle

    override fun onHandleIntent(intent: PermissionIntent.Intent) {
        when(intent){
            is PermissionIntent.Intent.CheckPermissions -> checkPermission()
            is PermissionIntent.Intent.RequestPermissions -> requestPermissions()
            is PermissionIntent.Intent.OpenSettings -> controller.openAppSettings()
        }
    }

    private fun checkPermission(){
        viewModelScope.launch {
            val states = requiredPermissions.map { permission ->
                controller.getPermissionState(permission)
            }
            when{
                states.all { it == PermissionState.Granted } -> setState { PermissionUiState.Granted }
                states.any { it == PermissionState.DeniedAlways } -> setState { PermissionUiState.DeniedAlways }
                states.any { it == PermissionState.Denied } -> setState { PermissionUiState.Denied }
                else -> setState { PermissionUiState.NotDetermined }
            }
        }
    }
    private fun requestPermissions() {
        viewModelScope.launch {
            try {
                requiredPermissions.forEach { permission ->
                    controller.providePermission(permission)
                }
                setState { PermissionUiState.Granted }
            } catch (_: DeniedException) {
                setState { PermissionUiState.Denied }
            } catch (_: DeniedAlwaysException) {
                setState { PermissionUiState.DeniedAlways }
            } catch (_: RequestCanceledException) {
                setState { PermissionUiState.Denied }
            }
        }
    }

}