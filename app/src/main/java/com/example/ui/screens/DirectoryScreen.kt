package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DataTransferHelper
import com.example.data.SchoolClass
import com.example.data.SchoolLogoImage
import com.example.data.SchoolSettings
import com.example.data.StaffMember
import com.example.data.Student
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint
import kotlinx.coroutines.launch

@Composable
fun DirectoryScreen(
    initialSection: Int = 0, // 0: Siswa, 1: Kelas, 2: Guru & Staf, 3: Sekolah & Logo
    classes: List<SchoolClass>,
    students: List<Student>,
    staff: List<StaffMember>,
    school: SchoolSettings?,
    onAddStudent: (Student) -> Unit,
    onImportStudents: (List<Student>) -> Unit,
    onSaveSchoolClass: (SchoolClass) -> Unit,
    onDeleteSchoolClass: (String) -> Unit,
    onAddStaff: (StaffMember) -> Unit,
    onUpdateSchoolSettings: (SchoolSettings) -> Unit,
    onUpdateSchoolLogo: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSection by remember { mutableIntStateOf(initialSection.coerceIn(0, 3)) }
    LaunchedEffect(initialSection) {
        selectedSection = initialSection.coerceIn(0, 3)
    }

    var gradeFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showAddClassDialog by remember { mutableStateOf(false) }
    var editingClass by remember { mutableStateOf<SchoolClass?>(null) }
    var showAddStaffDialog by remember { mutableStateOf(false) }
    var showEditSchoolDialog by remember { mutableStateOf(false) }
    var pendingCsvPayload by remember { mutableStateOf("") }

    val currentSchool = school ?: SchoolSettings()

    // Photo Picker (zero storage permission, Play-policy compliant)
    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                DataTransferHelper.encodeLogoUriToBase64(context, uri)
                    .onSuccess { b64 -> onUpdateSchoolLogo(b64) }
                    .onFailure { err -> onShowMessage(err.localizedMessage ?: "Gagal memproses logo") }
            }
        }
    }

    // SAF CSV Export / Template / Import for Students
    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null && pendingCsvPayload.isNotEmpty()) {
            val content = pendingCsvPayload
            scope.launch {
                val ok = writeTextToUri(context, uri, content)
                onShowMessage(if (ok) "Berkas CSV siswa tersimpan" else "Gagal menyimpan berkas CSV")
            }
        }
    }

    val importStudentCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = readTextFromUri(context, uri)
                if (text == null) {
                    onShowMessage("Gagal membaca berkas CSV")
                } else {
                    val parsed = DataTransferHelper.parseStudentsCsv(text)
                    if (parsed.isEmpty()) {
                        onShowMessage("Tidak ditemukan data siswa yang valid di CSV")
                    } else {
                        onImportStudents(parsed)
                    }
                }
            }
        }
    }

    val filteredStudents = remember(students, gradeFilter, searchQuery) {
        students.filter { st ->
            (gradeFilter == "Semua" || st.gradeLevel == gradeFilter) &&
                (searchQuery.isBlank() || st.fullName.contains(searchQuery, ignoreCase = true) ||
                    st.className.contains(searchQuery, ignoreCase = true) ||
                    st.nis.contains(searchQuery, ignoreCase = true))
        }
    }

    val filteredClasses = remember(classes, gradeFilter, searchQuery) {
        classes.filter { cls ->
            (gradeFilter == "Semua" || cls.gradeLevel == gradeFilter) &&
                (searchQuery.isBlank() || cls.className.contains(searchQuery, ignoreCase = true) ||
                    cls.homeroomTeacher.contains(searchQuery, ignoreCase = true) ||
                    cls.major.contains(searchQuery, ignoreCase = true))
        }.sortedBy { it.className }
    }

    val filteredStaff = remember(staff, searchQuery) {
        staff.filter { st ->
            searchQuery.isBlank() || st.fullName.contains(searchQuery, ignoreCase = true) ||
                st.role.contains(searchQuery, ignoreCase = true) ||
                st.subjectOrUnit.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("directory_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlossyCard {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Siswa", "Kelas", "Guru", "Sekolah").forEachIndexed { idx, title ->
                        SegmentedButton(
                            selected = selectedSection == idx,
                            onClick = { selectedSection = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 4),
                            modifier = Modifier.testTag("dir_tab_$idx")
                        ) {
                            Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                if (selectedSection != 3) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = {
                            Text(
                                when (selectedSection) {
                                    0 -> "Cari nama siswa, NIS, atau kelas"
                                    1 -> "Cari nama kelas, jurusan, atau wali kelas"
                                    else -> "Cari guru, staf, atau mapel"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                when (selectedSection) {
                    0 -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(listOf("Semua", "X", "XI", "XII")) { lvl ->
                                    FilterChip(
                                        selected = gradeFilter == lvl,
                                        onClick = { gradeFilter = lvl },
                                        label = { Text(if (lvl == "Semua") "Semua" else "Kls $lvl") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalNavy,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { showAddStudentDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                                modifier = Modifier.testTag("add_student_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Siswa")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    pendingCsvPayload = DataTransferHelper.buildStudentTemplateCsv()
                                    saveCsvLauncher.launch("template_data_siswa.csv")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(44.dp).testTag("student_template_button")
                            ) {
                                Icon(AppIcons.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Template", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    importStudentCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(44.dp).testTag("student_import_button")
                            ) {
                                Icon(AppIcons.FileUpload, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Impor CSV", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    pendingCsvPayload = DataTransferHelper.exportStudentsCsv(filteredStudents)
                                    saveCsvLauncher.launch("data_siswa_sman1_cilamaya.csv")
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(44.dp).testTag("student_export_button")
                            ) {
                                Icon(AppIcons.CloudDownload, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Export", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }

                    1 -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(listOf("Semua", "X", "XI", "XII")) { lvl ->
                                    FilterChip(
                                        selected = gradeFilter == lvl,
                                        onClick = { gradeFilter = lvl },
                                        label = { Text(if (lvl == "Semua") "Semua" else "Tingkat $lvl") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalNavy,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { showAddClassDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                                modifier = Modifier.testTag("add_class_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kelas")
                            }
                        }
                    }

                    2 -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showAddStaffDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                            modifier = Modifier.fillMaxWidth().testTag("add_staff_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Data Guru / Staf Pengajar")
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> {
                items(filteredStudents.size, key = { index -> filteredStudents[index].id }) { index ->
                    val st = filteredStudents[index]
                    GlossyCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "NIS: ${st.nis} • NISN: ${st.nisn.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (st.parentPhone.isNotBlank()) {
                                    Text(
                                        text = "Kontak Wali: ${st.parentPhone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusBadge(text = st.className, backgroundColor = SkyTint, contentColor = RoyalNavy)
                                StatusBadge(
                                    text = if (st.gender == "L") "Putra" else "Putri",
                                    backgroundColor = GoldSoft,
                                    contentColor = AcademicGold
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                items(filteredClasses.size, key = { index -> filteredClasses[index].id }) { index ->
                    val cls = filteredClasses[index]
                    val memberCount = students.count { it.className.equals(cls.className, ignoreCase = true) }
                    GlossyCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(AppIcons.ClassRoom, contentDescription = null, tint = RoyalNavy, modifier = Modifier.size(18.dp))
                                    Text("Kelas ${cls.className}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    StatusBadge("Tingkat ${cls.gradeLevel}", SkyTint, RoyalNavy)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${cls.major} • Ruang ${cls.room}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Wali Kelas: ${cls.homeroomTeacher.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                StatusBadge(
                                    text = "$memberCount / ${cls.capacity} Siswa Terdaftar",
                                    backgroundColor = EmeraldSoft,
                                    contentColor = EmeraldPresent
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(onClick = { editingClass = cls }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit kelas", tint = RoyalNavy)
                                }
                                IconButton(onClick = { onDeleteSchoolClass(cls.id) }) {
                                    Icon(AppIcons.DeleteOutline, contentDescription = "Hapus kelas", tint = CrimsonAlfa)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                items(filteredStaff.size, key = { index -> filteredStaff[index].id }) { index ->
                    val member = filteredStaff[index]
                    GlossyCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(AppIcons.Badge, contentDescription = null, tint = RoyalNavy, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(member.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "${member.role} • ${member.subjectOrUnit}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (member.nip.isNotBlank()) {
                                    Text(
                                        text = "NIP: ${member.nip}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (member.assignedClass.isNotBlank() && member.assignedClass != "-") {
                                    Text(
                                        text = "Tugas Kelas: ${member.assignedClass}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusBadge(
                                text = member.employmentStatus,
                                backgroundColor = EmeraldSoft,
                                contentColor = EmeraldPresent
                            )
                        }
                    }
                }
            }

            else -> {
                item {
                    GlossyCard {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 6.dp,
                                modifier = Modifier.size(116.dp)
                            ) {
                                SchoolLogoImage(
                                    customLogoBase64 = currentSchool.customLogoBase64,
                                    contentDescription = "Logo Resmi ${currentSchool.schoolName}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().padding(6.dp).clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        logoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("upload_school_logo_button")
                                ) {
                                    Icon(AppIcons.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Upload Logo", maxLines = 1)
                                }
                                if (currentSchool.customLogoBase64.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { onUpdateSchoolLogo("") },
                                        modifier = Modifier.height(48.dp).testTag("reset_school_logo_button")
                                    ) {
                                        Icon(AppIcons.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Default")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = currentSchool.schoolName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = RoyalNavy
                            )
                            Text(
                                text = "Beriman, Berilmu, Berbudaya",
                                style = MaterialTheme.typography.titleSmall,
                                color = AcademicGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        IdentityRow("NPSN / NSS", "${currentSchool.npsn} / ${currentSchool.nss}")
                        IdentityRow("Akreditasi", currentSchool.accreditation)
                        IdentityRow("Kepala Sekolah", "${currentSchool.principalName} (${currentSchool.principalNip})")
                        IdentityRow("Tahun Ajaran", "${currentSchool.academicYear} • Semester ${currentSchool.activeSemester}")
                        IdentityRow("Alamat", currentSchool.address)
                        IdentityRow("Website & Email", "${currentSchool.website} • ${currentSchool.email}")

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusBadge("X: ${students.count { it.gradeLevel == "X" }}", SkyTint, RoyalNavy)
                            StatusBadge("XI: ${students.count { it.gradeLevel == "XI" }}", GoldSoft, AcademicGold)
                            StatusBadge("XII: ${students.count { it.gradeLevel == "XII" }}", EmeraldSoft, EmeraldPresent)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { showEditSchoolDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_school_data_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Identitas Data Sekolah")
                        }
                    }
                }
            }
        }
    }

    if (showAddStudentDialog) {
        var nis by remember { mutableStateOf("") }
        var nisn by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var className by remember { mutableStateOf("X-1") }
        var gradeLevel by remember { mutableStateOf("X") }
        var gender by remember { mutableStateOf("L") }
        var parentPhone by remember { mutableStateOf("") }
        var studentError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.School, contentDescription = null, tint = RoyalNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Siswa Baru")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it; studentError = null }, label = { Text("Nama Lengkap Siswa") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = nis, onValueChange = { nis = it; studentError = null }, label = { Text("NIS") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = nisn, onValueChange = { nisn = it }, label = { Text("NISN") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("X", "XI", "XII").forEach { lvl ->
                            FilterChip(selected = gradeLevel == lvl, onClick = { gradeLevel = lvl; className = "$lvl-1" }, label = { Text(lvl) })
                        }
                        listOf("L", "P").forEach { g ->
                            FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                        }
                    }
                    OutlinedTextField(value = className, onValueChange = { className = it; studentError = null }, label = { Text("Nama Kelas (contoh: XI-1)") }, singleLine = true)
                    OutlinedTextField(value = parentPhone, onValueChange = { parentPhone = it }, label = { Text("No. HP Orang Tua") }, singleLine = true)
                    studentError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        name.trim().length < 2 -> studentError = "Nama siswa minimal 2 karakter"
                        nis.trim().isBlank() -> studentError = "NIS siswa wajib diisi"
                        className.trim().length < 2 -> studentError = "Nama kelas minimal 2 karakter (misal: X-1)"
                        else -> {
                            onAddStudent(
                                Student(
                                    nis = nis.trim(),
                                    nisn = nisn.trim(),
                                    fullName = name.trim(),
                                    className = className.trim(),
                                    gradeLevel = gradeLevel,
                                    gender = gender,
                                    parentPhone = parentPhone.trim()
                                )
                            )
                            showAddStudentDialog = false
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) { Text("Batal") }
            }
        )
    }

    val classTarget = editingClass ?: if (showAddClassDialog) SchoolClass() else null
    if (classTarget != null) {
        var className by remember(classTarget.id, showAddClassDialog) { mutableStateOf(if (showAddClassDialog) "" else classTarget.className) }
        var gradeLevel by remember(classTarget.id, showAddClassDialog) { mutableStateOf(classTarget.gradeLevel) }
        var major by remember(classTarget.id, showAddClassDialog) { mutableStateOf(classTarget.major) }
        var homeroom by remember(classTarget.id, showAddClassDialog) { mutableStateOf(classTarget.homeroomTeacher) }
        var room by remember(classTarget.id, showAddClassDialog) { mutableStateOf(classTarget.room) }
        var capacityStr by remember(classTarget.id, showAddClassDialog) { mutableStateOf(classTarget.capacity.toString()) }
        var classError by remember(classTarget.id, showAddClassDialog) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = {
                showAddClassDialog = false
                editingClass = null
            },
            title = { Text(if (showAddClassDialog) "Tambah Data Kelas" else "Edit Kelas ${classTarget.className}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("X", "XI", "XII").forEach { lvl ->
                            FilterChip(selected = gradeLevel == lvl, onClick = { gradeLevel = lvl }, label = { Text("Tingkat $lvl") })
                        }
                    }
                    OutlinedTextField(value = className, onValueChange = { className = it; classError = null }, label = { Text("Nama Kelas (misal: X-3)") }, singleLine = true)
                    OutlinedTextField(value = major, onValueChange = { major = it }, label = { Text("Program / Jurusan") }, singleLine = true)
                    OutlinedTextField(value = homeroom, onValueChange = { homeroom = it }, label = { Text("Wali Kelas") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Ruang") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(
                            value = capacityStr,
                            onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) capacityStr = it },
                            label = { Text("Kapasitas") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    classError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (className.trim().length < 2) {
                        classError = "Nama kelas minimal 2 karakter"
                        return@Button
                    }
                    onSaveSchoolClass(
                        classTarget.copy(
                            className = className.trim(),
                            gradeLevel = gradeLevel,
                            major = major.trim().ifBlank { "Kurikulum Merdeka" },
                            homeroomTeacher = homeroom.trim(),
                            room = room.trim().ifBlank { "R.101" },
                            capacity = (capacityStr.toLongOrNull() ?: 36L).coerceIn(1L, 100L)
                        )
                    )
                    showAddClassDialog = false
                    editingClass = null
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddClassDialog = false
                    editingClass = null
                }) { Text("Batal") }
            }
        )
    }

    if (showAddStaffDialog) {
        var name by remember { mutableStateOf("") }
        var nip by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("Guru Mapel") }
        var subject by remember { mutableStateOf("") }
        var assignedClass by remember { mutableStateOf("") }
        var status by remember { mutableStateOf("PNS") }
        var staffError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddStaffDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Groups, contentDescription = null, tint = RoyalNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Guru / Staf")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it; staffError = null }, label = { Text("Nama Lengkap & Gelar") }, singleLine = true)
                    OutlinedTextField(value = nip, onValueChange = { nip = it }, label = { Text("NIP (Opsional)") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it; staffError = null }, label = { Text("Jabatan (Guru Mapel/Wali Kelas/TU)") }, singleLine = true)
                    OutlinedTextField(value = subject, onValueChange = { subject = it; staffError = null }, label = { Text("Mata Pelajaran / Unit") }, singleLine = true)
                    OutlinedTextField(value = assignedClass, onValueChange = { assignedClass = it }, label = { Text("Kelas Ampuan") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PNS", "PPPK", "Honorer").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }
                    staffError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        name.trim().length < 2 -> staffError = "Nama guru/staf minimal 2 karakter"
                        subject.trim().isBlank() -> staffError = "Mata pelajaran / unit wajib diisi"
                        role.trim().length < 2 -> staffError = "Jabatan minimal 2 karakter"
                        else -> {
                            onAddStaff(
                                StaffMember(
                                    nip = nip.trim(),
                                    fullName = name.trim(),
                                    role = role.trim(),
                                    subjectOrUnit = subject.trim(),
                                    assignedClass = assignedClass.trim(),
                                    employmentStatus = status
                                )
                            )
                            showAddStaffDialog = false
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showAddStaffDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showEditSchoolDialog) {
        var name by remember(currentSchool) { mutableStateOf(currentSchool.schoolName) }
        var npsn by remember(currentSchool) { mutableStateOf(currentSchool.npsn) }
        var nss by remember(currentSchool) { mutableStateOf(currentSchool.nss) }
        var accred by remember(currentSchool) { mutableStateOf(currentSchool.accreditation) }
        var addr by remember(currentSchool) { mutableStateOf(currentSchool.address) }
        var web by remember(currentSchool) { mutableStateOf(currentSchool.website) }
        var email by remember(currentSchool) { mutableStateOf(currentSchool.email) }
        var year by remember(currentSchool) { mutableStateOf(currentSchool.academicYear) }
        var sem by remember(currentSchool) { mutableStateOf(currentSchool.activeSemester) }
        var schoolError by remember(currentSchool) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showEditSchoolDialog = false },
            title = { Text("Edit Data Sekolah") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it; schoolError = null }, label = { Text("Nama Sekolah") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = npsn, onValueChange = { npsn = it }, label = { Text("NPSN") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = nss, onValueChange = { nss = it }, label = { Text("NSS") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = accred, onValueChange = { accred = it }, label = { Text("Akreditasi") }, singleLine = true)
                    OutlinedTextField(value = addr, onValueChange = { addr = it; schoolError = null }, label = { Text("Alamat Lengkap") }, maxLines = 2)
                    OutlinedTextField(value = web, onValueChange = { web = it }, label = { Text("Website") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Sekolah") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = year, onValueChange = { year = it; schoolError = null }, label = { Text("Tahun Ajaran") }, singleLine = true, modifier = Modifier.weight(1f))
                        FilterChip(
                            selected = sem == "Ganjil",
                            onClick = { sem = if (sem == "Ganjil") "Genap" else "Ganjil" },
                            label = { Text("Sem: $sem") }
                        )
                    }
                    schoolError?.let { Text(it, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        name.trim().length < 2 -> schoolError = "Nama sekolah minimal 2 karakter"
                        addr.trim().length < 2 -> schoolError = "Alamat sekolah minimal 2 karakter"
                        year.trim().length < 4 -> schoolError = "Tahun ajaran tidak valid (contoh: 2026/2027)"
                        else -> {
                            onUpdateSchoolSettings(
                                currentSchool.copy(
                                    schoolName = name.trim(),
                                    npsn = npsn.trim().ifBlank { "20217787" },
                                    nss = nss.trim(),
                                    accreditation = accred.trim().ifBlank { "A (Unggul)" },
                                    address = addr.trim(),
                                    website = web.trim(),
                                    email = email.trim(),
                                    academicYear = year.trim(),
                                    activeSemester = sem
                                )
                            )
                            showEditSchoolDialog = false
                        }
                    }
                }) { Text("Simpan Data") }
            },
            dismissButton = {
                TextButton(onClick = { showEditSchoolDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun IdentityRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
