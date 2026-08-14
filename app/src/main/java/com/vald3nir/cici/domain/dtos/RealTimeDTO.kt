package com.vald3nir.cici.domain.dtos

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
internal data class RealTimeDTO(
    @get:PropertyName("sensor_id")
    @set:PropertyName("sensor_id")
    var sensorId: String? = null,
    var alias: String? = null,
    @get:PropertyName("is_online")
    @set:PropertyName("is_online")
    var isOnline: Boolean? = null,
    val humidity: Double? = null,
    val temperature: Double? = null,
    val power: Double? = null,
    val distance: Double? = null,
    val level: Double? = null,
)