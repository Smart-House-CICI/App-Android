package com.vald3nir.cici.presentation.features.solar.input

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.SelectDateDTO
import com.vald3nir.cici.domain.dtos.SolarDTO
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.cici.repository.usecases.SolarUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import com.vald3nir.toolkit.core.utils.extensions.currentMonth
import com.vald3nir.toolkit.core.utils.extensions.currentYear
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class InputSolarViewModel @Inject constructor(
    private val sensorsUseCase: SensorsUseCase,
    private val solarUseCase: SolarUseCase,
    parameters: BaseViewModelParameters
) : BaseViewModel(parameters) {

    private val sensorId = MutableStateFlow("")
    private val selectedDate = MutableStateFlow(SelectDateDTO(month = currentMonth(), year = currentYear()))

    fun loadSolarSensorId() {
        runTaskUiState(
            action = {
                sensorsUseCase.getSolarSensorId()?.let { sensorId.value = it }
            }
        )
    }

    val uiModel: StateFlow<InputSolarUiModel> = combine(sensorId, selectedDate) { id, date ->
        Pair(id, date)
    }.flatMapLatest { (id, date) ->
        solarUseCase.loadSolarMonthly(sensorId = id, date = date).map { items ->
            InputSolarUiModel(items = items)
        }
    }
        .onStart { notifyState(BaseUiState.LoadingState()) }
        .onEach { data ->
            notifyState(BaseUiState.ShowState(data))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = InputSolarUiModel(),
        )

    fun loadSolarEdits(month: Int, year: Int) {
        selectedDate.value = SelectDateDTO(month = month, year = year)
    }

    fun updateDataSolar(date: String, power: Double) {
        safeLaunch {
            solarUseCase.updateSolarData(
                SolarDTO(
                    sensorId = sensorId.value,
                    date = date,
                    power = power
                )
            )
        }
    }
}