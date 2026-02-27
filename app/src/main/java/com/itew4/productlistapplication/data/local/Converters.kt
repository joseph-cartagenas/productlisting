package com.itew4.productlistapplication.data.local

import androidx.room.TypeConverter

/**
 * Converters for Room database to handle custom types.
 * This class provides methods to convert between the `SyncStatus` enum and its string representation for storage in the database.
 * - `fromSyncStatus`: Converts a `SyncStatus` enum value to its string name for storage.
 * - `toSyncStatus`: Converts a string back to a `SyncStatus` enum value when reading from the database.
 */
class Converters {
    @TypeConverter
    fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)
}