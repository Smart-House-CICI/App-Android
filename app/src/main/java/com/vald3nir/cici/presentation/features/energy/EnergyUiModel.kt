package com.vald3nir.cici.presentation.features.energy

import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.presentation.components.ComparisonTableUiModel
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel
import com.vald3nir.toolkit.core.utils.extensions.currentYear

internal data class EnergyUiModel(
    val sensors: EnergySensorsUiModel = EnergySensorsUiModel(),
    val selectedYear: Int = currentYear(),
    val charts: EnergyChartsUiModel = EnergyChartsUiModel(),
    val comparisonTable: ComparisonTableUiModel = ComparisonTableUiModel(),
)

internal data class EnergySensorsUiModel(
    val sensors: List<SensorDTO> = emptyList(),
    val selectedSensor: SensorDTO? = null,
)

internal data class EnergyChartsUiModel(
    val totalChartData: List<AppDataBarChartUiModel> = emptyList(),
    val last7DaysChartData: List<AppDataBarChartUiModel> = emptyList(),
    val last24HoursChartData: List<AppDataBarChartUiModel> = emptyList(),
)