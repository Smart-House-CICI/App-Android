package com.vald3nir.cici.domain.workers

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vald3nir.cici.R
import com.vald3nir.cici.repository.database.dao.RealtimeEntity
import com.vald3nir.cici.repository.usecases.RealtimeUseCase
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.services.sync.worker.BaseSyncWorker
import com.vald3nir.toolkit.core.services.threads.Dispatcher
import com.vald3nir.toolkit.core.services.threads.JobScope
import com.vald3nir.toolkit.core.utils.extensions.buildNotification
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@HiltWorker
internal class OfflineSensorNotificationWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val realtimeUseCase: RealtimeUseCase,
    @Dispatcher(JobScope.IO) private val ioDispatcher: CoroutineDispatcher,
    private val analyticsHelper: AnalyticsHelper,
) : BaseSyncWorker(
    notificationTitle = appContext.getString(R.string.offline_sensor_notification_title),
    appContext = appContext,
    workerParams = workerParams,
    ioDispatcher = ioDispatcher
) {

    override suspend fun doSafeWork(): Result = withContext(ioDispatcher) {
        val offlineSensors = realtimeUseCase.getObserverSensorsOffline().first()
        if (offlineSensors.isEmpty()) {
            return@withContext Result.success()
        }

        if (!NotificationManagerCompat.from(appContext).areNotificationsEnabled()) {
            analyticsHelper.onLog("Offline sensor notification skipped: notifications disabled")
            return@withContext Result.success()
        }

        notifyOfflineSensors(offlineSensors)
        Result.success()
    }

    private fun notifyOfflineSensors(offlineSensors: List<RealtimeEntity>) {
        val sensorNames = offlineSensors.joinToString(separator = ", ") { it.alias?.takeIf(String::isNotBlank) ?: it.sensorId }
        appContext.buildNotification(
            channelId = NOTIFICATION_CHANNEL_ID,
            channelName = appContext.getString(R.string.offline_sensor_notification_channel_name),
            channelDescription = appContext.getString(R.string.offline_sensor_notification_channel_description),
            notificationTitle = appContext.getString(R.string.offline_sensor_notification_title),
            icon = com.vald3nir.toolkit.core.R.drawable.ic_notification
        )

        val notificationManager = ContextCompat.getSystemService(appContext, NotificationManager::class.java)
        notificationManager?.notify(
            OFFLINE_SENSOR_NOTIFICATION_ID,
            NotificationCompat.Builder(appContext, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(com.vald3nir.toolkit.core.R.drawable.ic_notification)
                .setContentTitle(appContext.getString(R.string.offline_sensor_notification_title))
                .setContentText(
                    appContext.resources.getQuantityString(
                        R.plurals.offline_sensor_notification_content,
                        offlineSensors.size,
                        sensorNames
                    )
                )
                .setStyle(NotificationCompat.BigTextStyle().bigText(sensorNames))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
        )
    }

    companion object {
        private const val WORK_NAME = "OfflineSensorNotificationWork"
        private const val NOTIFICATION_CHANNEL_ID = "OfflineSensorNotificationChannel"
        private const val OFFLINE_SENSOR_NOTIFICATION_ID = 2002

        fun scheduleSyncWork(context: Context) {
            val request = PeriodicWorkRequestBuilder<OfflineSensorNotificationWorker>(
                15,
                TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancelSyncWork(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
