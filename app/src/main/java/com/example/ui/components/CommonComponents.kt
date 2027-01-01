package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChartHouse
import com.example.data.model.DailyEnergySegment
import com.example.data.model.DayChipItem
import com.example.data.model.TimingQuality
import com.example.ui.theme.JyotishTheme

@Composable
fun qualityForeground(quality: TimingQuality): Color {
    val ext = JyotishTheme.colors
    return when (quality) {
        TimingQuality.UTTAM -> ext.auspicious
        TimingQuality.SHUBH -> ext.goldAccent
        TimingQuality.MADHYAM -> ext.info
        TimingQuality.AVOID -> ext.caution
    }
}

@Composable
fun qualityBackground(quality: TimingQuality): Color {
    val ext = JyotishTheme.colors
    return when (quality) {
        TimingQuality.UTTAM -> ext.auspiciousContainer
        TimingQuality.SHUBH -> ext.goldSoftContainer
        TimingQuality.MADHYAM -> ext.infoContainer
        TimingQuality.AVOID -> ext.cautionContainer
    }
}

@Composable
fun DemoBadge(
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.demo_badge_short),
    onHero: Boolean = false
) {
    val bgColor = if (onHero) Color.White.copy(alpha = 0.14f) else JyotishTheme.colors.moderateContainer
    val fgColor = if (onHero) JyotishTheme.colors.heroGold else JyotishTheme.colors.moderate
    val borderColor = if (onHero) JyotishTheme.colors.heroGold.copy(alpha = 0.45f) else JyotishTheme.colors.moderate.copy(alpha = 0.35f)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(fgColor)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DemoDisclosureBanner(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    val ext = JyotishTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ext.moderateContainer.copy(alpha = if (ext.isDark) 0.55f else 0.72f),
        border = BorderStroke(1.dp, ext.moderate.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.cd_demo_info),
                tint = ext.moderate,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.moderate
                    )
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
fun JyotishSurfaceCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (highlighted) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)
    } else {
        JyotishTheme.colors.subtleOutline
    }
    val containerColor = if (highlighted) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surface
    }

    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(onClick = onClick)
                } else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = if (highlighted) 3.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ScoreBadge(
    score: Int,
    quality: TimingQuality,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val fg = qualityForeground(quality)
    val bg = qualityBackground(quality)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 4.dp else 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
            if (!compact) {
                Text(
                    text = quality.label.substringBefore(" ·"),
                    style = MaterialTheme.typography.labelSmall,
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CareerStrengthGauge(
    score: Int,
    label: String,
    caption: String,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "career_gauge"
    )
    val trackColor = Color.White.copy(alpha = 0.14f)
    val goldStart = JyotishTheme.colors.heroGold
    val goldEnd = JyotishTheme.colors.auspicious

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val strokePx = 8.dp.toPx()
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(goldStart, goldEnd, goldStart)),
                startAngle = 140f,
                sweepAngle = 260f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    lineHeight = 32.sp
                ),
                color = JyotishTheme.colors.heroTextPrimary
            )
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                color = JyotishTheme.colors.heroGold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.5.sp),
                color = JyotishTheme.colors.heroTextSecondary
            )
        }
    }
}

@Composable
fun UpcomingDaysStrip(
    days: List<DayChipItem>,
    selectedOffset: Int,
    onSelectOffset: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(days, key = { it.offsetDays }) { day ->
            val selected = day.offsetDays == selectedOffset
            val dotColor = qualityForeground(day.quality)
            val shape = RoundedCornerShape(16.dp)

            Surface(
                modifier = Modifier
                    .heightIn(min = 68.dp)
                    .width(58.dp)
                    .clip(shape)
                    .clickable { onSelectOffset(day.offsetDays) }
                    .testTag("day_chip_${day.offsetDays}"),
                shape = shape,
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        JyotishTheme.colors.subtleOutline
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = day.dayShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1
                    )
                    Text(
                        text = day.dateNumber,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyEnergyTimelineCanvas(
    segments: List<DailyEnergySegment>,
    modifier: Modifier = Modifier
) {
    val ext = JyotishTheme.colors
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium
    )
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val totalMinutes = 900f // 6 AM to 9 PM
            val barTop = 4.dp.toPx()
            val barHeight = size.height - 8.dp.toPx()
            val gap = 2.dp.toPx()

            // Base rounded track
            drawRoundRect(
                color = ext.subtleOutline.copy(alpha = 0.45f),
                topLeft = Offset(0f, barTop),
                size = Size(size.width, barHeight),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )

            segments.forEachIndexed { idx, seg ->
                val x0 = (seg.startMinutesFrom6Am / totalMinutes) * size.width
                val x1 = (seg.endMinutesFrom6Am / totalMinutes) * size.width
                val segWidth = (x1 - x0 - if (idx < segments.lastIndex) gap else 0f).coerceAtLeast(2f)
                val color = when (seg.quality) {
                    TimingQuality.UTTAM -> ext.auspicious
                    TimingQuality.SHUBH -> ext.goldAccent
                    TimingQuality.MADHYAM -> ext.info.copy(alpha = 0.52f)
                    TimingQuality.AVOID -> ext.caution
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x0, barTop),
                    size = Size(segWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("6 AM", "9 AM", "12 PM", "3 PM", "6 PM", "9 PM").forEach { tick ->
                Text(
                    text = tick,
                    style = labelStyle,
                    color = labelColor
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = ext.auspicious, text = stringResource(R.string.hr_legend_peak))
            LegendDot(color = ext.goldAccent, text = stringResource(R.string.hr_legend_good))
            LegendDot(color = ext.caution, text = stringResource(R.string.hr_legend_avoid))
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Geometric North-Indian Diamond Kundali Chart rendered cleanly on Canvas.
 * House 10 (Career / Karma) is subtly illuminated in burnished gold.
 */
@Composable
fun NorthIndianKundaliCanvas(
    houses: List<ChartHouse>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    val bgColor = MaterialTheme.colorScheme.surfaceContainerLow
    val tenthFill = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val signTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    val planetTextColor = MaterialTheme.colorScheme.onSurface
    val careerPlanetColor = MaterialTheme.colorScheme.primary

    val signStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 9.sp,
        fontWeight = FontWeight.Medium
    )
    val planetStyle = MaterialTheme.typography.labelMedium.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold
    )

    // Normalized center points for each of the 12 houses in a North-Indian square diamond chart
    val houseCenters = mapOf(
        1 to Offset(0.50f, 0.25f),
        2 to Offset(0.25f, 0.11f),
        3 to Offset(0.11f, 0.25f),
        4 to Offset(0.25f, 0.50f),
        5 to Offset(0.11f, 0.75f),
        6 to Offset(0.25f, 0.89f),
        7 to Offset(0.50f, 0.75f),
        8 to Offset(0.75f, 0.89f),
        9 to Offset(0.89f, 0.75f),
        10 to Offset(0.75f, 0.50f),
        11 to Offset(0.89f, 0.25f),
        12 to Offset(0.75f, 0.11f)
    )

    val signCenters = mapOf(
        1 to Offset(0.50f, 0.42f),
        2 to Offset(0.25f, 0.20f),
        3 to Offset(0.20f, 0.25f),
        4 to Offset(0.42f, 0.50f),
        5 to Offset(0.20f, 0.75f),
        6 to Offset(0.25f, 0.80f),
        7 to Offset(0.50f, 0.58f),
        8 to Offset(0.75f, 0.80f),
        9 to Offset(0.80f, 0.75f),
        10 to Offset(0.58f, 0.50f),
        11 to Offset(0.80f, 0.25f),
        12 to Offset(0.75f, 0.20f)
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
    ) {
        val w = size.width
        val h = size.height

        drawRect(color = bgColor)

        // Highlight 10th house (right inner diamond: (0.5,0.5), (0.75,0.25), (1.0,0.5), (0.75,0.75))
        val tenthPath = Path().apply {
            moveTo(0.50f * w, 0.50f * h)
            lineTo(0.75f * w, 0.25f * h)
            lineTo(1.00f * w, 0.50f * h)
            lineTo(0.75f * w, 0.75f * h)
            close()
        }
        drawPath(tenthPath, color = tenthFill)

        val strokeWidth = 1.4.dp.toPx()
        // Outer square
        drawRect(
            color = lineColor,
            topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
            size = Size(w - strokeWidth, h - strokeWidth),
            style = Stroke(width = strokeWidth * 1.2f)
        )
        // Diagonals
        drawLine(lineColor, Offset(0f, 0f), Offset(w, h), strokeWidth)
        drawLine(lineColor, Offset(w, 0f), Offset(0f, h), strokeWidth)
        // Inner diamond connecting midpoints
        val diamond = Path().apply {
            moveTo(w / 2f, 0f)
            lineTo(w, h / 2f)
            lineTo(w / 2f, h)
            lineTo(0f, h / 2f)
            close()
        }
        drawPath(diamond, color = lineColor, style = Stroke(width = strokeWidth))

        houses.forEach { house ->
            val signPos = signCenters[house.houseNumber]
            if (signPos != null) {
                val measured = textMeasurer.measure(
                    text = house.signNumber.toString(),
                    style = signStyle.copy(
                        color = if (house.isCareerHouse) careerPlanetColor else signTextColor
                    )
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = signPos.x * w - measured.size.width / 2f,
                        y = signPos.y * h - measured.size.height / 2f
                    )
                )
            }

            val centerPos = houseCenters[house.houseNumber]
            if (centerPos != null && (house.planets.isNotEmpty() || house.isCareerHouse)) {
                val label = buildString {
                    if (house.planets.isNotEmpty()) {
                        append(house.planets.joinToString(" "))
                    }
                    if (house.isCareerHouse) {
                        if (isNotEmpty()) append("\n")
                        append("10th·Karma")
                    }
                }
                val measured = textMeasurer.measure(
                    text = label,
                    style = planetStyle.copy(
                        color = if (house.isCareerHouse) careerPlanetColor else planetTextColor,
                        textAlign = TextAlign.Center
                    )
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(
                        x = centerPos.x * w - measured.size.width / 2f,
                        y = centerPos.y * h - measured.size.height / 2f
                    )
                )
            }
        }
    }
}
