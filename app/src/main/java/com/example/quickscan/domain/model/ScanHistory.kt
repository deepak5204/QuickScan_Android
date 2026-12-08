package com.example.quickscan.domain.model


data class ScanHistory(
    val id: Long,
    val rawValue: String,
    val format: String,
    val scannedAt: Long
)
