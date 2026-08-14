package com.vald3nir.cici.presentation.features.sensors.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.cici.R
import com.vald3nir.cici.domain.enums.SensorTypeEnum
import com.vald3nir.cici.presentation.components.AppPreview
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpaceHeight
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingLg
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitBaseButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputText
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitSelectionOptions
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitImageTopBar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun RegisterSensorScreen(viewModel: RegisterSensorViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    if (uiState is BaseUiState.LoadingState) {
        ToolkitLoadingFullscreen()
        return
    }
    ScreenContent(
        onRegisterSensor = viewModel::registerSensor,
        onBackPressed = viewModel::navigateBack
    )
}

@Composable
private fun ScreenContent(
    onRegisterSensor: (alias: String?, type: SensorTypeEnum?) -> Unit,
    onBackPressed: () -> Unit,
) {

    var sensorAlias by rememberSaveable { mutableStateOf("") }
    var sensorType by rememberSaveable { mutableStateOf<SensorTypeEnum?>(null) }

    ToolkitColumn(modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd)) {

        ToolkitImageTopBar(
            title = stringResource(R.string.sensors_register_title),
            textCenterAligned = true,
            imageSize = 40.dp,
            image = painterResource(id = R.drawable.ic_logo),
            onClickLeftIcon = onBackPressed
        )

        Column(modifier = Modifier.weight(1f)) {
            ToolkitSpaceHeight(ToolkitSpacingLg)

            ToolkitText(
                modifier = Modifier.padding(horizontal = ToolkitSpacingMd),
                text = stringResource(R.string.sensors_register_description),
                style = ToolkitTextStyle.TitleMedium
            )

            ToolkitInputText(
                inputValue = sensorAlias,
                label = stringResource(R.string.sensors_edit_alias_label),
                placeholder = stringResource(R.string.sensors_edit_alias_placeholder),
                onValueChange = { sensorAlias = it },
            )

            ToolkitSelectionOptions(
                options = SensorTypeEnum.keys(),
                selectedOption = sensorType?.value,
                onOptionSelected = { type ->
                    sensorType = SensorTypeEnum.from(type)
                }
            )
        }

        if (sensorAlias.isNotEmpty() && sensorType != null) {
            ToolkitBaseButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ToolkitSpacingMd),
                onClick = {
                    onRegisterSensor(sensorAlias, sensorType)
                },
                text = "Registrar Sensor",
                leadingIcon = ToolkitIconCatalog.Save
            )
        }
    }
}

@AppPreview
@Composable
private fun Preview() {
    ToolkitPreviewContainer {
        ScreenContent(
            onRegisterSensor = { _, _ -> },
            onBackPressed = {}
        )
    }
}