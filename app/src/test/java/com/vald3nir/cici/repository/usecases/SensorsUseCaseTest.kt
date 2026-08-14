package com.vald3nir.cici.repository.usecases

import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.SensorApiModel
import com.vald3nir.cici.repository.database.dao.SensorDao
import com.vald3nir.cici.repository.database.dao.SensorEntity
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

class SensorsUseCaseTest {

    private val dao: SensorDao = mockk()
    private val dataSource: ApiDataSource = mockk()
    private val analyticsHelper: AnalyticsHelper = mockk(relaxed = true)
    private val useCase = SensorsUseCase(dao, dataSource, analyticsHelper)

    @Test
    fun `getSensorsFlow should map dao entities to dto`() = runBlocking {
        every { dao.getSensors() } returns flowOf(
            listOf(
                SensorEntity(
                    sensorId = "sensor-1",
                    alias = "Sala",
                    enabled = true,
                    type = "climate",
                    createdAt = "2026-09-14"
                )
            )
        )

        assertEquals(
            listOf(
                SensorDTO(
                    alias = "Sala",
                    createdAt = "2026-09-14",
                    sensorId = "sensor-1",
                    enabled = true,
                    type = "climate"
                )
            ),
            useCase.getSensorsFlow().first()
        )
    }

    @Test
    fun `getSensorFlow should map dao entity to dto`() = runBlocking {
        every { dao.getSensor("sensor-1") } returns flowOf(
            SensorEntity(sensorId = "sensor-1", alias = "Sala", enabled = true, type = "climate")
        )

        assertEquals(
            SensorDTO(
                alias = "Sala",
                createdAt = "",
                sensorId = "sensor-1",
                enabled = true,
                type = "climate"
            ),
            useCase.getSensorFlow("sensor-1").first()
        )
    }

    @Test
    fun `syncSensorsData should persist only sensors with an id`() = runBlocking {
        val expected = listOf(
            SensorEntity(
                sensorId = "sensor-1",
                alias = "Sala",
                enabled = true,
                type = "climate",
                createdAt = "2026-09-14",
                ip = "192.168.0.10"
            )
        )
        coEvery {
            dataSource.downloadSensors()
        } returns listOf(
            SensorApiModel(
                sensorId = "sensor-1",
                alias = "Sala",
                enabled = true,
                type = "climate",
                createdAt = "2026-09-14",
                ip = "192.168.0.10"
            ),
            SensorApiModel(sensorId = null, alias = "Invalid")
        )
        coEvery { dao.insertAll(expected) } returns Unit

        useCase.syncSensorsData()

        coVerify(exactly = 1) { dataSource.downloadSensors() }
        coVerify(exactly = 1) { dao.insertAll(expected) }
    }

    @Test
    fun `syncSensorsData should skip insertion when api returns no sensors`() = runBlocking {
        coEvery { dataSource.downloadSensors() } returns null

        useCase.syncSensorsData()

        coVerify(exactly = 1) { dataSource.downloadSensors() }
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }

    @Test
    fun `updateSensor should send mapped dto payload to datasource`() = runBlocking {
        val sensor = SensorDTO(
            alias = "Sala",
            createdAt = "2026-09-14",
            sensorId = "sensor-1",
            enabled = true,
            type = "climate"
        )
        val expectedPayload = SensorApiModel(
            alias = "Sala",
            createdAt = "2026-09-14",
            sensorId = "sensor-1",
            enabled = true,
            type = "climate"
        )
        coEvery { dataSource.updateSensor(expectedPayload) } returns Unit

        useCase.updateSensor(sensor)

        coVerify(exactly = 1) { dataSource.updateSensor(expectedPayload) }
    }

    @Test
    fun `getSolarSensorId should return id from dao`() = runBlocking {
        coEvery { dao.getSolarSensorId() } returns "solar-1"

        assertEquals("solar-1", useCase.getSolarSensorId())
    }
}
