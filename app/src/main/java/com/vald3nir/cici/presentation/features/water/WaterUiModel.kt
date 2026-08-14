package com.vald3nir.cici.presentation.features.water

import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.presentation.components.ComparisonTableUiModel
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel
import com.vald3nir.toolkit.core.utils.extensions.currentYear

internal data class WaterUiModel(
    val sensors: List<SensorDTO> = emptyList(),
    val selectedSensor: SensorDTO? = null,
    val selectedYear: Int = currentYear(),
    val totalChartData: List<AppDataBarChartUiModel> = emptyList(),
    val last7DaysChartData: List<AppDataBarChartUiModel> = emptyList(),
    val comparisonTable: ComparisonTableUiModel = ComparisonTableUiModel(),
)