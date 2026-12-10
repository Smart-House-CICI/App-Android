package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.domain.dtos.EnergyDTO
import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.database.dao.EnergyDao
import com.vald3nir.cici.repository.database.dao.EnergyEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.extensions.orZero
import com.vald3nir.toolkit.core.utils.security.orNewUUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class EnergyUseCase @Inject constructor(
    private val dao: EnergyDao,
    private val dataSource: ApiDataSource,
    private val analyticsHelper: AnalyticsHelper,
) {

    suspend fun tableIsEmpty() = dao.isEmpty()

    suspend fun syncEnergyData() {
        val entities: List<EnergyEntity> = dataSource.downloadEnergy().orEmpty()
            .filter { it.sensorId != null && it.date != null }
            .map {
                EnergyEntity(
                    date = it.date.orEmpty(),
                    power = it.power.orZero(),
                    sensorId = it.sensorId.orNewUUID(),
                )
            }
        analyticsHelper.onLog("Saving Energy: ${entities.size} entities")
        dao.clearAndInsertAll(entities)
    }

    fun loadEnergyTotal(sensorId: String): Flow<List<EnergyDTO>> =
        dao.loadEnergyTotal(sensorId = sensorId).map { list ->
            list.map { EnergyDTO(sensorId = sensorId, date = it.year, power = it.power) }
        }

    fun loadEnergyYearly(sensorId: String, year: String): Flow<List<EnergyDTO>> =
        dao.loadEnergyYearly(sensorId = sensorId, year = year).map { list ->
            list.map { EnergyDTO(sensorId = sensorId, date = it.month, power = it.power) }
        }

    fun loadEnergyLast24Hours(sensorId: String): Flow<List<EnergyDTO>> =
        dao.loadEnergyLast24Hours(sensorId = sensorId).map { list ->
            list.map { EnergyDTO(sensorId = sensorId, date = it.hour, power = it.power) }
        }

    fun loadEnergyLast7Days(sensorId: String): Flow<List<EnergyDTO>> =
        dao.loadEnergyLast7Days(sensorId = sensorId).map { list ->
            list.map { EnergyDTO(sensorId = sensorId, date = it.day, power = it.power) }
        }
}