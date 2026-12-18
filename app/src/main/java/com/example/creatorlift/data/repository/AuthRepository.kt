package com.example.creatorlift.data.repository

import com.example.creatorlift.domain.model.AuthUser
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<AuthUser?>
    val isFirebaseConfigured: Boolean

    suspend fun signIn(email: String, password: String): Result<AuthUser>
    suspend fun register(name: String, email: String, password: String): Result<AuthUser>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    suspend fun deleteAccount(): Result<Unit>
    fun signOut()
}
