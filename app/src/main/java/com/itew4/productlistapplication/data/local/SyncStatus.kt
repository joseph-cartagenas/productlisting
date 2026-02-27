package com.itew4.productlistapplication.data.local

/**
 * Enum class representing the synchronization status of a product.
 *
 * - SYNCED: The product is synchronized with the remote server.
 * - PENDING_UPSERT: The product has pending changes that need to be synchronized with the remote server.
 */
enum class SyncStatus {
    SYNCED,
    PENDING_UPSERT
}