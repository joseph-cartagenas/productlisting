package com.itew4.productlistapplication.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.itew4.productlistapplication.domain.repository.ProductRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Worker class for synchronizing product data in the background.
 * This worker is designed to be used with WorkManager for scheduling periodic sync tasks.
 * It uses Hilt for dependency injection, allowing it to receive the `ProductRepository` instance.
 * The `doWork` method attempts to perform a sync operation and returns a success result if it succeeds,
 * or a retry result if it encounters an error.
 */
@HiltWorker
class ProductSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repo: ProductRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            repo.syncOnce()
            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }
}