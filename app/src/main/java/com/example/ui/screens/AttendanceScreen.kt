package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import com.example.ui.components.AppIcons
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.SchoolSettings
import com.example.data.Student
import com.example.ui.components.AttendanceDonutChart
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AmberSick
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint

@Composable
fun AttendanceScreen(
    students: List<Student>,
    attendances: List<AttendanceRecord>,
    school: SchoolSettings?,
    onMarkAttendance: (Student, String, String, AttendanceStatus) -> Unit,
    onMarkAllPresent: (List<Student>, String, String) -> Unit
) {
    val classes = remember(students) {
        listOf("Semua") + students.map { it.className }.distinct().sorted()
    }
    var selectedClass by remember { mutableStateOf("Semua") }
    var dateIso by remember { mutableStateOf("2026-12-15") }
    val activeSemester = school?.activeSemester ?: "Ganjil"
    val isValidDate = remember(dateIso) {
        Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateIso.trim())
    }

    val filteredStudents = remember(students, selectedClass) {
        if (selectedClass == "Semua") students else students.filter { it.className == selectedClass }
    }

    val recordByStudentId = remember(attendances, dateIso) {
        attendances.filter { it.dateIso == dateIso }.associateBy { it.studentId }
    }

    val currentDateRecords = remember(filteredStudents, recordByStudentId) {
        filteredStudents.mapNotNull { recordByStudentId[it.id] }
    }

    val hadirCount = currentDateRecords.count { it.status == AttendanceStatus.HADIR.name }
    val izinCount = currentDateRecords.count { it.status == AttendanceStatus.IZIN.name }
    val sakitCount = currentDateRecords.count { it.status == AttendanceStatus.SAKIT.name }
    val alfaCount = currentDateRecords.count { it.status == AttendanceStatus.ALFA.name }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("attendance_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Chart & Summary Header
        item {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.HowToReg, contentDescription = null, tint = EmeraldPresent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Absensi Harian Satu Klik",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Hadir • Izin • Sakit • Alfa ($activeSemester)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    StatusBadge(
                        text = "${currentDateRecords.size}/${filteredStudents.size}",
                        backgroundColor = SkyTint,
                        contentColor = RoyalNavy
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                AttendanceDonutChart(
                    hadir = hadirCount,
                    izin = izinCount,
                    sakit = sakitCount,
                    alfa = alfaCount
                )
            }
        }

        // Date Picker Input + Class Filter + Mark All Present
        item {
            GlossyCard {
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text("Tanggal Absensi (YYYY-MM-DD)") },
                    leadingIcon = { Icon(AppIcons.CalendarToday, contentDescription = null) },
                    isError = !isValidDate,
                    supportingText = if (!isValidDate) {
                        { Text("Gunakan format YYYY-MM-DD (contoh: 2026-12-15)") }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("attendance_date_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(classes) { cls ->
                        FilterChip(
                            selected = selectedClass == cls,
                            onClick = { selectedClass = cls },
                            label = { Text(cls) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalNavy,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (filteredStudents.isNotEmpty() && isValidDate) {
                            onMarkAllPresent(filteredStudents, dateIso.trim(), activeSemester)
                        }
                    },
                    enabled = filteredStudents.isNotEmpty() && isValidDate,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPresent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("mark_all_present_button")
                ) {
                    Icon(AppIcons.DoneAll, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tandai Semua Hadir (${filteredStudents.size} Siswa)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // One-click student rows
        items(filteredStudents.size, key = { index -> filteredStudents[index].id }) { index ->
            val student = filteredStudents[index]
            val currentRecord = recordByStudentId[student.id]
            val currentStatus = currentRecord?.status?.let { AttendanceStatus.fromRaw(it) }

            GlossyCard(modifier = Modifier.testTag("attendance_student_${student.id}")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = student.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "NIS ${student.nis} • Kelas ${student.className}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(
                        text = currentStatus?.label ?: "Belum Diabsen",
                        backgroundColor = when (currentStatus) {
                            AttendanceStatus.HADIR -> EmeraldPresent.copy(alpha = 0.14f)
                            AttendanceStatus.IZIN -> AzurePermit.copy(alpha = 0.14f)
                            AttendanceStatus.SAKIT -> AmberSick.copy(alpha = 0.16f)
                            AttendanceStatus.ALFA -> CrimsonAlfa.copy(alpha = 0.14f)
                            null -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = when (currentStatus) {
                            AttendanceStatus.HADIR -> EmeraldPresent
                            AttendanceStatus.IZIN -> AzurePermit
                            AttendanceStatus.SAKIT -> AcademicGold
                            AttendanceStatus.ALFA -> CrimsonAlfa
                            null -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        AttendanceStatus.HADIR to EmeraldPresent,
                        AttendanceStatus.IZIN to AzurePermit,
                        AttendanceStatus.SAKIT to AmberSick,
                        AttendanceStatus.ALFA to CrimsonAlfa
                    ).forEach { (status, accent) ->
                        val isSelected = currentStatus == status
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) accent else accent.copy(alpha = 0.08f))
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) accent else accent.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = isValidDate) {
                                    onMarkAttendance(student, dateIso.trim(), activeSemester, status)
                                }
                                .testTag("att_btn_${student.id}_${status.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${status.shortCode} • ${status.label}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else accent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
