package com.vald3nir.cici.presentation.features.solar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vald3nir.cici.presentation.features.solar.home.SolarHomeScreen
import com.vald3nir.cici.presentation.features.solar.input.InputSolarScreen
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal sealed class SolarRoutes {

    @Serializable
    @SerialName("solar_home")
    data object Home : SolarRoutes()

    @Serializable
    @SerialName("solar_input")
    data object Input : SolarRoutes()
}

@Composable
internal fun SolarRouter(modifier: Modifier = Modifier, navController: NavHostController) {
    NavHost(navController = navController, startDestination = SolarRoutes.Home, modifier = modifier) {

        composable<SolarRoutes.Home> {
            SolarHomeScreen(onRedirectToInput = {
                navController.navigate(SolarRoutes.Input)
            })
        }

        composable<SolarRoutes.Input> {
            InputSolarScreen()
        }
    }
}