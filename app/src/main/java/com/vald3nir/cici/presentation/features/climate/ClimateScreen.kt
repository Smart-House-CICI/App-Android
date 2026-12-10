package com.vald3nir.cici.presentation.features.climate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.cici.R
import com.vald3nir.cici.presentation.components.AppPreview
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.utils.extensions.isoToShortDate
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitLinkButton
import com.vald3nir.toolkit.designsystem.components.charts.ToolkitMultilineChart
import com.vald3nir.toolkit.designsystem.components.charts.ToolkitMultilineSeriesDTO
import com.vald3nir.toolkit.designsystem.components.dialogs.toolkitDatePickerDialog
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitImageTopBar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun ClimateScreen(viewModel: ClimateViewModel = hiltViewModel()) {
    val uiModel by viewModel.uiModel.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    if (uiState is BaseUiState.LoadingState) {
        ToolkitLoadingFullscreen()
    } else {
        ScreenContent(
            uiModel = uiModel,
            onSelectedDate = viewModel::onSelectedDate,
            onUpdateData = viewModel::onUpdateData
        )
    }
}

@Composable
private fun ScreenContent(
    uiModel: ClimateUiModel,
    onSelectedDate: (String) -> Unit = {},
    onUpdateData: () -> Unit = {},
) {
    val context = LocalContext.current
    val datePickerDialog = toolkitDatePickerDialog(context = context, onSelect = onSelectedDate)
    LazyColumn(modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd)) {
        item(key = "header") {
            Column {
                ToolkitImageTopBar(
                    title = stringResource(R.string.climate_screen_title),
                    textCenterAligned = true,
                    leftIcon = null,
                    imageSize = 40.dp,
                    image = painterResource(id = R.drawable.ic_logo),
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    ToolkitText(
                        text = stringResource(R.string.climate_screen_selected_date, uiModel.selectedDate.isoToShortDate()),
                        style = ToolkitTextStyle.TitleSmall
                    )
                    ToolkitIcon(
                        imageVector = ToolkitIconCatalog.Calendar,
                        onClick = { datePickerDialog.show() },
                    )
                }
            }
        }
        itemsIndexed(items = uiModel.items, key = { _, item -> item.sensor.sensorId.orEmpty() }) { _, item ->
            ToolkitMultilineChart(
                title = "Sensor: ${item.sensor.alias}",
                series = listOf(
                    ToolkitMultilineSeriesDTO(
                        label = "Temperatura",
                        color = Color(0xFF4A90E2),
                        items = item.temperatureChartData
                    ),
                    ToolkitMultilineSeriesDTO(
                        label = "Umidade",
                        color = Color(0xFFFF9800),
                        items = item.humidityChartData
                    )
                )
            )
        }
        item {
            ToolkitLinkButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onUpdateData,
                label = stringResource(id = R.string.action_reload),
                trailingIcon = ToolkitIconCatalog.CloudSync
            )
        }
    }
}

@AppPreview
@Composable
private fun Preview(@PreviewParameter(ClimateProvider::class) uiModel: ClimateUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel)
    }
}