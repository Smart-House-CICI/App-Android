package com.vald3nir.cici.repository.api.datasource

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.ApiService
import com.vald3nir.cici.repository.api.ClimateApiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ClimateDataSourceTest {

    private val api: ApiService = mockk()
    private val dataSource = ApiDataSource(api)

    @Test
    fun `downloadClimate should delegate to api and return downloaded data`() = runBlocking {
        val expected = listOf(
            ClimateApiModel(
                date = "2026-09-01",
                humidity = 30.1,
                sensorId = "sensor-1",
                temperature = 26.4
            )
        )
        coEvery { api.downloadClimate() } returns expected

        assertEquals(expected, dataSource.downloadClimate())
        coVerify(exactly = 1) { api.downloadClimate() }
    }
}
