package com.vald3nir.cici.presentation.features.solar.home

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.SelectSensorDTO
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.domain.dtos.SolarDTO
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel
import com.vald3nir.cici.presentation.components.MONTHS_MAP
import com.vald3nir.cici.presentation.components.buildComparisonTableUiModel
import com.vald3nir.cici.repository.usecases.SensorsUseCase
import com.vald3nir.cici.repository.usecases.SolarUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import com.vald3nir.toolkit.core.utils.extensions.currentYear
import dagger.hilt.android.lifecycle.HiltViewModel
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

@HiltViewModel
internal class SolarHomeViewModel @Inject constructor(
    sensorsUseCase: SensorsUseCase,
    private val solarUseCase: SolarUseCase,
    parameters: BaseViewModelParameters
) : BaseViewModel(parameters) {

    private val selectedSensorId = MutableStateFlow<String?>(null)
    private val selectedYear = MutableStateFlow(currentYear())

    fun onSensorSelected(sensor: SensorDTO) {
        selectedSensorId.value = sensor.sensorId
    }

    fun onYearSelected(year: Int) {
        selectedYear.value = year
    }

    val uiModel: StateFlow<SolarHomeUiModel> = combine(
        sensorsUseCase.getSolarSensorsFlow(),
        selectedSensorId,
        selectedYear,
    ) { sensors, selectedId, year ->
        // Mantém o sensor escolhido se ainda existir na lista; senão, usa o primeiro.
        val sensor = sensors.firstOrNull { it.sensorId == selectedId } ?: sensors.firstOrNull()
        SelectSensorDTO(sensors, sensor, year)
    }
        .distinctUntilChanged()
        .flatMapLatest { (sensors, sensor, year) ->
            val sensorId = sensor?.sensorId ?: return@flatMapLatest flowOf(SolarHomeUiModel(sensors = sensors, selectedYear = year))
            combine(
                solarUseCase.loadSolarTotal(sensorId = sensorId),
                solarUseCase.loadSolarYearly(sensorId, (year - 1).toString()),
                solarUseCase.loadSolarYearly(sensorId, year.toString()),
                solarUseCase.loadSolarYearly(sensorId, (year + 1).toString()),
            ) { total, last, current, next ->
                SolarHomeUiModel(
                    sensors = sensors,
                    selectedSensor = sensor,
                    selectedYear = year,
                    yearChartData = total.toConsumptionBarChartUiModel(),
                    comparisonTable = buildComparisonTableUiModel(
                        year,
                        last.toMonthlyMap(),
                        current.toMonthlyMap(),
                        next.toMonthlyMap(),
                    ),
                )
            }
        }
        .onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { notifyState(BaseUiState.ShowState(it)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SolarHomeUiModel(),
        )

    fun onUpdateData() {
        runTaskUiState {
            solarUseCase.syncSolarData()
        }
    }

    private fun List<SolarDTO>.toConsumptionBarChartUiModel() = this.map { AppDataBarChartUiModel(date = it.date, value = it.power) }
    private fun List<SolarDTO>.toMonthlyMap(): Map<String, Double> = groupBy { MONTHS_MAP[it.date].orEmpty() }.mapValues { (_, items) -> items.sumOf { it.power } }
}