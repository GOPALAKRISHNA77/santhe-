package com.santheconnect.santheconnect.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santheconnect.santheconnect.data.model.SantheMarket
import com.santheconnect.santheconnect.data.repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class CalendarUiState(
    val markets: List<SantheMarket> = emptyList(),
    val selectedDay: Int = Calendar.getInstance()
        .get(Calendar.DAY_OF_WEEK).toSantheDay(),
    val isLoading: Boolean = true,
    val error: String? = null
)

// Convert Java Calendar day (1=Sunday) to our day (1=Monday)
fun Int.toSantheDay(): Int = when (this) {
    Calendar.MONDAY    -> 1
    Calendar.TUESDAY   -> 2
    Calendar.WEDNESDAY -> 3
    Calendar.THURSDAY  -> 4
    Calendar.FRIDAY    -> 5
    Calendar.SATURDAY  -> 6
    Calendar.SUNDAY    -> 7
    else               -> 1
}

class CalendarViewModel : ViewModel() {

    private val repository = LocationRepository()

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadMarkets()
    }

    private fun loadMarkets() {
        viewModelScope.launch {
            repository.getSantheMarkets().collect { markets ->
                _uiState.value = _uiState.value.copy(
                    markets = markets,
                    isLoading = false
                )
            }
        }
    }

    fun selectDay(day: Int) {
        _uiState.value = _uiState.value.copy(selectedDay = day)
    }

    fun getMarketsForDay(day: Int): List<SantheMarket> {
        return _uiState.value.markets.filter { it.dayOfWeek == day }
    }

    fun getTodayDay(): Int {
        return Calendar.getInstance()
            .get(Calendar.DAY_OF_WEEK).toSantheDay()
    }

    fun getAllWeekData(): Map<Int, List<SantheMarket>> {
        return (1..7).associateWith { day ->
            _uiState.value.markets.filter { it.dayOfWeek == day }
        }
    }
}