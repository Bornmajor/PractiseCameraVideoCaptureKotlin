package com.majasociet.practisecameravideocapturekotlin.data

// Step 1: Define the two camera workflows the UI can switch between.
// Step 2: Keep this as a single source of truth for mode checks in UI and ViewModel.
enum class CaptureMode{
    photo,
    video
}