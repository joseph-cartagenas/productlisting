package com.itew4.productlistapplication.di

import com.itew4.productlistapplication.data.remote.ProductApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

/**
 * Hilt module for providing network-related dependencies.
 * This module includes:
 * - `provideMoshi`: Provides a singleton instance of the Moshi JSON parser with Kotlin support.
 * - `provideOkHttp`: Provides a singleton instance of the OkHttpClient with logging capabilities.
 * - `provideRetrofit`: Provides a singleton instance of Retrofit configured with the base URL, OkHttpClient, and Moshi converter.
 * - `provideProductApi`: Provides an instance of the ProductApi interface for making API calls to fetch product data.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Replace with your Postman mock base URL later.
    private const val BASE_URL = "https://d999a29f-c8d0-461d-9957-f738da351ca3.mock.pstmn.io/"

    @Provides
    @Singleton
    fun provideMoshi(): Moshi =
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logger)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    @Singleton
    fun provideProductApi(retrofit: Retrofit): ProductApi =
        retrofit.create(ProductApi::class.java)
}