package com.vald3nir.cici.repository.usecases

import com.google.firebase.database.DataSnapshot
import com.vald3nir.cici.domain.dtos.RealTimeDTO
import com.vald3nir.cici.repository.database.dao.RealtimeDao
import com.vald3nir.cici.repository.database.dao.RealtimeEntity
import com.vald3nir.toolkit.core.services.analytics.AnalyticsHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RealtimeUseCaseTest {

    private val analyticsHelper: AnalyticsHelper = mockk(relaxed = true)
    private val realtimeDao: RealtimeDao = mockk(relaxed = true)
    private val useCase = RealtimeUseCase(analyticsHelper, realtimeDao)

    @Test
    fun `updateRealtime should save mapped firebase items`() = runBlocking {
        val snapshot: DataSnapshot = mockk()
        val child: DataSnapshot = mockk()
        val inserted = slot<List<RealtimeEntity>>()
        val dto = RealTimeDTO(
            sensorId = "sensor-1",
            alias = "Sala",
            isOnline = true,
            temperature = 25.0,
            humidity = 60.0
        )
        every { snapshot.children } returns listOf(child)
        every { child.getValue(RealTimeDTO::class.java) } returns dto
        coEvery { realtimeDao.insertAll(capture(inserted)) } returns Unit

        useCase.updateRealtime(snapshot)

        assertEquals(
            listOf(
                RealtimeEntity(
                    sensorId = "sensor-1",
                    alias = "Sala",
                    isOnline = true,
                    humidity = 60.0,
                    temperature = 25.0
                )
            ),
            inserted.captured
        )
    }

    @Test
    fun `updateRealtime should not save when snapshot has no valid items`() = runBlocking {
        val snapshot: DataSnapshot = mockk()
        val child: DataSnapshot = mockk()
        every { snapshot.children } returns listOf(child)
        every { child.getValue(RealTimeDTO::class.java) } returns null

        useCase.updateRealtime(snapshot)

        coVerify(exactly = 0) { realtimeDao.insertAll(any()) }
    }

    @Test
    fun `getObserver should map entities to realtime dto list`() = runBlocking {
        every { realtimeDao.getObserver() } returns flowOf(
            listOf(
                RealtimeEntity(
                    sensorId = "sensor-1",
                    alias = "Sala",
                    isOnline = true,
                    humidity = 60.0,
                    temperature = 25.0,
                    power = 120.0
                ),
                RealtimeEntity(
                    sensorId = "sensor-2",
                    alias = "Vazio",
                    humidity = null,
                    temperature = null
                )
            )
        )

        val result = useCase.getObserver().first()

        assertEquals(
            listOf(
                RealTimeDTO(
                    sensorId = "sensor-1",
                    alias = "Sala",
                    isOnline = true,
                    humidity = 60.0,
                    temperature = 25.0,
                    power = 120.0
                ),
                RealTimeDTO(sensorId = "sensor-2", alias = "Vazio", isOnline = false)
            ),
            result
        )
    }

    @Test
    fun `getObserverSensorsOffline should expose offline sensor entities`() = runBlocking {
        val offline = listOf(
            RealtimeEntity(
                sensorId = "sensor-2",
                isOnline = false,
                humidity = null,
                temperature = null
            )
        )
        every { realtimeDao.getObserverSensorsOffline() } returns flowOf(offline)

        assertEquals(offline, useCase.getObserverSensorsOffline().first())
    }
}
