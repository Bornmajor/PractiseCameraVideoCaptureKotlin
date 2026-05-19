package com.majasociet.practisecameravideocapturekotlin.ui

import androidx.camera.core.ImageCapture
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.majasociet.practisecameravideocapturekotlin.R
import com.majasociet.practisecameravideocapturekotlin.data.CaptureMode
import com.majasociet.practisecameravideocapturekotlin.ui.utils.ToastUtils
import com.majasociet.practisecameravideocapturekotlin.ui.utils.capturePhoto
import com.majasociet.practisecameravideocapturekotlin.ui.viewmodel.AppViewModel
import com.majasociet.practisecameravideocapturekotlin.ui.widgets.ActionButtons
import com.majasociet.practisecameravideocapturekotlin.ui.widgets.CameraPreview
import kotlinx.coroutines.flow.collectLatest

// Step 1: Main camera screen that composes preview, timer, and capture controls.
// Step 2: Collect state/events from ViewModel and forward user actions back.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureScreen(
    appModel: AppViewModel
){
    // Keep a lifecycle-aware snapshot of screen state for Compose rendering.
    val appState = appModel.appState.collectAsStateWithLifecycle().value
    // Android context is required for CameraX actions and toast display.
    val context = LocalContext.current
    // State to hold reference to the bound imageCapture
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCaptureRef by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }

    // Step 3: Observe one-off UI events (toasts).
    LaunchedEffect(Unit) {
        appModel.uiEvent.collectLatest {
            event ->
            when(event){
                is AppViewModel.UIEvent.ShowToast -> {
                    ToastUtils.show(context, event.message)
                }
            }
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    IconButton(
                        onClick = {
                           appModel.toggleCameraSelector()
                        }
                    ) {
                        Icon(
                            modifier = Modifier.size(40.dp),
                            painter = painterResource(R.drawable.baseline_flip_camera_android_24),
                            contentDescription = "Switch Camera",
                            tint = Color.White
                        )

                    }
                },
                // Show recording timer only while the user is in video mode.
                actions = {
                    if(appState.captureMode == CaptureMode.video)
                        Text(
                            text = appState.recordingTime,
                            modifier = Modifier.padding(16.dp),
                            color = Color.Red
                        )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )


            )
        }
    ) {
            innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
                .fillMaxSize().
                background(
                    color = Color.Black
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(0.75f)
            ){
                // Bind CameraX use-cases and keep latest references for action callbacks.
                CameraPreview(
                    cameraSelector = appState.cameraSelector,
                    onImageCaptureCreated = {
                        // Save photo use-case reference when preview binding is ready.
                        captureInstance ->
                        imageCaptureRef = captureInstance
                    },
                    onVideoCaptureCreated = { videoCaptureInstance ->
                        // Save video use-case reference so record/stop can use it.
                        videoCaptureRef = videoCaptureInstance
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier.fillMaxWidth().weight(0.25f)
            ){
                // Step 4: Wire camera action callbacks to ViewModel intents.
                ActionButtons(
                    selectedCaptureMode = appState.captureMode,
                    onChangeCaptureMode = {
                        appModel.onChangeCaptureMode(it)
                    },
                    appModel = appModel,
                    onCapturePhoto = {
                        appModel.onCapturePhoto(
                            imageCaptureRef = imageCaptureRef,
                                context = context
                        )
                    },
                    onRecordVideo = {
                        appModel.onRecordVideo(
                            videoCaptureRef = videoCaptureRef,
                            context = context
                        )
                    }
                )

            }

        }


    }
}