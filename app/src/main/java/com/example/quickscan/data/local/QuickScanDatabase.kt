package com.example.quickscan.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.quickscan.data.local.dao.ScanHistoryDao
import com.example.quickscan.data.local.entity.ScanHistoryEntity

@Database(
    entities = [ScanHistoryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class QuickScanDatabase : RoomDatabase() {

    abstract fun scanHistoryDao(): ScanHistoryDao
}
