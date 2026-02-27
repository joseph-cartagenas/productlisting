package com.itew4.productlistapplication.data.repository

import javax.inject.Qualifier

/**
 * Qualifier annotation to identify the IO dispatcher for dependency injection.
 * This is used to distinguish the IO dispatcher from other dispatchers
 * (e.g., Main, Default) when injecting dependencies.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher