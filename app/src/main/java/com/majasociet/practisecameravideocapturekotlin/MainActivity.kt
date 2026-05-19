package com.majasociet.practisecameravideocapturekotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.majasociet.practisecameravideocapturekotlin.ui.App
import com.majasociet.practisecameravideocapturekotlin.ui.theme.PractiseCameraVideoCaptureKotlinTheme
import com.majasociet.practisecameravideocapturekotlin.ui.viewmodel.AppViewModel

// Step 1: Activity is the app entry point for Compose content.
// Step 2: Create and hold one AppViewModel instance for the screen tree.
// Step 3: Render App() inside the project theme.
class MainActivity : ComponentActivity() {
    private val appModel: AppViewModel = AppViewModel()
    // Step 4: Set up edge-to-edge and attach Composable content.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PractiseCameraVideoCaptureKotlinTheme {
                App(
                    appModel = appModel
                )
            }
        }
    }
}

