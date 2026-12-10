package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.domain.enums.SensorTypeEnum
import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.SensorApiModel
import com.vald3nir.cici.repository.database.dao.SensorDao
import com.vald3nir.cici.repository.database.dao.SensorEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.security.generateUUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SensorsUseCase @Inject constructor(
    private val dao: SensorDao,
    private val dataSource: ApiDataSource,
    private val analyticsHelper: AnalyticsHelper,
) {
    suspend fun tableIsEmpty() = dao.isEmpty()

    fun getSensorsFlow(): Flow<List<SensorDTO>> = dao.getSensors().map { entities ->
        entities.map { it.toSensorDTO() }
    }

    fun getSensorFlow(sensorId: String): Flow<SensorDTO> = dao.getSensor(sensorId).map { entity ->
        entity.toSensorDTO()
    }

    suspend fun getSolarSensorId() = dao.getSolarSensorId()

    fun getSolarSensorsFlow(): Flow<List<SensorDTO>> = dao.getSolarSensorsFlow().map { list ->
        list.map { it.toSensorDTO() }
    }

    fun getWaterSensorsFlow(): Flow<List<SensorDTO>> = dao.getWaterSensorsFlow().map { list ->
        list.map { it.toSensorDTO() }
    }

    fun getEnergySensorsFlow(): Flow<List<SensorDTO>> = dao.getEnergySensorsFlow().map { list ->
        list.map { it.toSensorDTO() }
    }

    suspend fun syncSensorsData() {
        val entities: List<SensorEntity> = dataSource.downloadSensors().orEmpty()
            .filter { it.sensorId != null }
            .map { it.toEntity() }
        analyticsHelper.onLog("Saving Sensors: ${entities.size} entities")
        dao.clearAndInsertAll(entities)
    }

    suspend fun updateSensor(sensor: SensorDTO) {
        analyticsHelper.onLog("Update sensor: ${sensor.sensorId}")
        dataSource.updateSensor(sensor.toSensorApiModel())
        dao.update(sensor.toEntity())
    }

    suspend fun registerSensor(alias: String?, type: SensorTypeEnum?) {
        analyticsHelper.onLog("Register sensor: Alias - ${alias}, type: $type")
        dataSource.registerSensor(payload = SensorApiModel(alias = alias, type = type?.value))
    }
}

private fun SensorEntity.toSensorDTO() = SensorDTO(
    alias = alias.orEmpty(),
    createdAt = createdAt.orEmpty(),
    sensorId = sensorId,
    enabled = enabled,
    type = type,
    ip = ip,
    mac = mac,
    updateAt = updateAt,
    wifi = wifi,
    wifiQuality = wifiQuality
)

private fun SensorDTO.toSensorApiModel() = SensorApiModel(
    alias = alias,
    createdAt = createdAt,
    sensorId = sensorId,
    enabled = enabled,
    type = type,
    ip = ip,
    mac = mac,
    updateAt = updateAt,
    wifi = wifi,
    wifiQuality = wifiQuality
)

private fun SensorDTO.toEntity() = SensorEntity(
    sensorId = sensorId ?: generateUUID(),
    alias = alias,
    createdAt = createdAt,
    enabled = enabled,
    type = type,
    ip = ip,
    mac = mac,
    updateAt = updateAt,
    wifi = wifi,
    wifiQuality = wifiQuality
)

private fun SensorApiModel.toEntity() = SensorEntity(
    sensorId = sensorId ?: generateUUID(),
    alias = alias,
    createdAt = createdAt,
    enabled = enabled,
    type = type,
    ip = ip,
    mac = mac,
    updateAt = updateAt,
    wifi = wifi,
    wifiQuality = wifiQuality
)
