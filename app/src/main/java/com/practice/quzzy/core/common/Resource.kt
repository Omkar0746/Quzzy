package com.practice.quzzy.core.common

/**
 * Generic wrapper representing the state of an asynchronous operation across layers.
 */
sealed interface Resource<out T> {
    data object Loading : Resource<Nothing>
    data class Success<out T>(val data: T) : Resource<T>
    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : Resource<Nothing>
}
