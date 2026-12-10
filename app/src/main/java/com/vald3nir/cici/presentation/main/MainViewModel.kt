package com.vald3nir.cici.presentation.main

import com.vald3nir.cici.repository.usecases.ClimateUseCase
import com.vald3nir.cici.repository.usecases.EnergyUseCase
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.cici.repository.usecases.SolarUseCase
import com.vald3nir.cici.repository.usecases.WaterUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class MainViewModel @Inject constructor(
    parameters: BaseViewModelParameters,
    private val energyUseCase: EnergyUseCase,
    private val sensorsUseCase: SensorsUseCase,
    private val waterUseCase: WaterUseCase,
    private val climateUseCase: ClimateUseCase,
    private val solarUseCase: SolarUseCase,
) : BaseViewModel(parameters) {

    fun updateDatabase() {
        runTaskUiState(
            action = {
                if (solarUseCase.tableIsEmpty()) solarUseCase.syncSolarData()
                if (energyUseCase.tableIsEmpty()) energyUseCase.syncEnergyData()
                if (climateUseCase.tableIsEmpty()) climateUseCase.syncClimateData()
                if (waterUseCase.tableIsEmpty()) waterUseCase.syncWaterData()
                if (sensorsUseCase.tableIsEmpty()) sensorsUseCase.syncSensorsData()
            }
        )
    }
}