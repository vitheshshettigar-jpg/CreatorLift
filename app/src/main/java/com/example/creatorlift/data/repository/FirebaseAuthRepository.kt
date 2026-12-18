package com.example.creatorlift.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.creatorlift.domain.model.AuthUser
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Handles authentication using Firebase Auth + Cloud Firestore when google-services.json is configured,
 * and falls back to a clearly-labeled Local Demo Auth mode when Firebase is not yet connected.
 */
class FirebaseAuthRepository(context: Context) : AuthRepository {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override val isFirebaseConfigured: Boolean =
        FirebaseApp.getApps(appContext).isNotEmpty() || initializeFirebaseIfAvailable()

    private val firebaseAuth: FirebaseAuth? =
        if (isFirebaseConfigured) FirebaseAuth.getInstance() else null

    private val _currentUser = MutableStateFlow(loadInitialUser())
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    init {
        firebaseAuth?.addAuthStateListener { auth ->
            val fbUser = auth.currentUser
            _currentUser.value = fbUser?.let {
                AuthUser(
                    uid = it.uid,
                    displayName = it.displayName.orEmpty().ifBlank { "Creator" },
                    email = it.email.orEmpty(),
                    isDemoMode = false
                )
            }
        }
    }

    private fun initializeFirebaseIfAvailable(): Boolean {
        return try {
            FirebaseApp.initializeApp(appContext) != null
        } catch (_: Exception) {
            false
        }
    }

    private fun loadInitialUser(): AuthUser? {
        if (isFirebaseConfigured) {
            val fbUser = firebaseAuth?.currentUser ?: return null
            return AuthUser(
                uid = fbUser.uid,
                displayName = fbUser.displayName.orEmpty().ifBlank { "Creator" },
                email = fbUser.email.orEmpty(),
                isDemoMode = false
            )
        }
        val uid = prefs.getString(KEY_DEMO_UID, null) ?: return null
        val email = prefs.getString(KEY_DEMO_EMAIL, null) ?: return null
        val name = prefs.getString(KEY_DEMO_NAME, "Creator") ?: "Creator"
        return AuthUser(uid = uid, displayName = name, email = email, isDemoMode = true)
    }

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        val cleanEmail = email.trim()
        if (firebaseAuth != null) {
            return try {
                val result = firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).await()
                val user = result.user ?: return Result.failure(IllegalStateException("Sign-in failed."))
                val authUser = AuthUser(
                    uid = user.uid,
                    displayName = user.displayName.orEmpty().ifBlank { "Creator" },
                    email = user.email.orEmpty(),
                    isDemoMode = false
                )
                _currentUser.value = authUser
                Result.success(authUser)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // Local Demo Auth fallback
        val savedEmail = prefs.getString(KEY_REGISTERED_EMAIL, null)
        val savedPassword = prefs.getString(KEY_REGISTERED_PASSWORD, null)
        val savedName = prefs.getString(KEY_REGISTERED_NAME, "Creator") ?: "Creator"
        val savedUid = prefs.getString(KEY_REGISTERED_UID, null)

        return if (savedEmail != null && savedEmail.equals(cleanEmail, ignoreCase = true) && savedPassword == password && savedUid != null) {
            val demoUser = AuthUser(uid = savedUid, displayName = savedName, email = cleanEmail, isDemoMode = true)
            saveActiveDemoSession(demoUser)
            _currentUser.value = demoUser
            Result.success(demoUser)
        } else {
            Result.failure(IllegalArgumentException("Invalid email or password. Register a demo account first."))
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<AuthUser> {
        val cleanName = name.trim()
        val cleanEmail = email.trim()

        if (firebaseAuth != null) {
            return try {
                val result = firebaseAuth.createUserWithEmailAndPassword(cleanEmail, password).await()
                val user = result.user ?: return Result.failure(IllegalStateException("Registration failed."))

                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanName)
                    .build()
                user.updateProfile(profileUpdates).await()

                initializeFirestoreUserRecords(uid = user.uid, name = cleanName, email = cleanEmail)

                val authUser = AuthUser(
                    uid = user.uid,
                    displayName = cleanName,
                    email = cleanEmail,
                    isDemoMode = false
                )
                _currentUser.value = authUser
                Result.success(authUser)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // Local Demo Auth fallback
        val demoUid = "demo_${UUID.randomUUID().toString().take(8)}"
        prefs.edit()
            .putString(KEY_REGISTERED_UID, demoUid)
            .putString(KEY_REGISTERED_NAME, cleanName)
            .putString(KEY_REGISTERED_EMAIL, cleanEmail)
            .putString(KEY_REGISTERED_PASSWORD, password)
            .apply()

        val demoUser = AuthUser(uid = demoUid, displayName = cleanName, email = cleanEmail, isDemoMode = true)
        saveActiveDemoSession(demoUser)
        _currentUser.value = demoUser
        return Result.success(demoUser)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (firebaseAuth != null) {
            return try {
                firebaseAuth.sendPasswordResetEmail(cleanEmail).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        return Result.success(Unit)
    }

    override suspend fun deleteAccount(): Result<Unit> {
        val fbUser = firebaseAuth?.currentUser
        if (fbUser != null) {
            return try {
                val uid = fbUser.uid
                val db = FirebaseFirestore.getInstance()
                // Delete user-owned documents where rules allow or clear user profile/settings
                listOf("saved_ideas", "content_plans", "collaborations").forEach { col ->
                    val snap = db.collection(col).whereEqualTo("uid", uid).get().await()
                    snap.documents.forEach { it.reference.delete().await() }
                }
                fbUser.delete().await()
                _currentUser.value = null
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        // Local Demo Mode permanent deletion
        prefs.edit().clear().apply()
        _currentUser.value = null
        return Result.success(Unit)
    }

    override fun signOut() {
        firebaseAuth?.signOut()
        prefs.edit()
            .remove(KEY_DEMO_UID)
            .remove(KEY_DEMO_EMAIL)
            .remove(KEY_DEMO_NAME)
            .apply()
        _currentUser.value = null
    }

    private fun saveActiveDemoSession(user: AuthUser) {
        prefs.edit()
            .putString(KEY_DEMO_UID, user.uid)
            .putString(KEY_DEMO_EMAIL, user.email)
            .putString(KEY_DEMO_NAME, user.displayName)
            .apply()
    }

    /**
     * Creates the initial user, Free Plan subscription, and usage tracking documents in Firestore.
     */
    private suspend fun initializeFirestoreUserRecords(uid: String, name: String, email: String) {
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()

        val userRef = db.collection("users").document(uid)
        batch.set(
            userRef,
            mapOf(
                "uid" to uid,
                "displayName" to name,
                "email" to email,
                "onboardingCompleted" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )

        val subscriptionRef = db.collection("subscriptions").document(uid)
        batch.set(
            subscriptionRef,
            mapOf(
                "uid" to uid,
                "planId" to "free",
                "planName" to "Free Plan",
                "status" to "active",
                "isDemoMode" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val usageRef = db.collection("usage").document(uid)
        batch.set(
            usageRef,
            mapOf(
                "uid" to uid,
                "dailyIdeasUsed" to 0,
                "dailyCaptionsUsed" to 0,
                "lastResetAt" to FieldValue.serverTimestamp()
            )
        )

        batch.commit().await()
    }

    private companion object {
        const val PREFS_NAME = "creatorlift_demo_auth"
        const val KEY_DEMO_UID = "demo_uid"
        const val KEY_DEMO_EMAIL = "demo_email"
        const val KEY_DEMO_NAME = "demo_name"
        const val KEY_REGISTERED_UID = "reg_uid"
        const val KEY_REGISTERED_NAME = "reg_name"
        const val KEY_REGISTERED_EMAIL = "reg_email"
        const val KEY_REGISTERED_PASSWORD = "reg_password"
    }
}
