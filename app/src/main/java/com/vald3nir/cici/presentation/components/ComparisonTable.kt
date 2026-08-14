package com.vald3nir.cici.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.dividers.ToolkitDivider
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

internal data class ComparisonTableUiModel(
    val header: ComparisonItemTableUiModel = ComparisonItemTableUiModel(),
    val items: List<ComparisonItemTableUiModel> = listOf(),
)

internal data class ComparisonItemTableUiModel(
    val index: String = "",
    val lastValue: String = "",
    val currentValue: String = "",
    val nextValue: String = ""
)

internal val MONTHS_MAP = mapOf(
    "01" to "jan", "02" to "fev", "03" to "mar", "04" to "abr",
    "05" to "mai", "06" to "jun", "07" to "jul", "08" to "ago",
    "09" to "set", "10" to "out", "11" to "nov", "12" to "dez"
)

@Composable
private fun TableRow(
    item: ComparisonItemTableUiModel,
    style: ToolkitTextStyle
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = ToolkitSpacingSm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val cellModifier = Modifier.weight(1f)
        TableCell(text = item.index, style = style, modifier = cellModifier)
        TableCell(text = item.lastValue, style = style, modifier = cellModifier)
        TableCell(text = item.currentValue, style = style, modifier = cellModifier, color = Color.Yellow)
        TableCell(text = item.nextValue, style = style, modifier = cellModifier)
    }
    ToolkitDivider()
}

@Composable
private fun TableCell(
    text: String,
    style: ToolkitTextStyle,
    modifier: Modifier,
    color: Color = Color.Unspecified
) {
    ToolkitText(
        text = text,
        style = style,
        textAlign = TextAlign.Center,
        modifier = modifier,
        textColor = color
    )
}

@Composable
internal fun ComparisonTable(uiModel: ComparisonTableUiModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(650.dp),
        verticalArrangement = Arrangement.spacedBy(ToolkitSpacingMd),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "header") {
            TableRow(uiModel.header, ToolkitTextStyle.TitleSmall)
        }

        itemsIndexed(items = uiModel.items, key = { _, item -> item.index }) { _, item ->
            TableRow(item, ToolkitTextStyle.BodyMedium)
        }
    }
}

internal fun buildComparisonTableUiModel(
    year: Int,
    lastData: Map<String, Double>,
    currentData: Map<String, Double>,
    nextData: Map<String, Double>
): ComparisonTableUiModel {

    fun formatValueLabel(value: Double): String = value.toInt().toString()

    val months = listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")
    val items = months.map { month ->
        ComparisonItemTableUiModel(
            index = month,
            lastValue = lastData[month]?.let { formatValueLabel(it) } ?: "-",
            currentValue = currentData[month]?.let { formatValueLabel(it) } ?: "-",
            nextValue = nextData[month]?.let { formatValueLabel(it) } ?: "-"
        )
    }
    // Cabeçalho gerado dinamicamente com base no ano selecionado no fluxo
    val header = ComparisonItemTableUiModel(
        index = "",
        lastValue = (year - 1).toString(),
        currentValue = year.toString(),
        nextValue = (year + 1).toString()
    )
    return ComparisonTableUiModel(header = header, items = items)
}

@AppPreview
@Composable
private fun Preview() {
    ToolkitPreviewContainer {
        ComparisonTable(
            uiModel = ComparisonTableUiModel(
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
    }
}