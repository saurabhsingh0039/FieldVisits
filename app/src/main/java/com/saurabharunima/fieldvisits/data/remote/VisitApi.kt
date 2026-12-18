package com.saurabharunima.fieldvisits.data.remote

import com.saurabharunima.fieldvisits.data.local.VisitEntity

interface VisitApi {
    suspend fun uploadVisit(visit: VisitEntity): Result<Unit>
}
