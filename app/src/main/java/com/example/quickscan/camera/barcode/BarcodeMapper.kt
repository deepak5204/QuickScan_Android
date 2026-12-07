package com.example.quickscan.camera.barcode


import com.example.quickscan.domain.model.ScanResult
import com.google.mlkit.vision.barcode.common.Barcode

object BarcodeMapper {

    fun map(barcode: Barcode): ScanResult? {

        val rawValue = barcode.rawValue
            ?: return null

        val format = when (barcode.format) {
            Barcode.FORMAT_QR_CODE -> "QR Code"
            Barcode.FORMAT_EAN_13 -> "EAN-13"
            Barcode.FORMAT_EAN_8 -> "EAN-8"
            Barcode.FORMAT_UPC_A -> "UPC-A"
            Barcode.FORMAT_UPC_E -> "UPC-E"
            else -> "Unknown"
        }

        return ScanResult(
            rawValue = rawValue,
            format = format
        )
    }
}
