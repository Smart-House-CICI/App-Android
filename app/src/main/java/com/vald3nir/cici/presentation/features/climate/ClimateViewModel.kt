package com.vald3nir.cici.presentation.features.climate

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.ClimateDTO
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.repository.usecases.ClimateUseCase
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import com.vald3nir.toolkit.core.utils.extensions.getShortDate
import com.vald3nir.toolkit.designsystem.components.charts.ItemChartDTO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class ClimateViewModel @Inject constructor(
    sensorsUseCase: SensorsUseCase,
    private val climateUseCase: ClimateUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    private val selectedDateFlow = MutableStateFlow(getShortDate().formatDate())

    fun onSelectedDate(date: String) {
        selectedDateFlow.value = date.formatDate()
    }

    private fun String.formatDate(): String {
        val (day, month, year) = this.split("/")
        return "$year-$month-$day"
    }

    val uiModel: StateFlow<ClimateUiModel> = selectedDateFlow.flatMapLatest { date ->
        combine(
            sensorsUseCase.getSensorsFlow(),
            climateUseCase.loadEnergyLast24Hours(date)
        ) { sensors, data ->
            buildClimateUiModel(selectedDate = date, sensors = sensors, data = data)
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { notifyState(BaseUiState.ShowState(it)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ClimateUiModel(),
        )

    private fun buildClimateUiModel(selectedDate: String, sensors: List<SensorDTO>, data: List<ClimateDTO>): ClimateUiModel {
        val dataBySensorId = data.groupBy { it.sensorId }
        val items = sensors.map { sensor ->
            val sensorData = dataBySensorId[sensor.sensorId].orEmpty()
            ClimateItemUiModel(
                sensor = sensor,
                temperatureChartData = sensorData.map {
                    ItemChartDTO(label = it.date, value = it.temperature.toFloat())
                },
                humidityChartData = sensorData.map {
                    ItemChartDTO(label = it.date, value = it.humidity.toFloat())
                },
            )
        }
        return ClimateUiModel(selectedDate = selectedDate, items = items)
    }

    fun onUpdateData() {
        runTaskUiState {
            climateUseCase.syncClimateData()
        }
    }
}