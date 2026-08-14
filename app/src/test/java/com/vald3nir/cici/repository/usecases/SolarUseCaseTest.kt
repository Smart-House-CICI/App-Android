package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.domain.dtos.SelectDateDTO
import com.vald3nir.cici.domain.dtos.SolarDTO
import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.SolarApiModel
import com.vald3nir.cici.repository.database.dao.SolarYearlyResult
import com.vald3nir.cici.repository.database.dao.SolarTotalResult
import com.vald3nir.cici.repository.database.dao.SolarDao
import com.vald3nir.cici.repository.database.dao.SolarEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SolarUseCaseTest {

    private val dao: SolarDao = mockk()
    private val dataSource: ApiDataSource = mockk()
    private val analyticsHelper: AnalyticsHelper = mockk(relaxed = true)
    private val useCase = SolarUseCase(dao, dataSource, analyticsHelper)

    @Test
    fun `syncSolarData should persist valid solar records`() = runBlocking {
        val expected = listOf(
            SolarEntity(
                sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                date = "2026-09-01",
                power = 14.2
            )
        )
        coEvery {
            dataSource.downloadSolar()
        } returns listOf(
            SolarApiModel(
                date = "2026-09-01",
                power = 14.2,
                sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2"
            ),
            SolarApiModel(date = "2026-09-02", power = 5.0, sensorId = null),
            SolarApiModel(
                date = null,
                power = 5.0,
                sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2"
            )
        )
        coEvery { dao.insertAll(expected) } returns Unit

        useCase.syncSolarData()

        coVerify(exactly = 1) { dataSource.downloadSolar() }
        coVerify(exactly = 1) { dao.insertAll(expected) }
    }

    @Test
    fun `loadSolarPowerSumByYear should map dao totals to solar dto`() = runBlocking {
        every {
            dao.loadSolarTotal("31f820c2-9729-11ec-882e-a463a116a9e2")
        } returns flowOf(
            listOf(
                SolarTotalResult(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    year = "2026",
                    power = 120.0
                )
            )
        )

        assertEquals(
            listOf(
                SolarDTO(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    date = "2026",
                    power = 120.0
                )
            ),
            useCase.loadSolarTotal("31f820c2-9729-11ec-882e-a463a116a9e2").first()
        )
    }

    @Test
    fun `loadSolarPowerSumByMonthForYear should map dao totals to solar dto`() = runBlocking {
        every {
            dao.loadSolarYearly("31f820c2-9729-11ec-882e-a463a116a9e2", "2026")
        } returns flowOf(
            listOf(
                SolarYearlyResult(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    month = "09",
                    power = 120.0
                )
            )
        )

        assertEquals(
            listOf(
                SolarDTO(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    date = "09",
                    power = 120.0
                )
            ),
            useCase.loadSolarYearly(
                "31f820c2-9729-11ec-882e-a463a116a9e2",
                "2026"
            ).first()
        )
    }

    @Test
    fun `observeByYearMonth should format month and map records to dto`() = runBlocking {
        every {
            dao.loadSolarMonthly("31f820c2-9729-11ec-882e-a463a116a9e2", "2026-09")
        } returns flowOf(
            listOf(
                SolarEntity(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    date = "2026-09-01",
                    power = 14.2
                )
            )
        )

        assertEquals(
            listOf(
                SolarDTO(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    date = "2026-09-01",
                    power = 14.2
                )
            ),
            useCase.loadSolarMonthly(
                "31f820c2-9729-11ec-882e-a463a116a9e2",
                SelectDateDTO(month = 9, year = 2026)
            ).first()
        )
    }

    @Test
    fun `updateSolarData should update local database and api`() = runBlocking {
        val sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2"
        val solar = SolarDTO(sensorId = sensorId, date = "2026-09-01", power = 14.2)
        val entity = SolarEntity(sensorId = sensorId, date = "2026-09-01", power = 14.2)
        val payload = SolarApiModel(date = "2026-09-01", power = 14.2, sensorId = sensorId)
        coEvery { dao.insert(entity) } returns Unit
        coEvery { dataSource.updateSolar(payload) } returns Unit

        useCase.updateSolarData(solar)

        coVerify(exactly = 1) { dao.insert(entity) }
        coVerify(exactly = 1) { dataSource.updateSolar(payload) }
    }
}
