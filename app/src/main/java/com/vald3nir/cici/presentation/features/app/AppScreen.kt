package com.vald3nir.cici.presentation.features.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.vald3nir.cici.R
import com.vald3nir.cici.presentation.features.climate.ClimateScreen
import com.vald3nir.cici.presentation.features.energy.EnergyScreen
import com.vald3nir.cici.presentation.features.realtime.RealTimeScreen
import com.vald3nir.cici.presentation.features.sensors.SensorsRouter
import com.vald3nir.cici.presentation.features.solar.SolarRouter
import com.vald3nir.cici.presentation.features.water.WaterScreen
import com.vald3nir.toolkit.designsystem.components.containers.ToolkitBackground
import com.vald3nir.toolkit.designsystem.components.containers.ToolkitGradientBackground
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.navigation.ToolkitNavigationSuiteScaffold
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold
import com.vald3nir.toolkit.designsystem.theme.providers.LocalGradientColors

@Composable
internal fun AppScreen(viewModel: AppViewModel = hiltViewModel()) {
    val snackBarHostState = remember { SnackbarHostState() }
    val navController: NavHostController = rememberNavController()

    LaunchedEffect(Unit) {
        viewModel.messageObserver().collect { message ->
            if (message.isNotEmpty()) {
                snackBarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigateObserver().collect {
            navController.popBackStack()
        }
    }

    ToolkitBackground(modifier = Modifier) {
        ToolkitGradientBackground(gradientColors = LocalGradientColors.current) {
            ToolkitScaffold(snackBarHostState = snackBarHostState) {
                AppNavigation(navController = navController)
            }
        }
    }
}

private enum class AppTab { Realtime, Sensors, Solar, Energy, Climate, Water }

@Composable
private fun AppNavigation(navController: NavHostController) {

    var selectedTab: AppTab by remember { mutableStateOf(AppTab.Realtime) }

    ToolkitNavigationSuiteScaffold(
        modifier = Modifier.fillMaxSize(),
        navigationSuiteItems = {
            item(
                selected = selectedTab == AppTab.Realtime,
                onClick = { selectedTab = AppTab.Realtime },
                icon = { ToolkitIcon(imageVector = ToolkitIconCatalog.Bolt) },
                label = { Text(stringResource(R.string.app_nav_tab_realtime)) }
            )
            item(
                selected = selectedTab == AppTab.Energy,
                onClick = { selectedTab = AppTab.Energy },
                icon = { ToolkitIcon(imageVector = ToolkitIconCatalog.Power) },
                label = { Text(stringResource(R.string.app_nav_tab_energy)) }
            )
            item(
                selected = selectedTab == AppTab.Climate,
                onClick = { selectedTab = AppTab.Climate },
                icon = { ToolkitIcon(imageVector = ToolkitIconCatalog.DeviceThermostat) },
                label = { Text(stringResource(R.string.app_nav_tab_climate)) }
            )
            item(
                selected = selectedTab == AppTab.Water,
                onClick = { selectedTab = AppTab.Water },
                icon = { ToolkitIcon(imageVector = ToolkitIconCatalog.WaterDrop) },
                label = { Text(stringResource(R.string.app_nav_tab_water)) }
            )
            item(
                selected = selectedTab == AppTab.Solar,
                onClick = { selectedTab = AppTab.Solar },
                icon = { ToolkitIcon(imageVector = ToolkitIconCatalog.SolarPower) },
                label = { Text(stringResource(R.string.app_nav_tab_solar)) },
            )
            item(
                selected = selectedTab == AppTab.Sensors,
                onClick = { selectedTab = AppTab.Sensors },
                icon = { ToolkitIcon(imageVector = ToolkitIconCatalog.WifiDevice) },
                label = { Text(stringResource(R.string.app_nav_tab_sensors)) },
            )
        },
    ) {
        when (selectedTab) {
            AppTab.Realtime -> RealTimeScreen()
            AppTab.Solar -> SolarRouter(navController = navController)
            AppTab.Sensors -> SensorsRouter(navController = navController)
            AppTab.Energy -> EnergyScreen()
            AppTab.Climate -> ClimateScreen()
            AppTab.Water -> WaterScreen()
        }
    }
}