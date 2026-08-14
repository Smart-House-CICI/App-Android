package com.vald3nir.cici.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.vald3nir.toolkit.designsystem.components.charts.ItemChartDTO
import com.vald3nir.toolkit.designsystem.components.charts.ToolkitBarChart
import com.vald3nir.toolkit.designsystem.components.charts.ToolkitLineChart
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

internal data class AppDataBarChartUiModel(val date: String, val value: Double)

@Composable
internal fun AppDataBarChart(modifier: Modifier = Modifier, chartData: List<AppDataBarChartUiModel>) {
    val averageValue = if (chartData.isEmpty()) 0f else chartData.sumOf { it.value }.toFloat() / chartData.size
    ToolkitBarChart(
        fitToWidth = true,
        useRoundedValue = false,
        useDecimalValue = false,
        modifier = modifier,
        data = chartData.map { item ->
            ItemChartDTO(
                value = item.value.toFloat(),
                label = item.date,
                color = if (item.value > averageValue * 1.2f) {
                    Color(0xFFE53935)
                } else {
                    Color(0xFF4A90E2)
                }
            )
        }
    )
}

@Composable
internal fun AppDataLineChart(modifier: Modifier = Modifier, chartData: List<AppDataBarChartUiModel>) {
    val averageValue = if (chartData.isEmpty()) 0f else chartData.sumOf { it.value }.toFloat() / chartData.size
    ToolkitLineChart(
        modifier = modifier,
        data = chartData.map { item ->
            ItemChartDTO(
                value = item.value.toFloat(),
                label = item.date,
                color = if (item.value > averageValue * 1.2f) {
                    Color(0xFFE53935)
                } else {
                    Color(0xFF4A90E2)
                }
            )
        }
    )
}

@AppPreview
@Composable
private fun Preview() {
    val data = listOf(
        AppDataBarChartUiModel("Jan", 100.0),
        AppDataBarChartUiModel("Fev", 110.0),
        AppDataBarChartUiModel("Mar", 120.0),
        AppDataBarChartUiModel("Abr", 130.0),
        AppDataBarChartUiModel("Mai", 140.0),
        AppDataBarChartUiModel("Jun", 150.0),
        AppDataBarChartUiModel("Jul", 500.0),
        AppDataBarChartUiModel("Ago", 520.0),
        AppDataBarChartUiModel("Set", 180.0),
        AppDataBarChartUiModel("Out", 190.0),
        AppDataBarChartUiModel("Nov", 220.0),
        AppDataBarChartUiModel("Dez", 250.0),
    )
    ToolkitPreviewContainer {
        AppDataBarChart(
            modifier = Modifier.fillMaxWidth(),
            chartData = data
        )
        AppDataLineChart(
            modifier = Modifier.fillMaxWidth(),
            chartData = data
        )
    }
}