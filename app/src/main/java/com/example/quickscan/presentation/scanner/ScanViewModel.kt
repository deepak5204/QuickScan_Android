package com.example.quickscan.presentation.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quickscan.domain.model.ScanResult
import com.example.quickscan.domain.repository.ScanHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanHistoryRepository: ScanHistoryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    init {
        observeScanHistory()
    }

    private fun observeScanHistory() {
        viewModelScope.launch {
            scanHistoryRepository.getAllScans().collect { history ->
                _uiState.update { currentState ->
                    currentState.copy(
                        scanHistory = history
                    )
                }
            }
        }
    }
    fun onBarcodeDetected(scanResult: ScanResult) {
        _uiState.update { currentState ->
            currentState.copy(
                latestScan = scanResult
            )
        }

        viewModelScope.launch {
            scanHistoryRepository.saveScan(scanResult)
        }
    }

    fun deleteScan(scanId: Long) {
        viewModelScope.launch {
            scanHistoryRepository.deleteScan(scanId)
        }
    }
}