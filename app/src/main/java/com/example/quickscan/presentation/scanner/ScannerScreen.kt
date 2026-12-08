package com.example.quickscan.presentation.scanner


import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

import android.app.Activity
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quickscan.camera.controller.CameraController
import com.example.quickscan.domain.model.ScanHistory

@Composable
fun ScannerScreen(
    cameraController: CameraController,
    lifecycleOwner: LifecycleOwner,
    viewModel: ScanViewModel,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    var cameraError by remember {
        mutableStateOf<String?>(null)
    }

    var hasCameraPermission by rememberSaveable {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasRequestedPermission by rememberSaveable {
        mutableStateOf(false)
    }

    var showRationaleDialog by remember {
        mutableStateOf(false)
    }

    var showSettingsDialog by remember {
        mutableStateOf(false)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            hasCameraPermission = isGranted
        }

    val settingsLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            hasCameraPermission =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
        }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (hasCameraPermission) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )

            cameraError?.let { error ->
                Text(text = error)
            }

            uiState.latestScan?.let { scan ->
                Column {
                    Text("Barcode detected")
                    Text("Value: ${scan.rawValue}")
                    Text("Format: ${scan.format}")
                }
            } ?: Text("Point your camera at a QR code or barcode")

        } else {
            Text("Camera permission is required to scan QR codes and barcodes.")

            Button(
                onClick = {
                    when {
                        hasRequestedPermission &&
                                activity?.shouldShowRequestPermissionRationale(
                                    Manifest.permission.CAMERA
                                ) == true -> {
                            showRationaleDialog = true
                        }

                        hasRequestedPermission -> {
                            showSettingsDialog = true
                        }

                        else -> {
                            hasRequestedPermission = true
                            permissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }
                    }
                }
            ) {
                Text("Enable Camera")
            }
        }
    }

    DisposableEffect(
        hasCameraPermission,
        previewView,
        lifecycleOwner
    ) {
        var isActive = true

        if (hasCameraPermission ) {
            cameraController.initialize(
                onInitialized = {
                    if (isActive) {
                        cameraController.bindCamera(
                            lifecycleOwner = lifecycleOwner,
                            previewView = previewView,
                            onBarcodeDetected = { scanResult ->
                                viewModel.onBarcodeDetected(scanResult)
                            },
                            onError = { exception ->
                                if (isActive) {
                                    cameraError = exception.message
                                        ?: "Unable to start camera"
                                }
                            }
                        )
                    }
                },
                onError = { exception ->
                    if (isActive) {
                        cameraError = exception.message
                            ?: "Camera initialization failed"
                    }
                }
            )
        }

        onDispose {
            isActive = false
            cameraController.unbindCamera()
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = {
                showRationaleDialog = false
            },
            title = {
                Text("Camera Permission Required")
            },
            text = {
                Text("QuickScan needs camera access to scan QR codes and barcodes.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationaleDialog = false
                        permissionLauncher.launch(
                            Manifest.permission.CAMERA
                        )
                    }
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRationaleDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = {
                showSettingsDialog = false
            },
            title = {
                Text("Permission Disabled")
            },
            text = {
                Text("Enable camera permission from app settings to use QuickScan.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSettingsDialog = false

                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )

                        settingsLauncher.launch(intent)
                    }
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSettingsDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
