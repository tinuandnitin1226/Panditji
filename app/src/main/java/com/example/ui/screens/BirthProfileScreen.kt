package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.ThemeMode
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoDisclosureBanner
import com.example.ui.components.JyotishSurfaceCard
import com.example.ui.components.NorthIndianKundaliCanvas
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JyotishTheme
import com.example.ui.viewmodel.CareerJyotishUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthProfileScreen(
    state: CareerJyotishUiState,
    onSaveProfile: (
        fullName: String,
        birthDateIso: String,
        birthTime24: String,
        birthCity: String,
        timezoneLabel: String,
        targetRole: String,
        experienceLevel: String
    ) -> Unit,
    onResetDemo: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onProfileSavedFeedback: () -> Unit,
    onProfileResetFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf(state.profile.fullName) }
    var birthDateIso by remember { mutableStateOf(state.profile.birthDateIso) }
    var birthTime24 by remember { mutableStateOf(state.profile.birthTime24) }
    var birthCity by remember { mutableStateOf(state.profile.birthCity) }
    var timezoneLabel by remember { mutableStateOf(state.profile.timezoneLabel) }
    var targetRole by remember { mutableStateOf(state.profile.targetRole) }
    var experienceLevel by remember { mutableStateOf(state.profile.experienceLevel) }

    var nameError by remember { mutableStateOf(false) }
    var cityError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.profile) {
        fullName = state.profile.fullName
        birthDateIso = state.profile.birthDateIso
        birthTime24 = state.profile.birthTime24
        birthCity = state.profile.birthCity
        timezoneLabel = state.profile.timezoneLabel
        targetRole = state.profile.targetRole
        experienceLevel = state.profile.experienceLevel
    }

    val timezoneOptions = remember {
        listOf("IST (UTC+5:30)", "EST (UTC-5)", "PST (UTC-8)", "GMT (UTC+0)", "SGT (UTC+8)")
    }
    val experienceOptions = remember {
        listOf("Early (0–2 yrs)", "Mid (2–5 yrs)", "Mid–Senior (5–8 yrs)", "Lead / Staff (8+ yrs)")
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_birth_chart_art)
    } else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.profile_title),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.profile_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DemoBadge(text = if (state.profile.isDemoDefault) "DEMO PROFILE" else "DEMO CHART")
                }

                // Header Summary Card with mandala artwork
                JyotishSurfaceCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_birth_chart_art,
                            contentDescription = stringResource(R.string.cd_birth_chart_art),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = state.profile.fullName.ifBlank { "Career Seeker" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.profile.targetRole.ifBlank { "Target role not set" },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.profile.birthDateIso} · ${state.profile.birthTime24} · ${state.profile.birthCity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                DemoDisclosureBanner(
                    message = stringResource(R.string.demo_profile_note)
                )

                // Demo North-Indian Rashi Chart Card
                JyotishSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.profile_chart_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.profile_chart_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DemoBadge()
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 360.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        NorthIndianKundaliCanvas(houses = state.chartSnapshot.houses)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Lg: Lagna · Su: Sun · Mo: Moon · Ma: Mars · Me: Mercury · Ju: Jupiter · Ve: Venus · Sa: Saturn · Ra/Ke: Nodes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Derived Demo Snapshot
                SectionHeader(title = stringResource(R.string.profile_section_derived))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DerivedStatTile(
                            label = "LAGNA (ASCENDANT)",
                            value = "${state.chartSnapshot.lagnaSign} (${state.chartSnapshot.lagnaSanskrit})",
                            modifier = Modifier.weight(1f)
                        )
                        DerivedStatTile(
                            label = "JANMA RASHI (MOON)",
                            value = "${state.chartSnapshot.moonSign} (${state.chartSnapshot.moonSanskrit})",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DerivedStatTile(
                            label = "NAKSHATRA & PADA",
                            value = "${state.chartSnapshot.nakshatra} · P${state.chartSnapshot.nakshatraPada}",
                            modifier = Modifier.weight(1f)
                        )
                        DerivedStatTile(
                            label = "10TH HOUSE LORD",
                            value = state.chartSnapshot.tenthHouseLord,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DerivedStatTile(
                            label = "CURRENT DEMO DASHA",
                            value = "${state.chartSnapshot.mahadasha.substringBefore(" (")} / ${state.chartSnapshot.antardasha.substringBefore(" (")}",
                            modifier = Modifier.weight(1f)
                        )
                        DerivedStatTile(
                            label = "FAVORABLE DIRECTION",
                            value = state.chartSnapshot.luckyDirection,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Editable Birth Details Form
                SectionHeader(title = stringResource(R.string.profile_section_edit))

                JyotishSurfaceCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                nameError = false
                            },
                            label = { Text(stringResource(R.string.profile_full_name)) },
                            isError = nameError,
                            supportingText = if (nameError) {
                                { Text(stringResource(R.string.profile_name_error)) }
                            } else null,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_full_name")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PickerDisplayField(
                                label = stringResource(R.string.profile_birth_date),
                                value = birthDateIso,
                                icon = Icons.Outlined.CalendarToday,
                                contentDescription = stringResource(R.string.cd_pick_date),
                                onClick = { showDatePicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("picker_birth_date")
                            )
                            PickerDisplayField(
                                label = stringResource(R.string.profile_birth_time),
                                value = birthTime24,
                                icon = Icons.Outlined.Schedule,
                                contentDescription = stringResource(R.string.cd_pick_time),
                                onClick = { showTimePicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("picker_birth_time")
                            )
                        }

                        OutlinedTextField(
                            value = birthCity,
                            onValueChange = {
                                birthCity = it
                                cityError = false
                            },
                            label = { Text(stringResource(R.string.profile_birth_city)) },
                            isError = cityError,
                            supportingText = if (cityError) {
                                { Text(stringResource(R.string.profile_city_error)) }
                            } else null,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_birth_city")
                        )

                        Text(
                            text = stringResource(R.string.profile_timezone),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(timezoneOptions) { tz ->
                                FilterChip(
                                    selected = timezoneLabel == tz,
                                    onClick = { timezoneLabel = tz },
                                    label = { Text(tz) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = targetRole,
                            onValueChange = { targetRole = it },
                            label = { Text(stringResource(R.string.profile_target_role)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_target_role")
                        )

                        Text(
                            text = stringResource(R.string.profile_experience),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(experienceOptions) { exp ->
                                FilterChip(
                                    selected = experienceLevel == exp,
                                    onClick = { experienceLevel = exp },
                                    label = { Text(exp) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                val invalidName = fullName.isBlank()
                                val invalidCity = birthCity.isBlank()
                                nameError = invalidName
                                cityError = invalidCity
                                if (!invalidName && !invalidCity) {
                                    onSaveProfile(
                                        fullName,
                                        birthDateIso,
                                        birthTime24,
                                        birthCity,
                                        timezoneLabel,
                                        targetRole,
                                        experienceLevel
                                    )
                                    onProfileSavedFeedback()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("save_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Save,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(stringResource(R.string.profile_save_btn))
                        }

                        OutlinedButton(
                            onClick = {
                                onResetDemo()
                                onProfileResetFeedback()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("reset_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(stringResource(R.string.profile_reset_btn))
                        }
                    }
                }

                // App Appearance Switcher
                JyotishSurfaceCard {
                    Text(
                        text = stringResource(R.string.profile_appearance),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = state.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = ThemeMode.entries.size
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("theme_${mode.name.lowercase()}")
                            ) {
                                Text(mode.label, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(birthDateIso) { parseIsoDateToUtcMillis(birthDateIso) }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        birthDateIso = fmt.format(millis)
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.btn_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val parts = birthTime24.split(":")
        val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8
        val initMin = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 42
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.profile_birth_time)) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    birthTime24 = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) {
                    Text(stringResource(R.string.btn_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }
}

@Composable
private fun DerivedStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, JyotishTheme.colors.subtleOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PickerDisplayField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = modifier
            .heightIn(min = 58.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

private fun parseIsoDateToUtcMillis(iso: String): Long {
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        fmt.parse(iso)?.time ?: Calendar.getInstance(TimeZone.getTimeZone("UTC")).timeInMillis
    } catch (_: Exception) {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).timeInMillis
    }
}
