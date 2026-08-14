package com.vald3nir.cici.presentation.features.solar.home

import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.presentation.components.ComparisonTableUiModel
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel
import com.vald3nir.toolkit.core.utils.extensions.currentYear

internal data class SolarHomeUiModel(
    val sensors: List<SensorDTO> = emptyList(),
    val selectedSensor: SensorDTO? = null,
    val selectedYear: Int = currentYear(),
    val yearChartData: List<AppDataBarChartUiModel> = emptyList(),
    val comparisonTable: ComparisonTableUiModel = ComparisonTableUiModel(),
)