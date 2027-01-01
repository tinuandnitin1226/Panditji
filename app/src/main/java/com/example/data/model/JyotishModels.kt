package com.example.data.model

import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String) {
    DARK("Midnight"),
    LIGHT("Parchment"),
    SYSTEM("System")
}

enum class TimingQuality(val label: String) {
    UTTAM("Uttam · Peak"),
    SHUBH("Shubh · Good"),
    MADHYAM("Madhyam · Steady"),
    AVOID("Avoid · Caution")
}

enum class InterviewRound(val label: String, val shortLabel: String) {
    ALL("All Rounds", "All"),
    HR_SCREENING("HR Screening", "HR"),
    TECHNICAL("Technical", "Tech"),
    FINAL_PANEL("Final Panel", "Panel"),
    SALARY_NEGOTIATION("Salary Round", "Salary")
}

enum class OutreachType(val label: String, val shortLabel: String) {
    ALL("All Outreach", "All"),
    COLD_EMAIL("Cold Email", "Cold"),
    FOLLOW_UP("Follow-Up", "Follow-Up"),
    OFFER_REPLY("Offer Reply", "Offer"),
    LINKEDIN_NOTE("LinkedIn Note", "LinkedIn"),
    SALARY_COUNTER("Salary Counter", "Counter")
}

@Immutable
data class DayChipItem(
    val offsetDays: Int,
    val dayShort: String,
    val dateNumber: String,
    val fullDateLabel: String,
    val quality: TimingQuality,
    val dayScore: Int
)

@Immutable
data class DemoPanchang(
    val dateLabel: String,
    val vara: String,
    val tithi: String,
    val nakshatra: String,
    val yoga: String,
    val karana: String,
    val abhijitMuhurta: String,
    val rahuKaal: String,
    val yamaganda: String,
    val rulingPlanet: String,
    val rulingPlanetSanskrit: String,
    val shubhWindow: String,
    val careerNote: String
)

@Immutable
data class ChartHouse(
    val houseNumber: Int,
    val signNumber: Int,
    val signShort: String,
    val planets: List<String>,
    val isCareerHouse: Boolean = false
)

@Immutable
data class DerivedChartSnapshot(
    val lagnaSign: String,
    val lagnaSanskrit: String,
    val moonSign: String,
    val moonSanskrit: String,
    val nakshatra: String,
    val nakshatraPada: Int,
    val tenthHouseLord: String,
    val mahadasha: String,
    val antardasha: String,
    val careerStrengthIndex: Int,
    val careerStrengthSummary: String,
    val favorableDays: String,
    val luckyDirection: String,
    val houses: List<ChartHouse>
)

@Immutable
data class InterviewMuhurtaSlot(
    val id: String,
    val dateOffset: Int,
    val dateLabel: String,
    val timeRange: String,
    val startHour24: Int,
    val startMinute: Int,
    val durationLabel: String,
    val round: InterviewRound,
    val score: Int,
    val quality: TimingQuality,
    val horaRuler: String,
    val choghadiya: String,
    val headline: String,
    val rationale: String,
    val preparationTip: String,
    val cautionNote: String? = null
)

@Immutable
data class CustomSlotEvaluation(
    val proposedTimeLabel: String,
    val roundLabel: String,
    val score: Int,
    val quality: TimingQuality,
    val horaRuler: String,
    val verdict: String,
    val recommendation: String,
    val rahuKaalOverlap: Boolean
)

@Immutable
data class DailyEnergySegment(
    val label: String,
    val startMinutesFrom6Am: Int,
    val endMinutesFrom6Am: Int,
    val quality: TimingQuality,
    val shortNote: String
)

@Immutable
data class HrTimingWindow(
    val id: String,
    val dateOffset: Int,
    val dateLabel: String,
    val timeRange: String,
    val outreachType: OutreachType,
    val score: Int,
    val quality: TimingQuality,
    val planetRuler: String,
    val recommendedTone: String,
    val rationale: String,
    val subjectStarter: String,
    val cautionNote: String? = null
)

@Immutable
data class CadenceTip(
    val title: String,
    val detail: String,
    val timingRule: String
)
