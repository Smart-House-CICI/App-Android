package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.domain.dtos.SelectDateDTO
import com.vald3nir.cici.domain.dtos.SolarDTO
import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.SolarApiModel
import com.vald3nir.cici.repository.database.dao.SolarDao
import com.vald3nir.cici.repository.database.dao.SolarEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import com.vald3nir.toolkit.core.utils.extensions.formatNumberWithZeroPrefix
import com.vald3nir.toolkit.core.utils.extensions.orZero
import com.vald3nir.toolkit.core.utils.security.orNewUUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SolarUseCase @Inject constructor(
    private val dao: SolarDao,
    private val dataSource: ApiDataSource,
    private val analyticsHelper: AnalyticsHelper,
) {

    suspend fun tableIsEmpty() = dao.isEmpty()

    suspend fun syncSolarData() {
        val entities: List<SolarEntity> = dataSource.downloadSolar().orEmpty()
            .filter { it.sensorId != null && it.date != null }
            .map {
                SolarEntity(
                    date = it.date.orEmpty(),
                    power = it.power.orZero(),
                    sensorId = it.sensorId.orNewUUID(),
                )
            }

        analyticsHelper.onLog("Saving Solar: ${entities.size} entities")
        dao.clearAndInsertAll(entities)
    }

    fun loadSolarTotal(sensorId: String): Flow<List<SolarDTO>> = dao.loadSolarTotal(sensorId).map { list ->
        list.map { SolarDTO(sensorId = sensorId, date = it.year, power = it.power) }
    }

    fun loadSolarYearly(sensorId: String, year: String): Flow<List<SolarDTO>> = dao.loadSolarYearly(sensorId = sensorId, year = year).map { list ->
        list.map { SolarDTO(sensorId = sensorId, date = it.month, power = it.power) }
    }

    fun loadSolarMonthly(sensorId: String, date: SelectDateDTO): Flow<List<SolarDTO>> = dao.loadSolarMonthly(
        sensorId = sensorId,
        yearMonth = "${date.year}-${date.month.formatNumberWithZeroPrefix()}"
    ).map { list ->
        list.map { SolarDTO(sensorId = sensorId, date = it.date, power = it.power) }
    }

    suspend fun updateSolarData(solar: SolarDTO) {
        val sensorId = solar.sensorId.orNewUUID()
        val power = solar.power.orZero()
        val date = solar.date
        // Atualização local (Room)
        analyticsHelper.onLog("Update Solar on BD: $sensorId")
        dao.insert(SolarEntity(date = date, power = power, sensorId = sensorId))
        // Atualização remota (API)
        analyticsHelper.onLog("Update Solar on API: $sensorId")
        dataSource.updateSolar(SolarApiModel(date = date, power = power, sensorId = sensorId))
    }
}