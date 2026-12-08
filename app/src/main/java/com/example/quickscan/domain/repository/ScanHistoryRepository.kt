package com.example.quickscan.domain.repository

import com.example.quickscan.domain.model.ScanHistory
import com.example.quickscan.domain.model.ScanResult
import kotlinx.coroutines.flow.Flow

interface ScanHistoryRepository {

    suspend fun saveScan(scanResult: ScanResult)

    fun getAllScans(): Flow<List<ScanHistory>>

    suspend fun deleteScan(scanId: Long)
}