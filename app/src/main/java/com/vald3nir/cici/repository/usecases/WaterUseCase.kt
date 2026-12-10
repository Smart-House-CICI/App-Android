package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.domain.dtos.WaterDTO
import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.database.dao.WaterDao
import com.vald3nir.cici.repository.database.dao.WaterEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.extensions.orZero
import com.vald3nir.toolkit.core.utils.security.orNewUUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class WaterUseCase @Inject constructor(
    private val dao: WaterDao,
    private val dataSource: ApiDataSource,
    private val analyticsHelper: AnalyticsHelper,
) {

    suspend fun tableIsEmpty() = dao.isEmpty()

    suspend fun syncWaterData() {
        val entities: List<WaterEntity> = dataSource.downloadWater().orEmpty()
            .filter { it.sensorId != null && it.date != null }
            .map {
                WaterEntity(
                    date = it.date.orEmpty(),
                    consumption = it.consumption.orZero(),
                    sensorId = it.sensorId.orNewUUID(),
                )
            }
        analyticsHelper.onLog("Saving Water: ${entities.size} entities")
        dao.clearAndInsertAll(entities)
    }

    fun loadWaterTotal(sensorId: String): Flow<List<WaterDTO>> = dao.loadWaterTotal(sensorId = sensorId).map { list ->
        list.map { WaterDTO(sensorId = sensorId, date = it.year, consumption = it.consumption) }
    }

    fun loadWaterYearly(sensorId: String, year: String): Flow<List<WaterDTO>> = dao.loadWaterYearly(sensorId = sensorId, year = year).map { list ->
        list.map { WaterDTO(sensorId = sensorId, date = it.month, consumption = it.consumption) }
    }

    fun loadWaterLast7Days(sensorId: String): Flow<List<WaterDTO>> = dao.loadWaterLast7Days(sensorId = sensorId).map { list ->
        list.map { WaterDTO(sensorId = sensorId, date = it.date, consumption = it.consumption) }
    }
}