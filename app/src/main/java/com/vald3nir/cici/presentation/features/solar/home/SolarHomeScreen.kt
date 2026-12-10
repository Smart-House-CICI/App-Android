package com.vald3nir.cici.presentation.features.solar.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.cici.R
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.presentation.components.AppDataBarChart
import com.vald3nir.cici.presentation.components.AppPreview
import com.vald3nir.cici.presentation.components.ComparisonTable
import com.vald3nir.cici.presentation.components.SensorSelector
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitLinkButton
import com.vald3nir.toolkit.designsystem.components.calendar.ToolkitSelectorYear
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitImageTopBar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun SolarHomeScreen(viewModel: SolarHomeViewModel = hiltViewModel(), onRedirectToInput: () -> Unit) {
    val uiModel by viewModel.uiModel.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    if (uiState is BaseUiState.LoadingState) {
        ToolkitLoadingFullscreen()
    } else {
        ScreenContent(
            uiModel = uiModel,
            onChangeSensor = viewModel::onSensorSelected,
            updateCurrentYear = viewModel::onYearSelected,
            onRedirectToInput = onRedirectToInput,
            onUpdateData = viewModel::onUpdateData
        )
    }
}

@Composable
private fun ScreenContent(
    uiModel: SolarHomeUiModel,
    onRedirectToInput: () -> Unit = {},
    onChangeSensor: (SensorDTO) -> Unit = {},
    updateCurrentYear: (year: Int) -> Unit = {},
    onUpdateData: () -> Unit = {},
) {
    ToolkitColumn(modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd)) {
        ToolkitImageTopBar(
            title = stringResource(R.string.solar_home_title),
            textCenterAligned = true,
            leftIcon = null,
            imageSize = 40.dp,
            image = painterResource(id = R.drawable.ic_logo),
        )
        if (uiModel.sensors.size > 1) {
            SensorSelector(
                sensors = uiModel.sensors,
                current = uiModel.selectedSensor,
                onChangeText = onChangeSensor
            )
        }
        AppDataBarChart(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp), chartData = uiModel.yearChartData
        )
        ToolkitText(
            modifier = Modifier.padding(vertical = ToolkitSpacingMd),
            text = stringResource(R.string.solar_home_chart_title),
            style = ToolkitTextStyle.TitleMedium
        )
        ToolkitSelectorYear(
            year = uiModel.selectedYear,
            onYearChange = updateCurrentYear
        )
        ComparisonTable(uiModel = uiModel.comparisonTable)
        ToolkitLinkButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onRedirectToInput,
            label = stringResource(R.string.solar_home_update_button),
            trailingIcon = ToolkitIconCatalog.Edit
        )
        ToolkitLinkButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onUpdateData,
            label = stringResource(id = R.string.action_reload),
            trailingIcon = ToolkitIconCatalog.CloudSync
        )
    }
}

@AppPreview
@Composable
private fun Preview(@PreviewParameter(SolarHomeProvider::class) uiModel: SolarHomeUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel)
    }
}