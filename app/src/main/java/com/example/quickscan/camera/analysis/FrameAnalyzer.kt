package com.example.quickscan.camera.analysis


import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.quickscan.camera.barcode.BarcodeMapper
import com.example.quickscan.camera.barcode.BarcodeScannerClient
import com.example.quickscan.domain.model.ScanResult
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.atomic.AtomicReference

class FrameAnalyzer(
    private val barcodeScannerClient: BarcodeScannerClient,
    private val onBarcodeDetected: (ScanResult) -> Unit
) : ImageAnalysis.Analyzer {

    private val lastDetectedValue = AtomicReference<String?>(null)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        var imageTransferredToMlKit = false
        try {
            val mediaImage = image.image

            if (mediaImage == null) {
                Log.w("FrameAnalyzer", "Image is unavailable")
                return
            }

            val inputImage = InputImage.fromMediaImage(
                mediaImage, image.imageInfo.rotationDegrees
            )

            val task = barcodeScannerClient.process(inputImage)

            // ML Kit now owns the frame until processing completes.
            imageTransferredToMlKit = true

            task.addOnCompleteListener { result ->
                try {
                    if (result.isSuccessful) {

                        val scanResults = result.result.mapNotNull { barcode ->
                            BarcodeMapper.map(barcode)
                        }

                        scanResults.forEach { scanResult ->

                            val previousValue = lastDetectedValue.getAndSet(
                                scanResult.rawValue
                            )

                            if (previousValue != scanResult.rawValue) {
                                onBarcodeDetected(scanResult)
                                Log.d(
                                    "FrameAnalyzer", """
                                    Barcode detected
                                    Value: ${scanResult.rawValue}
                                    Format: ${scanResult.format}
                                    """.trimIndent()
                                )
                            }
                        }
                    } else {
                        Log.e(
                            "FrameAnalyzer", "Barcode processing failed", result.exception
                        )
                    }
                } finally {
                    image.close()
                }
            }
        } catch (exception: Exception) {
            Log.e(
                "FrameAnalyzer", "Frame processing failed", exception
            )
        } finally {
            // Close immediately only if ML Kit did not receive the frame.
            if (!imageTransferredToMlKit) {
                image.close()
            }
        }
    }
}
