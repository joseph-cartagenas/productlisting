package com.itew4.productlistapplication.data.repository

import androidx.room.withTransaction
import com.itew4.productlistapplication.data.local.AppDatabase
import com.itew4.productlistapplication.data.local.ProductDao
import com.itew4.productlistapplication.data.local.ProductEntity
import com.itew4.productlistapplication.data.local.SyncStatus
import com.itew4.productlistapplication.data.mapper.toDomain
import com.itew4.productlistapplication.data.mapper.toDto
import com.itew4.productlistapplication.data.mapper.toEntity
import com.itew4.productlistapplication.data.remote.ProductApi
import com.itew4.productlistapplication.domain.model.Product
import com.itew4.productlistapplication.domain.repository.ProductRepository
import com.itew4.productlistapplication.domain.sync.SyncState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single Source of Truth: Room
 * UI observes Room Flow; sync only mutates the database.
 *
 * Two-way sync:
 * 1) Push local pending upserts to remote (LWW handled by updatedAt).
 * 2) Pull remote list and merge into local (LWW).
 */
@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
    private val db: AppDatabase,
    private val dao: ProductDao,
    @IoDispatcher private val io: CoroutineDispatcher
) : ProductRepository {

    private val syncState = MutableStateFlow<SyncState>(SyncState.Idle)

    override fun syncStates(): Flow<SyncState> = syncState

    override fun observeProducts(): Flow<List<Product>> =
        dao.observeAll()
            .map { entities -> entities.map { it.toDomain() } }
            .distinctUntilChanged()

    /**
     * For simplicity, we treat upsertLocal as "create or update" with LWW. In a real app, you might want separate create vs update methods to handle IDs more cleanly.
     * - If id is null, we generate a new ID (this is a simple approach; consider using UUIDs or a proper ID generation strategy).
     * - If id is provided, we treat it as an update to an existing product. The sync logic will handle merging based on timestamps.
     *
     * This method creates or updates a product locally with a pending sync status.
     * The actual synchronization with the remote server will be handled in the `syncOnce` method, which will resolve conflicts using the Last-Write-Wins strategy based on the `updatedAt` timestamp.
     */
    override suspend fun upsertLocal(description: String, price: Double, id: Int?) {
        val now = System.currentTimeMillis()
        val entity = ProductEntity(
            id = id ?: (now % Int.MAX_VALUE).toInt(), // simple ID generator; replace if needed
            description = description,
            price = price,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPSERT
        )
        withContext(io) { dao.upsert(entity) }
    }

    /**
     * This method updates an existing product locally with a pending sync status.
     * It takes a `Product` object as input, creates a corresponding `ProductEntity` with the updated information, and marks it as pending for synchronization.
     * The `syncOnce` method will later handle the actual synchronization with the remote server, resolving any conflicts using the Last-Write-Wins strategy based on the `updatedAt` timestamp.
     */
    override suspend fun editLocal(product: Product) {
        val now = System.currentTimeMillis()
        val updated = ProductEntity(
            id = product.id,
            description = product.description,
            price = product.price,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING_UPSERT
        )
        withContext(io) { dao.upsert(updated) }
    }

    /**
     * This method performs a one-time synchronization between the local database and the remote server.
     * It first pushes any local changes that are pending synchronization to the remote server, and then pulls the latest data from the remote server to merge it into the local database.
     * The synchronization process uses a Last-Write-Wins strategy to resolve conflicts based on the `updatedAt` timestamp of the products.
     * If any errors occur during synchronization, the `syncState` is updated to reflect the error state, allowing the UI to react accordingly.
     */
    override suspend fun syncOnce() = withContext(io) {
        syncState.value = SyncState.Running
        try {
            // 1) PUSH local changes first
            pushPendingUpserts()

            // 2) PULL remote and merge into local (Room is SoT)
            pullAndMergeRemote()

            syncState.value = SyncState.Idle
        } catch (t: Throwable) {
            syncState.value = SyncState.Error(message = t.message ?: "Sync failed", throwable = t)
        }
    }

    /**
     * This method handles the pushing of local changes that are pending synchronization to the remote server.
     * It retrieves all products from the local database that have a synchronization status indicating they are pending, and attempts to synchronize each one with the remote server.
     * The method first tries to update the product on the remote server; if the product does not exist (e.g., if the server treats missing items as an error), it falls back to creating a new product on the remote server.
     * After successfully synchronizing with the remote server, it uses a Last-Write-Wins strategy to resolve any conflicts between the local and remote versions of the product based on their `updatedAt` timestamps, and updates the local database accordingly.
     */
    private suspend fun pushPendingUpserts() {
        val pending = dao.getPending()

        for (local in pending) {
            // We attempt update first; if server treats missing as error, fallback to create.
            // Adjust based on your API behavior.
            val remoteResult = runCatching {
                api.updateProduct(local.id, local.toDto())
            }.recoverCatching {
                api.createProduct(local.toDto())
            }.getOrThrow()

            // LWW handling:
            // - If server returns a newer version, take it
            // - If server echoes our data, we just mark synced
            db.withTransaction {
                val currentLocal = dao.getById(local.id)
                // currentLocal might have been edited again while we were syncing.
                // Only mark synced if the row hasn't changed since we read it.
                if (currentLocal != null && currentLocal.updatedAt == local.updatedAt) {
                    val merged = resolveLww(local = currentLocal, remote = remoteResult.toEntity(syncStatus = SyncStatus.SYNCED))
                    dao.upsert(merged.copy(syncStatus = SyncStatus.SYNCED))
                } else if (currentLocal != null) {
                    // Local changed again; don't override it, keep pending.
                    // But we can still merge remote if remote is newer.
                    val remoteEntity = remoteResult.toEntity(syncStatus = currentLocal.syncStatus)
                    val merged = resolveLww(local = currentLocal, remote = remoteEntity)
                    dao.upsert(merged)
                }
            }
        }
    }

    /**
     * This method handles pulling the latest data from the remote server and merging it into the local database.
     * It retrieves the list of products from the remote server, and for each product, it checks if there is a corresponding local product in the database.
     * If there is no local product, it simply inserts the remote product into the local database.
     * If there is a local product, it uses a Last-Write-Wins strategy to resolve any conflicts between the local and remote versions of the product based on their `updatedAt` timestamps, and updates the local database accordingly.
     * The method ensures that any pending local changes are not overwritten by newer remote data, allowing for proper synchronization between the local and remote sources.
     */
    private suspend fun pullAndMergeRemote() {
        val remote = api.getProducts().products
        db.withTransaction {
            val localAll = dao.getAllOnce().associateBy { it.id }

            val merged = remote.map { dto ->
                val remoteEntity = dto.toEntity(syncStatus = SyncStatus.SYNCED)
                val local = localAll[remoteEntity.id]

                if (local == null) {
                    remoteEntity // new remote row
                } else {
                    // If local is pending and newer, keep local (it will be pushed later).
                    // Otherwise apply LWW.
                    resolveLww(local = local, remote = remoteEntity)
                }
            }

            dao.upsertAll(merged)
        }
    }

    /**
     * Last-Write-Wins merge:
     * - Newer updatedAt wins.
     * - If equal, prefer local to keep local syncStatus (pending stays pending).
     */
    private fun resolveLww(local: ProductEntity, remote: ProductEntity): ProductEntity {
        return when {
            remote.updatedAt > local.updatedAt -> {
                // Apply remote data; keep local pending if it is still pending AND newer? Not possible here (remote newer).
                remote.copy(syncStatus = SyncStatus.SYNCED)
            }
            local.updatedAt > remote.updatedAt -> {
                // Keep local (likely pending upsert)
                local
            }
            else -> {
                // Equal timestamps: preserve local to avoid losing syncStatus
                local
            }
        }
    }
}