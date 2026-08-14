package com.vald3nir.cici.repository.api.datasource

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.ApiService
import com.vald3nir.cici.repository.api.SolarApiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SolarDataSourceTest {

    private val api: ApiService = mockk()
    private val dataSource = ApiDataSource(api)

    @Test
    fun `downloadSolar should delegate to api and return downloaded data`() = runBlocking {
        val expected = listOf(
            SolarApiModel(date = "2026-09-01", power = 14.2, sensorId = "sensor-1")
        )
        coEvery { api.downloadSolar() } returns expected

        assertEquals(expected, dataSource.downloadSolar())
        coVerify(exactly = 1) { api.downloadSolar() }
    }

    @Test
    fun `updateSolar should delegate payload to api`() = runBlocking {
        val payload = SolarApiModel(date = "2026-09-01", power = 14.2, sensorId = "sensor-1")
        coEvery { api.updateSolar(payload) } returns Unit

        dataSource.updateSolar(payload)

        coVerify(exactly = 1) { api.updateSolar(payload) }
    }
}
