package com.itew4.productlistapplication.domain.repository

import com.itew4.productlistapplication.domain.model.Product
import com.itew4.productlistapplication.domain.sync.SyncState
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing products in the application.
 * This interface defines the contract for observing products, performing local updates,
 * and synchronizing with a remote data source. Implementations of this interface
 * will handle the actual data operations, such as database access and network requests.
 * The methods include:
 * - `observeProducts()`: Returns a Flow that emits the list of products, allowing for real-time updates to the UI when the data changes.
 * - `upsertLocal(description: String, price: Double, id: Int? = null)`: Creates or updates a product locally with the given description and price. If an ID is provided, it will update the existing product; otherwise, it will create a new product. The actual synchronization with the remote server will be handled separately.
 * - `editLocal(product: Product)`: Updates an existing product locally. This method is used for editing a product's details and will mark the product as pending synchronization.
 * - `syncStates()`: Returns a Flow that emits the current synchronization state, allowing the UI to react to changes in the sync process (e.g., showing loading indicators or error messages).
 * - `syncOnce()`: Performs a one-time synchronization with the remote server, pushing local changes and pulling remote updates. This method will handle conflict resolution using a Last-Write-Wins strategy based on timestamps.
 */
interface ProductRepository {
    fun observeProducts(): Flow<List<Product>>
    suspend fun upsertLocal(description: String, price: Double, id: Int? = null)
    suspend fun editLocal(product: Product)
    fun syncStates(): Flow<SyncState>
    suspend fun syncOnce()
}