package com.saurabharunima.fieldvisits.data.remote

import com.saurabharunima.fieldvisits.data.local.VisitEntity
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap

open class FakeVisitApi(
    var failRate: Double = 0.0,
    var forceOffline: Boolean = false,
    private val delayMs: Long = 500L
) : VisitApi {

    protected val uploadedVisits = ConcurrentHashMap<String, VisitEntity>()

    open val uploadedCount: Int
        get() = uploadedVisits.size

    open fun getUploadedVisits(): List<VisitEntity> = uploadedVisits.values.toList()

    override suspend fun uploadVisit(visit: VisitEntity): Result<Unit> {
        delay(delayMs)
        if (forceOffline) {
            return Result.failure(Exception("Offline mode active"))
        }
        if (failRate > 0.0 && Math.random() < failRate) {
            return Result.failure(Exception("Simulated network failure"))
        }
        // Deduplicate by id (idempotency)
        uploadedVisits[visit.id] = visit
        return Result.success(Unit)
    }
}
