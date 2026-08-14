package com.vald3nir.cici.presentation.features.sensors

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.vald3nir.cici.presentation.features.sensors.details.EditSensorsScreen
import com.vald3nir.cici.presentation.features.sensors.home.SensorsHomeScreen
import com.vald3nir.cici.presentation.features.sensors.register.RegisterSensorScreen
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

internal sealed class SensorsRoutes {

    @Serializable
    @SerialName("sensors_home")
    data object Home : SensorsRoutes()

    @Serializable
    @SerialName("sensor_details")
    data class Details(val sensorId: String) : SensorsRoutes()

    @Serializable
    @SerialName("sensor_register")
    data object Register : SensorsRoutes()
}

@Composable
internal fun SensorsRouter(modifier: Modifier = Modifier, navController: NavHostController) {
    NavHost(navController = navController, startDestination = SensorsRoutes.Home, modifier = modifier) {

        composable<SensorsRoutes.Home> {
            SensorsHomeScreen(
                onRedirectToEdit = { sensorId ->
                    navController.navigate(SensorsRoutes.Details(sensorId = sensorId))
                },
                onRedirectToRegister = {
                    navController.navigate(SensorsRoutes.Register)
                }
            )
        }

        composable<SensorsRoutes.Register> {
            RegisterSensorScreen()
        }

        composable<SensorsRoutes.Details> { entry ->
            val args = entry.toRoute<SensorsRoutes.Details>()
            EditSensorsScreen(sensorId = args.sensorId)
        }
    }
}