package com.vald3nir.cici.presentation.features.realtime

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.cici.R
import com.vald3nir.cici.presentation.components.AppPreview
import com.vald3nir.cici.presentation.components.SensorValueChart
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpaceHeight
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXl
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.chips.ToolkitConnectionChip
import com.vald3nir.toolkit.designsystem.components.containers.ToolkitCard
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitAppHeader
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitEmptyStateScreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun RealTimeScreen(viewModel: RealTimeViewModel = hiltViewModel()) {
    val uiModel by viewModel.uiModel.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        is BaseUiState.LoadingState -> ToolkitLoadingFullscreen()
        is BaseUiState.EmptyState -> EmptyStateScreen()
        else -> ScreenContent(
            uiModel = uiModel,
            onChangeVisibility = viewModel::changeVisibility
        )
    }
}

@Composable
private fun Header() {
    ToolkitAppHeader(
        modifier = Modifier.padding(top = ToolkitSpacingXl),
        title = stringResource(R.string.app_name),
        subtitle = stringResource(R.string.app_alias),
        description = stringResource(id = R.string.realtime_title),
        appLogo = R.drawable.ic_logo
    )
}

@Composable
private fun ScreenContent(uiModel: RealtimeUiModel, onChangeVisibility: (sensorAlias: String, isVisible: Boolean) -> Unit) {
    LazyColumn(
        modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd),
        verticalArrangement = Arrangement.spacedBy(ToolkitSpacingMd),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        item { Header() }

        itemsIndexed(
            items = uiModel.items, key = { index, item -> "${item.sensorAlias}-$index" }) { index, item ->
            val delay = (index * 40).coerceAtMost(300)
            AnimatedVisibility(
                visible = true, enter = slideInVertically(
                    initialOffsetY = { 60 }, animationSpec = tween(durationMillis = 300, delayMillis = delay)
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 300, delayMillis = delay)
                )
            ) {
                ItemDashboard(uiModel = item, onChangeVisibility = onChangeVisibility)
            }
        }
    }
}

@Composable
private fun ItemDashboard(uiModel: RealtimeListUiModel, onChangeVisibility: (sensorAlias: String, isVisible: Boolean) -> Unit) {
    ToolkitCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(ToolkitSpacingMd)) {
            Row(
                modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ToolkitSpacingSm), verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    ToolkitText(
                        text = uiModel.sensorAlias, style = ToolkitTextStyle.TitleMedium
                    )
                    ToolkitSpaceHeight(ToolkitSpacingSm)
                    ToolkitConnectionChip(isConnected = uiModel.isOnline)
                }
                ToolkitIcon(
                    imageVector = if (uiModel.isVisible) ToolkitIconCatalog.Visibility else ToolkitIconCatalog.VisibilityOff, onClick = { onChangeVisibility(uiModel.sensorAlias, !uiModel.isVisible) })
            }
            if (uiModel.isVisible) {
                ToolkitSpaceHeight()
                uiModel.cells.forEachIndexed { index, cell ->
                    if (index > 0) {
                        ToolkitSpaceHeight()
                    }
                    SensorValueChart(item = cell, onClick = {})
                }
            }
        }
    }
}

@Composable
private fun EmptyStateScreen() {
    ToolkitColumn(
        modifier = Modifier.padding(vertical = ToolkitSpacingXs, horizontal = ToolkitSpacingMd),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header()
        ToolkitEmptyStateScreen(
            modifier = Modifier.weight(1f),
            title = stringResource(id = R.string.realtime_empty_state_title),
        )
    }
}

@AppPreview
@Composable
private fun PreviewScreenContent(@PreviewParameter(RealtimeProvider::class) uiModel: RealtimeUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(
            uiModel = uiModel,
            onChangeVisibility = { _, _ -> }
        )
    }
}

@AppPreview
@Composable
private fun PreviewEmptyState() {
    ToolkitPreviewContainer {
        EmptyStateScreen()
    }
}