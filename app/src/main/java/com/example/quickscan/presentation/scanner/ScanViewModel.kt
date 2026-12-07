package com.example.quickscan.presentation.scanner

import androidx.lifecycle.ViewModel
import com.example.quickscan.domain.model.ScanResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun onBarcodeDetected(scanResult: ScanResult) {
        _uiState.update { currentState ->
            currentState.copy(
                latestScan = scanResult
            )
        }
    }
}