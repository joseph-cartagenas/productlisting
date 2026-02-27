package com.itew4.productlistapplication.domain.sync

/**
 * Represents the state of the synchronization process for products.
 * This sealed class can be used to indicate whether the sync is idle, running, or has encountered an error.
 * - Idle: Indicates that the synchronization process is not currently running.
 * - Running: Indicates that the synchronization process is currently in progress.
 * - Error: Indicates that an error occurred during synchronization, containing an error message and an optional throwable for debugging purposes.
 *
 * This class can be used in the UI layer to display appropriate messages or indicators based on the current sync state.
 */
sealed class SyncState {
    data object Idle : SyncState()
    data object Running : SyncState()
    data class Error(val message: String, val throwable: Throwable? = null) : SyncState()
}