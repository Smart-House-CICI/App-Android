package com.vald3nir.cici.presentation.features.solar.input

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.domain.dtos.SolarDTO
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal class InputSolarProvider : PreviewParameterProvider<InputSolarUiModel> {
    override val values: Sequence<InputSolarUiModel> = sequenceOf(generateFakeData())
}

private fun generateFakeData(): InputSolarUiModel {
    val sensorId = generateUUID()
    return InputSolarUiModel(
        items = listOf(
            SolarDTO(date = "2026-11-15", power = 12.0, sensorId = sensorId),
            SolarDTO(date = "2026-11-14", power = 8.5, sensorId = sensorId),
            SolarDTO(date = "2026-11-10", power = 20.0, sensorId = sensorId),
            SolarDTO(date = "2026-11-09", power = 5.0, sensorId = sensorId),
            SolarDTO(date = "2026-11-08", power = 17.3, sensorId = sensorId),
            SolarDTO(date = "2026-11-04", power = 9.0, sensorId = sensorId),
        )
    )
}