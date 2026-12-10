package com.vald3nir.cici.domain.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.vald3nir.cici.repository.usecases.RealtimeUseCase
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.services.threads.Dispatcher
import com.vald3nir.toolkit.core.services.threads.JobScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

@HiltWorker
internal class RealTimeWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val realtimeUseCase: RealtimeUseCase,
    @Dispatcher(JobScope.IO) private val ioDispatcher: CoroutineDispatcher,
    private val analyticsHelper: AnalyticsHelper,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = try {
        val dashboardReference = Firebase.database.getReference("real_time")
        suspendCancellableCoroutine { continuation ->
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    GlobalScope.launch(ioDispatcher) {
                        realtimeUseCase.updateRealtime(snapshot)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    analyticsHelper.onLog("Firebase listener cancelled: ${error.message}")
                    if (continuation.isActive) {
                        continuation.resume(Result.retry())
                    }
                }
            }
            dashboardReference.addValueEventListener(listener)
            // Garante que o listener do Firebase será removido se o Worker for cancelado
            continuation.invokeOnCancellation {
                dashboardReference.removeEventListener(listener)
            }
        }
    } catch (e: Exception) {
        analyticsHelper.onLog("Dashboard sync worker error: ${e.message}")
        Result.retry()
    }

    companion object {
        private const val WORK_NAME = "DashboardSyncWork"
        private const val WORK_NAME_FOREGROUND = "DashboardSyncWorkForeground"

        fun scheduleSyncWork(context: Context) {
            val workManager = WorkManager.getInstance(context)
            val immediateRequest = OneTimeWorkRequestBuilder<RealTimeWorker>().build()
            val periodicRequest = PeriodicWorkRequestBuilder<RealTimeWorker>(
                15, // O WorkManager não permite PeriodicWork com intervalo de 1 segundo (o mínimo é 15 minutos).
                TimeUnit.MINUTES
            ).build()
            workManager.enqueueUniqueWork(
                WORK_NAME_FOREGROUND,
                ExistingWorkPolicy.KEEP,
                immediateRequest
            )
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        }

        fun cancelSyncWork(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME_FOREGROUND)
        }
    }
}