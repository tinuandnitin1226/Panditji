package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CustomSlotEvaluation
import com.example.data.model.InterviewMuhurtaSlot
import com.example.data.model.InterviewRound
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoDisclosureBanner
import com.example.ui.components.JyotishSurfaceCard
import com.example.ui.components.ScoreBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.UpcomingDaysStrip
import com.example.ui.components.qualityBackground
import com.example.ui.components.qualityForeground
import com.example.ui.theme.JyotishTheme
import com.example.ui.viewmodel.CareerJyotishUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewMuhurtaScreen(
    state: CareerJyotishUiState,
    onSelectDay: (Int) -> Unit,
    onSelectRound: (InterviewRound) -> Unit,
    onToggleBookmark: (InterviewMuhurtaSlot) -> Unit,
    onEvaluateCustomSlot: (Int, Int, InterviewRound) -> Unit,
    onClearCustomSlot: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSlotSheet by remember { mutableStateOf(false) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filteredSlots = remember(state.interviewSlots, state.selectedRoundFilter) {
        if (state.selectedRoundFilter == InterviewRound.ALL) {
            state.interviewSlots
        } else {
            state.interviewSlots.filter { it.round == state.selectedRoundFilter }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("interview_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.interview_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.interview_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DemoBadge()
                }

                DemoDisclosureBanner(
                    message = stringResource(R.string.demo_muhurta_note)
                )

                // Interactive Day Selector Strip
                UpcomingDaysStrip(
                    days = state.upcomingDays,
                    selectedOffset = state.selectedDayOffset,
                    onSelectOffset = onSelectDay
                )

                // Round Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(InterviewRound.entries) { round ->
                        val selected = state.selectedRoundFilter == round
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectRound(round) },
                            label = {
                                Text(
                                    text = round.shortLabel,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("round_chip_${round.name.lowercase()}")
                        )
                    }
                }

                // Custom Slot Checker CTA Card
                JyotishSurfaceCard(
                    highlighted = true,
                    onClick = { showSlotSheet = true },
                    modifier = Modifier.testTag("check_custom_slot_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.interview_check_slot),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.interview_check_slot),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.interview_check_slot_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Check",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                SectionHeader(title = stringResource(R.string.interview_section_windows))
            }
        }

        items(filteredSlots, key = { it.id }) { slot ->
            val isBookmarked = state.savedIds.contains(slot.id)
            val isExpanded = expandedId == slot.id

            MuhurtaSlotCard(
                slot = slot,
                isBookmarked = isBookmarked,
                isExpanded = isExpanded,
                onToggleExpand = { expandedId = if (isExpanded) null else slot.id },
                onToggleBookmark = { onToggleBookmark(slot) },
                modifier = Modifier.widthIn(max = 840.dp)
            )
        }
    }

    if (showSlotSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                showSlotSheet = false
                onClearCustomSlot()
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CustomSlotCheckerContent(
                dateLabel = state.panchang.dateLabel,
                evaluation = state.customSlotEvaluation,
                onEvaluate = onEvaluateCustomSlot,
                onClose = {
                    showSlotSheet = false
                    onClearCustomSlot()
                }
            )
        }
    }
}

@Composable
private fun MuhurtaSlotCard(
    slot: InterviewMuhurtaSlot,
    isBookmarked: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = JyotishTheme.colors
    JyotishSurfaceCard(
        modifier = modifier.testTag("muhurta_card_${slot.id}"),
        onClick = onToggleExpand,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = qualityForeground(slot.quality),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = slot.timeRange,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MaterialTheme.typography.labelMedium.fontFamily
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ScoreBadge(score = slot.score, quality = slot.quality)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = slot.headline,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = slot.round.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "${slot.durationLabel} · ${slot.choghadiya}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_slot_${slot.id}")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) {
                        stringResource(R.string.interview_unsave_cd)
                    } else {
                        stringResource(R.string.interview_save_cd)
                    },
                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = slot.rationale,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (slot.cautionNote != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.cautionContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, ext.caution.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = ext.caution,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${stringResource(R.string.interview_caution_prefix)} ${slot.cautionNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Hora: ${slot.horaRuler}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.interview_prep_guidance),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = stringResource(R.string.cd_expand_details),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
            ) {
                Text(
                    text = slot.preparationTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomSlotCheckerContent(
    dateLabel: String,
    evaluation: CustomSlotEvaluation?,
    onEvaluate: (Int, Int, InterviewRound) -> Unit,
    onClose: () -> Unit
) {
    val timeState = rememberTimePickerState(initialHour = 10, initialMinute = 30, is24Hour = false)
    var selectedRound by remember { mutableStateOf(InterviewRound.TECHNICAL) }
    val rounds = remember { InterviewRound.entries.filter { it != InterviewRound.ALL } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.interview_check_slot),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DemoBadge()
        }

        Text(
            text = stringResource(R.string.interview_slot_round_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rounds) { round ->
                FilterChip(
                    selected = selectedRound == round,
                    onClick = { selectedRound = round },
                    label = { Text(round.shortLabel) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        TimePicker(state = timeState)

        if (evaluation != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = qualityBackground(evaluation.quality),
                border = BorderStroke(1.dp, qualityForeground(evaluation.quality).copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${evaluation.proposedTimeLabel} · ${evaluation.roundLabel}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ScoreBadge(score = evaluation.score, quality = evaluation.quality, compact = true)
                    }
                    Text(
                        text = evaluation.verdict,
                        style = MaterialTheme.typography.labelLarge,
                        color = qualityForeground(evaluation.quality)
                    )
                    Text(
                        text = evaluation.recommendation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.interview_slot_close))
            }
            Button(
                onClick = {
                    onEvaluate(timeState.hour, timeState.minute, selectedRound)
                },
                modifier = Modifier
                    .weight(1.4f)
                    .heightIn(min = 48.dp)
                    .testTag("evaluate_slot_button")
            ) {
                Text(stringResource(R.string.interview_slot_evaluate))
            }
        }
    }
}
