package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import com.example.ui.components.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceStatus
import com.example.data.DataTransferHelper
import com.example.data.EskulRecord
import com.example.data.Extracurricular
import com.example.data.SchoolSettings
import com.example.data.Student
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import kotlinx.coroutines.launch
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AmberSick
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint

@Composable
fun EskulScreen(
    extracurriculars: List<Extracurricular>,
    eskulRecords: List<EskulRecord>,
    students: List<Student>,
    school: SchoolSettings?,
    onAddExtracurricular: (Extracurricular) -> Unit,
    onSaveEskulRecord: (
        eskul: Extracurricular,
        student: Student,
        dateIso: String,
        semester: String,
        attendanceStatus: AttendanceStatus,
        predicate: String,
        note: String
    ) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedEskulId by remember(extracurriculars) {
        mutableStateOf(extracurriculars.firstOrNull()?.id ?: "")
    }
    val selectedEskul = extracurriculars.firstOrNull { it.id == selectedEskulId } ?: extracurriculars.firstOrNull()
    var dateIso by remember { mutableStateOf("2026-12-15") }
    val isValidDate = remember(dateIso) { Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateIso.trim()) }
    val activeSemester = school?.activeSemester ?: "Ganjil"
    var showAddEskulDialog by remember { mutableStateOf(false) }
    var gradingStudent by remember { mutableStateOf<Student?>(null) }

    val exportEskulLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            val csv = DataTransferHelper.exportEskulCsv(eskulRecords)
            scope.launch {
                val ok = writeTextToUri(context, uri, csv)
                onShowMessage(if (ok) "Nilai eskul diekspor ke CSV" else "Gagal mengekspor nilai eskul")
            }
        }
    }

    val recordMap = remember(eskulRecords, selectedEskul, dateIso) {
        if (selectedEskul == null) emptyMap()
        else {
            val matching = eskulRecords.filter { it.eskulId == selectedEskul.id }
            matching.groupBy { it.studentId }.mapValues { (_, list) ->
                list.firstOrNull { it.dateIso == dateIso.trim() } ?: list.first()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("eskul_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(AppIcons.EmojiEvents, contentDescription = null, tint = AcademicGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Pembina & Penilaian Ekstrakurikuler",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Absensi dan predikat pembinaan eskul terintegrasi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = { showAddEskulDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                        modifier = Modifier.testTag("add_eskul_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Eskul")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(extracurriculars) { eskul ->
                        FilterChip(
                            selected = selectedEskul?.id == eskul.id,
                            onClick = { selectedEskulId = eskul.id },
                            label = { Text(eskul.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalNavy,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { exportEskulLauncher.launch("nilai_eskul_sman1_cilamaya.csv") },
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("export_eskul_screen_button")
                ) {
                    Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export Nilai & Absensi Eskul (CSV)")
                }
            }
        }

        // Selected Eskul Pembina Details
        selectedEskul?.let { eskul ->
            item {
                GlossyCard {
                    Text(eskul.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalNavy)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Groups, contentDescription = null, tint = AcademicGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pembina: ${eskul.coachName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Schedule, contentDescription = null, tint = AzurePermit, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${eskul.scheduleDay}, ${eskul.scheduleTime}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldPresent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(eskul.location, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = dateIso,
                        onValueChange = { dateIso = it },
                        label = { Text("Tanggal Kegiatan Eskul (YYYY-MM-DD)") },
                        isError = !isValidDate,
                        supportingText = if (!isValidDate) {
                            { Text("Gunakan format YYYY-MM-DD (contoh: 2026-12-15)") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Student Eskul Attendance & Predicate List
            items(students.size, key = { index -> students[index].id }) { index ->
                val student = students[index]
                val rec = recordMap[student.id]
                val attStatus = rec?.attendanceStatus?.let { AttendanceStatus.fromRaw(it) }

                GlossyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Kelas ${student.className}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusBadge(
                            text = rec?.predicate ?: "Belum Dinilai",
                            backgroundColor = if (rec != null) EmeraldSoft else GoldSoft,
                            contentColor = if (rec != null) EmeraldPresent else AcademicGold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // One-click Eskul Attendance pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            AttendanceStatus.HADIR to EmeraldPresent,
                            AttendanceStatus.IZIN to AzurePermit,
                            AttendanceStatus.SAKIT to AmberSick,
                            AttendanceStatus.ALFA to CrimsonAlfa
                        ).forEach { (status, accent) ->
                            val isSelected = attStatus == status
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) accent else accent.copy(alpha = 0.08f))
                                    .border(1.dp, if (isSelected) accent else accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .clickable(enabled = isValidDate) {
                                        onSaveEskulRecord(
                                            eskul,
                                            student,
                                            dateIso.trim(),
                                            activeSemester,
                                            status,
                                            rec?.predicate ?: "Baik (B)",
                                            rec?.note ?: ""
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = status.shortCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else accent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { gradingStudent = student },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Atur Predikat & Catatan Pembina")
                    }
                }
            }
        }
    }

    if (showAddEskulDialog) {
        var name by remember { mutableStateOf("") }
        var coach by remember { mutableStateOf("") }
        var day by remember { mutableStateOf("Sabtu") }
        var time by remember { mutableStateOf("08:00 - 10:00") }
        var location by remember { mutableStateOf("Lapangan SMAN 1 Cilamaya") }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddEskulDialog = false },
            title = { Text("Tambah Ekstrakurikuler") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it; dialogError = null }, label = { Text("Nama Ekstrakurikuler") }, singleLine = true)
                    OutlinedTextField(value = coach, onValueChange = { coach = it; dialogError = null }, label = { Text("Nama Pembina Eskul") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = day, onValueChange = { day = it; dialogError = null }, label = { Text("Hari") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = time, onValueChange = { time = it; dialogError = null }, label = { Text("Jam") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = location, onValueChange = { location = it; dialogError = null }, label = { Text("Lokasi Latihan") }, singleLine = true)
                    dialogError?.let { err ->
                        Text(err, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanName = name.trim()
                    if (cleanName.length < 2) {
                        dialogError = "Nama ekstrakurikuler minimal 2 karakter"
                        return@Button
                    }
                    onAddExtracurricular(
                        Extracurricular(
                            name = cleanName,
                            coachName = coach.trim().ifBlank { "Pembina SMAN 1 Cilamaya" },
                            scheduleDay = day.trim().ifBlank { "Sabtu" },
                            scheduleTime = time.trim().ifBlank { "08:00 - 10:00" },
                            location = location.trim().ifBlank { "Lapangan Utama" }
                        )
                    )
                    showAddEskulDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showAddEskulDialog = false }) { Text("Batal") }
            }
        )
    }

    val eskulTarget = selectedEskul
    val studentTarget = gradingStudent
    if (eskulTarget != null && studentTarget != null) {
        val existing = recordMap[studentTarget.id]
        val dialogKey = "${studentTarget.id}_${eskulTarget.id}_${dateIso.trim()}"
        val predicates = listOf("Sangat Baik (A)", "Baik (B)", "Cukup (C)", "Kurang (D)")
        var chosenPredicate by remember(dialogKey) { mutableStateOf(existing?.predicate ?: "Baik (B)") }
        var chosenStatus by remember(dialogKey) {
            mutableStateOf(existing?.attendanceStatus?.let { AttendanceStatus.fromRaw(it) } ?: AttendanceStatus.HADIR)
        }
        var note by remember(dialogKey) { mutableStateOf(existing?.note ?: "") }

        AlertDialog(
            onDismissRequest = { gradingStudent = null },
            title = { Text("Penilaian Eskul: ${studentTarget.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ekstrakurikuler: ${eskulTarget.name}", style = MaterialTheme.typography.labelMedium, color = RoyalNavy)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AttendanceStatus.entries.toList()) { st ->
                            FilterChip(
                                selected = chosenStatus == st,
                                onClick = { chosenStatus = st },
                                label = { Text(st.label) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(predicates) { pred ->
                            FilterChip(
                                selected = chosenPredicate == pred,
                                onClick = { chosenPredicate = pred },
                                label = { Text(pred) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan Keaktifan & Prestasi") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val safeDate = if (isValidDate) dateIso.trim() else "2026-12-15"
                    onSaveEskulRecord(
                        eskulTarget,
                        studentTarget,
                        safeDate,
                        activeSemester,
                        chosenStatus,
                        chosenPredicate,
                        note
                    )
                    gradingStudent = null
                }) { Text("Simpan Penilaian") }
            },
            dismissButton = {
                TextButton(onClick = { gradingStudent = null }) { Text("Batal") }
            }
        )
    }
}
