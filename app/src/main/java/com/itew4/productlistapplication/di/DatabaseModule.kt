package com.itew4.productlistapplication.di

import android.content.Context
import androidx.room.Room
import com.itew4.productlistapplication.data.local.AppDatabase
import com.itew4.productlistapplication.data.local.ProductDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing database-related dependencies.
 * This module includes:
 * - `provideDb`: Provides a singleton instance of the Room database (`AppDatabase`).
 * - `provideProductDao`: Provides an instance of the `ProductDao` for accessing product data in the database.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDb(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "product_list.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideProductDao(db: AppDatabase): ProductDao = db.productDao()
}