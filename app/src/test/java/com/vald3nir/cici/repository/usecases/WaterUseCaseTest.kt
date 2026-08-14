package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.WaterApiModel
import com.vald3nir.cici.repository.database.dao.WaterDao
import com.vald3nir.cici.repository.database.dao.WaterEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test

class WaterUseCaseTest {

    private val dao: WaterDao = mockk()
    private val dataSource: ApiDataSource = mockk()
    private val analyticsHelper: AnalyticsHelper = mockk(relaxed = true)
    private val useCase = WaterUseCase(dao, dataSource, analyticsHelper)

    @Test
    fun `syncWaterData should persist valid water records and default missing consumption`() = runBlocking {
        val expected = listOf(
            WaterEntity(
                sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                date = "2026-09-01",
                consumption = 0.0
            )
        )
        coEvery {
            dataSource.downloadWater()
        } returns listOf(
            WaterApiModel(date = "2026-09-01", sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2"),
            WaterApiModel(date = "2026-09-02", consumption = 10.0, sensorId = null),
            WaterApiModel(
                date = null,
                consumption = 10.0,
                sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2"
            )
        )
        coEvery { dao.insertAll(expected) } returns listOf(1L)

        useCase.syncWaterData()

        coVerify(exactly = 1) { dataSource.downloadWater() }
        coVerify(exactly = 1) { dao.insertAll(expected) }
    }

    @Test
    fun `syncWaterData should skip insertion when api returns no water data`() = runBlocking {
        coEvery { dataSource.downloadWater() } returns null

        useCase.syncWaterData()

        coVerify(exactly = 1) { dataSource.downloadWater() }
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }
}
