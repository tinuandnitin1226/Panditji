package com.example.data.repository

import com.example.data.local.BirthProfileEntity
import com.example.data.model.CadenceTip
import com.example.data.model.ChartHouse
import com.example.data.model.CustomSlotEvaluation
import com.example.data.model.DailyEnergySegment
import com.example.data.model.DayChipItem
import com.example.data.model.DemoPanchang
import com.example.data.model.DerivedChartSnapshot
import com.example.data.model.HrTimingWindow
import com.example.data.model.InterviewMuhurtaSlot
import com.example.data.model.InterviewRound
import com.example.data.model.OutreachType
import com.example.data.model.TimingQuality
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

/**
 * Deterministic DEMONSTRATION Jyotish engine.
 * All outputs are simulated sample values for UI exploration—not real ephemeris calculations.
 */
object DemoAstrologyEngine {

    private data class RashiInfo(val english: String, val sanskrit: String, val short: String, val lord: String)

    private val rashis = listOf(
        RashiInfo("Aries", "Mesha", "Ar", "Mars (Mangal)"),
        RashiInfo("Taurus", "Vrishabha", "Ta", "Venus (Shukra)"),
        RashiInfo("Gemini", "Mithuna", "Ge", "Mercury (Budha)"),
        RashiInfo("Cancer", "Karka", "Cn", "Moon (Chandra)"),
        RashiInfo("Leo", "Simha", "Le", "Sun (Surya)"),
        RashiInfo("Virgo", "Kanya", "Vi", "Mercury (Budha)"),
        RashiInfo("Libra", "Tula", "Li", "Venus (Shukra)"),
        RashiInfo("Scorpio", "Vrishchika", "Sc", "Mars (Mangal)"),
        RashiInfo("Sagittarius", "Dhanu", "Sg", "Jupiter (Guru)"),
        RashiInfo("Capricorn", "Makara", "Cp", "Saturn (Shani)"),
        RashiInfo("Aquarius", "Kumbha", "Aq", "Saturn (Shani)"),
        RashiInfo("Pisces", "Meena", "Pi", "Jupiter (Guru)")
    )

    private val nakshatras = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta",
        "Shatabhisha", "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    private val mahadashas = listOf(
        "Jupiter (Guru)", "Saturn (Shani)", "Mercury (Budha)",
        "Venus (Shukra)", "Sun (Surya)", "Moon (Chandra)"
    )

    private val tithis = listOf(
        "Shukla Dwitiya", "Shukla Tritiya", "Shukla Panchami", "Shukla Saptami",
        "Shukla Dashami", "Shukla Ekadashi", "Shukla Trayodashi"
    )

    private val yogas = listOf(
        "Siddha", "Shubha", "Sadhya", "Amrita", "Shiva", "Brahma", "Harshana"
    )

    private val karanas = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija"
    )

    private val rahuKaalByDayOfWeek = mapOf(
        Calendar.SUNDAY to ("04:30 PM – 06:00 PM" to (630 to 720)),
        Calendar.MONDAY to ("07:30 AM – 09:00 AM" to (90 to 180)),
        Calendar.TUESDAY to ("03:00 PM – 04:30 PM" to (540 to 630)),
        Calendar.WEDNESDAY to ("12:00 PM – 01:30 PM" to (360 to 450)),
        Calendar.THURSDAY to ("01:30 PM – 03:00 PM" to (450 to 540)),
        Calendar.FRIDAY to ("10:30 AM – 12:00 PM" to (270 to 360)),
        Calendar.SATURDAY to ("09:00 AM – 10:30 AM" to (180 to 270))
    )

    private val yamagandaByDayOfWeek = mapOf(
        Calendar.SUNDAY to "12:00 PM – 01:30 PM",
        Calendar.MONDAY to "10:30 AM – 12:00 PM",
        Calendar.TUESDAY to "09:00 AM – 10:30 AM",
        Calendar.WEDNESDAY to "07:30 AM – 09:00 AM",
        Calendar.THURSDAY to "06:00 AM – 07:30 AM",
        Calendar.FRIDAY to "03:00 PM – 04:30 PM",
        Calendar.SATURDAY to "01:30 PM – 03:00 PM"
    )

    private val rulingPlanetByDayOfWeek = mapOf(
        Calendar.SUNDAY to ("Sun" to "Surya · Leadership"),
        Calendar.MONDAY to ("Moon" to "Chandra · Empathy"),
        Calendar.TUESDAY to ("Mars" to "Mangal · Drive"),
        Calendar.WEDNESDAY to ("Mercury" to "Budha · Articulation"),
        Calendar.THURSDAY to ("Jupiter" to "Guru · Wisdom"),
        Calendar.FRIDAY to ("Venus" to "Shukra · Rapport"),
        Calendar.SATURDAY to ("Saturn" to "Shani · Precision")
    )

    fun defaultDemoProfile(): BirthProfileEntity = BirthProfileEntity(
        id = 1,
        fullName = "Aarav Mehta",
        birthDateIso = "1994-05-14",
        birthTime24 = "08:42",
        birthCity = "Bengaluru, India",
        timezoneLabel = "IST (UTC+5:30)",
        targetRole = "Senior Product Engineer",
        experienceLevel = "Mid–Senior (5–8 yrs)",
        isDemoDefault = true
    )

    fun seedForProfile(profile: BirthProfileEntity): Int {
        val raw = "${profile.birthDateIso}|${profile.birthTime24}|${profile.birthCity.trim().lowercase(Locale.ROOT)}"
        return raw.hashCode() and 0x7fffffff
    }

    fun computeDerivedChart(profile: BirthProfileEntity): DerivedChartSnapshot {
        val seed = seedForProfile(profile)
        val lagnaIndex = seed % 12
        val moonIndex = (seed / 7 + 3) % 12
        val nakshatraIndex = (seed / 13) % nakshatras.size
        val pada = (seed % 4) + 1
        val tenthSignIndex = (lagnaIndex + 9) % 12

        val lagna = rashis[lagnaIndex]
        val moon = rashis[moonIndex]
        val tenthLord = rashis[tenthSignIndex].lord
        val mahadasha = mahadashas[(seed / 5) % mahadashas.size]
        val antardasha = mahadashas[(seed / 5 + 2) % mahadashas.size]
        val careerIndex = 72 + (seed % 21) // 72..92 realistic optimistic demo band

        val planetPlacements = mutableMapOf<Int, MutableList<String>>()
        fun place(houseOffset: Int, glyph: String) {
            val houseNum = ((houseOffset % 12) + 12) % 12 + 1
            planetPlacements.getOrPut(houseNum) { mutableListOf() }.add(glyph)
        }

        // Deterministic sample planetary placements for the demo North-Indian diamond chart
        place(0, "Lg")
        place((seed % 4) + 9, "Su")       // Sun favored around 10th/11th karma houses
        place((moonIndex - lagnaIndex + 12) % 12, "Mo")
        place((seed / 3) % 12, "Ma")
        place(((seed % 4) + 9 + 1) % 12, "Me")
        place((seed / 11 + 8) % 12, "Ju")
        place((seed / 17 + 1) % 12, "Ve")
        place((seed / 19 + 9) % 12, "Sa")
        val rahuHouse = (seed / 23) % 12
        place(rahuHouse, "Ra")
        place((rahuHouse + 6) % 12, "Ke")

        val houses = (1..12).map { houseNum ->
            val signIdx = (lagnaIndex + houseNum - 1) % 12
            val rashi = rashis[signIdx]
            ChartHouse(
                houseNumber = houseNum,
                signNumber = signIdx + 1,
                signShort = rashi.short,
                planets = planetPlacements[houseNum]?.toList().orEmpty(),
                isCareerHouse = (houseNum == 10)
            )
        }

        val directionOptions = listOf("North-East (Ishanya)", "East (Purva)", "North (Uttara)")
        val favorableDayOptions = listOf(
            "Wednesday & Thursday",
            "Tuesday & Thursday",
            "Monday & Friday",
            "Wednesday & Friday"
        )

        return DerivedChartSnapshot(
            lagnaSign = lagna.english,
            lagnaSanskrit = lagna.sanskrit,
            moonSign = moon.english,
            moonSanskrit = moon.sanskrit,
            nakshatra = nakshatras[nakshatraIndex],
            nakshatraPada = pada,
            tenthHouseLord = tenthLord,
            mahadasha = mahadasha,
            antardasha = antardasha,
            careerStrengthIndex = careerIndex,
            careerStrengthSummary = when {
                careerIndex >= 86 -> "High-clarity career phase favoring final rounds, leadership visibility, and calm salary dialogue."
                careerIndex >= 78 -> "Steady momentum for technical depth, recruiter outreach, and structured interview follow-ups."
                else -> "Balanced consolidation phase—strongest results come from well-prepared morning windows."
            },
            favorableDays = favorableDayOptions[seed % favorableDayOptions.size],
            luckyDirection = directionOptions[(seed / 3) % directionOptions.size],
            houses = houses
        )
    }

    fun getUpcomingDays(profile: BirthProfileEntity): List<DayChipItem> {
        val seed = seedForProfile(profile)
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val numFmt = SimpleDateFormat("d", Locale.getDefault())
        val fullFmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())

        return (0 until 7).map { offset ->
            val cal = calendarForOffset(offset)
            val score = 68 + ((seed + offset * 17) % 28)
            val quality = scoreToQuality(score)
            DayChipItem(
                offsetDays = offset,
                dayShort = if (offset == 0) "Today" else dayFmt.format(cal.time),
                dateNumber = numFmt.format(cal.time),
                fullDateLabel = fullFmt.format(cal.time),
                quality = quality,
                dayScore = score
            )
        }
    }

    fun getDemoPanchang(profile: BirthProfileEntity, dayOffset: Int): DemoPanchang {
        val seed = seedForProfile(profile)
        val cal = calendarForOffset(dayOffset)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val varaFmt = SimpleDateFormat("EEEE", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())

        val planetPair = rulingPlanetByDayOfWeek[dow] ?: ("Mercury" to "Budha · Articulation")
        val rahuText = rahuKaalByDayOfWeek[dow]?.first ?: "10:30 AM – 12:00 PM"
        val yamaText = yamagandaByDayOfWeek[dow] ?: "03:00 PM – 04:30 PM"

        return DemoPanchang(
            dateLabel = dateFmt.format(cal.time),
            vara = "${varaFmt.format(cal.time)} (Var)",
            tithi = tithis[(seed + dayOffset) % tithis.size],
            nakshatra = nakshatras[(seed / 5 + dayOffset * 2) % nakshatras.size],
            yoga = yogas[(seed + dayOffset * 3) % yogas.size],
            karana = karanas[(seed + dayOffset) % karanas.size],
            abhijitMuhurta = if (dow == Calendar.WEDNESDAY) "11:52 AM – 12:40 PM (neutral)" else "11:52 AM – 12:44 PM",
            rahuKaal = rahuText,
            yamaganda = yamaText,
            rulingPlanet = planetPair.first,
            rulingPlanetSanskrit = planetPair.second,
            shubhWindow = if (dow == Calendar.MONDAY || dow == Calendar.SATURDAY) "10:45 AM – 12:15 PM" else "09:15 AM – 10:30 AM",
            careerNote = when (dow) {
                Calendar.WEDNESDAY -> "Ideal demo day for technical discussions, system design, and crisp email replies."
                Calendar.THURSDAY -> "Supportive Jupiter energy highlights mentorship, leadership panels, and final offers."
                Calendar.FRIDAY -> "Venus emphasis favors culture-fit chats, networking intros, and collaborative rapport."
                Calendar.MONDAY -> "Calm midday hours work best for recruiter alignments and role clarification calls."
                else -> "Focus on structured written outreach, portfolio prep, and deliberate afternoon scheduling."
            }
        )
    }

    fun getInterviewMuhurtas(profile: BirthProfileEntity, dayOffset: Int): List<InterviewMuhurtaSlot> {
        val seed = seedForProfile(profile)
        val cal = calendarForOffset(dayOffset)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val dateLabel = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(cal.time)
        val rahuRange = rahuKaalByDayOfWeek[dow]?.second ?: (270 to 360)

        fun overlapsRahu(startFrom6Am: Int, durationMin: Int): Boolean {
            val end = startFrom6Am + durationMin
            return startFrom6Am < rahuRange.second && end > rahuRange.first
        }

        val templates = listOf(
            SlotTemplate(
                key = "hr_am",
                timeRange = "09:15 – 10:00 AM",
                startHour = 9,
                startMin = 15,
                duration = "45 min",
                round = InterviewRound.HR_SCREENING,
                baseScore = 91,
                hora = "Jupiter (Guru)",
                choghadiya = "Amrit",
                headline = "Clear First Impression Window",
                rationale = "Balanced morning calm paired with Jupiter Hora helps convey warmth, credibility, and clear role expectations.",
                tip = "Open with a 60-second career arc anchored on measurable outcomes before asking about team priorities."
            ),
            SlotTemplate(
                key = "tech_am",
                timeRange = "10:15 – 11:30 AM",
                startHour = 10,
                startMin = 15,
                duration = "75 min",
                round = InterviewRound.TECHNICAL,
                baseScore = 94,
                hora = "Mercury (Budha)",
                choghadiya = "Shubh",
                headline = "Peak Analytical Precision",
                rationale = "Mercury Hora aligns cleanly with structured problem-solving, trade-off articulation, and debugging composure.",
                tip = "Think aloud briefly before coding; confirm constraints and edge cases in the first 3 minutes."
            ),
            SlotTemplate(
                key = "panel_mid",
                timeRange = "11:45 AM – 12:45 PM",
                startHour = 11,
                startMin = 45,
                duration = "60 min",
                round = InterviewRound.FINAL_PANEL,
                baseScore = 86,
                hora = "Sun (Surya)",
                choghadiya = "Labh",
                headline = "Executive Presence & Abhijit Arc",
                rationale = "Midday solar resonance supports calm authority, stakeholder stories, and high-trust vision framing.",
                tip = "Prepare two concise examples of cross-functional conflict resolved through data rather than escalation."
            ),
            SlotTemplate(
                key = "salary_pm",
                timeRange = "02:30 – 03:15 PM",
                startHour = 14,
                startMin = 30,
                duration = "45 min",
                round = InterviewRound.SALARY_NEGOTIATION,
                baseScore = 83,
                hora = "Venus (Shukra)",
                choghadiya = "Chara",
                headline = "Harmonious Value Negotiation",
                rationale = "Venusian tone encourages mutually respectful compensation framing without rigid friction.",
                tip = "Anchor to total compensation scope and market range, keeping your pause calm after stating your band."
            ),
            SlotTemplate(
                key = "tech_pm",
                timeRange = "04:00 – 05:00 PM",
                startHour = 16,
                startMin = 0,
                duration = "60 min",
                round = InterviewRound.TECHNICAL,
                baseScore = 76,
                hora = "Saturn (Shani)",
                choghadiya = "Amrit",
                headline = "Methodical Deep-Dive Slot",
                rationale = "Late afternoon Saturn Hora rewards patience, reliability checks, and thorough architectural walkthroughs.",
                tip = "Keep diagrams crisp and summarize decisions clearly at the close of each technical segment."
            ),
            SlotTemplate(
                key = "panel_eve",
                timeRange = "05:30 – 06:15 PM",
                startHour = 17,
                startMin = 30,
                duration = "45 min",
                round = InterviewRound.FINAL_PANEL,
                baseScore = 71,
                hora = "Jupiter (Guru)",
                choghadiya = "Shubh",
                headline = "Reflective Leadership Wrap-Up",
                rationale = "Lower ambient distraction supports thoughtful cultural dialogue and long-term roadmap alignment.",
                tip = "Close with one sharp question about what distinguishes top performers during their first 90 days."
            )
        )

        return templates.mapIndexed { idx, tpl ->
            val startFrom6Am = (tpl.startHour - 6) * 60 + tpl.startMin
            val durationMin = if (tpl.duration.startsWith("75")) 75 else if (tpl.duration.startsWith("60")) 60 else 45
            val rahuConflict = overlapsRahu(startFrom6Am, durationMin)
            val jitter = ((seed + dayOffset * 11 + idx * 7) % 9) - 4 // -4..+4
            val adjusted = (tpl.baseScore + jitter - if (rahuConflict) 22 else 0).coerceIn(48, 97)
            val quality = if (rahuConflict) TimingQuality.AVOID else scoreToQuality(adjusted)

            InterviewMuhurtaSlot(
                id = "iv_${dayOffset}_${tpl.key}",
                dateOffset = dayOffset,
                dateLabel = dateLabel,
                timeRange = tpl.timeRange,
                startHour24 = tpl.startHour,
                startMinute = tpl.startMin,
                durationLabel = tpl.duration,
                round = tpl.round,
                score = adjusted,
                quality = quality,
                horaRuler = tpl.hora,
                choghadiya = tpl.choghadiya,
                headline = tpl.headline,
                rationale = tpl.rationale,
                preparationTip = tpl.tip,
                cautionNote = if (rahuConflict) {
                    "Overlaps demo Rahu Kaal (${rahuKaalByDayOfWeek[dow]?.first}). Consider moving earlier or later if flexible."
                } else null
            )
        }.sortedByDescending { it.score }
    }

    fun evaluateCustomSlot(
        profile: BirthProfileEntity,
        dayOffset: Int,
        hour24: Int,
        minute: Int,
        round: InterviewRound
    ): CustomSlotEvaluation {
        val seed = seedForProfile(profile)
        val cal = calendarForOffset(dayOffset)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val rahuRange = rahuKaalByDayOfWeek[dow]?.second ?: (270 to 360)
        val startFrom6Am = ((hour24 - 6) * 60 + minute).coerceIn(-360, 1080)
        val rahuOverlap = startFrom6Am < rahuRange.second && (startFrom6Am + 45) > rahuRange.first

        val horas = listOf("Sun (Surya)", "Venus (Shukra)", "Mercury (Budha)", "Moon (Chandra)", "Saturn (Shani)", "Jupiter (Guru)", "Mars (Mangal)")
        val hora = horas[abs(hour24 + dow) % horas.size]

        val base = when {
            hour24 in 9..11 -> 90
            hour24 in 14..16 -> 80
            hour24 in 12..13 -> 78
            hour24 in 17..18 -> 72
            else -> 62
        }
        val roundBonus = if (round == InterviewRound.TECHNICAL && hora.startsWith("Mercury")) 5 else 0
        val penalty = if (rahuOverlap) 24 else 0
        val score = (base + ((seed + minute) % 7) - 3 + roundBonus - penalty).coerceIn(42, 96)
        val quality = if (rahuOverlap) TimingQuality.AVOID else scoreToQuality(score)

        val displayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
        }
        val timeText = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(displayCal.time)

        val verdict = when (quality) {
            TimingQuality.UTTAM -> "Highly auspicious demo alignment"
            TimingQuality.SHUBH -> "Favorable window for clear dialogue"
            TimingQuality.MADHYAM -> "Neutral window — strong prep drives outcome"
            TimingQuality.AVOID -> "Overlaps demo Rahu Kaal caution window"
        }

        val recommendation = if (rahuOverlap) {
            "If you can reschedule by 45–60 minutes outside ${rahuKaalByDayOfWeek[dow]?.first}, clarity improves. If fixed, start 5 minutes early and ground with written talking points."
        } else {
            "Under $hora Hora, keep your opening summary crisp for ${round.label}. Pause intentionally before answering behavioral or scope questions."
        }

        return CustomSlotEvaluation(
            proposedTimeLabel = timeText,
            roundLabel = round.label,
            score = score,
            quality = quality,
            horaRuler = hora,
            verdict = verdict,
            recommendation = recommendation,
            rahuKaalOverlap = rahuOverlap
        )
    }

    fun getDailyEnergyTimeline(dayOffset: Int): List<DailyEnergySegment> {
        val cal = calendarForOffset(dayOffset)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val rahu = rahuKaalByDayOfWeek[dow]?.second ?: (270 to 360)

        // Timeline spans 6:00 AM (0) to 9:00 PM (900)
        val segments = mutableListOf(
            DailyEnergySegment("6–9 AM", 0, 180, TimingQuality.MADHYAM, "Warm-up & planning"),
            DailyEnergySegment("9–11:30", 180, 330, TimingQuality.UTTAM, "Peak clarity"),
            DailyEnergySegment("11:30–1", 330, 420, TimingQuality.SHUBH, "Abhijit flow"),
            DailyEnergySegment("1–3:30", 420, 570, TimingQuality.SHUBH, "Steady replies"),
            DailyEnergySegment("3:30–6", 570, 720, TimingQuality.MADHYAM, "Follow-up band"),
            DailyEnergySegment("6–9 PM", 720, 900, TimingQuality.MADHYAM, "Draft & schedule")
        )

        // Overlay Rahu Kaal avoid segment clearly
        val clippedStart = rahu.first.coerceIn(0, 900)
        val clippedEnd = rahu.second.coerceIn(0, 900)
        val result = mutableListOf<DailyEnergySegment>()
        for (seg in segments) {
            if (seg.endMinutesFrom6Am <= clippedStart || seg.startMinutesFrom6Am >= clippedEnd) {
                result.add(seg)
            } else {
                if (seg.startMinutesFrom6Am < clippedStart) {
                    result.add(seg.copy(endMinutesFrom6Am = clippedStart))
                }
                if (result.none { it.quality == TimingQuality.AVOID }) {
                    result.add(
                        DailyEnergySegment(
                            label = "Rahu Kaal",
                            startMinutesFrom6Am = clippedStart,
                            endMinutesFrom6Am = clippedEnd,
                            quality = TimingQuality.AVOID,
                            shortNote = "Pause cold outreach"
                        )
                    )
                }
                if (seg.endMinutesFrom6Am > clippedEnd) {
                    result.add(seg.copy(startMinutesFrom6Am = clippedEnd))
                }
            }
        }
        return result.sortedBy { it.startMinutesFrom6Am }
    }

    fun getHrTimingWindows(profile: BirthProfileEntity, dayOffset: Int): List<HrTimingWindow> {
        val seed = seedForProfile(profile)
        val cal = calendarForOffset(dayOffset)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val dateLabel = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(cal.time)
        val rahuRange = rahuKaalByDayOfWeek[dow]?.second ?: (270 to 360)

        fun hitsRahu(startFrom6Am: Int, durMin: Int): Boolean {
            return startFrom6Am < rahuRange.second && (startFrom6Am + durMin) > rahuRange.first
        }

        val role = profile.targetRole.ifBlank { "the role" }

        val items = listOf(
            HrTemplate(
                key = "cold_am",
                timeRange = "09:30 – 10:45 AM",
                startMin6 = 210,
                dur = 75,
                type = OutreachType.COLD_EMAIL,
                baseScore = 92,
                ruler = "Mercury (Budha)",
                tone = "Crisp & Specific",
                rationale = "Top-of-inbox morning clarity when recruiters scan priority roles before midday meetings.",
                subject = "Quick intro: $role — shipping measurable impact"
            ),
            HrTemplate(
                key = "followup_am",
                timeRange = "11:15 AM – 12:15 PM",
                startMin6 = 315,
                dur = 60,
                type = OutreachType.FOLLOW_UP,
                baseScore = 88,
                ruler = "Jupiter (Guru)",
                tone = "Warm & Concise",
                rationale = "Encourages positive recall without sounding urgent or repetitive.",
                subject = "Checking in — $role conversation & next steps"
            ),
            HrTemplate(
                key = "linkedin_mid",
                timeRange = "01:15 – 02:15 PM",
                startMin6 = 435,
                dur = 60,
                type = OutreachType.LINKEDIN_NOTE,
                baseScore = 84,
                ruler = "Moon (Chandra)",
                tone = "Human & Brief",
                rationale = "Post-lunch browsing window favors short, approachable connection notes.",
                subject = "Loved your team's recent work — happy to connect"
            ),
            HrTemplate(
                key = "offer_pm",
                timeRange = "03:15 – 04:30 PM",
                startMin6 = 555,
                dur = 75,
                type = OutreachType.OFFER_REPLY,
                baseScore = 90,
                ruler = "Venus (Shukra)",
                tone = "Gracious & Clear",
                rationale = "Balanced afternoon harmony keeps written offer acknowledgments grounded and enthusiastic.",
                subject = "Thank you for the $role offer — excited to discuss details"
            ),
            HrTemplate(
                key = "counter_pm",
                timeRange = "04:45 – 05:30 PM",
                startMin6 = 645,
                dur = 45,
                type = OutreachType.SALARY_COUNTER,
                baseScore = 81,
                ruler = "Saturn (Shani)",
                tone = "Measured & Firm",
                rationale = "Disciplined end-of-day tone supports objective compensation alignment with HR partners.",
                subject = "Thoughts on total compensation for $role"
            )
        )

        return items.mapIndexed { idx, item ->
            val conflict = hitsRahu(item.startMin6, item.dur)
            val jitter = ((seed + dayOffset * 13 + idx * 5) % 7) - 3
            val score = (item.baseScore + jitter - if (conflict) 21 else 0).coerceIn(48, 96)
            val quality = if (conflict) TimingQuality.AVOID else scoreToQuality(score)

            HrTimingWindow(
                id = "hr_${dayOffset}_${item.key}",
                dateOffset = dayOffset,
                dateLabel = dateLabel,
                timeRange = item.timeRange,
                outreachType = item.type,
                score = score,
                quality = quality,
                planetRuler = item.ruler,
                recommendedTone = item.tone,
                rationale = item.rationale,
                subjectStarter = item.subject,
                cautionNote = if (conflict) {
                    "Crosses demo Rahu Kaal (${rahuKaalByDayOfWeek[dow]?.first}). Schedule-send outside this band if possible."
                } else null
            )
        }.sortedByDescending { it.score }
    }

    fun getCadenceTips(): List<CadenceTip> = listOf(
        CadenceTip(
            title = "Post-Interview Thank-You",
            detail = "Reference one specific problem discussed and keep the note under 120 words.",
            timingRule = "Within 4–6 hours"
        ),
        CadenceTip(
            title = "Recruiter Follow-Up",
            detail = "Restate enthusiasm and availability clearly during a morning Mercury or Jupiter window.",
            timingRule = "After 3–4 business days"
        ),
        CadenceTip(
            title = "Offer Counter Reply",
            detail = "Lead with appreciation for the role before sharing your benchmarked range calmly.",
            timingRule = "Avoid sending in Rahu Kaal"
        ),
        CadenceTip(
            title = "Cold Referral Note",
            detail = "Name the exact role ID and include one concise proof point so replying takes 15 seconds.",
            timingRule = "Tue–Thu, 9:30–11:00 AM"
        )
    )

    private fun scoreToQuality(score: Int): TimingQuality = when {
        score >= 88 -> TimingQuality.UTTAM
        score >= 78 -> TimingQuality.SHUBH
        score >= 64 -> TimingQuality.MADHYAM
        else -> TimingQuality.AVOID
    }

    private fun calendarForOffset(dayOffset: Int): Calendar {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
    }

    private data class SlotTemplate(
        val key: String,
        val timeRange: String,
        val startHour: Int,
        val startMin: Int,
        val duration: String,
        val round: InterviewRound,
        val baseScore: Int,
        val hora: String,
        val choghadiya: String,
        val headline: String,
        val rationale: String,
        val tip: String
    )

    private data class HrTemplate(
        val key: String,
        val timeRange: String,
        val startMin6: Int,
        val dur: Int,
        val type: OutreachType,
        val baseScore: Int,
        val ruler: String,
        val tone: String,
        val rationale: String,
        val subject: String
    )
}
