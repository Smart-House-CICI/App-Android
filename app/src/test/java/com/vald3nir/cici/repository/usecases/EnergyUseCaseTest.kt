package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.EnergyApiModel
import com.vald3nir.cici.repository.database.dao.EnergyDao
import com.vald3nir.cici.repository.database.dao.EnergyEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class EnergyUseCaseTest {

    private val dao: EnergyDao = mockk()
    private val dataSource: ApiDataSource = mockk()
    private val analyticsHelper: AnalyticsHelper = mockk(relaxed = true)
    private val useCase = EnergyUseCase(dao, dataSource, analyticsHelper)

    @Test
    fun `syncEnergyData should persist valid energy data and default missing power`() = runBlocking {
        val sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2"
        val expected = listOf(
            EnergyEntity(date = "2026-09-01", power = 0.0, sensorId = sensorId)
        )
        coEvery {
            dataSource.downloadEnergy()
        } returns listOf(
            EnergyApiModel(date = "2026-09-01", sensorId = sensorId),
            EnergyApiModel(date = "2026-09-02", sensorId = null),
            EnergyApiModel(date = null, sensorId = sensorId)
        )
        coEvery { dao.insertAll(expected) } returns Unit

        useCase.syncEnergyData()

        coVerify(exactly = 1) { dataSource.downloadEnergy() }
        coVerify(exactly = 1) { dao.insertAll(expected) }
    }

    @Test
    fun `syncEnergyData should skip insertion when there is no valid data`() = runBlocking {
        coEvery { dataSource.downloadEnergy() } returns emptyList()

        useCase.syncEnergyData()

        coVerify(exactly = 1) { dataSource.downloadEnergy() }
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }
}
