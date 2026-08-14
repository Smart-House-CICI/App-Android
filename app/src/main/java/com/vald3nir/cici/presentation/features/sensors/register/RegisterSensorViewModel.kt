package com.vald3nir.cici.presentation.features.sensors.register

import com.vald3nir.cici.domain.enums.SensorTypeEnum
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class RegisterSensorViewModel @Inject constructor(
    private val sensorsUseCase: SensorsUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    init {
        notifyState(BaseUiState.ShowState())
    }

    fun registerSensor(alias: String?, type: SensorTypeEnum?) {
        safeLaunch(
            action = {
                sensorsUseCase.registerSensor(alias = alias, type = type)
                sensorsUseCase.syncSensorsData()
            },
            onSuccessEvent = { navigateBack() }
        )
    }
}