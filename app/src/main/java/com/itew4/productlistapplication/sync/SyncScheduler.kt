package com.itew4.productlistapplication.sync

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SyncScheduler is responsible for scheduling periodic synchronization tasks using WorkManager.
 * It ensures that the product data is kept up-to-date by periodically syncing with the remote API.
 * The sync task is scheduled to run every 15 minutes, and it requires a network connection to execute.
 */
@Singleton
class SyncScheduler @Inject constructor(
    private val workManager: WorkManager
) {
    /**
     * Schedules a periodic synchronization task that runs every 15 minutes.
     * The task is defined by the ProductSyncWorker class, which performs the actual sync operation.
     * The sync will only run when the device is connected to a network, ensuring that it can communicate with the remote API.
     * If a periodic sync task with the same name already exists, it will be kept and not replaced.
     *
     * It's not directly called in this example, but you can invoke this method from your Application class or any initialization
     * logic to ensure that the sync is scheduled when the app starts.
     */
    fun schedulePeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<ProductSyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            "product_periodic_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}