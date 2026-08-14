package com.vald3nir.cici.repository.api.datasource

import com.vald3nir.cici.repository.api.ApiDataSource
import com.vald3nir.cici.repository.api.ApiService
import com.vald3nir.cici.repository.api.WaterApiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WaterDataSourceTest {

    private val api: ApiService = mockk()
    private val dataSource = ApiDataSource(api)

    @Test
    fun `downloadWater should delegate to api and return downloaded data`() = runBlocking {
        val expected = listOf(
            WaterApiModel(date = "2026-09-01", consumption = 26.4, sensorId = "sensor-1")
        )
        coEvery { api.downloadWater() } returns expected

        assertEquals(expected, dataSource.downloadWater())
        coVerify(exactly = 1) { api.downloadWater() }
    }
}
