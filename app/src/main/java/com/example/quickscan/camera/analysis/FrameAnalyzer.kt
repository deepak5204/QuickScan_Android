package com.example.quickscan.camera.analysis


import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

class FrameAnalyzer : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        // Temporary: release the frame immediately.
        // Actual frame processing will be added later.
        image.close()
    }
}
