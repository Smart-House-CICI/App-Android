package com.vald3nir.cici.repository.usecases

import com.google.firebase.database.DataSnapshot
import com.vald3nir.cici.domain.dtos.RealTimeDTO
import com.vald3nir.cici.repository.database.dao.RealtimeDao
import com.vald3nir.cici.repository.database.dao.RealtimeEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.extensions.orFalse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class RealtimeUseCase @Inject constructor(private val analyticsHelper: AnalyticsHelper, private val dao: RealtimeDao) {

    suspend fun updateRealtime(snapshot: DataSnapshot) {

        val items = snapshot.children.mapNotNull { child ->
            child.getValue(RealTimeDTO::class.java)?.toRealTimeEntity()
        }
        if (items.isNotEmpty()) {
            try {
                dao.insertAll(items)
                analyticsHelper.onLog("Dashboard items synced: ${items.size}")
            } catch (e: Exception) {
                analyticsHelper.onLog("Error saving items: ${e.message}")
            }
        } else {
            analyticsHelper.onLog("No items received from Firebase")
        }
    }

    fun getObserver(): Flow<List<RealTimeDTO>> = dao.getObserver().map { it.toRealTimeDTO() }

    fun getObserverSensorsOffline(): Flow<List<RealtimeEntity>> = dao.getObserverSensorsOffline()
}

private fun RealTimeDTO.toRealTimeEntity() = RealtimeEntity(
    sensorId = sensorId.orEmpty(),
    alias = alias,
    isOnline = isOnline.orFalse(),
    humidity = humidity,
    temperature = temperature,
    power = power,
    distance = distance,
    level = level
)

private fun List<RealtimeEntity>.toRealTimeDTO() = map { it.toRealTimeDTO() }

private fun RealtimeEntity.toRealTimeDTO() = RealTimeDTO(
    sensorId = sensorId,
    alias = alias,
    isOnline = isOnline.orFalse(),
    humidity = humidity,
    temperature = temperature,
    power = power,
    distance = distance,
    level = level
)