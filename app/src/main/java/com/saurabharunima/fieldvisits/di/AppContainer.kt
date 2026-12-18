package com.saurabharunima.fieldvisits.di

import android.content.Context
import com.saurabharunima.fieldvisits.data.VisitRepository
import com.saurabharunima.fieldvisits.data.local.VisitDatabase
import com.saurabharunima.fieldvisits.data.local.VisitDao
import com.saurabharunima.fieldvisits.data.remote.FakeVisitApi
import com.saurabharunima.fieldvisits.sync.SyncScheduler

class AppContainer(
    context: Context,
    customDao: VisitDao? = null,
    customApi: FakeVisitApi? = null
) {
    val database: VisitDatabase? = if (customDao == null) VisitDatabase.getDatabase(context) else null

    val visitDao: VisitDao = customDao ?: database!!.visitDao()

    val visitApi: FakeVisitApi = customApi ?: FakeVisitApi(failRate = 0.0, forceOffline = false, delayMs = 500L)

    val syncScheduler: SyncScheduler by lazy {
        SyncScheduler(context)
    }

    val visitRepository: VisitRepository by lazy {
        VisitRepository(visitDao, syncScheduler)
    }
}
