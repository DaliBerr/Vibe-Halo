package com.vibe.halo.mobile.notifications

import android.content.Context
import androidx.work.*
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.vibe.halo.mobile.VibeHaloApplication
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/** Bounded token maintenance only: never watches events or submits decisions. */
class TokenMaintenance(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val afterBoot = inputData.getBoolean(AFTER_BOOT, false)
        if (afterBoot && (!NotificationBootReceiver.isEnabled(applicationContext) ||
                FirebaseApp.getApps(applicationContext).isEmpty())) return Result.success()
        val repository = (applicationContext as VibeHaloApplication).repository
        return try {
            repository.load(startDiscovery = false)
            if (!repository.state.value.loaded) return retryOrFail()
            val token = if (afterBoot) {
                if (repository.state.value.computers.none { it.state == "active" }) return Result.success()
                withContext(Dispatchers.IO) {
                    Tasks.await(FirebaseMessaging.getInstance().token, 20, TimeUnit.SECONDS)
                }
            } else null
            if (afterBoot && !NotificationBootReceiver.isEnabled(applicationContext)) return Result.success()
            if (repository.syncMaintenance(token)) Result.success() else retryOrFail()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            retryOrFail()
        }
    }

    private fun retryOrFail(): Result = if (runAttemptCount < 4) Result.retry() else Result.failure()

    companion object {
        private const val AFTER_BOOT = "after-boot"
        private const val BOOT_WORK_NAME = "vibe-halo-token-after-boot"

        private fun request(afterBoot: Boolean) = OneTimeWorkRequestBuilder<TokenMaintenance>()
            .setInputData(workDataOf(AFTER_BOOT to afterBoot))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build()

        fun enqueue(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork("vibe-halo-token", ExistingWorkPolicy.REPLACE, request(false))
        }

        fun enqueueAfterBoot(context: Context): Operation =
            WorkManager.getInstance(context).enqueueUniqueWork(BOOT_WORK_NAME, ExistingWorkPolicy.KEEP, request(true))

        fun cancelAfterBoot(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(BOOT_WORK_NAME)
        }
    }
}
