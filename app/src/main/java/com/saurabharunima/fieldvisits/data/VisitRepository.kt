package com.saurabharunima.fieldvisits.data

import com.saurabharunima.fieldvisits.data.local.Outcome
import com.saurabharunima.fieldvisits.data.local.SyncStatus
import com.saurabharunima.fieldvisits.data.local.VisitDao
import com.saurabharunima.fieldvisits.data.local.VisitEntity
import com.saurabharunima.fieldvisits.sync.SyncScheduler
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.UUID

class VisitRepository(
    private val visitDao: VisitDao,
    private val syncScheduler: SyncScheduler
) {
    val todayVisits: Flow<List<VisitEntity>>
        get() {
            val startOfDay = getStartOfDayTimestamp()
            return visitDao.observeVisitsForToday(startOfDay)
        }

    suspend fun saveVisit(
        shopName: String,
        outcome: Outcome,
        note: String,
        photoPath: String? = null
    ): String {
        val id = UUID.randomUUID().toString()
        val visit = VisitEntity(
            id = id,
            shopName = shopName.trim(),
            outcome = outcome,
            note = note.trim(),
            createdAt = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING,
            attempts = 0,
            lastError = null,
            photoPath = photoPath
        )
        visitDao.insertVisit(visit)
        syncScheduler.enqueueSync()
        return id
    }

    suspend fun triggerManualSync() {
        syncScheduler.enqueueSync()
    }

    private fun getStartOfDayTimestamp(): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}
