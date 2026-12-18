package com.saurabharunima.fieldvisits.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromOutcome(outcome: Outcome): String = outcome.name

    @TypeConverter
    fun toOutcome(value: String): Outcome = Outcome.valueOf(value)

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
}
