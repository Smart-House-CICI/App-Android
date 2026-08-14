package com.vald3nir.cici.presentation.features.sensors.home

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.vald3nir.cici.R
import com.vald3nir.cici.domain.enums.SensorTypeEnum
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.lists.ToolkitItemListUiModel

internal data class SensorsHomeUIModel(
    val items: List<SensorsHomeItemListUiModel> = emptyList(),
)

internal data class SensorsHomeItemListUiModel(
    val sensorId: String,
    val sensorAlias: String,
    val sensorType: SensorTypeEnum
)

internal fun SensorsHomeItemListUiModel.buildToolkitItemListUiModel(context: Context) = when (sensorType) {

    SensorTypeEnum.ENERGY -> ToolkitItemListUiModel(
        id = sensorId,
        title = sensorAlias,
        description = context.getString(R.string.sensor_type_energy_pt),
        icon = ToolkitIconCatalog.Bolt,
        iconTint = Color(0xFFFFC107)
    )

    SensorTypeEnum.CLIMATE -> ToolkitItemListUiModel(
        id = sensorId,
        title = sensorAlias,
        description = context.getString(R.string.sensor_type_climate_pt),
        icon = ToolkitIconCatalog.Thermometer,
        iconTint = Color(0xFF6F9BEE)
    )

    SensorTypeEnum.WATER -> ToolkitItemListUiModel(
        id = sensorId,
        title = sensorAlias,
        description = context.getString(R.string.sensor_type_water_pt),
        icon = ToolkitIconCatalog.WaterDrop,
        iconTint = Color(0xFFE4E7EE)
    )

    SensorTypeEnum.SOLAR -> ToolkitItemListUiModel(
        id = sensorId,
        title = sensorAlias,
        description = context.getString(R.string.sensor_type_solar_pt),
        icon = ToolkitIconCatalog.SolarPower,
        iconTint = Color(0xFFFF5722)
    )

    SensorTypeEnum.OTHER -> ToolkitItemListUiModel(
        id = sensorId,
        title = sensorAlias,
        description = context.getString(R.string.sensor_type_other_pt),
        icon = ToolkitIconCatalog.WifiDevice,
        iconTint = Color(0xFF4CAF50)
    )
}