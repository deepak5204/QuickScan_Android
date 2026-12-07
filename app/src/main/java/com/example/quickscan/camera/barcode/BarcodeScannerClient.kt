package com.example.quickscan.camera.barcode

import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import jakarta.inject.Inject

class BarcodeScannerClient @Inject constructor() {

    private val scanner: BarcodeScanner

    init {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build()

        scanner = BarcodeScanning.getClient(options)
    }

    fun process(inputImage: InputImage): Task<List<Barcode>> {
        return scanner.process(inputImage)
    }

    fun close() {
        scanner.close()
    }
}