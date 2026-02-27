package com.itew4.productlistapplication.di

import com.itew4.productlistapplication.data.repository.ProductRepositoryImpl
import com.itew4.productlistapplication.domain.repository.ProductRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * It's not called directly but Hilt uses it at compile time to
 * generate the code that will make the dependency injection work.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository
}