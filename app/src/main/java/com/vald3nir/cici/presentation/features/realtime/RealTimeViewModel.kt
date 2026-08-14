package com.vald3nir.cici.presentation.features.realtime

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.RealTimeDTO
import com.vald3nir.cici.repository.usecases.RealtimeUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import com.vald3nir.toolkit.core.utils.extensions.orFalse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
internal class RealTimeViewModel @Inject constructor(
    realtimeUseCase: RealtimeUseCase,
    parameters: BaseViewModelParameters
) : BaseViewModel(parameters) {

    private val itemVisibility = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    val uiModel: StateFlow<RealtimeUiModel> = combine(realtimeUseCase.getObserver().map { it.toRealtimeUiModel() }, itemVisibility) { data, visibility ->
        data.copy(
            items = data.items.map { item ->
                item.copy(isVisible = visibility[item.sensorAlias] ?: item.isVisible)
            }
        )
    }.onStart { notifyState(BaseUiState.LoadingState()) }.onEach { data ->
        if (data.items.isEmpty()) {
            notifyState(BaseUiState.EmptyState)
        } else {
            notifyState(BaseUiState.ShowState(data))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = RealtimeUiModel(),
    )

    fun changeVisibility(sensorAlias: String, isVisible: Boolean) {
        itemVisibility.update { currentVisibility ->
            currentVisibility + (sensorAlias to isVisible)
        }
    }
}

private fun List<RealTimeDTO>.toRealtimeUiModel() = RealtimeUiModel(
    items = mapNotNull { it.toRealtimeItemScreenDTO().takeIf { item -> item.cells.isNotEmpty() } }
)

private fun RealTimeDTO.toRealtimeItemScreenDTO() = RealtimeListUiModel(
    sensorAlias = alias.orEmpty(),
    isOnline = isOnline.orFalse(),
    cells = toCells()
)

private fun RealTimeDTO.toCells(): List<RealtimeCellUiModel> {
    val cells = mutableListOf<RealtimeCellUiModel>()
    sensorId?.let { id ->

        power?.let {
            cells.add(RealtimeCellUiModel.Energy(sensorId = id, power = it))
        }

        temperature?.let {
            cells.add(RealtimeCellUiModel.Temperature(sensorId = id, temperature = it))
        }

        humidity?.let {
            cells.add(RealtimeCellUiModel.Humidity(sensorId = id, humidity = it))
        }

        if (distance != null && level != null) {
            cells.add(RealtimeCellUiModel.Water(sensorId = id, distance = distance, level = level))
        }
    }
    return cells
}