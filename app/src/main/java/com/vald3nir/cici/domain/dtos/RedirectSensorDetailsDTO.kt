package com.vald3nir.cici.domain.dtos

import com.vald3nir.cici.domain.enums.SensorTypeEnum

internal data class RedirectSensorDetailsDTO  (
    val sensorID: String,
    val sensorType: SensorTypeEnum,
)