# PractiseCameraVideoCaptureKotlin
Jetpack Compose + CameraX practice app for:
- Photo capture
- Video recording
- Switching front/back camera
- Runtime permission handling
- Recording timer (`HH:mm:ss`)
## Tech Stack
- Kotlin
- Jetpack Compose (Material 3)
- CameraX (`1.6.0`)
- Android Gradle Plugin via Kotlin DSL (`build.gradle.kts`)
## Requirements
- Android Studio (recent stable build)
- JDK 11
- Android SDK configured
- Physical Android device recommended (camera + microphone)
From project config:
- `minSdk = 24`
- `targetSdk = 36`
- `compileSdk = 36`
## Run Locally
1. Open the project in Android Studio.
2. Let Gradle sync finish.
3. Connect a device or start an emulator.
4. Run the `app` configuration.
Optional CLI build check:
```zsh
cd /Users/osborn/StudioProjects/PractiseCameraVideoCaptureKotlin
./gradlew :app:compileDebugKotlin
```
## Permissions
Declared in `app/src/main/AndroidManifest.xml`:
- `android.permission.CAMERA`
- `android.permission.RECORD_AUDIO`
- `android.permission.WRITE_EXTERNAL_STORAGE` (only up to SDK 28)
Runtime behavior in `app/src/main/java/com/majasociet/practisecameravideocapturekotlin/ui/App.kt`:
- Requests camera + microphone at runtime
- Shows a permission dialog before entering capture screen
## Project Structure
- `app/src/main/java/com/majasociet/practisecameravideocapturekotlin/MainActivity.kt` - app entry point
- `app/src/main/java/com/majasociet/practisecameravideocapturekotlin/ui/App.kt` - permission gate + root routing
- `app/src/main/java/com/majasociet/practisecameravideocapturekotlin/ui/CaptureScreen.kt` - camera UI screen
- `app/src/main/java/com/majasociet/practisecameravideocapturekotlin/ui/viewmodel/AppViewModel.kt` - state + camera actions + timer logic
- `app/src/main/java/com/majasociet/practisecameravideocapturekotlin/ui/widgets/CameraPreview.kt` - CameraX preview binding
- `app/src/main/java/com/majasociet/practisecameravideocapturekotlin/ui/utils/CameraUtils.kt` - photo/video capture helpers
## Notes
- The app uses CameraX `VideoCapture` with `Recorder` and stores media via `MediaStore`.
- If recording fails with source inactive errors, ensure camera is fully initialized and avoid quickly switching camera/mode while recording starts.
## Next Improvements (Optional)
- Add pause/resume recording support
- Add gallery preview after capture
- Add unit tests around timer and permission state transitions
