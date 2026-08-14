package com.vald3nir.cici.presentation.features.realtime

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel.Humidity
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel.Temperature
import com.vald3nir.cici.presentation.features.realtime.RealtimeCellUiModel.Water

internal class RealtimeProvider : PreviewParameterProvider<RealtimeUiModel> {
    override val values: Sequence<RealtimeUiModel> = sequenceOf(generateFakeData())
}

private fun generateFakeData() = RealtimeUiModel(
    items = listOf(
        RealtimeListUiModel(
            sensorAlias = "José Félix 153",
            isOnline = true,
            cells = listOf(
                Temperature(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    temperature = 35.0
                ),
                Humidity(
                    sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
                    humidity = 28.0
                )
            )
        ),
        RealtimeListUiModel(
            sensorAlias = "Raquel Holanda 615",
            isOnline = false,
            cells = listOf(
                Water(
                    sensorId = "7c00c670-9546-4f12-ae25-10afdc810156",
                    distance = 32.283,
                    level = 79.19
                )
            )
        )
    )
)