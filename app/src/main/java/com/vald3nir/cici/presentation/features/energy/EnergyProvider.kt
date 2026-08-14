package com.vald3nir.cici.presentation.features.energy

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.presentation.components.ComparisonItemTableUiModel
import com.vald3nir.cici.presentation.components.ComparisonTableUiModel
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel

internal class EnergyProvider : PreviewParameterProvider<EnergyUiModel> {
    override val values: Sequence<EnergyUiModel> = sequenceOf(generateFakeData())
}

private fun generateFakeData() = EnergyUiModel(
    sensors = EnergySensorsUiModel(
        sensors = listOf(
            SensorDTO(
                sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                alias = "José Félix 153",
            ),
            SensorDTO(
                sensorId = "7c00c670-9546-4f12-ae25-10afdc810156",
                alias = "Raquel Holanda 615",
            ),
            SensorDTO(
                sensorId = "7c00c670-9546-4f12-ae25-10afdc810157",
                alias = "Rua A",
            ),
        ),
        selectedSensor = SensorDTO(
            sensorId = "7c00c670-9546-4f12-ae25-10afdc810156",
            alias = "Raquel Holanda 615",
        ),
    ),
    selectedYear = 2025,
    charts = EnergyChartsUiModel(
        totalChartData = listOf(
            AppDataBarChartUiModel(date = "2026", value = 150.0),
            AppDataBarChartUiModel(date = "2025", value = 200.0),
            AppDataBarChartUiModel(date = "2024", value = 350.0),
            AppDataBarChartUiModel(date = "2023", value = 140.0),
        ),
        last7DaysChartData = listOf(
            AppDataBarChartUiModel(date = "24/11", value = 150.0),
            AppDataBarChartUiModel(date = "25/11", value = 200.0),
            AppDataBarChartUiModel(date = "26/11", value = 350.0),
            AppDataBarChartUiModel(date = "27/11", value = 140.0),
        ),
        last24HoursChartData = listOf(
            AppDataBarChartUiModel(date = "08", value = 150.0),
            AppDataBarChartUiModel(date = "09", value = 200.0),
            AppDataBarChartUiModel(date = "10", value = 350.0),
            AppDataBarChartUiModel(date = "11", value = 140.0),
        ),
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