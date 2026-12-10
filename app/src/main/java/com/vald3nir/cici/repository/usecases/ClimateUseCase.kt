package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.domain.dtos.ClimateDTO
import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.database.dao.ClimateDao
import com.vald3nir.cici.repository.database.dao.ClimateEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.extensions.orZero
import com.vald3nir.toolkit.core.utils.security.orNewUUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class ClimateUseCase @Inject constructor(
    private val dao: ClimateDao,
    private val dataSource: ApiDataSource,
    private val analyticsHelper: AnalyticsHelper,
) {

    suspend fun tableIsEmpty() = dao.isEmpty()

    suspend fun syncClimateData() {
        val entities: List<ClimateEntity> = dataSource.downloadClimate().orEmpty()
            .filter { it.sensorId != null && it.date != null }
            .map {
                ClimateEntity(
                    date = it.date.orEmpty(),
                    humidity = it.humidity.orZero(),
                    sensorId = it.sensorId.orNewUUID(),
                    temperature = it.temperature.orZero(),
                )
            }
        analyticsHelper.onLog("Saving Climate: ${entities.size} entities")
        dao.clearAndInsertAll(entities)
    }

    fun loadEnergyLast24Hours(date: String): Flow<List<ClimateDTO>> =
        dao.loadClimateLast24Hours(date = date).map { list ->
            list.map {
                ClimateDTO(
                    date = it.date,
                    humidity = it.humidity,
                    sensorId = it.sensorId,
                    temperature = it.temperature,
                )
            }
        }
}