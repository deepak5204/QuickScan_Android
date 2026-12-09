package com.example.quickscan.camera.analysis

import android.graphics.Rect
import android.os.Handler
import android.os.Looper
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
    private val previewViewProvider: () -> Pair<Int, Int>,
    private val scanBoxFraction: Float = 0.66f,
    private val onBarcodeDetected: (ScanResult) -> Unit,
    private val onBarcodeOutsideFrame: () -> Unit = {},
    private val onNoBarcodeDetected: () -> Unit = {}
) : ImageAnalysis.Analyzer {

    private val lastDetectedValue = AtomicReference<String?>(null)
    private val mainHandler = Handler(Looper.getMainLooper())

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {
        var imageTransferredToMlKit = false
        try {
            val mediaImage = image.image

            if (mediaImage == null) {
                Log.w("FrameAnalyzer", "Image is unavailable")
                return
            }

            val rotationDegrees = image.imageInfo.rotationDegrees
            val isRotated90Or270 = rotationDegrees == 90 || rotationDegrees == 270
            val rotatedImageWidth = if (isRotated90Or270) image.height else image.width
            val rotatedImageHeight = if (isRotated90Or270) image.width else image.height

            val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)
            val task = barcodeScannerClient.process(inputImage)

            // ML Kit now owns the frame until processing completes.
            imageTransferredToMlKit = true

            task.addOnCompleteListener { result ->
                try {
                    if (result.isSuccessful) {
                        val detectedBarcodes = result.result

                        if (detectedBarcodes.isEmpty()) {
                            postToMain { onNoBarcodeDetected() }
                            return@addOnCompleteListener
                        }

                        val (previewWidth, previewHeight) = previewViewProvider()

                        val insideFrameBarcodes = detectedBarcodes.filter { barcode ->
                            isCenterInsideScanBox(
                                boundingBox = barcode.boundingBox,
                                imageWidth = rotatedImageWidth,
                                imageHeight = rotatedImageHeight,
                                previewWidth = previewWidth,
                                previewHeight = previewHeight,
                                scanBoxFraction = scanBoxFraction
                            )
                        }

                        if (insideFrameBarcodes.isEmpty()) {
                            postToMain { onBarcodeOutsideFrame() }
                            return@addOnCompleteListener
                        }

                        insideFrameBarcodes.forEach { barcode ->
                            val scanResult = BarcodeMapper.map(barcode) ?: return@forEach
                            val previousValue = lastDetectedValue.getAndSet(scanResult.rawValue)

                            if (previousValue != scanResult.rawValue) {
                                postToMain { onBarcodeDetected(scanResult) }
                                Log.d(
                                    "FrameAnalyzer",
                                    """
                                    Barcode detected inside frame
                                    Value: ${scanResult.rawValue}
                                    Format: ${scanResult.format}
                                    """.trimIndent()
                                )
                            }
                        }
                    } else {
                        Log.e(
                            "FrameAnalyzer",
                            "Barcode processing failed",
                            result.exception
                        )
                    }
                } finally {
                    image.close()
                }
            }
        } catch (exception: Exception) {
            Log.e(
                "FrameAnalyzer",
                "Frame processing failed",
                exception
            )
        } finally {
            // Close immediately only if ML Kit did not receive the frame.
            if (!imageTransferredToMlKit) {
                image.close()
            }
        }
    }

    private fun isCenterInsideScanBox(
        boundingBox: Rect?,
        imageWidth: Int,
        imageHeight: Int,
        previewWidth: Int,
        previewHeight: Int,
        scanBoxFraction: Float
    ): Boolean {
        if (
            boundingBox == null ||
            imageWidth <= 0 ||
            imageHeight <= 0 ||
            previewWidth <= 0 ||
            previewHeight <= 0
        ) {
            return false
        }

        // Matches PreviewView.ScaleType.FILL_CENTER
        val scale = maxOf(
            previewWidth.toFloat() / imageWidth,
            previewHeight.toFloat() / imageHeight
        )
        val offsetX = (imageWidth * scale - previewWidth) / 2f
        val offsetY = (imageHeight * scale - previewHeight) / 2f

        val barcodeCenterX = boundingBox.centerX() * scale - offsetX
        val barcodeCenterY = boundingBox.centerY() * scale - offsetY

        val boxSize = minOf(previewWidth, previewHeight) * scanBoxFraction
        val left = (previewWidth - boxSize) / 2f
        val right = left + boxSize
        val top = (previewHeight - boxSize) / 2f
        val bottom = top + boxSize

        return barcodeCenterX in left..right && barcodeCenterY in top..bottom
    }

    private fun postToMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }
}