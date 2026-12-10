package com.vald3nir.cici.presentation.features.sensors.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.cici.R
import com.vald3nir.cici.presentation.components.AppPreview
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitLinkButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.lists.ToolkitItemList
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitImageTopBar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitEmptyStateScreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun SensorsHomeScreen(
    viewModel: SensorsHomeViewModel = hiltViewModel(),
    onRedirectToEdit: (sensorId: String) -> Unit = {},
    onRedirectToRegister: () -> Unit = {},
) {
    val uiModel by viewModel.uiModel.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        is BaseUiState.LoadingState -> ToolkitLoadingFullscreen()
        is BaseUiState.EmptyState -> EmptyStateScreen(onRedirectToRegister = onRedirectToRegister)
        else -> ScreenContent(
            uiModel = uiModel,
            onRedirectToEdit = onRedirectToEdit,
            onRedirectToRegister = onRedirectToRegister,
            onUpdateData = viewModel::onUpdateData
        )
    }
}

@Composable
private fun Header() {
    ToolkitImageTopBar(
        title = stringResource(R.string.sensors_home_title),
        textCenterAligned = true,
        leftIcon = null,
        imageSize = 40.dp,
        image = painterResource(id = R.drawable.ic_logo),
    )
}

@Composable
private fun ScreenContent(
    uiModel: SensorsHomeUIModel,
    onRedirectToEdit: (sensorId: String) -> Unit = {},
    onRedirectToRegister: () -> Unit = {},
    onUpdateData: () -> Unit = {},
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd),
        verticalArrangement = Arrangement.spacedBy(ToolkitSpacingMd),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        item { Header() }

        items(count = uiModel.items.size, key = { uiModel.items[it].sensorId }) { index ->
            ToolkitItemList(
                item = uiModel.items[index].buildToolkitItemListUiModel(context),
                imageVector = ToolkitIconCatalog.ChevronRight,
                onClick = onRedirectToEdit
            )
        }

        item {
            ToolkitLinkButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onRedirectToRegister,
                label = stringResource(id = R.string.sensors_home_btn_add_sensor),
                trailingIcon = ToolkitIconCatalog.Add
            )
            ToolkitLinkButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onUpdateData,
                label = stringResource(id = R.string.action_reload),
                trailingIcon = ToolkitIconCatalog.CloudSync
            )
        }
    }
}

@Composable
private fun EmptyStateScreen(onRedirectToRegister: () -> Unit = {}) {
    ToolkitColumn(
        modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd),
        verticalArrangement = Arrangement.spacedBy(ToolkitSpacingMd),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Header()
        ToolkitEmptyStateScreen(
            modifier = Modifier.weight(1f),
            title = stringResource(id = R.string.sensors_home_empty_title),
            btnText = stringResource(id = R.string.sensors_home_btn_add_sensor),
            onClickBtn = onRedirectToRegister,
        )
    }
}

@AppPreview
@Composable
private fun Preview(@PreviewParameter(SensorsHomeProvider::class) uiModel: SensorsHomeUIModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel = uiModel)
    }
}

@AppPreview
@Composable
private fun EmptyStateScreenPreview() {
    ToolkitPreviewContainer {
        EmptyStateScreen()
    }
}