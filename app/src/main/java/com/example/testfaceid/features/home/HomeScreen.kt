package com.example.testfaceid.features.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.testfaceid.R
import com.example.testfaceid.Routes
import com.example.testfaceid.extensions.toDimension
import com.example.testfaceid.extensions.toStringResource
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(navController: NavController) {
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    if (!cameraPermissionState.status.isGranted) {
        BuildPermission(cameraPermissionState)
        return
    }


    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = R.string.app_name.toStringResource())
        Spacer(Modifier.height(R.dimen.spacing_big.toDimension()))
        Button(onClick = {
            navController.navigate(Routes.SCAN_SCREEN)
        }) {
            Text(R.string.home_screen_scan_face.toStringResource())
        }
    }
}

@Composable
@OptIn(ExperimentalPermissionsApi::class)
private fun BuildPermission(cameraPermissionState: PermissionState) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (cameraPermissionState.status) {
            is PermissionStatus.Denied -> {
                Text(R.string.face_scan_screen_camera_permission.toStringResource())
                Spacer(Modifier.height(R.dimen.spacing_big.toDimension()))
                Button(onClick = { navigateToSettingsApp(context) }) {
                    Text(R.string.face_scan_screen_button_permission_camera.toStringResource())
                }
            }

            is PermissionStatus.Granted -> {
                Text(R.string.face_scan_screen_camera_permission.toStringResource())
                Spacer(Modifier.height(R.dimen.spacing_big.toDimension()))
                Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                    Text(R.string.face_scan_screen_button_permission_camera.toStringResource())
                }
            }
        }
    }

}


private fun navigateToSettingsApp(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    val uri = Uri.fromParts("package", context.packageName, null)
    intent.data = uri
    context.startActivity(intent)
}