package com.vald3nir.cici.repository.api.datasource

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.ApiService
import com.vald3nir.cici.repository.api.SensorApiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SensorDataSourceTest {

    private val api: ApiService = mockk()
    private val dataSource = ApiDataSource(api)

    @Test
    fun `downloadSensors should delegate to api and return downloaded data`() = runBlocking {
        val expected = listOf(
            SensorApiModel(
                alias = "Sala",
                sensorId = "sensor-1",
                enabled = true,
                type = "climate",
                wifiQuality = "-48"
            )
        )
        coEvery { api.downloadSensors() } returns expected

        assertEquals(expected, dataSource.downloadSensors())
        coVerify(exactly = 1) { api.downloadSensors() }
    }

    @Test
    fun `updateSensor should delegate payload to api`() = runBlocking {
        val payload = SensorApiModel(sensorId = "sensor-1", alias = "Sala", enabled = true)
        coEvery { api.updateSensor(payload) } returns Unit

        dataSource.updateSensor(payload)

        coVerify(exactly = 1) { api.updateSensor(payload) }
    }
}
