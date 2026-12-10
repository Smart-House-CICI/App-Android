package com.vald3nir.cici.presentation.features.sensors.home

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.domain.enums.SensorTypeEnum
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class SensorsHomeViewModel @Inject constructor(
    private val sensorsUseCase: SensorsUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val uiModel: StateFlow<SensorsHomeUIModel> = sensorsUseCase.getSensorsFlow()
        .map { it.toSensorsHomeUIModel() }
        .onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { data ->
            if (data.items.isEmpty()) {
                notifyState(BaseUiState.EmptyState)
            } else {
                notifyState(BaseUiState.ShowState(data))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = SensorsHomeUIModel(),
        )

    internal fun List<SensorDTO>.toSensorsHomeUIModel() = SensorsHomeUIModel(
        items = map {
            SensorsHomeItemListUiModel(
                sensorId = it.sensorId.orEmpty(),
                sensorAlias = it.alias.orEmpty(),
                sensorType = SensorTypeEnum.from(it.type)
            )
        }
    )

    fun onUpdateData() {
        runTaskUiState {
            sensorsUseCase.syncSensorsData()
        }
    }
}
