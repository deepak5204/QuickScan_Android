package com.example.quickscan.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.quickscan.data.local.entity.ScanHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanHistoryDao{
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: ScanHistoryEntity)

    @Query("select * from scan_history order by scannedAt desc")
    fun getAllScans(): Flow<List<ScanHistoryEntity>>

    @Query("delete from scan_history where id = :scanId")
    suspend fun deleteScan(scanId: Long)
}