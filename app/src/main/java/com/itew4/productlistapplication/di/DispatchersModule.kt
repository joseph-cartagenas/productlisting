package com.itew4.productlistapplication.di

import com.itew4.productlistapplication.data.repository.IoDispatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Hilt module for providing dispatcher-related dependencies.
 * This module includes:
 * - `providesIoDispatcher`: Provides the IO dispatcher for performing background tasks such as network requests and database operations.
 */
@Module
@InstallIn(SingletonComponent::class)
object DispatchersModule {
    @Provides
    @IoDispatcher
    fun providesIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}