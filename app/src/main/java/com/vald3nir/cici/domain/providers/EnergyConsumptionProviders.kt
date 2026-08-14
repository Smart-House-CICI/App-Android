package com.vald3nir.cici.domain.providers

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.cici.domain.dtos.EnergyDTO

private const val SENSOR_ID = "31f820c2-9729-11ec-882e-a463a116a9e2"

private fun mock(date: String, power: Double) = EnergyDTO(
    date = date,
    power = power,
    sensorId = SENSOR_ID,
)

internal class EnergyConsumptionDaysProvider : PreviewParameterProvider<List<EnergyDTO>> {
    override val values = sequenceOf(
        listOf(
            mock("2026-04-07", 15.52), mock("2026-04-06", 28.19),
            mock("2026-04-05", 22.63), mock("2026-04-04", 26.44),
            mock("2026-04-03", 65.81), mock("2026-04-02", 42.67),
            mock("2026-04-01", 29.53), mock("2026-03-31", 34.04),
            mock("2026-03-30", 27.33), mock("2026-03-29", 34.08),
            mock("2026-03-28", 36.19), mock("2026-03-27", 35.46),
            mock("2026-03-26", 34.47), mock("2026-03-25", 38.30),
            mock("2026-03-24", 31.53)
        )
    )
}

internal class EnergyConsumptionMonthsProvider : PreviewParameterProvider<List<EnergyDTO>> {
    override val values = sequenceOf(
        listOf(
            mock("2026-04", 230.83),
            mock("2026-03", 1009.08),
            mock("2026-02", 1043.46),
            mock("2026-01", 1072.19),
            mock("2025-12", 417.56)
        )
    )
}

internal class EnergyConsumptionYearsProvider : PreviewParameterProvider<List<EnergyDTO>> {
    override val values = sequenceOf(
        listOf(
            mock("2026", 3355.93),
            mock("2025", 2188.14),
            mock("2024", 1366.94),
            mock("2023", 1135.08),
            mock("2022", 83.58)
        )
    )
}
