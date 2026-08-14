package com.vald3nir.cici.presentation.features.climate

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.toolkit.designsystem.components.charts.ItemChartDTO

internal class ClimateProvider : PreviewParameterProvider<ClimateUiModel> {
    override val values: Sequence<ClimateUiModel> = sequenceOf(generateFakeData())
}

private fun generateFakeData() = ClimateUiModel(
    selectedDate = "2026-11-29",
    items = listOf(
        ClimateItemUiModel(
            SensorDTO(
                sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                alias = "José Félix 153",
            ),
            temperatureChartData = listOf(
                ItemChartDTO(label = "05:00", value = 30f),
                ItemChartDTO(label = "06:00", value = 31f),
                ItemChartDTO(label = "07:00", value = 30f),
                ItemChartDTO(label = "08:00", value = 30f),
            ),
            humidityChartData = listOf(
                ItemChartDTO(label = "05:00", value = 60f),
                ItemChartDTO(label = "06:00", value = 61f),
                ItemChartDTO(label = "07:00", value = 60f),
                ItemChartDTO(label = "08:00", value = 60f),
            ),
        ),
        ClimateItemUiModel(
            SensorDTO(
                sensorId = "7c00c670-9546-4f12-ae25-10afdc810156",
                alias = "Raquel Holanda 615",
            ),
            temperatureChartData = listOf(
                ItemChartDTO(label = "05:00", value = 30f),
                ItemChartDTO(label = "06:00", value = 31f),
                ItemChartDTO(label = "07:00", value = 30f),
                ItemChartDTO(label = "08:00", value = 30f),
            ),
            humidityChartData = listOf(
                ItemChartDTO(label = "05:00", value = 60f),
                ItemChartDTO(label = "06:00", value = 61f),
                ItemChartDTO(label = "07:00", value = 60f),
                ItemChartDTO(label = "08:00", value = 60f),
            ),
        )
    )
)