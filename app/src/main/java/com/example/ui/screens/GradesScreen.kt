package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DataTransferHelper
import com.example.data.SchoolSettings
import com.example.data.Student
import com.example.data.StudentGrade
import com.example.data.TeacherProfile
import com.example.ui.components.GlossyCard
import com.example.ui.components.GradeDistributionBarChart
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint
import kotlinx.coroutines.launch

@Composable
fun GradesScreen(
    students: List<Student>,
    grades: List<StudentGrade>,
    teacher: TeacherProfile?,
    school: SchoolSettings?,
    onSaveGrade: (
        student: Student,
        subject: String,
        semester: String,
        h1: Double,
        h2: Double,
        h3: Double,
        taskScore: Double,
        pts: Double,
        pas: Double,
        teacherNote: String
    ) -> Unit,
    onImportGrades: (List<StudentGrade>) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val classes = remember(students) {
        listOf("Semua") + students.map { it.className }.distinct().sorted()
    }
    var selectedClass by remember { mutableStateOf("Semua") }
    var selectedSemester by remember(school?.activeSemester) { mutableStateOf(school?.activeSemester ?: "Ganjil") }
    var activeSubject by remember(teacher?.subject) { mutableStateOf(teacher?.subject?.ifBlank { "Matematika" } ?: "Matematika") }

    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var pendingCsv by remember { mutableStateOf("") }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null && pendingCsv.isNotEmpty()) {
            val content = pendingCsv
            scope.launch {
                val ok = writeTextToUri(context, uri, content)
                onShowMessage(if (ok) "Berkas CSV nilai tersimpan" else "Gagal menyimpan CSV nilai")
            }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = readTextFromUri(context, uri)
                if (text == null) {
                    onShowMessage("Gagal membaca berkas CSV nilai")
                } else {
                    val parsed = DataTransferHelper.parseGradesCsv(text, students, activeSubject, selectedSemester)
                    if (parsed.isEmpty()) {
                        onShowMessage("Tidak ditemukan data nilai valid pada CSV")
                    } else {
                        onImportGrades(parsed)
                    }
                }
            }
        }
    }

    val filteredStudents = remember(students, selectedClass) {
        if (selectedClass == "Semua") students else students.filter { it.className == selectedClass }
    }

    val gradeMap = remember(grades, selectedSemester, activeSubject) {
        val cleanSubj = activeSubject.trim()
        grades.filter {
            it.semester == selectedSemester &&
                (cleanSubj.isBlank() || it.subject.equals(cleanSubj, ignoreCase = true))
        }.associateBy { it.studentId }
    }

    val relevantGrades = remember(filteredStudents, gradeMap) {
        filteredStudents.mapNotNull { gradeMap[it.id] }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("grades_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Overview Chart
        item {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Assessment, contentDescription = null, tint = RoyalNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Penilaian Digital & E-Rapor",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "H1, H2, H3, Tugas, PTS, PAS/ASAS • $activeSubject",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    StatusBadge(
                        text = selectedSemester.uppercase(),
                        backgroundColor = GoldSoft,
                        contentColor = AcademicGold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                GradeDistributionBarChart(
                    avgH1 = if (relevantGrades.isEmpty()) 0.0 else relevantGrades.map { it.h1 }.average(),
                    avgH2 = if (relevantGrades.isEmpty()) 0.0 else relevantGrades.map { it.h2 }.average(),
                    avgH3 = if (relevantGrades.isEmpty()) 0.0 else relevantGrades.map { it.h3 }.average(),
                    avgPts = if (relevantGrades.isEmpty()) 0.0 else relevantGrades.map { it.pts }.average(),
                    avgPas = if (relevantGrades.isEmpty()) 0.0 else relevantGrades.map { it.pas }.average()
                )
            }
        }

        // Filter Bar
        item {
            GlossyCard {
                OutlinedTextField(
                    value = activeSubject,
                    onValueChange = { activeSubject = it },
                    label = { Text("Mata Pelajaran Penilaian") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Ganjil", "Genap").forEach { sem ->
                        FilterChip(
                            selected = selectedSemester == sem,
                            onClick = { selectedSemester = sem },
                            label = { Text("Semester $sem") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcademicGold,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            pendingCsv = DataTransferHelper.buildGradesTemplateCsv(filteredStudents, activeSubject, selectedSemester)
                            saveCsvLauncher.launch("template_nilai_siswa.csv")
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("grades_template_button")
                    ) {
                        Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Template", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("grades_import_button")
                    ) {
                        Icon(AppIcons.FileUpload, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Impor CSV", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            pendingCsv = DataTransferHelper.exportGradesCsv(relevantGrades.ifEmpty { grades })
                            saveCsvLauncher.launch("data_nilai_sman1_cilamaya.csv")
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(44.dp).testTag("grades_export_button")
                    ) {
                        Icon(AppIcons.CloudDownload, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }

        // Student Grade Cards
        items(filteredStudents.size, key = { index -> filteredStudents[index].id }) { index ->
            val student = filteredStudents[index]
            val grade = gradeMap[student.id]
            val predColor = when (grade?.predicate) {
                "A" -> EmeraldSoft to EmeraldPresent
                "B" -> SkyTint to RoyalNavy
                "C" -> GoldSoft to AcademicGold
                "D" -> CrimsonSoft to CrimsonAlfa
                else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
            }

            GlossyCard {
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
                            text = "Kelas ${student.className} • NIS ${student.nis}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBadge(
                            text = if (grade != null) "Rapor ${grade.finalScore} (${grade.predicate})" else "Belum Dinilai",
                            backgroundColor = predColor.first,
                            contentColor = predColor.second
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ScoreChip("H1", grade?.h1)
                    ScoreChip("H2", grade?.h2)
                    ScoreChip("H3", grade?.h3)
                    ScoreChip("TGS", grade?.taskScore)
                    ScoreChip("PTS", grade?.pts)
                    ScoreChip("PAS", grade?.pas)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { editingStudent = student },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("edit_grade_${student.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (grade == null) "Input Nilai Digital" else "Perbarui Nilai & Catatan Rapor")
                }
            }
        }
    }

    editingStudent?.let { student ->
        val existing = gradeMap[student.id]
        val dialogKey = "${student.id}_${activeSubject.trim()}_$selectedSemester"
        var h1Str by remember(dialogKey) { mutableStateOf(existing?.h1?.toInt()?.toString() ?: "85") }
        var h2Str by remember(dialogKey) { mutableStateOf(existing?.h2?.toInt()?.toString() ?: "85") }
        var h3Str by remember(dialogKey) { mutableStateOf(existing?.h3?.toInt()?.toString() ?: "85") }
        var taskStr by remember(dialogKey) { mutableStateOf(existing?.taskScore?.toInt()?.toString() ?: "88") }
        var ptsStr by remember(dialogKey) { mutableStateOf(existing?.pts?.toInt()?.toString() ?: "84") }
        var pasStr by remember(dialogKey) { mutableStateOf(existing?.pas?.toInt()?.toString() ?: "86") }
        var note by remember(dialogKey) { mutableStateOf(existing?.teacherNote ?: "") }

        val previewFinal = StudentGrade.computeFinalScore(
            h1Str.toDoubleOrNull() ?: 0.0,
            h2Str.toDoubleOrNull() ?: 0.0,
            h3Str.toDoubleOrNull() ?: 0.0,
            taskStr.toDoubleOrNull() ?: 0.0,
            ptsStr.toDoubleOrNull() ?: 0.0,
            pasStr.toDoubleOrNull() ?: 0.0
        )
        val previewPred = StudentGrade.computePredicate(previewFinal)

        AlertDialog(
            onDismissRequest = { editingStudent = null },
            title = { Text("Nilai: ${student.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = SkyTint,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Nilai Rapor Terpadu: $previewFinal • Predikat $previewPred",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavy,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScoreField("H1", h1Str, { h1Str = it }, Modifier.weight(1f))
                        ScoreField("H2", h2Str, { h2Str = it }, Modifier.weight(1f))
                        ScoreField("H3", h3Str, { h3Str = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScoreField("Tugas", taskStr, { taskStr = it }, Modifier.weight(1f))
                        ScoreField("PTS", ptsStr, { ptsStr = it }, Modifier.weight(1f))
                        ScoreField("PAS/ASAS", pasStr, { pasStr = it }, Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan Deskripsi Rapor") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveGrade(
                            student,
                            activeSubject.ifBlank { "Matematika" },
                            selectedSemester,
                            h1Str.toDoubleOrNull() ?: 0.0,
                            h2Str.toDoubleOrNull() ?: 0.0,
                            h3Str.toDoubleOrNull() ?: 0.0,
                            taskStr.toDoubleOrNull() ?: 0.0,
                            ptsStr.toDoubleOrNull() ?: 0.0,
                            pasStr.toDoubleOrNull() ?: 0.0,
                            note
                        )
                        editingStudent = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy)
                ) {
                    Text("Simpan Nilai")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingStudent = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ScoreChip(label: String, value: Double?) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value?.toInt()?.toString() ?: "-",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if ((value ?: 0.0) >= 80.0) EmeraldPresent else AzurePermit
            )
        }
    }
}

@Composable
private fun ScoreField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.length <= 3 && input.all { it.isDigit() }) onValueChange(input)
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier
    )
}
