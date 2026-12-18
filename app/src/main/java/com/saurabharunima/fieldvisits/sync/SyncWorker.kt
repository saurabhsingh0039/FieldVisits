package com.saurabharunima.fieldvisits.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.saurabharunima.fieldvisits.FieldVisitsApplication
import com.saurabharunima.fieldvisits.data.local.SyncStatus

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val WORK_NAME = "SyncVisitsWork"
    }

    override suspend fun doWork(): Result {
        val appContainer = (applicationContext as FieldVisitsApplication).container
        val visitDao = appContainer.visitDao
        val api = appContainer.visitApi

        val unsynced = visitDao.getUnsyncedVisits()
        if (unsynced.isEmpty()) {
            return Result.success()
        }

        var anyFailed = false

        for (visit in unsynced) {
            visitDao.updateSyncStatusOnly(visit.id, SyncStatus.SYNCING)

            val result = api.uploadVisit(visit)
            if (result.isSuccess) {
                visitDao.updateSyncStatus(visit.id, SyncStatus.SYNCED, visit.attempts, null)
            } else {
                val errorMessage = result.exceptionOrNull()?.message ?: "Unknown error"
                val newAttempts = visit.attempts + 1
                visitDao.updateSyncStatus(visit.id, SyncStatus.FAILED, newAttempts, errorMessage)
                anyFailed = true
            }
        }

        return if (anyFailed) {
            Result.retry()
        } else {
            Result.success()
        }
    }
}
