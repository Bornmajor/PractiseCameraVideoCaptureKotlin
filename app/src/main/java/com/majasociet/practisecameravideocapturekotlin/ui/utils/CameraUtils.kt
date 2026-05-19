package com.majasociet.practisecameravideocapturekotlin.ui.utils
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.media.MediaActionSound
import android.provider.MediaStore
import android.util.Log
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Locale

// Step 1: Build photo output metadata and destination in MediaStore.
// Step 2: Trigger CameraX capture and surface success/error callbacks.
fun capturePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onPhotoCaptured: (String) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    // Optional: Play a shutter click sound when the photo is captured
    val sound = MediaActionSound()
    sound.load(MediaActionSound.SHUTTER_CLICK)
    // 1. Create a unique file name using a timestamp
    val name = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
        .format(System.currentTimeMillis())

    // 2. Set up metadata for Android's MediaStore (saves directly to Gallery)
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, name)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraX-Image")
    }

    // 3. Create the output options object containing file configurations
    val outputOptions = ImageCapture.OutputFileOptions.Builder(
        context.contentResolver,
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    ).build()

    // 4. Trigger the physical hardware shutter
    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val savedUri = outputFileResults.savedUri.toString()
                Log.d("CameraX", "Photo capture succeeded: $savedUri")
                sound.play(MediaActionSound.SHUTTER_CLICK)
                onPhotoCaptured(savedUri)
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraX", "Photo capture failed: ${exception.message}", exception)
                onError(exception)
            }
        }
    )
}

@SuppressLint("MissingPermission") // Ensure RECORD_AUDIO is granted before calling this
// Step 1: Build video output metadata and gallery destination.
// Step 2: Start CameraX recording and forward lifecycle events to caller.
fun startVideoRecording(
    context: Context,
    videoCapture: VideoCapture<Recorder>,
    onRecordingEvent: (VideoRecordEvent) -> Unit
): Recording {
    // 1. Setup file name and gallery target path
    val name = "Video-" + SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
        .format(System.currentTimeMillis())

    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, name)
        put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
        put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/CameraX-Video")
    }

    val mediaStoreOutputOptions = MediaStoreOutputOptions
        .Builder(context.contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
        .setContentValues(contentValues)
        .build()

    // 2. Prepare and start the recording session with Audio enabled
    return videoCapture.output
        .prepareRecording(context, mediaStoreOutputOptions)
        .withAudioEnabled()
        .start(ContextCompat.getMainExecutor(context)) { recordEvent ->
            // 3. This listener watches the stream state (Start, Pause, Finalize)
            onRecordingEvent(recordEvent)
        }
}