package com.vald3nir.cici.repository.api

import com.google.gson.annotations.SerializedName

data class ClimateApiModel(
    @SerializedName("date") val date: String? = null,
    @SerializedName("hour") val hour: String? = null,
    @SerializedName("humidity") val humidity: Double? = null,
    @SerializedName("sensor_id") val sensorId: String? = null,
    @SerializedName("temperature") val temperature: Double? = null
)

data class EnergyApiModel(
    @SerializedName("date") val date: String? = null,
    @SerializedName("hour") val hour: String? = null,
    @SerializedName("power") val power: Double? = null,
    @SerializedName("sensor_id") val sensorId: String? = null
)

internal data class SensorApiModel(
    @SerializedName("alias") val alias: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("ip") val ip: String? = null,
    @SerializedName("mac") val mac: String? = null,
    @SerializedName("sensor_id") val sensorId: String? = null,
    @SerializedName("enabled") val enabled: Boolean? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("update_at") val updateAt: String? = null,
    @SerializedName("wifi") val wifi: String? = null,
    @SerializedName("wifi_quality") val wifiQuality: String? = null
)

data class SolarApiModel(
    @SerializedName("date") val date: String? = null,
    @SerializedName("power") val power: Double? = null,
    @SerializedName("sensor_id") val sensorId: String? = null
)

data class WaterApiModel(
    @SerializedName("consumption") val consumption: Double? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("sensor_id") val sensorId: String? = null
)