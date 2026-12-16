package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import com.example.ui.components.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.DataTransferHelper
import com.example.data.EskulRecord
import com.example.data.SchoolLogoImage
import com.example.data.SchoolSettings
import com.example.data.Student
import com.example.data.StudentGrade
import com.example.data.TeacherProfile
import com.example.ui.components.GlossyCard
import com.example.ui.theme.RoyalNavy
import java.io.FileOutputStream

@Composable
fun ReportsScreen(
    school: SchoolSettings?,
    teacher: TeacherProfile? = null,
    students: List<Student>,
    attendances: List<AttendanceRecord>,
    grades: List<StudentGrade>,
    eskulRecords: List<EskulRecord>,
    onUpdateSchoolSettings: (SchoolSettings) -> Unit
) {
    val context = LocalContext.current
    val reportTabs = listOf(
        "Kehadiran / Bulan",
        "Laporan Semester",
        "Nilai H1-H3, PTS, PAS",
        "Absen & Predikat Eskul"
    )
    var selectedReportTab by remember { mutableIntStateOf(0) }
    var selectedMonth by remember { mutableStateOf("2026-12") }
    var selectedClass by remember { mutableStateOf("Semua") }
    var showEditKopDialog by remember { mutableStateOf(false) }

    val classes = remember(students) {
        listOf("Semua") + students.map { it.className }.distinct().sorted()
    }
    val filteredStudents = remember(students, selectedClass) {
        if (selectedClass == "Semua") students else students.filter { it.className == selectedClass }
    }

    val rawSchool = school ?: SchoolSettings()
    val resolvedTeacherName = rawSchool.subjectTeacherName.ifBlank {
        teacher?.fullName?.ifBlank { "Dra. Siti Aminah, M.Pd." } ?: "Dra. Siti Aminah, M.Pd."
    }
    val resolvedTeacherNip = rawSchool.subjectTeacherNip.ifBlank {
        teacher?.nip?.takeIf { it.isNotBlank() }?.let { "NIP. $it" } ?: "NIP. 19850615 201001 2 004"
    }
    val resolvedTeacherSig = rawSchool.subjectTeacherSignatureText.ifBlank { resolvedTeacherName }
    val resolvedTeacherTitle = rawSchool.subjectTeacherTitle.ifBlank {
        if (!teacher?.subject.isNullOrBlank()) "Guru ${teacher.subject}" else "Guru Mata Pelajaran"
    }

    val currentSchool = rawSchool.copy(
        subjectTeacherTitle = resolvedTeacherTitle,
        subjectTeacherName = resolvedTeacherName,
        subjectTeacherNip = resolvedTeacherNip,
        subjectTeacherSignatureText = resolvedTeacherSig
    )

    val reportTitle = when (selectedReportTab) {
        0 -> "LAPORAN KEHADIRAN SISWA BULAN $selectedMonth"
        1 -> "LAPORAN REKAPITULASI SISWA SEMESTER ${currentSchool.activeSemester.uppercase()}"
        2 -> "LAPORAN NILAI H1, H2, H3, PTS & PAS/ASAS"
        else -> "LAPORAN ABSENSI & PREDIKAT EKSTRAKURIKULER"
    }

    val reportLines: List<List<String>> = remember(
        selectedReportTab, filteredStudents, attendances, grades, eskulRecords, selectedMonth, currentSchool
    ) {
        when (selectedReportTab) {
            0 -> {
                filteredStudents.map { st ->
                    val recs = attendances.filter { it.studentId == st.id && it.monthKey == selectedMonth }
                    val h = recs.count { it.status == AttendanceStatus.HADIR.name }
                    val i = recs.count { it.status == AttendanceStatus.IZIN.name }
                    val s = recs.count { it.status == AttendanceStatus.SAKIT.name }
                    val a = recs.count { it.status == AttendanceStatus.ALFA.name }
                    val pct = if (recs.isEmpty()) "0%" else "${(h * 100) / recs.size}%"
                    listOf(st.fullName, st.className, "H:$h", "I:$i", "S:$s", "A:$a", pct)
                }
            }
            1 -> {
                filteredStudents.map { st ->
                    val semAtt = attendances.filter { it.studentId == st.id && it.semester == currentSchool.activeSemester }
                    val h = semAtt.count { it.status == AttendanceStatus.HADIR.name }
                    val attPct = if (semAtt.isEmpty()) "-" else "${(h * 100) / semAtt.size}%"
                    val grd = grades.firstOrNull { it.studentId == st.id && it.semester == currentSchool.activeSemester }
                    val esk = eskulRecords.firstOrNull { it.studentId == st.id && it.semester == currentSchool.activeSemester }
                    listOf(
                        st.fullName,
                        st.className,
                        "Hadir $attPct",
                        "Rapor ${grd?.finalScore ?: "-"} (${grd?.predicate ?: "-"})",
                        esk?.predicate ?: "-"
                    )
                }
            }
            2 -> {
                filteredStudents.map { st ->
                    val grd = grades.firstOrNull { it.studentId == st.id && it.semester == currentSchool.activeSemester }
                    listOf(
                        st.fullName,
                        st.className,
                        "H1:${grd?.h1?.toInt() ?: "-"}",
                        "H2:${grd?.h2?.toInt() ?: "-"}",
                        "H3:${grd?.h3?.toInt() ?: "-"}",
                        "PTS:${grd?.pts?.toInt() ?: "-"}",
                        "PAS:${grd?.pas?.toInt() ?: "-"}",
                        "${grd?.finalScore ?: "-"} (${grd?.predicate ?: "-"})"
                    )
                }
            }
            else -> {
                eskulRecords.map { rec ->
                    listOf(rec.studentName, rec.className, rec.eskulName, rec.attendanceStatus, rec.predicate)
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("reports_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        item(key = "controls") {
            GlossyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.PictureAsPdf, contentDescription = null, tint = RoyalNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Pusat Laporan Resmi Sekolah",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "TTD Kiri Kepala Sekolah & Kanan Guru Mapel (dapat diedit)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(reportTabs.indices.toList()) { idx ->
                        FilterChip(
                            selected = selectedReportTab == idx,
                            onClick = { selectedReportTab = idx },
                            label = { Text(reportTabs[idx]) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalNavy,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("report_tab_$idx")
                        )
                    }
                }

                if (selectedReportTab == 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = selectedMonth,
                        onValueChange = { selectedMonth = it },
                        label = { Text("Bulan Laporan (YYYY-MM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(classes) { cls ->
                        FilterChip(
                            selected = selectedClass == cls,
                            onClick = { selectedClass = cls },
                            label = { Text(cls) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditKopDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("edit_kop_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Kop & TTD", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            printOfficialReportPdf(
                                context = context,
                                school = currentSchool,
                                reportTitle = reportTitle,
                                rows = reportLines
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("print_pdf_button")
                    ) {
                        Icon(AppIcons.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cetak / PDF", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Authentic Official Document Preview (Virtualized White Paper with Kop Surat & Dual Signatures)
        item(key = "paper_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .border(
                        width = 1.dp,
                        color = Color(0xFFCBD5E1),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 10.dp)
            ) {
                // KOP SEKOLAH
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SchoolLogoImage(
                        customLogoBase64 = currentSchool.customLogoBase64,
                        contentDescription = "Logo Kop ${currentSchool.schoolName}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentSchool.kopLine1,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = currentSchool.kopLine2,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textAlign = TextAlign.Center
                        )
                        if (currentSchool.kopLine3.isNotBlank()) {
                            Text(
                                text = currentSchool.kopLine3,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = currentSchool.schoolName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavy,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "NPSN: ${currentSchool.npsn} • ${currentSchool.address}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = Color.Black)
                Spacer(modifier = Modifier.height(2.dp))
                HorizontalDivider(thickness = 0.8.dp, color = Color.Black)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = reportTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Tahun Ajaran ${currentSchool.academicYear} • Semester ${currentSchool.activeSemester}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                if (reportLines.isEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Belum ada data untuk filter laporan ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }

        if (reportLines.isNotEmpty()) {
            items(reportLines.size, key = { idx -> "rep_${selectedReportTab}_$idx" }) { idx ->
                val rowCols = reportLines[idx]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (idx % 2 == 0) Color(0xFFF8FAFC) else Color.White)
                        .padding(horizontal = 20.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "${idx + 1}. ${rowCols.firstOrNull() ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = rowCols.drop(1).joinToString("  |  "),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF334155)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE2E8F0))
                }
            }
        }

        item(key = "paper_footer") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    .border(
                        width = 1.dp,
                        color = Color(0xFFCBD5E1),
                        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                    )
                    .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 18.dp)
            ) {
                // DUAL SIGNATURE BLOCK: LEFT = KEPALA SEKOLAH, RIGHT = GURU MAPEL
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // KIRI: Kepala Sekolah
                    Column(
                        modifier = Modifier.weight(1f).testTag("signature_left_principal"),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Mengetahui,",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black
                        )
                        Text(
                            text = "Kepala ${currentSchool.schoolName},",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = currentSchool.principalSignatureText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic
                            ),
                            color = RoyalNavy
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentSchool.principalName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = currentSchool.principalNip,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF334155)
                        )
                    }

                    // KANAN: Guru Mata Pelajaran
                    Column(
                        modifier = Modifier.weight(1f).testTag("signature_right_teacher"),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "${currentSchool.signatureCity}, 15 Desember 2026",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black
                        )
                        Text(
                            text = "${currentSchool.subjectTeacherTitle},",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = currentSchool.subjectTeacherSignatureText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic
                            ),
                            color = RoyalNavy
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentSchool.subjectTeacherName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = currentSchool.subjectTeacherNip,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF334155)
                        )
                    }
                }
            }
        }
    }

    if (showEditKopDialog) {
        var kop1 by remember(currentSchool) { mutableStateOf(currentSchool.kopLine1) }
        var kop2 by remember(currentSchool) { mutableStateOf(currentSchool.kopLine2) }
        var kop3 by remember(currentSchool) { mutableStateOf(currentSchool.kopLine3) }
        var schoolName by remember(currentSchool) { mutableStateOf(currentSchool.schoolName) }
        var npsn by remember(currentSchool) { mutableStateOf(currentSchool.npsn) }
        var address by remember(currentSchool) { mutableStateOf(currentSchool.address) }
        var principalName by remember(currentSchool) { mutableStateOf(currentSchool.principalName) }
        var principalNip by remember(currentSchool) { mutableStateOf(currentSchool.principalNip) }
        var signatureText by remember(currentSchool) { mutableStateOf(currentSchool.principalSignatureText) }
        var subjTeacherTitle by remember(currentSchool) { mutableStateOf(currentSchool.subjectTeacherTitle) }
        var subjTeacherName by remember(currentSchool) { mutableStateOf(currentSchool.subjectTeacherName) }
        var subjTeacherNip by remember(currentSchool) { mutableStateOf(currentSchool.subjectTeacherNip) }
        var subjTeacherSig by remember(currentSchool) { mutableStateOf(currentSchool.subjectTeacherSignatureText) }
        var signatureCity by remember(currentSchool) { mutableStateOf(currentSchool.signatureCity) }
        var academicYear by remember(currentSchool) { mutableStateOf(currentSchool.academicYear) }
        var semester by remember(currentSchool) { mutableStateOf(currentSchool.activeSemester) }
        var kopError by remember(currentSchool) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showEditKopDialog = false },
            title = { Text("Edit Kop Sekolah & TTD Ganda") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Kop Surat Sekolah", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = RoyalNavy)
                    OutlinedTextField(value = kop1, onValueChange = { kop1 = it }, label = { Text("Kop Baris 1") }, singleLine = true)
                    OutlinedTextField(value = kop2, onValueChange = { kop2 = it }, label = { Text("Kop Baris 2") }, singleLine = true)
                    OutlinedTextField(value = kop3, onValueChange = { kop3 = it }, label = { Text("Kop Baris 3") }, singleLine = true)
                    OutlinedTextField(value = schoolName, onValueChange = { schoolName = it; kopError = null }, label = { Text("Nama Sekolah") }, singleLine = true)
                    OutlinedTextField(value = npsn, onValueChange = { npsn = it }, label = { Text("NPSN") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it; kopError = null }, label = { Text("Alamat Sekolah") }, maxLines = 2)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("TTD Kiri: Kepala Sekolah", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = RoyalNavy)
                    OutlinedTextField(value = principalName, onValueChange = { principalName = it; kopError = null }, label = { Text("Nama Kepala Sekolah") }, singleLine = true)
                    OutlinedTextField(value = principalNip, onValueChange = { principalNip = it }, label = { Text("NIP Kepala Sekolah") }, singleLine = true)
                    OutlinedTextField(value = signatureText, onValueChange = { signatureText = it }, label = { Text("Teks TTD Kepala Sekolah") }, singleLine = true)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("TTD Kanan: Guru Mata Pelajaran", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = RoyalNavy)
                    OutlinedTextField(value = subjTeacherTitle, onValueChange = { subjTeacherTitle = it }, label = { Text("Jabatan (misal: Guru Matematika)") }, singleLine = true)
                    OutlinedTextField(value = subjTeacherName, onValueChange = { subjTeacherName = it; kopError = null }, label = { Text("Nama Guru Mapel") }, singleLine = true)
                    OutlinedTextField(value = subjTeacherNip, onValueChange = { subjTeacherNip = it }, label = { Text("NIP Guru Mapel") }, singleLine = true)
                    OutlinedTextField(value = subjTeacherSig, onValueChange = { subjTeacherSig = it }, label = { Text("Teks TTD Guru Mapel") }, singleLine = true)

                    OutlinedTextField(value = signatureCity, onValueChange = { signatureCity = it; kopError = null }, label = { Text("Kota Tanda Tangan") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = academicYear, onValueChange = { academicYear = it; kopError = null }, label = { Text("Tahun Ajaran") }, singleLine = true, modifier = Modifier.weight(1f))
                        FilterChip(
                            selected = semester == "Ganjil",
                            onClick = { semester = if (semester == "Ganjil") "Genap" else "Ganjil" },
                            label = { Text("Sem: $semester") }
                        )
                    }
                    kopError?.let { err ->
                        Text(err, color = Color(0xFFDC2626), style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        schoolName.trim().length < 2 -> kopError = "Nama sekolah minimal 2 karakter"
                        principalName.trim().length < 2 -> kopError = "Nama kepala sekolah minimal 2 karakter"
                        address.trim().length < 2 -> kopError = "Alamat sekolah minimal 2 karakter"
                        signatureCity.trim().length < 2 -> kopError = "Kota tanda tangan minimal 2 karakter"
                        academicYear.trim().length < 4 -> kopError = "Tahun ajaran tidak valid"
                        else -> {
                            onUpdateSchoolSettings(
                                currentSchool.copy(
                                    kopLine1 = kop1.trim().ifBlank { "PEMERINTAH DAERAH PROVINSI JAWA BARAT" },
                                    kopLine2 = kop2.trim().ifBlank { "DINAS PENDIDIKAN" },
                                    kopLine3 = kop3.trim(),
                                    schoolName = schoolName.trim(),
                                    npsn = npsn.trim().ifBlank { "20217787" },
                                    address = address.trim(),
                                    principalName = principalName.trim(),
                                    principalNip = principalNip.trim().ifBlank { "-" },
                                    principalSignatureText = signatureText.trim().ifBlank { principalName.trim() },
                                    subjectTeacherTitle = subjTeacherTitle.trim().ifBlank { "Guru Mata Pelajaran" },
                                    subjectTeacherName = subjTeacherName.trim(),
                                    subjectTeacherNip = subjTeacherNip.trim(),
                                    subjectTeacherSignatureText = subjTeacherSig.trim().ifBlank { subjTeacherName.trim() },
                                    signatureCity = signatureCity.trim(),
                                    academicYear = academicYear.trim(),
                                    activeSemester = semester
                                )
                            )
                            showEditKopDialog = false
                        }
                    }
                }) { Text("Simpan Kop & TTD") }
            },
            dismissButton = {
                TextButton(onClick = { showEditKopDialog = false }) { Text("Batal") }
            }
        )
    }
}

private fun printOfficialReportPdf(
    context: Context,
    school: SchoolSettings,
    reportTitle: String,
    rows: List<List<String>>
) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val jobName = "Laporan_${school.schoolName.replace(" ", "_")}"

    val rowsPerPage = 24
    val pageChunks = if (rows.isEmpty()) listOf(emptyList()) else rows.chunked(rowsPerPage)

    printManager.print(
        jobName,
        object : PrintDocumentAdapter() {
            private var pdfDocument: PrintedPdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                pdfDocument?.close()
                pdfDocument = PrintedPdfDocument(context, newAttributes)
                if (cancellationSignal?.isCanceled == true) {
                    pdfDocument?.close()
                    pdfDocument = null
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(pageChunks.size)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val doc = pdfDocument
                if (doc == null) {
                    callback.onWriteFailed("Dokumen PDF belum siap")
                    return
                }

                var logoBmp: Bitmap? = null
                try {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }

                    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.BLACK
                        textSize = 14f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.DKGRAY
                        textSize = 10f
                    }
                    val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.rgb(10, 36, 99)
                        textSize = 13f
                        typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                    }
                    logoBmp = DataTransferHelper.decodeBase64ToBitmap(school.customLogoBase64)
                        ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_logo_sman1_cilamaya)

                    for (pageIndex in pageChunks.indices) {
                        if (cancellationSignal?.isCanceled == true) {
                            callback.onWriteCancelled()
                            return
                        }
                        val pageRows = pageChunks[pageIndex]
                        val page = doc.startPage(pageIndex)
                        val canvas: Canvas = page.canvas
                        var y = 44f

                        if (pageIndex == 0) {
                            if (logoBmp != null && !logoBmp.isRecycled) {
                                canvas.drawBitmap(logoBmp, null, Rect(36, 32, 92, 88), null)
                            }
                            canvas.drawText(school.kopLine1.take(70), 110f, 44f, bodyPaint)
                            canvas.drawText(school.kopLine2.take(65), 110f, 58f, titlePaint.apply { textSize = 12f })
                            canvas.drawText(school.schoolName.take(60), 110f, 74f, titlePaint.apply { textSize = 15f })
                            canvas.drawText("NPSN ${school.npsn} - ${school.address}".take(76), 110f, 88f, bodyPaint)

                            val linePaint = Paint().apply { strokeWidth = 2f; color = android.graphics.Color.BLACK }
                            canvas.drawLine(36f, 100f, 558f, 100f, linePaint)

                            y = 126f
                            canvas.drawText(reportTitle.take(72), 36f, y, titlePaint.apply { textSize = 12f })
                            y += 16f
                            canvas.drawText("Tahun Ajaran ${school.academicYear} | Semester ${school.activeSemester}", 36f, y, bodyPaint)
                            y += 22f
                        } else {
                            canvas.drawText("$reportTitle (Halaman ${pageIndex + 1})", 36f, y, titlePaint.apply { textSize = 11f })
                            y += 20f
                        }

                        val startNumber = pageIndex * rowsPerPage
                        pageRows.forEachIndexed { idx, cols ->
                            val line = "${startNumber + idx + 1}. ${cols.joinToString(" | ")}"
                            canvas.drawText(line.take(92), 36f, y, bodyPaint)
                            y += 16f
                        }

                        if (pageIndex == pageChunks.lastIndex) {
                            y += 24f
                            val leftX = 36f
                            val rightX = 330f

                            // Left Signature: Kepala Sekolah
                            canvas.drawText("Mengetahui,", leftX, y, bodyPaint)
                            canvas.drawText("Kepala ${school.schoolName},".take(38), leftX, y + 14f, bodyPaint)
                            canvas.drawText(school.principalSignatureText.take(36), leftX, y + 42f, sigPaint)
                            canvas.drawText(school.principalName.take(38), leftX, y + 64f, titlePaint.apply { textSize = 10.5f })
                            canvas.drawText(school.principalNip.take(36), leftX, y + 78f, bodyPaint)

                            // Right Signature: Guru Mata Pelajaran
                            canvas.drawText("${school.signatureCity}, 15 Desember 2026".take(38), rightX, y, bodyPaint)
                            canvas.drawText("${school.subjectTeacherTitle.ifBlank { "Guru Mata Pelajaran" }},".take(38), rightX, y + 14f, bodyPaint)
                            canvas.drawText(school.subjectTeacherSignatureText.ifBlank { school.subjectTeacherName }.take(36), rightX, y + 42f, sigPaint)
                            canvas.drawText(school.subjectTeacherName.take(38), rightX, y + 64f, titlePaint.apply { textSize = 10.5f })
                            canvas.drawText(school.subjectTeacherNip.take(36), rightX, y + 78f, bodyPaint)
                        }

                        doc.finishPage(page)
                    }

                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.localizedMessage ?: "Gagal mencetak dokumen PDF")
                } finally {
                    if (logoBmp != null && !logoBmp.isRecycled) {
                        logoBmp.recycle()
                    }
                    try {
                        doc.close()
                    } catch (_: Exception) {
                    }
                    pdfDocument = null
                }
            }
        },
        null
    )
}
