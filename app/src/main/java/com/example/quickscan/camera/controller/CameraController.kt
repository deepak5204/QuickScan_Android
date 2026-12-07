package com.example.quickscan.camera.controller


import android.content.Context
import android.util.Log
import android.util.Size
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import com.example.quickscan.camera.analysis.FrameAnalyzer
import com.example.quickscan.camera.barcode.BarcodeScannerClient
import com.example.quickscan.domain.model.ScanResult
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Singleton
class CameraController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val barcodeScannerClient: BarcodeScannerClient
) {

    private var cameraProvider: ProcessCameraProvider? = null

    private var analysisExecutor: ExecutorService? = null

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

    private fun releaseAnalysisExecutor() {
        analysisExecutor?.shutdown()
        analysisExecutor = null
    }

    fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onError: (Throwable) -> Unit,
        onBarcodeDetected: (ScanResult) -> Unit
    ) {
        try {
            val provider = cameraProvider
                ?: throw IllegalStateException(
                    "CameraProvider is not initialized"
                )

            // Configure Preview use case
            val preview = Preview.Builder()
                .build()

            val resolutionSelector = ResolutionSelector.Builder()
                .setResolutionStrategy(
                    ResolutionStrategy(
                        Size(1280, 720),
                        ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                    )
                )
                .build()

            val imageAnalysis = ImageAnalysis.Builder()
                .setResolutionSelector(resolutionSelector)
                .setBackpressureStrategy(
                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                )
                .build()

            val executor = Executors.newSingleThreadExecutor()
            analysisExecutor = executor

            imageAnalysis.setAnalyzer(
                executor,
                FrameAnalyzer(
                    barcodeScannerClient = barcodeScannerClient,
                    onBarcodeDetected = onBarcodeDetected
                )
            )

            // Connect Preview use case to PreviewView
            preview.surfaceProvider = previewView.surfaceProvider

            // Select the rear camera
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            // Bind camera to lifecycle
            provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )

        } catch (exception: Exception) {
            cameraProvider?.unbindAll()
            releaseAnalysisExecutor()
            onError(exception)
        }
    }


    fun unbindCamera() {
        cameraProvider?.unbindAll()
        releaseAnalysisExecutor()
    }

}


