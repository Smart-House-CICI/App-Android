package com.vald3nir.cici.presentation.features.solar.input

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.cici.R
import com.vald3nir.cici.presentation.components.AppPreview
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingLg
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.calendar.ToolkitCalendar
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitImageTopBar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import java.time.LocalDate

@Composable
internal fun InputSolarScreen(viewModel: InputSolarViewModel = hiltViewModel()) {
    val uiModel by viewModel.uiModel.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.loadSolarSensorId()
    }
    if (uiState is BaseUiState.LoadingState) {
        ToolkitLoadingFullscreen()
        return
    }
    ScreenContent(
        uiModel = uiModel,
        onLoad = viewModel::loadSolarEdits,
        onUpdate = viewModel::updateDataSolar,
        onBackPressed = viewModel::navigateBack,
    )
}

@Composable
private fun ScreenContent(
    uiModel: InputSolarUiModel,
    onLoad: (Int, Int) -> Unit = { _, _ -> },
    onUpdate: (String, Double) -> Unit = { _, _ -> },
    onBackPressed: () -> Unit = {},
) {
    val today = LocalDate.now()
    var month by remember { mutableIntStateOf(today.monthValue) }
    var year by remember { mutableIntStateOf(today.year) }
    var selectedDay by remember { mutableIntStateOf(-1) }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(month, year) {
        onLoad(month, year)
    }

    val powerGroup = uiModel.buildPowerGroup(month = month, year = year)
    val labels = uiModel.buildLabels(month = month, year = year, powerGroup = powerGroup)

    ToolkitColumn(modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd)) {

        ToolkitImageTopBar(
            title = stringResource(R.string.update_solar_title),
            textCenterAligned = true,
            imageSize = 40.dp,
            image = painterResource(id = R.drawable.ic_logo),
            onClickLeftIcon = onBackPressed
        )

        ToolkitText(
            modifier = Modifier.padding(vertical = ToolkitSpacingLg),
            text = stringResource(R.string.update_solar_description),
            style = ToolkitTextStyle.BodyLarge
        )

        ToolkitCalendar(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            month = month,
            year = year,
            selectedDay = selectedDay,
            labels = labels,
            onMonthYearChanged = { newMonth, newYear ->
                month = newMonth
                year = newYear
                selectedDay = -1
            },
            onDaySelected = { day ->
                selectedDay = day
                showDialog = true
            }
        )
    }

    if (showDialog && selectedDay > 0) {
        InputSolarDialog(
            day = selectedDay,
            month = month,
            year = year,
            initialPower = powerGroup[selectedDay] ?: 0.0,
            onConfirm = { power: Double ->
                val date = "%d-%02d-%02d".format(year, month, selectedDay)
                onUpdate(date, power)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@AppPreview
@Composable
private fun Preview(@PreviewParameter(InputSolarProvider::class) uiModel: InputSolarUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel)
    }
}
