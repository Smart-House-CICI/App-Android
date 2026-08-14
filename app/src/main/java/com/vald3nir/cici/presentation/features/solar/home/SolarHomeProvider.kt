package com.vald3nir.cici.presentation.features.solar.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.presentation.components.ComparisonItemTableUiModel
import com.vald3nir.cici.presentation.components.ComparisonTableUiModel
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel

internal class SolarHomeProvider : PreviewParameterProvider<SolarHomeUiModel> {
    override val values: Sequence<SolarHomeUiModel> = sequenceOf(generateFakeData())
}

private fun generateFakeData() = SolarHomeUiModel(
    selectedYear = 2025,
    yearChartData = listOf(
        AppDataBarChartUiModel(date = "2026", value = 150.0),
        AppDataBarChartUiModel(date = "2025", value = 200.0),
        AppDataBarChartUiModel(date = "2024", value = 350.0),
        AppDataBarChartUiModel(date = "2023", value = 140.0),
    ),
    comparisonTable = ComparisonTableUiModel(
        header = ComparisonItemTableUiModel(index = "", lastValue = "2025", currentValue = "2026", nextValue = "2027"),
        items = listOf(
            ComparisonItemTableUiModel("jan", "100", "110", "120"),
            ComparisonItemTableUiModel("fev", "130", "145", "160"),
            ComparisonItemTableUiModel("mar", "115", "125", "135"),
            ComparisonItemTableUiModel("abr", "140", "155", "170"),
            ComparisonItemTableUiModel("mai", "160", "175", "190"),
            ComparisonItemTableUiModel("jun", "180", "195", "210"),
            ComparisonItemTableUiModel("jul", "125", "135", "150"),
            ComparisonItemTableUiModel("ago", "135", "150", "165"),
            ComparisonItemTableUiModel("set", "150", "165", "180"),
            ComparisonItemTableUiModel("out", "170", "185", "200"),
            ComparisonItemTableUiModel("nov", "190", "210", "230"),
            ComparisonItemTableUiModel("dez", "220", "240", "260")
        )
    )
)