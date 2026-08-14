package com.vald3nir.cici.presentation.features.sensors.details

import android.content.Context
import com.vald3nir.cici.R
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.domain.enums.SensorTypeEnum

internal data class SensorDetailsUiModel(
    val sensor: SensorDTO = SensorDTO(),
) {
    fun buildDetails(context: Context) = listOf(
        context.getString(R.string.sensor_details_field_sensor) to sensor.alias.orEmpty(),
        context.getString(R.string.sensor_details_field_type) to sensor.type.formatSensorType(context),
        context.getString(R.string.sensor_details_field_wifi) to sensor.wifi.orEmpty(),
        context.getString(R.string.sensor_details_field_ip) to sensor.ip.orEmpty(),
        context.getString(R.string.sensor_details_field_mac) to sensor.mac.orEmpty(),
        context.getString(R.string.sensor_details_field_signal_quality) to sensor.wifiQuality.orEmpty()
    )
}

private fun String?.formatSensorType(context: Context): String = when (this) {
    SensorTypeEnum.ENERGY.value -> context.getString(R.string.sensor_type_energy_pt)
    SensorTypeEnum.CLIMATE.value -> context.getString(R.string.sensor_type_climate_pt)
    SensorTypeEnum.WATER.value -> context.getString(R.string.sensor_type_water_pt)
    SensorTypeEnum.SOLAR.value -> context.getString(R.string.sensor_type_solar_pt)
    else -> context.getString(R.string.sensor_type_other_pt)
}