package com.vald3nir.cici.presentation.features.realtime

internal data class RealtimeUiModel(
    val items: List<RealtimeListUiModel> = emptyList(),
)

internal data class RealtimeListUiModel(
    val sensorAlias: String,
    val isOnline: Boolean,
    val cells: List<RealtimeCellUiModel> = emptyList(),
    val isVisible: Boolean = false,
)

internal sealed class RealtimeCellUiModel(
    open val sensorId: String,
) {
    data class Energy(
        override val sensorId: String,
        val power: Double,
    ) : RealtimeCellUiModel(sensorId)

    data class Temperature(
        override val sensorId: String,
        val temperature: Double,
    ) : RealtimeCellUiModel(sensorId)

    data class Humidity(
        override val sensorId: String,
        val humidity: Double,
    ) : RealtimeCellUiModel(sensorId)

    data class Water(
        override val sensorId: String,
        val distance: Double,
        val level: Double,
    ) : RealtimeCellUiModel(sensorId)
}