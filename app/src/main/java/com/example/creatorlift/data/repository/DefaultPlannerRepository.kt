package com.example.creatorlift.data.repository

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.creatorlift.core.notifications.ContentReminderWorker
import com.example.creatorlift.data.local.ContentPlanEntity
import com.example.creatorlift.data.local.CreatorLiftDatabase
import com.example.creatorlift.domain.model.ContentPlan
import com.example.creatorlift.domain.model.PlanStatus
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class DefaultPlannerRepository(context: Context) : PlannerRepository {

    private val appContext = context.applicationContext
    private val dao = CreatorLiftDatabase.getInstance(appContext).contentPlanDao()
    private val workManager = WorkManager.getInstance(appContext)

    private val isFirebaseConfigured: Boolean
        get() = FirebaseApp.getApps(appContext).isNotEmpty()

    override fun observePlans(uid: String): Flow<List<ContentPlan>> {
        return dao.observePlans(uid).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun savePlan(plan: ContentPlan): Result<Unit> {
        dao.upsertPlan(ContentPlanEntity.fromDomain(plan))
        scheduleOrCancelReminder(plan)

        if (isFirebaseConfigured) {
            syncPlanToFirestore(plan)
        }
        return Result.success(Unit)
    }

    override suspend fun updateStatus(plan: ContentPlan, newStatus: PlanStatus): Result<Unit> {
        val updated = plan.copy(status = newStatus)
        return savePlan(updated)
    }

    override suspend fun deletePlan(plan: ContentPlan): Result<Unit> {
        dao.deletePlan(plan.id, plan.uid)
        workManager.cancelUniqueWork(workName(plan.id))

        if (isFirebaseConfigured) {
            try {
                FirebaseFirestore.getInstance()
                    .collection("content_plans")
                    .document(plan.id)
                    .delete()
                    .await()
            } catch (_: Exception) {
                // Ignore remote delete error when offline
            }
        }
        return Result.success(Unit)
    }

    private fun scheduleOrCancelReminder(plan: ContentPlan) {
        val uniqueName = workName(plan.id)
        if (!plan.reminderEnabled || plan.status == PlanStatus.COMPLETED) {
            workManager.cancelUniqueWork(uniqueName)
            return
        }

        val now = System.currentTimeMillis()
        // Schedule at 9:00 AM on the publish date, or 10 seconds from now if publish date is today/past
        val delayMillis = (plan.publishDateMillis - now).coerceAtLeast(10_000L)

        val request = OneTimeWorkRequestBuilder<ContentReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    ContentReminderWorker.KEY_PLAN_ID to plan.id,
                    ContentReminderWorker.KEY_TITLE to plan.title,
                    ContentReminderWorker.KEY_PLATFORM to plan.platform
                )
            )
            .build()

        workManager.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
    }

    private suspend fun syncPlanToFirestore(plan: ContentPlan) {
        try {
            FirebaseFirestore.getInstance()
                .collection("content_plans")
                .document(plan.id)
                .set(
                    mapOf(
                        "id" to plan.id,
                        "uid" to plan.uid,
                        "title" to plan.title,
                        "description" to plan.description,
                        "platform" to plan.platform,
                        "publishDateMillis" to plan.publishDateMillis,
                        "status" to plan.status.name,
                        "reminderEnabled" to plan.reminderEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
        } catch (_: Exception) {
            // Room retains offline copy
        }
    }

    private fun workName(planId: String) = "plan_reminder_$planId"
}
