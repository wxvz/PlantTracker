package com.example.planttracker.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.planttracker.R
import com.example.planttracker.ui.CameraUiState
import com.example.planttracker.ui.isLandscape
import com.example.planttracker.ui.theme.PlantTrackerTheme

/** True when the user has already allowed the camera. */
private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

/** Takes a photo of a plant. Asks for the camera permission first if the app does not have it. */
@Composable
fun CameraScreen(
    uiState: CameraUiState,
    onCaptureStarted: () -> Unit,
    onPhotoTaken: (photo: Bitmap, rotation: Int) -> Unit,
    onCaptureFailed: () -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(hasCameraPermission(context)) }
    // True once the user has said no, so the screen can explain what to do.
    var isDenied by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        isDenied = !isGranted
    }

    // Check again when the user comes back, because they may have allowed it in the settings.
    LifecycleResumeEffect(Unit) {
        hasPermission = hasCameraPermission(context)
        onPauseOrDispose { }
    }

    if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
        CameraMessage(
            message = stringResource(R.string.no_camera),
            onCancelClicked = onCancelClicked,
            modifier = modifier
        )
    } else if (hasPermission) {
        CameraPreview(
            uiState = uiState,
            onCaptureStarted = onCaptureStarted,
            onPhotoTaken = onPhotoTaken,
            onCaptureFailed = onCaptureFailed,
            onCancelClicked = onCancelClicked,
            modifier = modifier
        )
    } else {
        CameraMessage(
            message = stringResource(
                if (isDenied) R.string.camera_denied else R.string.camera_explanation
            ),
            onCancelClicked = onCancelClicked,
            modifier = modifier
        ) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text(stringResource(R.string.allow_camera))
            }
        }
    }
}

/** Shown instead of the camera when it cannot be used. buttons go between the text and Cancel. */
@Composable
private fun CameraMessage(
    message: String,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier,
    buttons: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message, textAlign = TextAlign.Center)
        buttons()
        OutlinedButton(onClick = onCancelClicked) {
            Text(stringResource(R.string.cancel))
        }
    }
}

/** The live picture from the camera, with the buttons below it, or beside it in landscape. */
@Composable
private fun CameraPreview(
    uiState: CameraUiState,
    onCaptureStarted: () -> Unit,
    onPhotoTaken: (photo: Bitmap, rotation: Int) -> Unit,
    onCaptureFailed: () -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraController = remember {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    // The camera turns on and off with the screen, so that other apps can use it.
    DisposableEffect(lifecycleOwner) {
        cameraController.bindToLifecycle(lifecycleOwner)
        onDispose { cameraController.unbind() }
    }

    val onCaptureClicked = {
        onCaptureStarted()
        cameraController.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    onPhotoTaken(image.toBitmap(), image.imageInfo.rotationDegrees)
                    // The camera cannot take another photo until this one is closed.
                    image.close()
                }

                override fun onError(exception: ImageCaptureException) = onCaptureFailed()
            }
        )
    }

    if (isLandscape()) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CameraView(cameraController, Modifier.weight(1f).fillMaxHeight())
            CameraButtons(
                uiState = uiState,
                onCaptureClicked = onCaptureClicked,
                onCancelClicked = onCancelClicked,
                modifier = Modifier
                    .width(200.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CameraView(cameraController, Modifier.weight(1f).fillMaxWidth())
            CameraButtons(
                uiState = uiState,
                onCaptureClicked = onCaptureClicked,
                onCancelClicked = onCancelClicked,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** CameraX draws its preview in an older kind of view, and AndroidView puts it inside Compose. */
@Composable
private fun CameraView(controller: LifecycleCameraController, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                this.controller = controller
                // This mode can be clipped and moved like other Compose content.
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                // Show the whole picture, so that what the user sees is what gets saved.
                scaleType = PreviewView.ScaleType.FIT_CENTER
            }
        },
        // Without this the picture is drawn over the space around it.
        modifier = modifier.clipToBounds()
    )
}

/** Capture and Cancel, with a message above them if a photo could not be saved. */
@Composable
private fun CameraButtons(
    uiState: CameraUiState,
    onCaptureClicked: () -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        if (uiState.hasFailed) {
            Text(
                text = stringResource(R.string.photo_failed),
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            onClick = onCaptureClicked,
            // Off while a photo is being saved, so that it is not taken twice.
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (uiState.isSaving) R.string.saving_photo else R.string.capture))
        }
        OutlinedButton(onClick = onCancelClicked, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.cancel))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CameraMessagePreview() {
    PlantTrackerTheme {
        CameraMessage(
            message = stringResource(R.string.camera_explanation),
            onCancelClicked = {}
        )
    }
}
