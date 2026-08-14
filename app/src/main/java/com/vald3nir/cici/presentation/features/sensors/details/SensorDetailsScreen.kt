package com.vald3nir.cici.presentation.features.sensors.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.cici.R
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.presentation.components.AppPreview
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpaceHeight
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingLg
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.dialogs.ToolkitAlertDialog
import com.vald3nir.toolkit.designsystem.components.dialogs.ToolkitInputTextDialog
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.menus.ToolkitBottomSheet
import com.vald3nir.toolkit.designsystem.components.menus.ToolkitItemBottomSheet
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitTopBar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun EditSensorsScreen(sensorId: String, viewModel: SensorDetailsViewModel = hiltViewModel()) {
    val uiModel by viewModel.uiModel.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(sensorId) {
        viewModel.loadSensor(sensorId)
    }
    if (uiState is BaseUiState.LoadingState) {
        ToolkitLoadingFullscreen()
        return
    }
    ScreenContent(
        uiModel = uiModel,
        onBackPressed = viewModel::navigateBack,
        onUpdateSensor = viewModel::onUpdateSensor,
    )
}

@Composable
private fun ScreenContent(
    uiModel: SensorDetailsUiModel,
    onBackPressed: () -> Unit = {},
    onUpdateSensor: (sensor: SensorDTO) -> Unit = {},
) {
    val sensor = uiModel.sensor
    var showMenu by remember { mutableStateOf(false) }
    var showRemoveSensorDialog by remember { mutableStateOf(false) }
    var showEditSensorDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    ToolkitColumn(modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd)) {

        ToolkitTopBar(
            title = stringResource(R.string.sensor_details_screen_title),
            textCenterAligned = true,
            leftIcon = ToolkitIconCatalog.ArrowBack,
            onClickLeftIcon = onBackPressed,
            rightIcon = ToolkitIconCatalog.Settings,
            onClickRightIcon = { showMenu = true }
        )

        ToolkitSpaceHeight(ToolkitSpacingLg)

        uiModel.buildDetails(context).forEachIndexed { index, (label, value) ->
            if (index > 0) {
                HorizontalDivider(modifier = Modifier.padding(ToolkitSpacingMd))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ToolkitSpacingMd),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ToolkitText(
                    modifier = Modifier.weight(1f),
                    text = label,
                    style = ToolkitTextStyle.LabelMedium
                )
                ToolkitText(
                    modifier = Modifier.padding(start = ToolkitSpacingLg),
                    text = value.ifBlank { "—" },
                    style = ToolkitTextStyle.BodyMedium,
                    textAlign = TextAlign.End
                )
            }
        }
    }
    if (showMenu) {
        BottomSheetMenu(
            onClickEditListName = {
                showMenu = false
                showEditSensorDialog = true
            },
            onClickDeleteList = {
                showMenu = false
                showRemoveSensorDialog = true
            },
            onCancel = { showMenu = false }
        )
    }
    if (showRemoveSensorDialog) {
        RemoveSensorDialog(
            sensorAlias = sensor.alias.orEmpty(),
            onConfirm = {
                onUpdateSensor(sensor.copy(enabled = false))
                showRemoveSensorDialog = false
            },
            onCancel = { showRemoveSensorDialog = false }
        )
    }
    if (showEditSensorDialog) {
        EditSensorDialog(
            sensorAlias = sensor.alias.orEmpty(),
            onConfirm = { alias ->
                onUpdateSensor(sensor.copy(alias = alias))
                showEditSensorDialog = false
            },
            onCancel = { showEditSensorDialog = false }
        )
    }
}

@Composable
internal fun BottomSheetMenu(
    onClickEditListName: () -> Unit,
    onClickDeleteList: () -> Unit,
    onCancel: () -> Unit,
) {
    ToolkitBottomSheet(
        items = listOf(
            ToolkitItemBottomSheet.Default(
                icon = ToolkitIconCatalog.Edit,
                title = stringResource(R.string.sensor_details_change_alias),
                onClick = onClickEditListName
            ),
            ToolkitItemBottomSheet.Default(
                icon = ToolkitIconCatalog.Delete,
                title = stringResource(R.string.sensor_details_delete_sensor_title),
                onClick = onClickDeleteList
            ),
        ),
        onDismissRequest = onCancel
    )
}

@Composable
internal fun RemoveSensorDialog(
    sensorAlias: String,
    onConfirm: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
    ToolkitAlertDialog(
        title = stringResource(R.string.sensor_details_delete_sensor_title),
        description = stringResource(R.string.sensor_details_delete_sensor_description, sensorAlias),
        btnConfirmLabel = stringResource(R.string.sensor_details_delete_sensor_btn_confirm),
        btnCancelLabel = stringResource(R.string.action_cancel),
        onConfirm = onConfirm,
        onCancel = onCancel,
    )
}

@Composable
internal fun EditSensorDialog(
    sensorAlias: String,
    onConfirm: (String) -> Unit = {},
    onCancel: () -> Unit = {}
) {
    ToolkitInputTextDialog(
        title = stringResource(R.string.sensor_details_alter_sensor_title),
        label = stringResource(R.string.sensor_details_alter_sensor_details),
        value = sensorAlias,
        btnConfirmLabel = stringResource(R.string.sensor_details_alter_sensor_btn_confirm),
        btnCancelLabel = stringResource(R.string.action_cancel),
        onConfirm = onConfirm,
        onCancel = onCancel,
    )
}

@AppPreview
@Composable
private fun Preview(@PreviewParameter(EditSensorProvider::class) uiModel: SensorDetailsUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel = uiModel)
    }
}