package com.example.creatorlift.domain.model

/**
 * Represents the currently authenticated CreatorLift user.
 * [isDemoMode] is true when running without a connected Firebase project (google-services.json).
 */
data class AuthUser(
    val uid: String,
    val displayName: String,
    val email: String,
    val isDemoMode: Boolean = false
)
