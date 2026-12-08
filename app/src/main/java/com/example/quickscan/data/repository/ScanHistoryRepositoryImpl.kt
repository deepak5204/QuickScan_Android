package com.example.quickscan.data.repository

import com.example.quickscan.data.local.dao.ScanHistoryDao
import com.example.quickscan.data.local.entity.ScanHistoryEntity
import com.example.quickscan.domain.model.ScanHistory
import com.example.quickscan.domain.model.ScanResult
import com.example.quickscan.domain.repository.ScanHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScanHistoryRepositoryImpl @Inject constructor(
    private val scanHistoryDao: ScanHistoryDao
) : ScanHistoryRepository {
    override suspend fun saveScan(scanResult: ScanResult) {
        scanHistoryDao.insertScan(
            ScanHistoryEntity(
                rawValue = scanResult.rawValue,
                format = scanResult.format
            )
        )
    }

    override fun getAllScans(): Flow<List<ScanHistory>> {
        return scanHistoryDao.getAllScans().map { entities ->
            entities.map { entity ->
                ScanHistory(
                    id = entity.id,
                    rawValue = entity.rawValue,
                    format = entity.format,
                    scannedAt = entity.scannedAt
                )
            }
        }
    }

    override suspend fun deleteScan(scanId: Long) {
        scanHistoryDao.deleteScan(scanId)
    }


}