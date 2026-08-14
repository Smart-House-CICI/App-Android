package com.vald3nir.cici.repository.api

import retrofit2.http.Body
import javax.inject.Inject

internal class ApiDataSource @Inject constructor(private val api: ApiService) {
    suspend fun downloadEnergy(): List<EnergyApiModel>? = api.downloadEnergy()
    suspend fun downloadClimate(): List<ClimateApiModel>? = api.downloadClimate()
    suspend fun downloadWater(): List<WaterApiModel>? = api.downloadWater()
    suspend fun downloadSensors(): List<SensorApiModel>? = api.downloadSensors()
    suspend fun updateSensor(@Body payload: SensorApiModel) = api.updateSensor(payload)
    suspend fun registerSensor(@Body payload: SensorApiModel) = api.registerSensor(payload)
    suspend fun downloadSolar(): List<SolarApiModel>? = api.downloadSolar()
    suspend fun updateSolar(@Body payload: SolarApiModel) = api.updateSolar(payload)
}