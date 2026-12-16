package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import com.example.ui.components.AppIcons
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AcademicEvent
import com.example.data.AttendanceRecord
import com.example.data.DataTransferHelper
import com.example.data.EskulRecord
import com.example.data.Extracurricular
import com.example.data.LearningModule
import com.example.data.ParsedBackupData
import com.example.data.SchoolClass
import com.example.data.SchoolSettings
import com.example.data.StaffMember
import com.example.data.Student
import com.example.data.StudentGrade
import com.example.data.TeacherProfile
import com.example.data.TeachingSchedule
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun DataTransferScreen(
    school: SchoolSettings?,
    teacher: TeacherProfile?,
    classes: List<SchoolClass>,
    students: List<Student>,
    staff: List<StaffMember>,
    schedules: List<TeachingSchedule>,
    events: List<AcademicEvent>,
    attendances: List<AttendanceRecord>,
    grades: List<StudentGrade>,
    modules: List<LearningModule>,
    extracurriculars: List<Extracurricular>,
    eskulRecords: List<EskulRecord>,
    onImportStudents: (List<Student>) -> Unit,
    onImportGrades: (List<StudentGrade>) -> Unit,
    onImportFullBackup: (ParsedBackupData) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingWritePayload by remember { mutableStateOf("") }

    val activeSubject = teacher?.subject?.ifBlank { "Matematika" } ?: "Matematika"
    val activeSemester = school?.activeSemester ?: "Ganjil"

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null && pendingWritePayload.isNotEmpty()) {
            val content = pendingWritePayload
            scope.launch {
                val ok = writeTextToUri(context, uri, content)
                onShowMessage(if (ok) "Berkas CSV berhasil disimpan" else "Gagal menyimpan berkas CSV")
            }
        }
    }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null && pendingWritePayload.isNotEmpty()) {
            val content = pendingWritePayload
            scope.launch {
                val ok = writeTextToUri(context, uri, content)
                onShowMessage(if (ok) "Cadangan data JSON berhasil disimpan" else "Gagal menyimpan cadangan JSON")
            }
        }
    }

    val importStudentsCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = readTextFromUri(context, uri)
                if (text == null) {
                    onShowMessage("Gagal membaca berkas CSV siswa")
                } else {
                    val parsed = DataTransferHelper.parseStudentsCsv(text)
                    if (parsed.isEmpty()) {
                        onShowMessage("Tidak ada baris siswa valid di berkas CSV")
                    } else {
                        onImportStudents(parsed)
                    }
                }
            }
        }
    }

    val importGradesCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = readTextFromUri(context, uri)
                if (text == null) {
                    onShowMessage("Gagal membaca berkas CSV nilai")
                } else {
                    val parsed = DataTransferHelper.parseGradesCsv(text, students, activeSubject, activeSemester)
                    if (parsed.isEmpty()) {
                        onShowMessage("Tidak ada baris nilai valid di berkas CSV")
                    } else {
                        onImportGrades(parsed)
                    }
                }
            }
        }
    }

    val importBackupJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = readTextFromUri(context, uri)
                if (text == null) {
                    onShowMessage("Gagal membaca berkas cadangan JSON")
                } else {
                    DataTransferHelper.parseFullBackupJson(text)
                        .onSuccess { parsed -> onImportFullBackup(parsed) }
                        .onFailure { onShowMessage("Format JSON cadangan tidak valid") }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("data_transfer_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section 1: Full JSON Backup & Restore
        item {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(AppIcons.CloudSync, contentDescription = null, tint = RoyalNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Cadangan & Pemulihan Lengkap (JSON)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ekspor & impor seluruh data sekolah, kelas, siswa, guru, jadwal, nilai & eskul",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    StatusBadge("JSON", SkyTint, RoyalNavy)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            pendingWritePayload = DataTransferHelper.buildFullBackupJson(
                                school = school,
                                classes = classes,
                                students = students,
                                staff = staff,
                                schedules = schedules,
                                events = events,
                                grades = grades,
                                modules = modules,
                                extracurriculars = extracurriculars
                            )
                            saveJsonLauncher.launch("backup_admin_guru_sman1_cilamaya.json")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_full_json_button")
                    ) {
                        Icon(AppIcons.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export JSON")
                    }
                    OutlinedButton(
                        onClick = {
                            importBackupJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_full_json_button")
                    ) {
                        Icon(AppIcons.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                }
            }
        }

        // Section 2: Student CSV Import / Export / Template
        item {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(AppIcons.TableChart, contentDescription = null, tint = EmeraldPresent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Data Siswa (${students.size} Siswa)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Format CSV kompatibel Excel / Google Sheets",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    StatusBadge("CSV", EmeraldSoft, EmeraldPresent)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            pendingWritePayload = DataTransferHelper.buildStudentTemplateCsv()
                            saveCsvLauncher.launch("template_data_siswa.csv")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("download_student_template_button")
                    ) {
                        Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Template", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            importStudentsCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_students_csv_button")
                    ) {
                        Icon(AppIcons.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Impor", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            pendingWritePayload = DataTransferHelper.exportStudentsCsv(students)
                            saveCsvLauncher.launch("data_siswa_sman1_cilamaya.csv")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPresent),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_students_csv_button")
                    ) {
                        Icon(AppIcons.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Section 3: Grades CSV Import / Export / Template
        item {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(AppIcons.TableChart, contentDescription = null, tint = AcademicGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Data Nilai (${grades.size} Nilai)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Template H1, H2, H3, Tugas, PTS, PAS/ASAS otomatis sesuai daftar siswa",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    StatusBadge("CSV", GoldSoft, AcademicGold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            pendingWritePayload = DataTransferHelper.buildGradesTemplateCsv(students, activeSubject, activeSemester)
                            saveCsvLauncher.launch("template_nilai_siswa.csv")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("download_grades_template_button")
                    ) {
                        Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Template", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            importGradesCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_grades_csv_button")
                    ) {
                        Icon(AppIcons.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Impor", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            pendingWritePayload = DataTransferHelper.exportGradesCsv(grades)
                            saveCsvLauncher.launch("data_nilai_sman1_cilamaya.csv")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AcademicGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_grades_csv_button")
                    ) {
                        Icon(AppIcons.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Section 4: Attendance & Eskul CSV Export
        item {
            GlossyCard {
                Text(
                    text = "Ekspor Rekap Kehadiran & Nilai Eskul",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Unduh arsip absensi harian (${attendances.size}) dan nilai eskul (${eskulRecords.size}) dalam CSV",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            pendingWritePayload = DataTransferHelper.exportAttendanceCsv(attendances)
                            saveCsvLauncher.launch("rekap_absensi_siswa.csv")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_attendance_csv_button")
                    ) {
                        Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Absensi")
                    }
                    Button(
                        onClick = {
                            pendingWritePayload = DataTransferHelper.exportEskulCsv(eskulRecords)
                            saveCsvLauncher.launch("rekap_nilai_eskul.csv")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AzurePermit),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_eskul_csv_button")
                    ) {
                        Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Eskul")
                    }
                }
            }
        }
    }
}

suspend fun writeTextToUri(context: Context, uri: Uri, content: String): Boolean = withContext(Dispatchers.IO) {
    try {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.flush()
        } != null
    } catch (_: Exception) {
        false
    }
}

suspend fun readTextFromUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        }
    } catch (_: Exception) {
        null
    }
}
