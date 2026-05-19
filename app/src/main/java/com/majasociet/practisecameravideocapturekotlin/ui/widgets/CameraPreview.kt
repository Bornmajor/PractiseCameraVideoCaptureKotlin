package com.majasociet.practisecameravideocapturekotlin.ui.widgets

import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.view.PreviewView
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

// Step 1: Build and bind CameraX preview, photo, and video use-cases.
// Step 2: Return capture use-case references back to parent screen via callbacks.
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    cameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA,
    onImageCaptureCreated: (ImageCapture) -> Unit,
    onVideoCaptureCreated: (VideoCapture<Recorder>) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 1. Initialize the PreviewView component (The actual surface UI)
    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            // Keeps the aspect ratio intact without stretching
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    // Remember the ImageCapture instance so it survives recompositions
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    // 1. Create a Recorder and wrap it inside a VideoCapture use-case
    val videoCapture = remember {
        val qualitySelector = QualitySelector.from(
            Quality.HD,
            FallbackStrategy.higherQualityOrLowerThan(Quality.HD)
        )
        val recorder = Recorder.Builder()
            .setQualitySelector(qualitySelector)
            .build()
        VideoCapture.withOutput(recorder)
    }

    // 2. Use AndroidView to embed the XML view into our Composable tree
    AndroidView(
        factory = { previewView },
        modifier = modifier.fillMaxSize()
    ) { _ ->
        // 3. Obtain the CameraProvider asynchronously
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            // 4. Configure the live feed preview use-case
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            try {
                // 5. Unbind any existing active use cases before rebinding
                cameraProvider.unbindAll()

                // 6. Bind the camera session to the Android lifecycle
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture,
                    videoCapture
                )

                onImageCaptureCreated(imageCapture)
                onVideoCaptureCreated(videoCapture)
            } catch (e: Exception) {
                Log.e("CameraPreview", "Camera binding failed", e)
            }

        }, ContextCompat.getMainExecutor(context)) // Runs safely on the main UI thread
    }
}