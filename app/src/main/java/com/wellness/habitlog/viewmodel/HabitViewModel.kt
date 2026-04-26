package com.wellness.habitlog.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.wellness.habitlog.data.HabitDatabase
import com.wellness.habitlog.data.HabitEntry
import com.wellness.habitlog.data.HabitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class FilterState(
    val habitType: String? = null,
    val startDate: Long? = null,
    val endDate: Long? = null
)

data class HabitSummary(
    val habitType: String,
    val totalToday: Double,
    val totalThisWeek: Double,
    val totalThisMonth: Double,
    val averageThisWeek: Double,
    val streak: Int,
    val unit: String
)

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    val habits: StateFlow<List<HabitEntry>> = _filterState
        .flatMapLatest { filter ->
            when {
                filter.habitType != null && filter.startDate != null && filter.endDate != null ->
                    repository.getHabitsByTypeAndDateRange(
                        filter.habitType, filter.startDate, filter.endDate
                    )
                filter.habitType != null ->
                    repository.getHabitsByType(filter.habitType)
                filter.startDate != null && filter.endDate != null ->
                    repository.getHabitsByDateRange(filter.startDate, filter.endDate)
                else ->
                    repository.allHabits
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun getHabitsByType(habitType: String): Flow<List<HabitEntry>> =
        repository.getHabitsByType(habitType)

    private val _summaries = MutableStateFlow<List<HabitSummary>>(emptyList())
    val summaries: StateFlow<List<HabitSummary>> = _summaries.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    init {
        val dao = HabitDatabase.getDatabase(application).habitDao()
        repository = HabitRepository(dao)

        viewModelScope.launch {
            repository.allHabits.collect { refreshSummaries() }
        }
    }

    fun addHabit(habit: HabitEntry) = viewModelScope.launch {
        try {
            repository.insertHabit(habit)
            _snackbarMessage.emit("Habit logged successfully! 🎉")
        } catch (e: Exception) {
            _snackbarMessage.emit("Failed to save entry: ${e.localizedMessage}")
        }
    }

    fun updateHabit(habit: HabitEntry) = viewModelScope.launch {
        try {
            repository.updateHabit(habit)
            _snackbarMessage.emit("Entry updated ✓")
        } catch (e: Exception) {
            _snackbarMessage.emit("Failed to update entry: ${e.localizedMessage}")
        }
    }

    fun deleteHabit(habit: HabitEntry) = viewModelScope.launch {
        try {
            repository.deleteHabit(habit)
            _snackbarMessage.emit("Entry deleted.")
        } catch (e: Exception) {
            _snackbarMessage.emit("Failed to delete entry: ${e.localizedMessage}")
        }
    }

    suspend fun getHabitById(id: Int): HabitEntry? =
        repository.getHabitById(id)

    fun setHabitTypeFilter(habitType: String?) {
        _filterState.update { it.copy(habitType = habitType) }
    }

    fun setDateRangeFilter(startDate: Long?, endDate: Long?) {
        _filterState.update { it.copy(startDate = startDate, endDate = endDate) }
    }

    fun clearFilters() {
        _filterState.value = FilterState()
    }

    private fun refreshSummaries() = viewModelScope.launch {
        val cal = Calendar.getInstance()

        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis
        val todayEnd = todayStart + 86_400_000L - 1L

        val weekCal = Calendar.getInstance()
        weekCal.set(Calendar.HOUR_OF_DAY, 0); weekCal.set(Calendar.MINUTE, 0); weekCal.set(Calendar.SECOND, 0); weekCal.set(Calendar.MILLISECOND, 0)
        val dow = weekCal.get(Calendar.DAY_OF_WEEK)
        val diff = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        weekCal.add(Calendar.DAY_OF_YEAR, -diff)
        val weekStart = weekCal.timeInMillis
        val weekEnd = weekStart + 7 * 86_400_000L - 1L

        val monthCal = Calendar.getInstance()
        monthCal.set(Calendar.DAY_OF_MONTH, 1)
        monthCal.set(Calendar.HOUR_OF_DAY, 0); monthCal.set(Calendar.MINUTE, 0); monthCal.set(Calendar.SECOND, 0); monthCal.set(Calendar.MILLISECOND, 0)
        val monthStart = monthCal.timeInMillis
        monthCal.add(Calendar.MONTH, 1)
        val monthEnd = monthCal.timeInMillis - 1L

        val summariesList = mutableListOf<HabitSummary>()
        for (type in HABIT_TYPES) {
            val unit = getDefaultUnit(type)
            val totalToday = repository.getTotalForHabitInRange(type, todayStart, todayEnd)
            val totalWeek = repository.getTotalForHabitInRange(type, weekStart, weekEnd)
            val totalMonth = repository.getTotalForHabitInRange(type, monthStart, monthEnd)
            val avgWeek = repository.getAverageForHabitInRange(type, weekStart, weekEnd)
            val streak = calculateStreak(type)
            summariesList.add(HabitSummary(type, totalToday, totalWeek, totalMonth, avgWeek, streak, unit))
        }
        _summaries.value = summariesList
    }

    private suspend fun calculateStreak(habitType: String): Int {
        val epochDays = repository.getDistinctEpochDaysForHabit(habitType).sortedDescending()
        if (epochDays.isEmpty()) return 0
        val todayEpochDay = (System.currentTimeMillis() / 86_400_000L).toInt()
        if (epochDays.first() < todayEpochDay - 1) return 0
        var streak = 0
        var expected = epochDays.first()
        for (day in epochDays) {
            if (day == expected) {
                streak++; expected--
            } else break
        }
        return streak
    }

    companion object {
        val HABIT_TYPES = listOf("Water", "Exercise", "Sleep", "Meditation")

        fun getDefaultUnit(habitType: String): String = when (habitType) {
            "Water"      -> "ml"
            "Exercise"   -> "min"
            "Sleep"      -> "hrs"
            "Meditation" -> "min"
            else         -> "units"
        }

        fun getHabitEmoji(habitType: String): String = when (habitType) {
            "Water"      -> "💧"
            "Exercise"   -> "🏃"
            "Sleep"      -> "😴"
            "Meditation" -> "🧘"
            else         -> "✨"
        }
    }
}
