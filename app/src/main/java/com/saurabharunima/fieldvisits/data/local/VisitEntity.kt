package com.saurabharunima.fieldvisits.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey
    val id: String,
    val shopName: String,
    val outcome: Outcome,
    val note: String,
    val createdAt: Long,
    val syncStatus: SyncStatus,
    val attempts: Int = 0,
    val lastError: String? = null,
    val photoPath: String? = null
)
