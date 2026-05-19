package com.majasociet.practisecameravideocapturekotlin.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.majasociet.practisecameravideocapturekotlin.R
import com.majasociet.practisecameravideocapturekotlin.data.CaptureMode
import com.majasociet.practisecameravideocapturekotlin.ui.viewmodel.AppViewModel
import com.majasociet.practisecameravideocapturekotlin.ui.widgets.ActionButtons
import com.majasociet.practisecameravideocapturekotlin.ui.widgets.CameraPreview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

// Step 1: App entry composable that gates camera UI behind permissions.
// Step 2: Show loading, permission dialog, or capture screen based on state.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    appModel: AppViewModel
){
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val appState = appModel.appState.collectAsStateWithLifecycle().value

    // Step 3: Re-check runtime permissions and sync results to UI state.
    fun checkPermissions(){
        val cameraPermissionGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        val microphonePermissionGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        // 1. Storage check condition for Scoped Storage (Android 10+)
        val storagePermissionGranted = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            true // Android 10+ does not need WRITE_EXTERNAL_STORAGE for saving media files anymore
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }

        // If all are granted, showDialog becomes false and disappears!
        val isGranted = cameraPermissionGranted && microphonePermissionGranted && storagePermissionGranted

        showDialog = !isGranted
        appModel.updatePermissionState(isGranted)
        appModel.updateLoadingState(isLoading = false)
    }

    // 2. Adjust the requested permissions array dynamically
    val permissionsToRequest = remember {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        } else {
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        checkPermissions()
    }

    LaunchedEffect(Unit) {
        checkPermissions()
    }

    if(appState.isLoading){
        LoadingScreen()
    } else {
        if(showDialog) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("Permission dialog") },
                text = { Text("We need you to allow the camera and microphone permissions to use this app.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            // 3. Launch with the filtered array
                            requestPermissionLauncher.launch(permissionsToRequest)
                        }
                    ) {
                        Text("Confirm")
                    }
                },

            )
        }

        CaptureScreen(appModel = appModel)
    }
}