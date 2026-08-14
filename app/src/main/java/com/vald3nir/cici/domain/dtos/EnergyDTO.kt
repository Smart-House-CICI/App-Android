package com.vald3nir.cici.domain.dtos

internal data class EnergyDTO(
    val sensorId: String,
    val date: String,
    val power: Double,
)