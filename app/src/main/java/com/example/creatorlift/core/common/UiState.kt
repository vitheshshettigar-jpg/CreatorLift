package com.example.creatorlift.core.common

/**
 * Represents the standard UI state for screens and async operations across CreatorLift.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val isOffline: Boolean = false) : UiState<Nothing>
    data class Empty(val message: String) : UiState<Nothing>
}
