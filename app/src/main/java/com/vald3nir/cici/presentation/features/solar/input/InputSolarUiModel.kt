package com.vald3nir.cici.presentation.features.solar.input

import com.vald3nir.cici.domain.dtos.SolarDTO
import java.time.LocalDate

internal data class InputSolarUiModel(
    val items: List<SolarDTO> = emptyList(),
) {
    fun buildPowerGroup(month: Int, year: Int): Map<Int, Double> = items.mapNotNull { dto ->
        val parts = dto.date.split("-")
        if (parts.size == 3) {
            val day = parts[2].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val y = parts[0].toIntOrNull()
            if (day != null && m == month && y == year) day to dto.power else null
        } else null
    }.toMap()

    fun buildLabels(month: Int, year: Int, powerGroup: Map<Int, Double>): List<String> {
        val daysInMonth = LocalDate.of(year, month, 1).lengthOfMonth()
        return (1..daysInMonth).map { day ->
            powerGroup[day]?.let { "${it.toInt()}W" }.orEmpty()
        }
    }
}