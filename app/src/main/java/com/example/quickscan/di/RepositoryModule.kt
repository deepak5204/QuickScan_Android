package com.example.quickscan.di



import com.example.quickscan.data.repository.ScanHistoryRepositoryImpl
import com.example.quickscan.domain.repository.ScanHistoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindScanHistoryRepository(
        implementation: ScanHistoryRepositoryImpl
    ): ScanHistoryRepository
}
