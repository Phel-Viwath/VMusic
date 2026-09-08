package com.v.music.presentation.permission

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.icerock.moko.permissions.compose.BindEffect
import dev.icerock.moko.permissions.compose.rememberPermissionsControllerFactory

@Composable
fun PermissionGate(
    content: @Composable () -> Unit
) {
    val factory = rememberPermissionsControllerFactory()
    val controller = remember(factory) { factory.createPermissionsController() }

    BindEffect(controller)

    val permissionsViewModel = remember(controller) {
        PermissionsViewModel(controller)
    }

    val uiState by permissionsViewModel.state.collectAsStateWithLifecycle()

    LocalProvider(permissionsViewModel) {
        LaunchedEffect(uiState) {
            when (uiState) {
                PermissionUiState.Idle -> {
                    permissionsViewModel.onHandleIntent(PermissionIntent.Intent.CheckPermissions)
                }
                PermissionUiState.NotDetermined -> {
                    permissionsViewModel.onHandleIntent(PermissionIntent.Intent.RequestPermissions)
                }
                else -> Unit
            }
        }

        when (uiState) {
            PermissionUiState.Granted -> content()
            PermissionUiState.Denied -> {
                PermissionGateScaffold(
                    message = "The app needs permissions to access your music library.",
                    buttonText = "Grant Permissions",
                    onAction = {
                        permissionsViewModel.onHandleIntent(PermissionIntent.Intent.RequestPermissions)
                    }
                )
            }
            PermissionUiState.DeniedAlways -> {
                PermissionGateScaffold(
                    message = "Required permissions are permanently denied.",
                    buttonText = "Open Settings",
                    onAction = {
                        permissionsViewModel.onHandleIntent(PermissionIntent.Intent.OpenSettings)
                    }
                )
            }
            else -> {}
        }
    }

}

@Composable
private fun LocalProvider(
    controller: PermissionIntent,
    content: @Composable () -> Unit
) = CompositionLocalProvider(
    value = LocalPermissionIntentional provides controller,
    content = content
)

@Composable
private fun PermissionGateScaffold(
    message: String,
    buttonText: String,
    onAction: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAction) {
                Text(buttonText)
            }
        }
    }
}
