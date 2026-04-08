package com.inride.client.core.base

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineExceptionHandler

/**
 * Base ViewModel for all new migrated screens.
 * Provides common coroutine exception handling.
 */
abstract class BaseViewModel : ViewModel() {

    /**
     * Global coroutine exception handler — logs errors to prevent silent crashes.
     * Subclasses can override this for custom error handling.
     */
    protected val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        com.inride.client.core.util.AppLogger.create(this::class.java).e("Coroutine exception: ${throwable.localizedMessage}", throwable)
    }
}
