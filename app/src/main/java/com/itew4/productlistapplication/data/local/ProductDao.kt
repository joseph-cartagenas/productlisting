package com.itew4.productlistapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * The Data Access Object (DAO) for the ProductEntity, providing methods to interact with the local database.
 * This interface defines the operations for querying, inserting, updating, and managing the synchronization status of products in the database.
 * - `observeAll()`: Returns a Flow that emits the list of all products in the database, ordered by their ID in ascending order. This allows for real-time updates to the UI when the data changes.
 * - `getAllOnce()`: Retrieves the list of all products from the database as a one-time operation, ordered by their ID in ascending order.
 * - `getPending()`: Fetches the list of products that have a synchronization status different from the specified `synced` status (default is `SyncStatus.SYNCED`), indicating that they are pending synchronization with the remote server.
 * - `upsertAll(items: List<ProductEntity>)`: Inserts or updates a list of products in the database. If a product with the same ID already exists, it will be replaced.
 * - `upsert(item: ProductEntity)`: Inserts or updates a single product in the database. If a product with the same ID already exists, it will be replaced.
 * - `update(item: ProductEntity)`: Updates an existing product in the database. The product must already exist, and the method will not insert a new product if it does not.
 * - `updateSyncStatus(id: Int, status: SyncStatus)`: Updates the synchronization status of a product identified by its ID. This is useful for marking products as synced or pending.
 * - `getById(id: Int)`: Retrieves a single product from the database by its ID. If no product with the specified ID exists, it returns null.
 */
@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY id ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id ASC")
    suspend fun getAllOnce(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE syncStatus != :synced")
    suspend fun getPending(synced: SyncStatus = SyncStatus.SYNCED): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ProductEntity)

    @Update
    suspend fun update(item: ProductEntity)

    @Query("UPDATE products SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: Int, status: SyncStatus)

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): ProductEntity?
}