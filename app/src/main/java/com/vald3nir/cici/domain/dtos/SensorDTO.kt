package com.vald3nir.cici.domain.dtos

internal data class SensorDTO(
    val alias: String? = null,
    val createdAt: String? = null,
    val sensorId: String? = null,
    val enabled: Boolean? = null,
    val type: String? = null,
    val ip: String? = null,
    val mac: String? = null,
    val updateAt: String? = null,
    val wifi: String? = null,
    val wifiQuality: String? = null
)