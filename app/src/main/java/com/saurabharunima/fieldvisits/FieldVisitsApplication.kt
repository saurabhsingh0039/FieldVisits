package com.saurabharunima.fieldvisits

import android.app.Application
import com.saurabharunima.fieldvisits.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FieldVisitsApplication : Application() {
    lateinit var container: AppContainer

    private val applicationScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // On app start: reset any rows stuck in SYNCING back to PENDING, then enqueue sync.
        applicationScope.launch {
            container.visitDao.resetSyncingToPending()
            container.syncScheduler.enqueueSync()
        }
    }
}
