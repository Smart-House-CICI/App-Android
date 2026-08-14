package com.vald3nir.cici.repository.api

import com.vald3nir.cici.BuildConfig
import com.vald3nir.toolkit.core.services.rest.interceptors.MockParam
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

internal interface ApiService {

    @MockParam(path = "mocks/energy.json", load = BuildConfig.ENABLE_API_MOCK)
    @GET("download/energy")
    suspend fun downloadEnergy(): List<EnergyApiModel>?

    @MockParam(path = "mocks/climate.json", load = BuildConfig.ENABLE_API_MOCK)
    @GET("download/climate")
    suspend fun downloadClimate(): List<ClimateApiModel>?

    @MockParam(path = "mocks/water.json", load = BuildConfig.ENABLE_API_MOCK)
    @GET("download/water")
    suspend fun downloadWater(): List<WaterApiModel>?

    @MockParam(path = "mocks/sensors.json", load = BuildConfig.ENABLE_API_MOCK)
    @GET("download/sensors")
    suspend fun downloadSensors(): List<SensorApiModel>?

    @PUT("update/sensor")
    suspend fun updateSensor(@Body payload: SensorApiModel)

    @POST("register/sensor")
    suspend fun registerSensor(@Body payload: SensorApiModel)

    @MockParam(path = "mocks/solar.json", load = BuildConfig.ENABLE_API_MOCK)
    @GET("download/solar")
    suspend fun downloadSolar(): List<SolarApiModel>?

    @PUT("update/solar")
    suspend fun updateSolar(@Body payload: SolarApiModel)
}