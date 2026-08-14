package com.vald3nir.cici.presentation.features.climate

import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.toolkit.designsystem.components.charts.ItemChartDTO

internal data class ClimateUiModel(
    val selectedDate: String = "",
    val items: List<ClimateItemUiModel> = emptyList(),
)

internal data class ClimateItemUiModel(
    val sensor: SensorDTO,
    val temperatureChartData: List<ItemChartDTO> = emptyList(),
    val humidityChartData: List<ItemChartDTO> = emptyList(),
)