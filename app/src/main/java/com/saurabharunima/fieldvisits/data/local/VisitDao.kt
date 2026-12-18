package com.saurabharunima.fieldvisits.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE createdAt >= :startOfDay ORDER BY createdAt DESC")
    fun observeVisitsForToday(startOfDay: Long): Flow<List<VisitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisit(visit: VisitEntity)

    @Query("SELECT * FROM visits WHERE syncStatus = 'PENDING' OR syncStatus = 'FAILED'")
    suspend fun getUnsyncedVisits(): List<VisitEntity>

    @Query("UPDATE visits SET syncStatus = :newStatus, attempts = :attempts, lastError = :error WHERE id = :id")
    suspend fun updateSyncStatus(id: String, newStatus: SyncStatus, attempts: Int, error: String?)

    @Query("UPDATE visits SET syncStatus = :newStatus WHERE id = :id")
    suspend fun updateSyncStatusOnly(id: String, newStatus: SyncStatus)

    @Query("UPDATE visits SET syncStatus = 'PENDING' WHERE syncStatus = 'SYNCING'")
    suspend fun resetSyncingToPending()

    @Query("SELECT * FROM visits WHERE id = :id")
    suspend fun getVisitById(id: String): VisitEntity?
}
