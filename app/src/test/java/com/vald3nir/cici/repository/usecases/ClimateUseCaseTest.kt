package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.ClimateApiModel
import com.vald3nir.cici.repository.database.dao.ClimateDao
import com.vald3nir.cici.repository.database.dao.ClimateEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class ClimateUseCaseTest {

    private val dao: ClimateDao = mockk()
    private val dataSource: ApiDataSource = mockk()
    private val analyticsHelper: AnalyticsHelper = mockk(relaxed = true)
    private val useCase = ClimateUseCase(dao, dataSource, analyticsHelper)

    @Test
    fun `syncClimateData should persist valid climate data with missing measurements defaulted`() = runBlocking {
        val sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2"
        val expected = listOf(
            ClimateEntity(date = "2026-09-01", humidity = 0.0, sensorId = sensorId, temperature = 0.0)
        )
        coEvery {
            dataSource.downloadClimate()
        } returns listOf(
            ClimateApiModel(date = "2026-09-01", sensorId = sensorId),
            ClimateApiModel(date = "2026-09-02", sensorId = null),
            ClimateApiModel(date = null, sensorId = sensorId)
        )
        coEvery { dao.insertAll(expected) } returns Unit

        useCase.syncClimateData()

        coVerify(exactly = 1) { dataSource.downloadClimate() }
        coVerify(exactly = 1) { dao.insertAll(expected) }
    }

    @Test
    fun `syncClimateData should skip insertion when there is no valid data`() = runBlocking {
        coEvery { dataSource.downloadClimate() } returns null

        useCase.syncClimateData()

        coVerify(exactly = 1) { dataSource.downloadClimate() }
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }
}
