package com.majasociet.practisecameravideocapturekotlin.ui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majasociet.practisecameravideocapturekotlin.data.CaptureMode

// Step 1: Render mode tabs.
// Step 2: Highlight the active mode and route tap events upward.
@Composable
fun TabsMode(
    captureMode: CaptureMode,
    onChangeCaptureMode:(CaptureMode) -> Unit
){
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        TabItem(
            modifier = Modifier.weight(1f),
            tabLabel = CaptureMode.photo.toString().replaceFirstChar { it.uppercase() },
            isActive = captureMode == CaptureMode.photo,
            onTap = {
                onChangeCaptureMode(CaptureMode.photo)
            }
        )
        TabItem(
            modifier = Modifier.weight(1f),
            tabLabel =  CaptureMode.video.toString().replaceFirstChar { it.uppercase() },
            isActive = captureMode == CaptureMode.video,
            onTap = {
                onChangeCaptureMode(CaptureMode.video)
            }
        )
    }


}


// Step 3: Reusable tab cell used by photo and video tabs.
@Composable
fun TabItem(
    tabLabel:String,
    isActive: Boolean,
    onTap:() -> Unit,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .clickable { onTap() },
        contentAlignment = Alignment.Center
    ){

        Text(tabLabel,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                color = if(isActive) Color.White else Color(0xFF737373),
                fontSize = 18.sp
            )
        )

    }
}
