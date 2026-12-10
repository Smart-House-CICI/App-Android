package com.vald3nir.cici.presentation.features.energy

import androidx.lifecycle.viewModelScope
import com.vald3nir.cici.domain.dtos.EnergyDTO
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.cici.presentation.components.AppDataBarChartUiModel
import com.vald3nir.cici.presentation.components.ComparisonTableUiModel
import com.vald3nir.cici.presentation.components.MONTHS_MAP
import com.vald3nir.cici.presentation.components.buildComparisonTableUiModel
import com.vald3nir.cici.repository.usecases.EnergyUseCase
import com.vald3nir.cici.repository.usecases.SensorsUseCase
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
internal class EnergyViewModel @Inject constructor(
    sensorsUseCase: SensorsUseCase,
    private val energyUseCase: EnergyUseCase,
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

    private val groupSensorsFlow: StateFlow<EnergySensorsUiModel> = combine(
        sensorsUseCase.getEnergySensorsFlow(),
        selectedSensorId,
    ) { sensors, selectedId ->
        // Mantém o sensor escolhido se ainda existir na lista; senão, usa o primeiro.
        val sensor = sensors.firstOrNull { it.sensorId == selectedId } ?: sensors.firstOrNull()
        EnergySensorsUiModel(sensors = sensors, selectedSensor = sensor)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EnergySensorsUiModel(),
    )

    private val activeSensorIdFlow = combine(sensorsUseCase.getEnergySensorsFlow(), selectedSensorId) { sensors, selectedId ->
        (sensors.firstOrNull { it.sensorId == selectedId } ?: sensors.firstOrNull())?.sensorId
    }.distinctUntilChanged()

    private val groupChartsFlow: StateFlow<EnergyChartsUiModel> = activeSensorIdFlow.flatMapLatest { sensorId ->
        if (sensorId.isNullOrBlank()) {
            flowOf(EnergyChartsUiModel())
        } else {
            combine(
                energyUseCase.loadEnergyTotal(sensorId = sensorId),
                energyUseCase.loadEnergyLast7Days(sensorId = sensorId),
                energyUseCase.loadEnergyLast24Hours(sensorId = sensorId),
            ) { last, current, next ->
                EnergyChartsUiModel(
                    totalChartData = last.map { AppDataBarChartUiModel(date = it.date, value = it.power) },
                    last7DaysChartData = current.map { AppDataBarChartUiModel(date = it.date.substring(startIndex = 8), value = it.power) },
                    last24HoursChartData = next.map { AppDataBarChartUiModel(date = it.date, value = it.power) },
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EnergyChartsUiModel(),
    )

    private val groupTableFlow: StateFlow<ComparisonTableUiModel> = combine(selectedYear, activeSensorIdFlow) { year, sensorId ->
        Pair(year, sensorId)
    }
        .distinctUntilChanged()
        .flatMapLatest { (year, sensorId) ->
            if (sensorId.isNullOrBlank()) {
                flowOf(ComparisonTableUiModel())
            } else {
                combine(
                    energyUseCase.loadEnergyYearly(sensorId, (year - 1).toString()),
                    energyUseCase.loadEnergyYearly(sensorId, year.toString()),
                    energyUseCase.loadEnergyYearly(sensorId, (year + 1).toString()),
                ) { last, current, next ->
                    buildComparisonTableUiModel(
                        year,
                        last.toMonthlyMap(),
                        current.toMonthlyMap(),
                        next.toMonthlyMap(),
                    )
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ComparisonTableUiModel(),
        )

    val uiModel: StateFlow<EnergyUiModel> = combine(
        groupSensorsFlow,
        selectedYear,
        groupChartsFlow,
        groupTableFlow,
    ) { sensors, year, charts, comparisonTable ->
        EnergyUiModel(
            sensors = sensors,
            selectedYear = year,
            charts = charts,
            comparisonTable = comparisonTable,
        )
    }
        .onStart { notifyState(BaseUiState.LoadingState) }
        .onEach { notifyState(BaseUiState.ShowState(it)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EnergyUiModel(),
        )

    private fun List<EnergyDTO>.toMonthlyMap(): Map<String, Double> = groupBy { MONTHS_MAP[it.date].orEmpty() }.mapValues { (_, items) -> items.sumOf { it.power } }

    fun onUpdateData() {
        runTaskUiState {
            energyUseCase.syncEnergyData()
        }
    }
}