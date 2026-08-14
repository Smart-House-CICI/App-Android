package com.vald3nir.cici.domain.dtos

internal data class SelectSensorDTO(
    val sensors: List<SensorDTO>,
    val sensor: SensorDTO?,
    val year: Int,
)