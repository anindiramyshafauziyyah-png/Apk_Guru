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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import com.example.ui.components.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AcademicEvent
import com.example.data.TeachingSchedule
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint

@Composable
fun ScheduleCalendarScreen(
    schedules: List<TeachingSchedule>,
    events: List<AcademicEvent>,
    onSaveSchedule: (TeachingSchedule) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onAddEvent: (AcademicEvent) -> Unit,
    onDeleteEvent: (String) -> Unit
) {
    val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    var selectedDay by remember { mutableStateOf("Senin") }
    var selectedDayNumber by remember { mutableStateOf(15) }
    var showAddScheduleDialog by remember { mutableStateOf(false) }
    var showAddEventDialog by remember { mutableStateOf(false) }

    val daySchedules = remember(schedules, selectedDay) {
        schedules.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startTime }
    }

    val selectedDateIso = remember(selectedDayNumber) {
        String.format(java.util.Locale.US, "2026-12-%02d", selectedDayNumber)
    }

    val eventDays = remember(events) {
        events.mapNotNull { it.dateIso.takeLast(2).toIntOrNull() }.toSet()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("schedule_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Integrated Monthly Academic Calendar Widget
        item {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.CalendarMonth, contentDescription = null, tint = RoyalNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Kalender Akademik • Desember 2026",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tanggal terpilih: $selectedDateIso",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showAddEventDialog = true },
                        modifier = Modifier.testTag("add_event_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Agenda", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Compact Calendar Grid (1..31 December 2026, Dec 1 = Tuesday)
                val dayHeaders = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    dayHeaders.forEach { hdr ->
                        Text(
                            text = hdr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                // 35 cells: offset 1 (Mon empty, Tue=1)
                val cells = listOf<Int?>(null) + (1..31).toList() + listOf(null, null, null)
                cells.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        week.forEach { dayNum ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            dayNum == selectedDayNumber -> RoyalNavy
                                            dayNum != null && dayNum in eventDays -> GoldSoft
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable(enabled = dayNum != null) {
                                        if (dayNum != null) selectedDayNumber = dayNum
                                    }
                                    .let { mod ->
                                        if (dayNum != null) mod.testTag("calendar_day_$dayNum") else mod
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (dayNum != null) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (dayNum == selectedDayNumber || dayNum in eventDays) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                dayNum == selectedDayNumber -> Color.White
                                                dayNum in eventDays -> AcademicGold
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        if (dayNum in eventDays) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (dayNum == selectedDayNumber) Color.White else AcademicGold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Weekly Timetable Header + Day Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal Pelajaran Mingguan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showAddScheduleDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                    modifier = Modifier.testTag("add_schedule_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah Jam")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(days) { day ->
                    FilterChip(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        label = { Text(day) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalNavy,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Schedule list for selected day
        if (daySchedules.isEmpty()) {
            item {
                GlossyCard {
                    Text(
                        text = "Tidak ada jam mengajar pada hari $selectedDay.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(daySchedules.size, key = { index -> daySchedules[index].id }) { index ->
                val item = daySchedules[index]
                GlossyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcons.Schedule, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${item.startTime} - ${item.endTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AcademicGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(
                                    text = item.className,
                                    backgroundColor = SkyTint,
                                    contentColor = RoyalNavy
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.subject,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (item.topic.isNotBlank()) {
                                Text(
                                    text = "Materi: ${item.topic}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcons.Room, contentDescription = null, tint = AzurePermit, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Ruang ${item.room}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AzurePermit
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteSchedule(item.id) }) {
                            Icon(AppIcons.DeleteOutline, contentDescription = "Hapus jadwal", tint = CrimsonAlfa)
                        }
                    }
                }
            }
        }

        // Academic Events List
        item {
            Text(
                text = "Agenda Kalender Akademik",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(events.size, key = { index -> events[index].id }) { index ->
            val evt = events[index]
            val (bg, fg) = when (evt.category) {
                "UJIAN" -> CrimsonSoft to CrimsonAlfa
                "LIBUR" -> EmeraldSoft to EmeraldPresent
                "ESKUL" -> SkyTint to RoyalNavy
                else -> AmberSoft to AcademicGold
            }
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(text = evt.category, backgroundColor = bg, contentColor = fg)
                            Text(
                                text = evt.dateIso,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = evt.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (evt.notes.isNotBlank()) {
                            Text(
                                text = evt.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { onDeleteEvent(evt.id) }) {
                        Icon(AppIcons.DeleteOutline, contentDescription = "Hapus agenda", tint = CrimsonAlfa)
                    }
                }
            }
        }
    }

    if (showAddScheduleDialog) {
        var subject by remember { mutableStateOf("Matematika") }
        var className by remember { mutableStateOf("X-1") }
        var startTime by remember { mutableStateOf("07:15") }
        var endTime by remember { mutableStateOf("08:45") }
        var room by remember { mutableStateOf("R.101") }
        var topic by remember { mutableStateOf("") }
        var scheduleError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddScheduleDialog = false },
            title = { Text("Tambah Jadwal ($selectedDay)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it; scheduleError = null }, label = { Text("Mata Pelajaran") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = className, onValueChange = { className = it; scheduleError = null }, label = { Text("Kelas") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = room, onValueChange = { room = it; scheduleError = null }, label = { Text("Ruang") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = startTime, onValueChange = { startTime = it; scheduleError = null }, label = { Text("Mulai") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = endTime, onValueChange = { endTime = it; scheduleError = null }, label = { Text("Selesai") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Pokok Bahasan") }, singleLine = true)
                    scheduleError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        subject.trim().isBlank() -> scheduleError = "Mata pelajaran wajib diisi"
                        className.trim().isBlank() -> scheduleError = "Kelas wajib diisi"
                        startTime.trim().length !in 4..10 || endTime.trim().length !in 4..10 ->
                            scheduleError = "Format jam tidak valid (contoh: 07:15)"
                        else -> {
                            onSaveSchedule(
                                TeachingSchedule(
                                    dayOfWeek = selectedDay,
                                    startTime = startTime.trim(),
                                    endTime = endTime.trim(),
                                    subject = subject.trim(),
                                    className = className.trim(),
                                    room = room.trim().ifBlank { "R.101" },
                                    topic = topic.trim()
                                )
                            )
                            showAddScheduleDialog = false
                        }
                    }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddScheduleDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showAddEventDialog) {
        var title by remember(selectedDateIso) { mutableStateOf("") }
        var dateIso by remember(selectedDateIso) { mutableStateOf(selectedDateIso) }
        var category by remember(selectedDateIso) { mutableStateOf("KEGIATAN") }
        var notes by remember(selectedDateIso) { mutableStateOf("") }
        var eventError by remember(selectedDateIso) { mutableStateOf<String?>(null) }
        val categories = listOf("UJIAN", "LIBUR", "RAPAT", "ESKUL", "KEGIATAN")

        AlertDialog(
            onDismissRequest = { showAddEventDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Event, contentDescription = null, tint = RoyalNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Agenda Akademik")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it; eventError = null }, label = { Text("Judul Agenda") }, singleLine = true)
                    OutlinedTextField(value = dateIso, onValueChange = { dateIso = it; eventError = null }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Keterangan") })
                    eventError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        title.trim().length < 2 -> eventError = "Judul agenda minimal 2 karakter"
                        dateIso.trim().length !in 8..12 -> eventError = "Tanggal harus format YYYY-MM-DD"
                        else -> {
                            onAddEvent(AcademicEvent(title = title.trim(), dateIso = dateIso.trim(), category = category, notes = notes.trim()))
                            showAddEventDialog = false
                        }
                    }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEventDialog = false }) { Text("Batal") }
            }
        )
    }
}
