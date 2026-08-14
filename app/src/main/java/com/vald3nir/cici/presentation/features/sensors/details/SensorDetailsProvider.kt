package com.vald3nir.cici.presentation.features.sensors.details

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.domain.enums.SensorTypeEnum

internal class EditSensorProvider : PreviewParameterProvider<SensorDetailsUiModel> {
    override val values: Sequence<SensorDetailsUiModel> = sequenceOf(generateFakeData())
}

private fun generateFakeData() = SensorDetailsUiModel(
    sensor = SensorDTO(
        alias = "José Félix 153",
        createdAt = "2022-10-22 17:33:01.129591",
        ip = "192.168.1.1",
        mac = "00:1B:44:11:3A:B7",
        sensorId = "31f820c2-9729-11ec-882e-a463a116a9e2",
        enabled = true,
        type = SensorTypeEnum.ENERGY.value,
        updateAt = "2026-08-13T20:50:03.Z",
        wifi = "minha rede wifi",
        wifiQuality = "Forte"
    )
)