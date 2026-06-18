package com.v.music.presentation.permission

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.RequestCanceledException
import kotlinx.coroutines.launch

class PermissionsViewModel(
    private val controller: PermissionsController
): ViewModel() {

    var state by mutableStateOf<Map<Permission, PermissionState>>(emptyMap())
        private set

    fun checkPermission(permission: Permission) {
        viewModelScope.launch {
            val permissionState = controller.getPermissionState(permission)
            state = state + (permission to permissionState)
        }
    }

    fun requestPermission(vararg permission: Permission) {
        viewModelScope.launch {
            permission.forEach { permission ->
                val permissionState = try {
                    controller.providePermission(permission)
                    PermissionState.Granted
                } catch (_: DeniedAlwaysException) {
                    PermissionState.DeniedAlways
                } catch (_: DeniedException) {
                    PermissionState.Denied
                } catch (_: RequestCanceledException) {
                    PermissionState.NotDetermined
                }

                state = state + (permission to permissionState)
            }
        }
    }
    fun openSettings() {
        controller.openAppSettings()
    }
}