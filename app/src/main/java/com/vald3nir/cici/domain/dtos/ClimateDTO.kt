package com.vald3nir.cici.domain.dtos

internal data class ClimateDTO(
    val sensorId: String,
    val date: String,
    val humidity: Double,
    val temperature: Double,
)