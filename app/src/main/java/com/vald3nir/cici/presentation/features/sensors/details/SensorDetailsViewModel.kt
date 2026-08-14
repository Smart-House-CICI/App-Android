package com.vald3nir.cici.presentation.features.sensors.details

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class SensorDetailsViewModel @Inject constructor(
    private val sensorsUseCase: SensorsUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    private val sensorIdFlow = MutableStateFlow<String?>(null)

    private val sensorFlow: Flow<SensorDTO?> = sensorIdFlow.flatMapLatest { id ->
        if (id.isNullOrBlank()) {
            flowOf(null)
        } else {
            sensorsUseCase.getSensorFlow(id)
        }
    }

    val uiModel: StateFlow<SensorDetailsUiModel> = sensorFlow
        .map { SensorDetailsUiModel(it ?: SensorDTO()) }
        .onStart { notifyState(BaseUiState.LoadingState()) }
        .onEach { notifyState(BaseUiState.ShowState(it)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = SensorDetailsUiModel(),
        )

    fun loadSensor(sensorId: String) {
        if (sensorIdFlow.value != sensorId) {
            sensorIdFlow.value = sensorId
        }
    }

    fun onUpdateSensor(sensor: SensorDTO) {
        runTaskUiState(
            action = { sensorsUseCase.updateSensor(sensor) },
            onSuccessEvent = {
                if (sensor.enabled == false) {
                    navigateBack()
                }
            },
        )
    }
}
