package com.example.quickscan.camera.analysis


import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

class FrameAnalyzer : ImageAnalysis.Analyzer {

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(image: ImageProxy) {

        try {
            val mediaImage = image.image

            if (mediaImage == null) {
                Log.w("FrameAnalyzer", "Image is unavailable")
                return
            }

            val rotationDegrees = image.imageInfo.rotationDegrees

            Log.d(
                "FrameAnalyzer",
                """
                Frame received
                Width: ${image.width}
                Height: ${image.height}
                Format: ${image.format}
                Rotation: $rotationDegrees
                """.trimIndent()
            )

            // Actual image processing

        } catch (exception: Exception) {
            Log.e(
                "FrameAnalyzer",
                "Frame processing failed",
                exception
            )
        }

        finally {
            image.close()
        }
    }
}
