package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SavedTimingEntity
import com.example.data.model.TimingQuality
import com.example.ui.components.CareerStrengthGauge
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoDisclosureBanner
import com.example.ui.components.JyotishSurfaceCard
import com.example.ui.components.ScoreBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JyotishTheme
import com.example.ui.viewmodel.CareerJyotishUiState

@Composable
fun HomeScreen(
    state: CareerJyotishUiState,
    onNavigateInterview: () -> Unit,
    onNavigateHr: () -> Unit,
    onNavigateProfile: () -> Unit,
    onRemoveSaved: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val firstName = state.profile.fullName.trim().substringBefore(" ").ifBlank { "Seeker" }
    val ext = JyotishTheme.colors

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Banner with Celestial Artwork
                HeroDashboardCard(
                    firstName = firstName,
                    targetRole = state.profile.targetRole.ifBlank { "Career Seeker" },
                    mahadashaLabel = "${state.chartSnapshot.mahadasha.substringBefore(" (")} · ${state.chartSnapshot.antardasha.substringBefore(" (")}",
                    careerIndex = state.chartSnapshot.careerStrengthIndex,
                    summary = state.chartSnapshot.careerStrengthSummary,
                    onProfileClick = onNavigateProfile
                )

                // Clear Demo Data Banner
                DemoDisclosureBanner(
                    title = stringResource(R.string.demo_banner_title),
                    message = stringResource(R.string.demo_banner_body)
                )

                // Today's Quick Highlights
                SectionHeader(title = stringResource(R.string.home_section_today))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HighlightMetricTile(
                        label = stringResource(R.string.home_shubh_window),
                        value = state.panchang.shubhWindow.substringBefore(" –") + "\n" + state.panchang.shubhWindow.substringAfter("– "),
                        accent = ext.auspicious,
                        container = ext.auspiciousContainer,
                        icon = Icons.Outlined.WbSunny,
                        modifier = Modifier.weight(1f)
                    )
                    HighlightMetricTile(
                        label = stringResource(R.string.home_avoid_window),
                        value = state.panchang.rahuKaal.substringBefore(" –") + "\n" + state.panchang.rahuKaal.substringAfter("– "),
                        accent = ext.caution,
                        container = ext.cautionContainer,
                        icon = Icons.Outlined.AccessTime,
                        modifier = Modifier.weight(1f)
                    )
                    HighlightMetricTile(
                        label = stringResource(R.string.home_ruling_planet),
                        value = state.panchang.rulingPlanet + "\n" + state.panchang.rulingPlanetSanskrit.substringAfter("· "),
                        accent = ext.goldAccent,
                        container = ext.goldSoftContainer,
                        icon = Icons.Outlined.AutoAwesome,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Navigation Planner Cards
                SectionHeader(title = stringResource(R.string.home_section_explore))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlannerShortcutCard(
                        title = stringResource(R.string.home_card_interview_title),
                        description = stringResource(R.string.home_card_interview_desc),
                        icon = Icons.Outlined.EventAvailable,
                        accent = ext.auspicious,
                        tag = "shortcut_interview",
                        onClick = onNavigateInterview
                    )
                    PlannerShortcutCard(
                        title = stringResource(R.string.home_card_hr_title),
                        description = stringResource(R.string.home_card_hr_desc),
                        icon = Icons.Outlined.Email,
                        accent = ext.info,
                        tag = "shortcut_hr",
                        onClick = onNavigateHr
                    )
                    PlannerShortcutCard(
                        title = stringResource(R.string.home_card_profile_title),
                        description = stringResource(R.string.home_card_profile_desc),
                        icon = Icons.Outlined.PersonOutline,
                        accent = ext.goldAccent,
                        tag = "shortcut_profile",
                        onClick = onNavigateProfile
                    )
                }

                // Career Panchang Snapshot Card
                SectionHeader(title = stringResource(R.string.home_section_panchang))

                JyotishSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.panchang.dateLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = state.panchang.vara,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DemoBadge()
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    PanchangRow("Tithi", state.panchang.tithi, "Nakshatra", state.panchang.nakshatra)
                    Spacer(modifier = Modifier.height(10.dp))
                    PanchangRow("Yoga", state.panchang.yoga, "Karana", state.panchang.karana)
                    Spacer(modifier = Modifier.height(10.dp))
                    PanchangRow("Abhijit", state.panchang.abhijitMuhurta, "Yamaganda", state.panchang.yamaganda)
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = state.panchang.careerNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Saved Shortlist
                SectionHeader(
                    title = stringResource(R.string.home_section_saved),
                    actionLabel = stringResource(R.string.home_open_planner),
                    onActionClick = onNavigateInterview
                )
            }
        }

        if (state.savedTimings.isEmpty()) {
            item {
                JyotishSurfaceCard(
                    modifier = Modifier.widthIn(max = 840.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_saved_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.savedTimings, key = { it.slotId }) { saved ->
                SavedTimingCard(
                    item = saved,
                    onOpen = {
                        if (saved.category == "HR") onNavigateHr() else onNavigateInterview()
                    },
                    onRemove = { onRemoveSaved(saved.slotId) },
                    modifier = Modifier.widthIn(max = 840.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroDashboardCard(
    firstName: String,
    targetRole: String,
    mahadashaLabel: String,
    careerIndex: Int,
    summary: String,
    onProfileClick: () -> Unit
) {
    val ext = JyotishTheme.colors
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_celestial_banner)
    } else null

    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onProfileClick)
            .testTag("home_hero_card")
    ) {
        AsyncImage(
            model = R.drawable.img_celestial_banner,
            contentDescription = stringResource(R.string.cd_celestial_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ext.heroScrimStart, ext.heroScrimStart.copy(alpha = 0.80f), ext.heroScrimEnd)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DemoBadge(onHero = true)
                Text(
                    text = mahadashaLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.heroGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${stringResource(R.string.home_greeting_prefix)} $firstName",
                        style = MaterialTheme.typography.displayMedium,
                        color = ext.heroTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = targetRole,
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.heroGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.heroTextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                CareerStrengthGauge(
                    score = careerIndex,
                    label = stringResource(R.string.home_career_index_label),
                    caption = stringResource(R.string.home_index_demo_caption),
                    size = 108.dp
                )
            }
        }
    }
}

@Composable
private fun HighlightMetricTile(
    label: String,
    value: String,
    accent: Color,
    container: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, JyotishTheme.colors.subtleOutline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(container),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PlannerShortcutCard(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    JyotishSurfaceCard(
        modifier = Modifier.testTag(tag),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PanchangRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = leftLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = leftValue,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rightLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = rightValue,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SavedTimingCard(
    item: SavedTimingEntity,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quality = TimingQuality.entries.firstOrNull { it.name == item.qualityName } ?: TimingQuality.SHUBH
    JyotishSurfaceCard(
        modifier = modifier,
        onClick = onOpen,
        contentPadding = PaddingValues(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${item.dateLabel} · ${item.timeRange}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ScoreBadge(score = item.score, quality = quality, compact = true)
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("remove_saved_${item.slotId}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_remove_saved),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
