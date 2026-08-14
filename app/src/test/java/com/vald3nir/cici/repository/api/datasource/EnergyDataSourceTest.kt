package com.vald3nir.cici.repository.api.datasource

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.ApiService
import com.vald3nir.cici.repository.api.EnergyApiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EnergyDataSourceTest {

    private val api: ApiService = mockk()
    private val dataSource = ApiDataSource(api)

    @Test
    fun `downloadEnergy should delegate to api and return downloaded data`() = runBlocking {
        val expected = listOf(
            EnergyApiModel(date = "2026-09-01", hour = "10:00", power = 1.2, sensorId = "sensor-1")
        )
        coEvery { api.downloadEnergy() } returns expected

        assertEquals(expected, dataSource.downloadEnergy())
        coVerify(exactly = 1) { api.downloadEnergy() }
    }
}
