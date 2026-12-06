package com.example.quickscan.camera.controller


import android.content.Context
import android.util.Log
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner

@Singleton
class CameraController @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var cameraProvider: ProcessCameraProvider? = null

    fun initialize(
        onInitialized: () -> Unit,
        onError: (Throwable) -> Unit
    ) {
        val existingProvider = cameraProvider

        if (existingProvider != null) {
            onInitialized()
            return
        }

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener(
            {
                try {
                    cameraProvider = cameraProviderFuture.get()
                    onInitialized()
                } catch (exception: Exception) {
                    onError(exception)
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }



    fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onError: (Throwable) -> Unit
    ) {
        try {
            val provider = cameraProvider
                ?: throw IllegalStateException(
                    "CameraProvider is not initialized"
                )

            // Configure Preview use case
            val preview = Preview.Builder()
                .build()

            // Connect Preview use case to PreviewView
            preview.surfaceProvider = previewView.surfaceProvider

            // Select the rear camera
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            // Bind camera to lifecycle
            provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview
            )

        } catch (exception: Exception) {
            onError(exception)
        }
    }


    fun unbindCamera() {
        Log.d("CameraController", "Camera unbind called")
        cameraProvider?.unbindAll()
    }

}
