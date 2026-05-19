package com.majasociet.practisecameravideocapturekotlin.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.majasociet.practisecameravideocapturekotlin.data.CaptureMode
import com.majasociet.practisecameravideocapturekotlin.R
import com.majasociet.practisecameravideocapturekotlin.ui.viewmodel.AppState
import com.majasociet.practisecameravideocapturekotlin.ui.viewmodel.AppViewModel

// Step 1: Show mode tabs and a single primary capture control.
// Step 2: Route click to photo or video action based on selected mode.
// Step 3: Disable controls while camera operations are in-flight.
@Composable
fun ActionButtons(
    selectedCaptureMode: CaptureMode,
    onChangeCaptureMode:(CaptureMode) -> Unit,
    appModel: AppViewModel,
    onCapturePhoto:() -> Unit,
    onRecordVideo:() -> Unit
){

    val appState = appModel.appState.collectAsStateWithLifecycle().value
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        TabsMode(
            captureMode = selectedCaptureMode,
            onChangeCaptureMode = {
                onChangeCaptureMode(it)
            }
        )
        // Step 4: Main shutter button changes behavior by current capture mode.
        IconButton(
            modifier = Modifier.size(80.dp),
            onClick = {
                if(selectedCaptureMode == CaptureMode.photo){
                    // Handle photo capture logic here
                    onCapturePhoto()
                }else{
                    onRecordVideo()
                }
            },
            enabled = appState.canUseCamera,
            colors = IconButtonDefaults.iconButtonColors(
                disabledContentColor = Color(0xFF737373), // Color for disabled icon
                disabledContainerColor = Color.Transparent, // Color for disabled background
                contentColor = if(appState.canUseCamera) Color.White else Color(0xFF737373) // Color for enabled icon
            )
        ) {
            if(selectedCaptureMode == CaptureMode.photo){
                Icon(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(R.drawable.circle_24px),
                    contentDescription = null,
                )

            }else{
                if(appState.isRecording){
                    Icon(
                        modifier = Modifier.fillMaxSize(),
                        painter = painterResource(R.drawable.square_circle_24px),
                        contentDescription = null,
                        tint = if(appState.canUseCamera) Color.Red else Color(0xFF737373)
                    )
                }else{
                    Icon(
                        modifier = Modifier.fillMaxSize(),
                        painter = painterResource(R.drawable.baseline_radio_button_checked_24),
                        contentDescription = null,
                        tint = if(appState.canUseCamera) Color.Red else Color(0xFF737373)
                    )
                }


            }
        }

    }


}