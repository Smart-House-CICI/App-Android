package com.vald3nir.cici.presentation.features.water

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.SelectSensorDTO
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.domain.dtos.WaterDTO
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel
import com.vald3nir.cici.presentation.components.MONTHS_MAP
import com.vald3nir.cici.presentation.components.buildComparisonTableUiModel
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.cici.repository.usecases.WaterUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import com.vald3nir.toolkit.core.utils.extensions.currentYear
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class WaterViewModel @Inject constructor(
    sensorsUseCase: SensorsUseCase,
    private val waterUseCase: WaterUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    private val selectedSensorId = MutableStateFlow<String?>(null)
    private val selectedYear = MutableStateFlow(currentYear())

    fun onSensorSelected(sensor: SensorDTO) {
        selectedSensorId.value = sensor.sensorId
    }

    fun onYearSelected(year: Int) {
        selectedYear.value = year
    }

    val uiModel: StateFlow<WaterUiModel> = combine(
        sensorsUseCase.getWaterSensorsFlow(),
        selectedSensorId,
        selectedYear,
    ) { sensors, selectedId, year ->
        // Mantém o sensor escolhido se ainda existir na lista; senão, usa o primeiro.
        val sensor = sensors.firstOrNull { it.sensorId == selectedId } ?: sensors.firstOrNull()
        SelectSensorDTO(sensors, sensor, year)
    }
        .distinctUntilChanged()
        .flatMapLatest { (sensors, sensor, year) ->
            val sensorId = sensor?.sensorId ?: return@flatMapLatest flowOf(
                WaterUiModel(
                    sensors = sensors,
                    selectedYear = year
                )
            )
            combine(
                waterUseCase.loadWaterTotal(sensorId = sensorId),
                waterUseCase.loadWaterYearly(sensorId = sensorId, year = (year - 1).toString()),
                waterUseCase.loadWaterYearly(sensorId = sensorId, year = year.toString()),
                waterUseCase.loadWaterYearly(sensorId = sensorId, year = (year + 1).toString()),
                waterUseCase.loadWaterLast7Days(sensorId = sensorId)
            ) { total, lastYear, currentYear, nextYear, last7Days ->
                WaterUiModel(
                    sensors = sensors,
                    selectedSensor = sensor,
                    selectedYear = year,
                    totalChartData = total.map {
                        AppDataBarChartUiModel(
                            date = it.date,
                            value = it.consumption
                        )
                    },
                    last7DaysChartData = last7Days.map {
                        AppDataBarChartUiModel(
                            date = it.date.substring(
                                startIndex = 8
                            ), value = it.consumption
                        )
                    },
                    comparisonTable = buildComparisonTableUiModel(
                        year,
                        lastYear.toMonthlyMap(),
                        currentYear.toMonthlyMap(),
                        nextYear.toMonthlyMap(),
                    ),
                )
            }
        }
        .onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { notifyState(BaseUiState.ShowState(it)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WaterUiModel(),
        )

    private fun List<WaterDTO>.toMonthlyMap(): Map<String, Double> = groupBy { MONTHS_MAP[it.date].orEmpty() }.mapValues { (_, items) -> items.sumOf { it.consumption } }

    fun onUpdateData() {
        runTaskUiState {
            waterUseCase.syncWaterData()
        }
    }
}