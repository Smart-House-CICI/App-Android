package com.vald3nir.cici.domain.dtos

internal data class WaterDTO(
    val sensorId: String,
    val date: String,
    val consumption: Double,
)