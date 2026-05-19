package com.majasociet.practisecameravideocapturekotlin.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.majasociet.practisecameravideocapturekotlin.data.CaptureMode
import com.majasociet.practisecameravideocapturekotlin.ui.utils.capturePhoto
import com.majasociet.practisecameravideocapturekotlin.ui.utils.startVideoRecording
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

// Step 1: Holds camera UI state and exposes actions the UI can trigger.
// Step 2: Coordinates timer updates, photo capture, and video recording lifecycle.
class AppViewModel: ViewModel() {

    // Tracks the active timer coroutine so we can stop/reset cleanly.
    private var timerJob: Job? = null;
    // Backing mutable state; UI reads the exposed immutable StateFlow below.
    private val _appState = MutableStateFlow(
        AppState()
    )

    val appState: StateFlow<AppState> = _appState.asStateFlow()



    fun onChangeCaptureMode(mode: CaptureMode) {
        _appState.value = _appState.value.copy(captureMode = mode)
        // Stop and reset timer when switching back to photo mode.
        if (mode == CaptureMode.photo) {
            stopCounter(resetTime = true)
        }
    }

    sealed class UIEvent{
        data class ShowToast(val message:String): UIEvent()
    }

    private val _uiEvent = Channel<UIEvent>()

    val uiEvent = _uiEvent.receiveAsFlow();

    // Converts CameraX numeric finalize codes into user-friendly messages.
    private fun mapVideoRecordError(error: Int): String {
        return when (error) {
            VideoRecordEvent.Finalize.ERROR_NONE -> "No error"
            VideoRecordEvent.Finalize.ERROR_UNKNOWN -> "Unknown recording error"
            VideoRecordEvent.Finalize.ERROR_FILE_SIZE_LIMIT_REACHED -> "File size limit reached"
            VideoRecordEvent.Finalize.ERROR_INSUFFICIENT_STORAGE -> "Insufficient storage space"
            VideoRecordEvent.Finalize.ERROR_SOURCE_INACTIVE -> "Camera source became inactive"
            VideoRecordEvent.Finalize.ERROR_INVALID_OUTPUT_OPTIONS -> "Invalid output options"
            VideoRecordEvent.Finalize.ERROR_ENCODING_FAILED -> "Video encoding failed"
            VideoRecordEvent.Finalize.ERROR_RECORDER_ERROR -> "Recorder internal error"
            VideoRecordEvent.Finalize.ERROR_NO_VALID_DATA -> "No valid video data captured"
            VideoRecordEvent.Finalize.ERROR_DURATION_LIMIT_REACHED -> "Duration limit reached"
            VideoRecordEvent.Finalize.ERROR_RECORDING_GARBAGE_COLLECTED -> "Recording object was released unexpectedly"
            else -> "Unrecognized recording error code: $error"
        }
    }

//    fun startRecording() {
//         startCounter()
//    }
//
//    fun stopRecording() {
//        stopCounter(resetTime = true)
//    }

    // Step 3: Starts a 1-second ticker used for recording duration display.
    fun startCounter() {
        if (_appState.value.isRecording) return

        timerJob?.cancel()
        _appState.value = _appState.value.copy(
            isRecording = true,
            elapsedSeconds = 0L
        )

        timerJob = viewModelScope.launch {
            while (isActive && _appState.value.isRecording) {
                delay(1_000)
                _appState.value = _appState.value.copy(
                    elapsedSeconds = _appState.value.elapsedSeconds + 1L
                )
            }
        }
    }

    // Step 4: Stops timer loop and optionally resets elapsed time back to zero.
    fun stopCounter(resetTime: Boolean = false) {
        timerJob?.cancel()
        timerJob = null
        _appState.value = _appState.value.copy(
            isRecording = false,
            elapsedSeconds = if (resetTime) 0L else _appState.value.elapsedSeconds
        )
    }

    // Startup permission checks drive this loading flag in App().
    fun updateLoadingState(isLoading: Boolean){
        _appState.update { currentState ->
            currentState.copy(isLoading = isLoading)
        }
    }
    // Mirrors runtime permission result so UI can gate camera actions.
    fun updatePermissionState(isGranted: Boolean){
        _appState.update { currentState ->
            currentState.copy(isPermissionGranted = isGranted)
        }
    }

    // Step 5: Requests a still image capture and emits result messages.
    fun onCapturePhoto(imageCaptureRef: ImageCapture?,context: Context){
        _appState.update {
            it.copy(
                canUseCamera = false
            )
        }
        imageCaptureRef?.let { imageCapture ->
            capturePhoto(
                context = context,
                imageCapture = imageCapture,
                onPhotoCaptured = { uri ->
                        viewModelScope.launch {
                            _uiEvent.send(UIEvent.ShowToast("Photo saved: $uri"))
                        }
                },
                onError = { error ->

                    viewModelScope.launch {
                        _uiEvent.send(UIEvent.ShowToast("Photo capture error: ${error.localizedMessage}"))
                    }

                }
            )
        }

        _appState.update {
            it.copy(
                canUseCamera = true
            )
        }



    }

    // Step 6: Toggles active recording and reacts to CameraX record events.
    fun onRecordVideo(videoCaptureRef: VideoCapture<Recorder>?,context:Context){

        Log.i("CameraXVideo", "Attempting to start video recording...")

        // 1. If we are already recording, click means STOP
        if (_appState.value.currentRecording != null) {
            _appState.value.currentRecording?.stop()
            return
        }

        // Start recording only if preview provided a valid video use-case instance.
        videoCaptureRef?.let { videoCapture ->
            // 2. Set temporary transition state
            _appState.update {
                it.copy(canUseCamera = false)
            }

            // 3. Fire off the recording framework request
            // CameraX returns a Recording handle that is required for manual stop().
            val recordingInstance = startVideoRecording(
                context = context,
                videoCapture = videoCapture,
                onRecordingEvent = { event ->
                    when (event) {
                        is VideoRecordEvent.Start -> {
                            // 4. Update state ONLY when CameraX says it actually started!
                            startCounter()
                            _appState.update {
                                it.copy(
                                    isRecording = true,
                                    canUseCamera = true
                                )
                            }
                            viewModelScope.launch {
                                _uiEvent.send(UIEvent.ShowToast("Recording started"))
                            }
                        }
                        is VideoRecordEvent.Finalize -> {
                            // 5. Update state ONLY when CameraX says it fully ended!
                            stopCounter(resetTime = true)
                            _appState.update {
                                it.copy(
                                    isRecording = false,
                                    currentRecording = null, // Clear instance
                                    canUseCamera = true
                                )
                            }

                            if (!event.hasError()) {
                                val savedUri = event.outputResults.outputUri
                                Log.d("CameraXVideo", "Video saved to: $savedUri")
                                viewModelScope.launch {
                                    _uiEvent.send(UIEvent.ShowToast("Video saved successfully!"))
                                }
                            } else {
                                val errorMsg = mapVideoRecordError(event.error)
                                Log.e("CameraXVideo", "Recording failed: $errorMsg (Code: ${event.error})")
                                viewModelScope.launch {
                                    _uiEvent.send(UIEvent.ShowToast("Recording error: $errorMsg"))
                                }
                            }
                        }
                    }
                }
            )

            // 6. Store the active recording pointer handle so we can stop it later
            _appState.update {
                it.copy(currentRecording = recordingInstance)
            }
        }
    }

    // Flip between back/front camera and let preview rebind on recomposition.
    fun toggleCameraSelector(){
        _appState.update { currentState ->
            val newSelector = if(currentState.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA){
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            currentState.copy(cameraSelector = newSelector)
        }
    }



}

// Step 7: Immutable state snapshot consumed by Compose UI.
data class AppState(
    val isRecording: Boolean = false,
    val captureMode: CaptureMode = CaptureMode.photo,
    val elapsedSeconds: Long = 0L,
    val isPermissionGranted: Boolean = false,
    val isLoading: Boolean = true,
    val cameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA,
    val canUseCamera: Boolean = true,
    val currentRecording: Recording? = null
) {
    // Formats elapsedSeconds into HH:mm:ss for the top-bar timer text.
    val recordingTime: String
        get() {
            val hours = elapsedSeconds / 3600
            val minutes = (elapsedSeconds % 3600) / 60
            val seconds = elapsedSeconds % 60
            return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        }
}