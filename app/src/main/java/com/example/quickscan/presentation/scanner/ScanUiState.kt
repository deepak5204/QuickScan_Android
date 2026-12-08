package com.example.quickscan.presentation.scanner

import com.example.quickscan.domain.model.ScanHistory
import com.example.quickscan.domain.model.ScanResult

data class ScanUiState(
    val latestScan: ScanResult? = null,
    val scanHistory: List<ScanHistory> = emptyList()
)