package com.saurabharunima.fieldvisits.sync

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.saurabharunima.fieldvisits.FieldVisitsApplication
import com.saurabharunima.fieldvisits.data.local.Outcome
import com.saurabharunima.fieldvisits.data.local.SyncStatus
import com.saurabharunima.fieldvisits.data.local.VisitDatabase
import com.saurabharunima.fieldvisits.data.local.VisitEntity
import com.saurabharunima.fieldvisits.data.remote.FakeVisitApi
import com.saurabharunima.fieldvisits.di.AppContainer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
class SyncWorkerTest {

    private lateinit var database: VisitDatabase
    private lateinit var context: Context
    private lateinit var fakeApi: FakeVisitApi

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, VisitDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        fakeApi = object : FakeVisitApi(failRate = 0.0, forceOffline = false, delayMs = 10L) {
            private var callCount = 0
            override suspend fun uploadVisit(visit: VisitEntity): Result<Unit> {
                callCount++
                return if (callCount == 1) {
                    Result.failure(Exception("Simulated network failure on first attempt"))
                } else {
                    super.uploadVisit(visit)
                }
            }
        }

        val testContainer = AppContainer(context, customDao = database.visitDao(), customApi = fakeApi)
        (context as FieldVisitsApplication).container = testContainer
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun syncWorker_failsOnceThenSucceeds_andEnsuresIdempotency() = runBlocking {
        val visitId = UUID.randomUUID().toString()
        val visit = VisitEntity(
            id = visitId,
            shopName = "Test Shop Sync",
            outcome = Outcome.ORDER_PLACED,
            note = "Testing worker",
            createdAt = System.currentTimeMillis(),
            syncStatus = SyncStatus.PENDING,
            attempts = 0,
            lastError = null
        )
        database.visitDao().insertVisit(visit)

        val worker = TestListenableWorkerBuilder<SyncWorker>(context).build()

        // Run 1: Should fail and return Result.retry()
        val result1 = worker.doWork()
        assertEquals(ListenableWorker.Result.retry(), result1)

        val updated1 = database.visitDao().getVisitById(visitId)
        assertEquals(SyncStatus.FAILED, updated1?.syncStatus)
        assertEquals(1, updated1?.attempts)
        assertEquals("Simulated network failure on first attempt", updated1?.lastError)

        // Run 2: Should succeed and return Result.success()
        val worker2 = TestListenableWorkerBuilder<SyncWorker>(context).build()
        val result2 = worker2.doWork()
        assertEquals(ListenableWorker.Result.success(), result2)

        val updated2 = database.visitDao().getVisitById(visitId)
        assertEquals(SyncStatus.SYNCED, updated2?.syncStatus)

        // Idempotency check: FakeVisitApi holds the visit exactly once
        assertEquals(1, fakeApi.uploadedCount)
        assertEquals(visitId, fakeApi.getUploadedVisits()[0].id)
    }
}
