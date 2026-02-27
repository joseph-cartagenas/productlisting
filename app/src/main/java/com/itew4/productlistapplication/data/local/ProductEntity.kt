package com.itew4.productlistapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity class representing a product in the local Room database.
 * This class defines the structure of the "products" table, including fields for the product's ID, description, price, last update timestamp, and synchronization status.
 * The `SyncStatus` field indicates whether the product data is synchronized with the remote server or if it has pending changes that need to be synced.
 */
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val description: String,
    val price: Double,
    val updatedAt: Long,
    val syncStatus: SyncStatus
)