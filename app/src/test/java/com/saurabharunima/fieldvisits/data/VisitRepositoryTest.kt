package com.saurabharunima.fieldvisits.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.saurabharunima.fieldvisits.data.local.Outcome
import com.saurabharunima.fieldvisits.data.local.SyncStatus
import com.saurabharunima.fieldvisits.data.local.VisitDatabase
import com.saurabharunima.fieldvisits.sync.SyncScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

class FakeSyncScheduler(context: Context) : SyncScheduler(context) {
    var enqueueSyncCalledCount = 0
        private set

    override fun enqueueSync() {
        enqueueSyncCalledCount++
    }
}

@RunWith(RobolectricTestRunner::class)
class VisitRepositoryTest {

    private lateinit var database: VisitDatabase
    private lateinit var repository: VisitRepository
    private lateinit var fakeScheduler: FakeSyncScheduler

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, VisitDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val fakeContext = ApplicationProvider.getApplicationContext<Context>()
        fakeScheduler = FakeSyncScheduler(fakeContext)
        repository = VisitRepository(database.visitDao(), fakeScheduler)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveVisit_insertsPendingRowAndEnqueuesSync() = runBlocking {
        val shopName = "Test Shop"
        val outcome = Outcome.ORDER_PLACED
        val note = "Great visit"

        val visitId = repository.saveVisit(shopName, outcome, note)

        val visits = repository.todayVisits.first()
        assertEquals(1, visits.size)
        val saved = visits[0]
        assertEquals(visitId, saved.id)
        assertEquals(shopName, saved.shopName)
        assertEquals(outcome, saved.outcome)
        assertEquals(note, saved.note)
        assertEquals(SyncStatus.PENDING, saved.syncStatus)

        assertEquals(1, fakeScheduler.enqueueSyncCalledCount)
    }
}
