package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import com.example.ui.components.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LearningModule
import com.example.data.QuizQuestion
import com.example.data.TeacherProfile
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint

@Composable
fun LearningScreen(
    initialTab: String = "SEMUA",
    modules: List<LearningModule>,
    quizQuestions: List<QuizQuestion>,
    teacher: TeacherProfile?,
    onAddModule: (LearningModule) -> Unit,
    onRecordSubmission: (LearningModule) -> Unit,
    onAddQuizQuestion: (QuizQuestion) -> Unit,
    onOpenSchedule: () -> Unit = {}
) {
    val tabs = listOf("SEMUA", "PERANGKAT", "MATERI", "TUGAS", "KUIS")
    var selectedTab by remember { mutableStateOf(if (initialTab in tabs) initialTab else "SEMUA") }
    LaunchedEffect(initialTab) {
        if (initialTab in tabs) selectedTab = initialTab
    }
    var showCreateModuleDialog by remember { mutableStateOf(false) }
    var activeQuizModule by remember { mutableStateOf<LearningModule?>(null) }
    var addingQuestionForModule by remember { mutableStateOf<LearningModule?>(null) }

    val filteredModules = remember(modules, selectedTab) {
        if (selectedTab == "SEMUA") modules else modules.filter { it.moduleType == selectedTab }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("learning_screen"),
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pembelajaran Online SMAN 1 Cilamaya",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kelola materi ajar, pengiriman tugas siswa, dan kuis interaktif",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showCreateModuleDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                        modifier = Modifier.testTag("add_module_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Modul")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs) { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            label = { Text(if (tab == "PERANGKAT") "Perangkat RPP" else tab) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalNavy,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenSchedule,
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("learning_open_schedule_button")
                ) {
                    Icon(AppIcons.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Buka Jadwal Ngajar & Kalender Akademik")
                }
            }
        }

        items(filteredModules.size, key = { index -> filteredModules[index].id }) { index ->
            val mod = filteredModules[index]
            val questionsForMod = quizQuestions.filter { it.moduleId == mod.id }
            val (badgeBg, badgeFg, icon) = when (mod.moduleType) {
                "MATERI" -> Triple(SkyTint, RoyalNavy, AppIcons.MenuBook)
                "TUGAS" -> Triple(GoldSoft, AcademicGold, AppIcons.Assignment)
                "PERANGKAT" -> Triple(Color(0xFFEDE9FE), Color(0xFF6D28D9), AppIcons.Description)
                else -> Triple(EmeraldSoft, EmeraldPresent, AppIcons.Quiz)
            }

            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(icon, contentDescription = null, tint = badgeFg)
                        StatusBadge(text = mod.moduleType, backgroundColor = badgeBg, contentColor = badgeFg)
                        StatusBadge(text = mod.className, backgroundColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)
                    }
                    if (mod.dueDateIso.isNotBlank()) {
                        Text(
                            text = "Batas: ${mod.dueDateIso}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = mod.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = mod.subject,
                    style = MaterialTheme.typography.labelMedium,
                    color = AzurePermit
                )
                if (mod.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = mod.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Submission / Participation Progress
                val total = mod.totalStudents.coerceAtLeast(1L)
                val progress = (mod.submissionCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (mod.moduleType == "MATERI") "Siswa Membaca" else "Pengumpulan / Partisipasi",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "${mod.submissionCount} / ${mod.totalStudents} siswa",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = badgeFg
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onRecordSubmission(mod) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Catat Kirim +1", style = MaterialTheme.typography.labelMedium)
                    }

                    if (mod.moduleType == "KUIS") {
                        Button(
                            onClick = { activeQuizModule = mod },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPresent),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("run_quiz_${mod.id}")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Kuis (${questionsForMod.size})")
                        }
                    }
                }

                if (mod.moduleType == "KUIS") {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { addingQuestionForModule = mod },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah Soal Kuis")
                    }
                }
            }
        }
    }

    if (showCreateModuleDialog) {
        var title by remember { mutableStateOf("") }
        var className by remember { mutableStateOf("X-1") }
        var subject by remember { mutableStateOf(teacher?.subject ?: "Matematika") }
        var moduleType by remember { mutableStateOf(if (selectedTab in listOf("PERANGKAT", "MATERI", "TUGAS", "KUIS")) selectedTab else "TUGAS") }
        var description by remember { mutableStateOf("") }
        var dueDateIso by remember { mutableStateOf("2026-12-20") }
        var moduleError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreateModuleDialog = false },
            title = { Text("Buat Modul Pembelajaran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("PERANGKAT", "MATERI", "TUGAS", "KUIS")) { type ->
                            FilterChip(
                                selected = moduleType == type,
                                onClick = { moduleType = type },
                                label = { Text(type) }
                            )
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it; moduleError = null }, label = { Text("Judul Materi / Tugas / Kuis") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = className, onValueChange = { className = it; moduleError = null }, label = { Text("Kelas") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = dueDateIso, onValueChange = { dueDateIso = it }, label = { Text("Batas Tgl") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it; moduleError = null }, label = { Text("Mata Pelajaran") }, singleLine = true)
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Instruksi / Deskripsi") }, maxLines = 3)
                    moduleError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        title.trim().length < 2 -> moduleError = "Judul modul minimal 2 karakter"
                        className.trim().isBlank() -> moduleError = "Kelas wajib diisi"
                        subject.trim().isBlank() -> moduleError = "Mata pelajaran wajib diisi"
                        else -> {
                            onAddModule(
                                LearningModule(
                                    title = title.trim(),
                                    className = className.trim(),
                                    subject = subject.trim(),
                                    moduleType = moduleType,
                                    description = description.trim(),
                                    dueDateIso = dueDateIso.trim(),
                                    submissionCount = 0L,
                                    totalStudents = 32L,
                                    published = true
                                )
                            )
                            showCreateModuleDialog = false
                        }
                    }
                }) {
                    Text("Publikasikan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateModuleDialog = false }) { Text("Batal") }
            }
        )
    }

    addingQuestionForModule?.let { mod ->
        var qText by remember(mod.id) { mutableStateOf("") }
        var optA by remember(mod.id) { mutableStateOf("") }
        var optB by remember(mod.id) { mutableStateOf("") }
        var optC by remember(mod.id) { mutableStateOf("") }
        var optD by remember(mod.id) { mutableStateOf("") }
        var correctIdx by remember(mod.id) { mutableIntStateOf(0) }
        var questionError by remember(mod.id) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { addingQuestionForModule = null },
            title = { Text("Tambah Soal: ${mod.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = qText, onValueChange = { qText = it; questionError = null }, label = { Text("Pertanyaan") }, maxLines = 2)
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Opsi A") }, singleLine = true)
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Opsi B") }, singleLine = true)
                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Opsi C") }, singleLine = true)
                    OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Opsi D") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Kunci:", style = MaterialTheme.typography.labelSmall)
                        listOf("A", "B", "C", "D").forEachIndexed { i, lbl ->
                            FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text(lbl) })
                        }
                    }
                    questionError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (qText.trim().length < 2) {
                        questionError = "Teks pertanyaan minimal 2 karakter"
                        return@Button
                    }
                    onAddQuizQuestion(
                        QuizQuestion(
                            moduleId = mod.id,
                            questionText = qText.trim(),
                            optionA = optA.trim().ifBlank { "Pilihan A" },
                            optionB = optB.trim().ifBlank { "Pilihan B" },
                            optionC = optC.trim().ifBlank { "Pilihan C" },
                            optionD = optD.trim().ifBlank { "Pilihan D" },
                            correctIndex = correctIdx.toLong()
                        )
                    )
                    addingQuestionForModule = null
                }) { Text("Simpan Soal") }
            },
            dismissButton = {
                TextButton(onClick = { addingQuestionForModule = null }) { Text("Batal") }
            }
        )
    }

    activeQuizModule?.let { mod ->
        val questions = quizQuestions.filter { it.moduleId == mod.id }
        val selectedAnswers = remember(mod.id) { mutableStateMapOf<String, Int>() }
        var submitted by remember(mod.id) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { activeQuizModule = null },
            title = { Text("Kuis Interaktif: ${mod.title}") },
            text = {
                if (questions.isEmpty()) {
                    Text("Belum ada soal pada kuis ini. Gunakan tombol 'Tambah Soal Kuis' terlebih dahulu.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(questions.size) { qIdx ->
                            val q = questions[qIdx]
                            val chosen = selectedAnswers[q.id]
                            Column {
                                Text(
                                    text = "${qIdx + 1}. ${q.questionText}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                listOf(q.optionA, q.optionB, q.optionC, q.optionD).forEachIndexed { oIdx, opt ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !submitted) {
                                                selectedAnswers[q.id] = oIdx
                                            }
                                            .padding(vertical = 2.dp)
                                    ) {
                                        RadioButton(
                                            selected = chosen == oIdx,
                                            onClick = { if (!submitted) selectedAnswers[q.id] = oIdx }
                                        )
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (submitted && oIdx.toLong() == q.correctIndex) EmeraldPresent
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (submitted) {
                            item {
                                val correct = questions.count { selectedAnswers[it.id]?.toLong() == it.correctIndex }
                                val score = (correct * 100) / questions.size
                                Surface(color = EmeraldSoft, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Skor Kuis Interaktif: $score / 100 ($correct dari ${questions.size} benar)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPresent,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (questions.isNotEmpty() && !submitted) {
                    Button(onClick = { submitted = true }) { Text("Selesai & Hitung Nilai") }
                } else {
                    Button(onClick = { activeQuizModule = null }) { Text("Tutup") }
                }
            },
            dismissButton = {
                if (submitted && questions.isNotEmpty()) {
                    TextButton(onClick = {
                        selectedAnswers.clear()
                        submitted = false
                    }) { Text("Ulangi Kuis") }
                } else if (!submitted && questions.isNotEmpty()) {
                    TextButton(onClick = { activeQuizModule = null }) { Text("Batal") }
                }
            }
        )
    }
}
