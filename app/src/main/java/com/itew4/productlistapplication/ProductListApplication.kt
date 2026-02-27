package com.itew4.productlistapplication

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * The @HiltAndroidApp annotation generates the Hilt dependency injection container
 * at the Application level, which is required for all @AndroidEntryPoint annotated
 * activities to work properly.
 *
 * Hilt is Google dependency injection library built on top of Dagger,
 * designed to simplify the process.
 *
 * Instead of your code manually creating objects like Retrofit, RoomDatabase, Repositories,
 * etc. A DI framework creates them for you.
 */
@HiltAndroidApp
class ProductListApplication : Application()