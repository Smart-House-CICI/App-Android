package com.vald3nir.cici.presentation.features.sensors.home

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.domain.enums.SensorTypeEnum

internal class SensorsHomeProvider : PreviewParameterProvider<SensorsHomeUIModel> {
    override val values: Sequence<SensorsHomeUIModel> = sequenceOf(generateFakeData())
}

private fun generateFakeData() = SensorsHomeUIModel(
    items = listOf(
        SensorsHomeItemListUiModel(
            sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
            sensorAlias = "José Félix 153",
            sensorType = SensorTypeEnum.CLIMATE
        ),
        SensorsHomeItemListUiModel(
            sensorId = "7c00c670-9546-4f12-ae25-10afdc810156",
            sensorAlias = "Raquel Holanda 615",
            sensorType = SensorTypeEnum.ENERGY
        ),
        SensorsHomeItemListUiModel(
            sensorId = "7c00c670-9546-4f12-ae25-10afdc810157",
            sensorAlias = "Raquel Holanda 615",
            sensorType = SensorTypeEnum.WATER
        ),
        SensorsHomeItemListUiModel(
            sensorId = "7c00c670-9546-4f12-ae25-10afdc810153",
            sensorAlias = "Raquel Holanda 615",
            sensorType = SensorTypeEnum.SOLAR
        ),
        SensorsHomeItemListUiModel(
            sensorId = "7c00c670-9546-4f12-ae25-10afdc810150",
            sensorAlias = "Raquel Holanda 615",
            sensorType = SensorTypeEnum.OTHER
        )
    )
)