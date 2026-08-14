package com.vald3nir.cici.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.vald3nir.cici.R
import com.vald3nir.cici.domain.dtos.RedirectSensorDetailsDTO
import com.vald3nir.cici.domain.enums.SensorTypeEnum
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel.Energy
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel.Humidity
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel.Temperature
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel.Water
import com.vald3nir.toolkit.designsystem.components.ToolkitSpaceHeight
import com.vald3nir.toolkit.designsystem.components.charts.ProgressChartColorDanger
import com.vald3nir.toolkit.designsystem.components.charts.ProgressChartColorNormal
import com.vald3nir.toolkit.designsystem.components.charts.ProgressChartColorThresholdDTO
import com.vald3nir.toolkit.designsystem.components.charts.ProgressChartColorWaring
import com.vald3nir.toolkit.designsystem.components.charts.ToolkitProgressChart
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

@Composable
internal fun SensorValueChart(item: RealtimeCellUiModel, onClick: (redirect: RedirectSensorDetailsDTO) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        when (item) {
            is Water -> {
                ToolkitProgressChart(
                    title = stringResource(R.string.chart_title_sensor_water),
                    unit = stringResource(R.string.chart_unit_sensor_water),
                    currentValue = item.level.toInt(),
                    thresholds = listOf(
                        ProgressChartColorThresholdDTO(20, ProgressChartColorDanger),
                        ProgressChartColorThresholdDTO(50, ProgressChartColorWaring),
                        ProgressChartColorThresholdDTO(100, ProgressChartColorNormal),
                    ),
                    onClick = {
                        onClick(
                            RedirectSensorDetailsDTO(
                                sensorID = item.sensorId,
                                sensorType = SensorTypeEnum.WATER
                            )
                        )
                    }
                )
                ToolkitSpaceHeight()
            }

            is Energy -> {
                ToolkitProgressChart(
                    title = stringResource(R.string.chart_title_sensor_energy),
                    unit = stringResource(R.string.chart_unit_sensor_energy),
                    currentValue = item.power.toInt(),
                    minValue = 0,
                    maxValue = 5000,
                    thresholds = listOf(
                        ProgressChartColorThresholdDTO(100, ProgressChartColorDanger),
                        ProgressChartColorThresholdDTO(40, ProgressChartColorWaring),
                        ProgressChartColorThresholdDTO(20, ProgressChartColorNormal),
                    ),
                    onClick = {
                        onClick(
                            RedirectSensorDetailsDTO(
                                sensorID = item.sensorId,
                                sensorType = SensorTypeEnum.ENERGY
                            )
                        )
                    }
                )
                ToolkitSpaceHeight()
            }

            is Temperature -> {
                ToolkitProgressChart(
                    title = stringResource(R.string.chart_title_sensor_temperature),
                    unit = stringResource(R.string.chart_unit_sensor_temperature),
                    currentValue = item.temperature.toInt(),
                    minValue = 10,
                    maxValue = 40,
                    thresholds = listOf(
                        ProgressChartColorThresholdDTO(100, ProgressChartColorDanger),
                        ProgressChartColorThresholdDTO(80, ProgressChartColorWaring),
                        ProgressChartColorThresholdDTO(72, ProgressChartColorNormal),
                    ),
                    onClick = {
                        onClick(
                            RedirectSensorDetailsDTO(
                                sensorID = item.sensorId,
                                sensorType = SensorTypeEnum.CLIMATE
                            )
                        )
                    }
                )
                ToolkitSpaceHeight()
            }

            is Humidity -> {
                ToolkitProgressChart(
                    title = stringResource(R.string.chart_title_sensor_humidity),
                    unit = stringResource(R.string.chart_unit_sensor_humidity),
                    currentValue = item.humidity.toInt(),
                    thresholds = listOf(
                        ProgressChartColorThresholdDTO(100, ProgressChartColorDanger),
                        ProgressChartColorThresholdDTO(80, ProgressChartColorWaring),
                        ProgressChartColorThresholdDTO(60, ProgressChartColorNormal),
                        ProgressChartColorThresholdDTO(39, ProgressChartColorWaring),
                        ProgressChartColorThresholdDTO(20, ProgressChartColorDanger),
                    ),
                    onClick = {
                        onClick(
                            RedirectSensorDetailsDTO(
                                sensorID = item.sensorId,
                                sensorType = SensorTypeEnum.CLIMATE
                            )
                        )
                    }
                )
            }
        }
    }
}

@AppPreview
@Composable
private fun Preview() {
    ToolkitPreviewContainer {
        Column {
            listOf(
                Water(
                    sensorId = "water-sensor",
                    distance = 10.0,
                    level = 75.0
                ),
                Energy(
                    sensorId = "energy-sensor",
                    power = 1500.0
                ),
                Temperature(
                    sensorId = "temperature-sensor",
                    temperature = 30.0
                ),
                Humidity(
                    sensorId = "humidity-sensor",
                    humidity = 20.0
                )
            ).forEach { item ->
                SensorValueChart(item = item, onClick = {})
            }
        }
    }
}