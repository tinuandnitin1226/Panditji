package com.example.data.repository

import com.example.data.local.BirthProfileDao
import com.example.data.local.BirthProfileEntity
import com.example.data.local.SavedTimingDao
import com.example.data.local.SavedTimingEntity
import com.example.data.local.ThemePreferenceStore
import com.example.data.model.CadenceTip
import com.example.data.model.CustomSlotEvaluation
import com.example.data.model.DailyEnergySegment
import com.example.data.model.DayChipItem
import com.example.data.model.DemoPanchang
import com.example.data.model.DerivedChartSnapshot
import com.example.data.model.HrTimingWindow
import com.example.data.model.InterviewMuhurtaSlot
import com.example.data.model.InterviewRound
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow

class JyotishRepository(
    private val birthProfileDao: BirthProfileDao,
    private val savedTimingDao: SavedTimingDao,
    private val themePrefs: ThemePreferenceStore
) {
    val profileFlow: Flow<BirthProfileEntity?> = birthProfileDao.observeProfile()
    val savedTimingsFlow: Flow<List<SavedTimingEntity>> = savedTimingDao.observeAll()

    suspend fun ensureDefaultProfileSeeded(): BirthProfileEntity {
        val existing = birthProfileDao.getProfileOnce()
        if (existing != null) return existing
        val demo = DemoAstrologyEngine.defaultDemoProfile()
        birthProfileDao.upsertProfile(demo)
        return demo
    }

    suspend fun saveProfile(profile: BirthProfileEntity) {
        birthProfileDao.upsertProfile(
            profile.copy(
                id = 1,
                isDemoDefault = false,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetToDemoProfile(): BirthProfileEntity {
        val demo = DemoAstrologyEngine.defaultDemoProfile().copy(updatedAtMillis = System.currentTimeMillis())
        birthProfileDao.upsertProfile(demo)
        return demo
    }

    suspend fun toggleSaveInterviewSlot(slot: InterviewMuhurtaSlot, currentlySaved: Boolean) {
        if (currentlySaved) {
            savedTimingDao.deleteById(slot.id)
        } else {
            savedTimingDao.save(
                SavedTimingEntity(
                    slotId = slot.id,
                    category = CATEGORY_INTERVIEW,
                    title = "${slot.round.label} · ${slot.headline}",
                    dateLabel = slot.dateLabel,
                    timeRange = slot.timeRange,
                    score = slot.score,
                    qualityName = slot.quality.name,
                    rulerLabel = slot.horaRuler
                )
            )
        }
    }

    suspend fun toggleSaveHrWindow(window: HrTimingWindow, currentlySaved: Boolean) {
        if (currentlySaved) {
            savedTimingDao.deleteById(window.id)
        } else {
            savedTimingDao.save(
                SavedTimingEntity(
                    slotId = window.id,
                    category = CATEGORY_HR,
                    title = "${window.outreachType.label} · ${window.recommendedTone}",
                    dateLabel = window.dateLabel,
                    timeRange = window.timeRange,
                    score = window.score,
                    qualityName = window.quality.name,
                    rulerLabel = window.planetRuler
                )
            )
        }
    }

    suspend fun removeSavedTiming(slotId: String) {
        savedTimingDao.deleteById(slotId)
    }

    fun getThemeMode(): ThemeMode = themePrefs.loadThemeMode()

    fun setThemeMode(mode: ThemeMode) = themePrefs.saveThemeMode(mode)

    fun computeSnapshot(profile: BirthProfileEntity): DerivedChartSnapshot =
        DemoAstrologyEngine.computeDerivedChart(profile)

    fun getUpcomingDays(profile: BirthProfileEntity): List<DayChipItem> =
        DemoAstrologyEngine.getUpcomingDays(profile)

    fun getPanchang(profile: BirthProfileEntity, dayOffset: Int): DemoPanchang =
        DemoAstrologyEngine.getDemoPanchang(profile, dayOffset)

    fun getInterviewSlots(profile: BirthProfileEntity, dayOffset: Int): List<InterviewMuhurtaSlot> =
        DemoAstrologyEngine.getInterviewMuhurtas(profile, dayOffset)

    fun getHrWindows(profile: BirthProfileEntity, dayOffset: Int): List<HrTimingWindow> =
        DemoAstrologyEngine.getHrTimingWindows(profile, dayOffset)

    fun getEnergyTimeline(dayOffset: Int): List<DailyEnergySegment> =
        DemoAstrologyEngine.getDailyEnergyTimeline(dayOffset)

    fun evaluateCustomSlot(
        profile: BirthProfileEntity,
        dayOffset: Int,
        hour24: Int,
        minute: Int,
        round: InterviewRound
    ): CustomSlotEvaluation =
        DemoAstrologyEngine.evaluateCustomSlot(profile, dayOffset, hour24, minute, round)

    fun getCadenceTips(): List<CadenceTip> = DemoAstrologyEngine.getCadenceTips()

    companion object {
        const val CATEGORY_INTERVIEW = "INTERVIEW"
        const val CATEGORY_HR = "HR"
    }
}
