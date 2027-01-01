package com.example.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BirthProfileEntity
import com.example.data.local.SavedTimingEntity
import com.example.data.model.CadenceTip
import com.example.data.model.CustomSlotEvaluation
import com.example.data.model.DailyEnergySegment
import com.example.data.model.DayChipItem
import com.example.data.model.DemoPanchang
import com.example.data.model.DerivedChartSnapshot
import com.example.data.model.HrTimingWindow
import com.example.data.model.InterviewMuhurtaSlot
import com.example.data.model.InterviewRound
import com.example.data.model.OutreachType
import com.example.data.model.ThemeMode
import com.example.data.repository.DemoAstrologyEngine
import com.example.data.repository.JyotishRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class CareerJyotishUiState(
    val isLoading: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val profile: BirthProfileEntity = DemoAstrologyEngine.defaultDemoProfile(),
    val chartSnapshot: DerivedChartSnapshot = DemoAstrologyEngine.computeDerivedChart(DemoAstrologyEngine.defaultDemoProfile()),
    val upcomingDays: List<DayChipItem> = emptyList(),
    val selectedDayOffset: Int = 0,
    val panchang: DemoPanchang = DemoAstrologyEngine.getDemoPanchang(DemoAstrologyEngine.defaultDemoProfile(), 0),
    val selectedRoundFilter: InterviewRound = InterviewRound.ALL,
    val interviewSlots: List<InterviewMuhurtaSlot> = emptyList(),
    val selectedOutreachFilter: OutreachType = OutreachType.ALL,
    val hrWindows: List<HrTimingWindow> = emptyList(),
    val energyTimeline: List<DailyEnergySegment> = emptyList(),
    val cadenceTips: List<CadenceTip> = DemoAstrologyEngine.getCadenceTips(),
    val savedTimings: List<SavedTimingEntity> = emptyList(),
    val savedIds: Set<String> = emptySet(),
    val customSlotEvaluation: CustomSlotEvaluation? = null
)

class CareerJyotishViewModel(
    private val repository: JyotishRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CareerJyotishUiState(themeMode = repository.getThemeMode())
    )
    val uiState: StateFlow<CareerJyotishUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initialProfile = repository.ensureDefaultProfileSeeded()
            recomputeForProfile(initialProfile, dayOffset = 0, markLoaded = true)
        }

        viewModelScope.launch {
            repository.profileFlow.collect { entity ->
                if (entity != null) {
                    recomputeForProfile(entity, dayOffset = _uiState.value.selectedDayOffset, markLoaded = true)
                }
            }
        }

        viewModelScope.launch {
            repository.savedTimingsFlow.collect { items ->
                _uiState.update { state ->
                    state.copy(
                        savedTimings = items,
                        savedIds = items.map { it.slotId }.toSet()
                    )
                }
            }
        }
    }

    private fun recomputeForProfile(
        profile: BirthProfileEntity,
        dayOffset: Int,
        markLoaded: Boolean = false
    ) {
        _uiState.update { current ->
            current.copy(
                isLoading = if (markLoaded) false else current.isLoading,
                profile = profile,
                selectedDayOffset = dayOffset,
                chartSnapshot = repository.computeSnapshot(profile),
                upcomingDays = repository.getUpcomingDays(profile),
                panchang = repository.getPanchang(profile, dayOffset),
                interviewSlots = repository.getInterviewSlots(profile, dayOffset),
                hrWindows = repository.getHrWindows(profile, dayOffset),
                energyTimeline = repository.getEnergyTimeline(dayOffset),
                customSlotEvaluation = null
            )
        }
    }

    fun selectDayOffset(offset: Int) {
        val profile = _uiState.value.profile
        recomputeForProfile(profile, offset)
    }

    fun selectRoundFilter(round: InterviewRound) {
        _uiState.update { it.copy(selectedRoundFilter = round) }
    }

    fun selectOutreachFilter(type: OutreachType) {
        _uiState.update { it.copy(selectedOutreachFilter = type) }
    }

    fun toggleBookmarkInterview(slot: InterviewMuhurtaSlot): Boolean {
        val wasSaved = _uiState.value.savedIds.contains(slot.id)
        viewModelScope.launch {
            repository.toggleSaveInterviewSlot(slot, currentlySaved = wasSaved)
        }
        return !wasSaved
    }

    fun toggleBookmarkHr(window: HrTimingWindow): Boolean {
        val wasSaved = _uiState.value.savedIds.contains(window.id)
        viewModelScope.launch {
            repository.toggleSaveHrWindow(window, currentlySaved = wasSaved)
        }
        return !wasSaved
    }

    fun removeSavedTiming(slotId: String) {
        viewModelScope.launch {
            repository.removeSavedTiming(slotId)
        }
    }

    fun evaluateCustomSlot(hour24: Int, minute: Int, round: InterviewRound) {
        val state = _uiState.value
        val result = repository.evaluateCustomSlot(
            profile = state.profile,
            dayOffset = state.selectedDayOffset,
            hour24 = hour24,
            minute = minute,
            round = round
        )
        _uiState.update { it.copy(customSlotEvaluation = result) }
    }

    fun clearCustomSlotEvaluation() {
        _uiState.update { it.copy(customSlotEvaluation = null) }
    }

    fun saveBirthProfile(
        fullName: String,
        birthDateIso: String,
        birthTime24: String,
        birthCity: String,
        timezoneLabel: String,
        targetRole: String,
        experienceLevel: String
    ) {
        viewModelScope.launch {
            val updated = BirthProfileEntity(
                id = 1,
                fullName = fullName.trim(),
                birthDateIso = birthDateIso.trim(),
                birthTime24 = birthTime24.trim(),
                birthCity = birthCity.trim(),
                timezoneLabel = timezoneLabel.trim(),
                targetRole = targetRole.trim(),
                experienceLevel = experienceLevel.trim(),
                isDemoDefault = false
            )
            repository.saveProfile(updated)
        }
    }

    fun resetToDemoProfile() {
        viewModelScope.launch {
            repository.resetToDemoProfile()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        repository.setThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    class Factory(private val repository: JyotishRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CareerJyotishViewModel::class.java)) {
                return CareerJyotishViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
