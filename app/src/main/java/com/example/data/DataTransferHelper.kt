package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import kotlin.math.max

data class ParsedBackupData(
    val school: SchoolSettings?,
    val classes: List<SchoolClass>,
    val students: List<Student>,
    val staff: List<StaffMember>,
    val schedules: List<TeachingSchedule>,
    val events: List<AcademicEvent>,
    val grades: List<StudentGrade>,
    val modules: List<LearningModule>,
    val extracurriculars: List<Extracurricular>
)

object DataTransferHelper {

    private val logoBitmapCache = LruCache<String, ImageBitmap>(4)

    suspend fun encodeLogoUriToBase64(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
                return@withContext Result.failure(IllegalArgumentException("File gambar tidak valid"))
            }

            val maxDim = max(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 384) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext Result.failure(IllegalStateException("Gagal membaca gambar"))

            val targetMax = 192
            val scale = targetMax.toFloat() / max(rawBitmap.width, rawBitmap.height).toFloat()
            val scaledBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    (rawBitmap.width * scale).toInt().coerceAtLeast(1),
                    (rawBitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                rawBitmap
            }

            val outStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 82, outStream)
            val bytes = outStream.toByteArray()
            if (scaledBitmap !== rawBitmap) scaledBitmap.recycle()
            rawBitmap.recycle()

            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (b64.length > 115_000) {
                return@withContext Result.failure(IllegalArgumentException("Ukuran logo terlalu besar setelah kompresi"))
            }
            Result.success(b64)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        } catch (_: Exception) {
            null
        }
    }

    fun getOrDecodeLogoBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        val key = "${base64.hashCode()}:${base64.length}"
        logoBitmapCache.get(key)?.let { return it }
        val decoded = decodeBase64ToBitmap(base64)?.asImageBitmap() ?: return null
        logoBitmapCache.put(key, decoded)
        return decoded
    }

    // --- CSV Helpers ---
    private fun csvEscape(raw: String): String {
        val clean = raw.replace("\r", " ").replace("\n", " ")
        return if (clean.contains(",") || clean.contains("\"") || clean.contains(";")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }

    private fun parseCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                    current.append('"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == delimiter && !inQuotes) {
                result.add(current.toString().trim())
                current.clear()
            } else {
                current.append(c)
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }

    private fun detectDelimiter(headerLine: String): Char {
        val commas = headerLine.count { it == ',' }
        val semis = headerLine.count { it == ';' }
        return if (semis > commas) ';' else ','
    }

    // --- Students CSV ---
    fun buildStudentTemplateCsv(): String {
        return listOf(
            "NIS,NISN,Nama Lengkap,Kelas,Tingkat,Jenis Kelamin,Telp Orang Tua",
            "252610001,0098765401,Bima Sakti Nugroho,X-1,X,L,081290001111",
            "252610002,0098765402,Klara Putri Mahardika,XI-1,XI,P,081290002222"
        ).joinToString("\n")
    }

    fun exportStudentsCsv(students: List<Student>): String {
        val header = "NIS,NISN,Nama Lengkap,Kelas,Tingkat,Jenis Kelamin,Telp Orang Tua"
        val rows = students.map { st ->
            listOf(
                csvEscape(st.nis),
                csvEscape(st.nisn),
                csvEscape(st.fullName),
                csvEscape(st.className),
                csvEscape(st.gradeLevel),
                csvEscape(st.gender),
                csvEscape(st.parentPhone)
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun parseStudentsCsv(csvText: String): List<Student> {
        val cleanText = csvText.removePrefix("\uFEFF").trim()
        if (cleanText.isBlank()) return emptyList()
        val lines = cleanText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val delimiter = detectDelimiter(lines.first())
        val parsed = mutableListOf<Student>()
        lines.forEachIndexed { idx, line ->
            val cols = parseCsvLine(line, delimiter)
            if (cols.size < 3) return@forEachIndexed
            val firstCol = cols[0].lowercase()
            if (idx == 0 && (firstCol.contains("nis") || firstCol.contains("nama"))) {
                return@forEachIndexed
            }
            val nis = cols.getOrNull(0).orEmpty().ifBlank { "SISWA_${idx + 1}" }
            val nisn = cols.getOrNull(1).orEmpty()
            val fullName = cols.getOrNull(2).orEmpty()
            if (fullName.length < 2) return@forEachIndexed
            val className = cols.getOrNull(3).orEmpty().ifBlank { "X-1" }
            val rawGrade = cols.getOrNull(4).orEmpty().uppercase()
            val gradeLevel = when {
                rawGrade in setOf("X", "XI", "XII") -> rawGrade
                className.startsWith("XII", ignoreCase = true) -> "XII"
                className.startsWith("XI", ignoreCase = true) -> "XI"
                else -> "X"
            }
            val rawGender = cols.getOrNull(5).orEmpty().uppercase()
            val gender = if (rawGender.startsWith("P") || rawGender == "W") "P" else "L"
            val phone = cols.getOrNull(6).orEmpty()

            parsed.add(
                Student(
                    nis = nis,
                    nisn = nisn,
                    fullName = fullName,
                    className = className,
                    gradeLevel = gradeLevel,
                    gender = gender,
                    parentPhone = phone
                )
            )
        }
        return parsed
    }

    // --- Grades CSV ---
    fun buildGradesTemplateCsv(students: List<Student>, subject: String, semester: String): String {
        val header = "NIS,Nama Siswa,Kelas,Mapel,Semester,H1,H2,H3,Tugas,PTS,PAS_ASAS,Catatan"
        val sampleRows = if (students.isNotEmpty()) {
            students.take(8).map { st ->
                listOf(
                    csvEscape(st.nis),
                    csvEscape(st.fullName),
                    csvEscape(st.className),
                    csvEscape(subject),
                    csvEscape(semester),
                    "85", "86", "88", "87", "84", "89",
                    csvEscape("Baik dalam mengikuti pembelajaran")
                ).joinToString(",")
            }
        } else {
            listOf(
                "242510001,Anindira Mysha Fauziyyah,X-1,$subject,$semester,90,92,91,93,90,94,Sangat tekun"
            )
        }
        return (listOf(header) + sampleRows).joinToString("\n")
    }

    fun exportGradesCsv(grades: List<StudentGrade>): String {
        val header = "NIS_ID,Nama Siswa,Kelas,Mapel,Semester,H1,H2,H3,Tugas,PTS,PAS_ASAS,Nilai Akhir,Predikat,Catatan"
        val rows = grades.map { g ->
            listOf(
                csvEscape(g.studentId),
                csvEscape(g.studentName),
                csvEscape(g.className),
                csvEscape(g.subject),
                csvEscape(g.semester),
                g.h1.toInt().toString(),
                g.h2.toInt().toString(),
                g.h3.toInt().toString(),
                g.taskScore.toInt().toString(),
                g.pts.toInt().toString(),
                g.pas.toInt().toString(),
                g.finalScore.toString(),
                csvEscape(g.predicate),
                csvEscape(g.teacherNote)
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun parseGradesCsv(
        csvText: String,
        existingStudents: List<Student>,
        defaultSubject: String,
        defaultSemester: String
    ): List<StudentGrade> {
        val cleanText = csvText.removePrefix("\uFEFF").trim()
        if (cleanText.isBlank()) return emptyList()
        val lines = cleanText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val delimiter = detectDelimiter(lines.first())
        val byNis = existingStudents.associateBy { it.nis.trim() }
        val byId = existingStudents.associateBy { it.id.trim() }
        val byName = existingStudents.associateBy { it.fullName.trim().lowercase() }

        val result = mutableListOf<StudentGrade>()
        lines.forEachIndexed { idx, line ->
            val cols = parseCsvLine(line, delimiter)
            if (cols.size < 6) return@forEachIndexed
            val firstCol = cols[0].lowercase()
            if (idx == 0 && (firstCol.contains("nis") || firstCol.contains("nama"))) {
                return@forEachIndexed
            }

            val idOrNis = cols.getOrNull(0).orEmpty()
            val nameCol = cols.getOrNull(1).orEmpty()
            val matchedStudent = byId[idOrNis] ?: byNis[idOrNis] ?: byName[nameCol.lowercase()]

            val studentId = matchedStudent?.id?.ifBlank { idOrNis } ?: idOrNis.ifBlank { "stu_imp_${idx + 1}" }
            val studentName = matchedStudent?.fullName ?: nameCol.ifBlank { "Siswa ${idx + 1}" }
            if (studentName.length < 2) return@forEachIndexed

            val className = cols.getOrNull(2)?.ifBlank { matchedStudent?.className ?: "X-1" } ?: "X-1"
            val subject = cols.getOrNull(3)?.ifBlank { defaultSubject } ?: defaultSubject
            val semRaw = cols.getOrNull(4).orEmpty()
            val semester = if (semRaw.equals("Genap", ignoreCase = true)) "Genap" else defaultSemester

            fun num(pos: Int): Double = (cols.getOrNull(pos)?.replace(",", ".")?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
            val h1 = num(5)
            val h2 = num(6)
            val h3 = num(7)
            val task = num(8)
            val pts = num(9)
            val pas = num(10)
            val note = if (cols.size >= 14) cols[13] else cols.getOrNull(11).orEmpty()

            val finalScore = StudentGrade.computeFinalScore(h1, h2, h3, task, pts, pas)
            val predicate = StudentGrade.computePredicate(finalScore)

            result.add(
                StudentGrade(
                    studentId = studentId,
                    studentName = studentName,
                    className = className,
                    subject = subject,
                    semester = semester,
                    h1 = h1,
                    h2 = h2,
                    h3 = h3,
                    taskScore = task,
                    pts = pts,
                    pas = pas,
                    finalScore = finalScore,
                    predicate = predicate,
                    teacherNote = note
                )
            )
        }
        return result
    }

    // --- Attendance & Eskul CSV Export ---
    fun exportAttendanceCsv(records: List<AttendanceRecord>): String {
        val header = "Tanggal,Bulan,Semester,Nama Siswa,Kelas,Status,Catatan"
        val rows = records.map { r ->
            listOf(
                csvEscape(r.dateIso),
                csvEscape(r.monthKey),
                csvEscape(r.semester),
                csvEscape(r.studentName),
                csvEscape(r.className),
                csvEscape(r.status),
                csvEscape(r.note)
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun exportEskulCsv(records: List<EskulRecord>): String {
        val header = "Ekstrakurikuler,Nama Siswa,Kelas,Tanggal,Semester,Kehadiran,Predikat,Catatan"
        val rows = records.map { r ->
            listOf(
                csvEscape(r.eskulName),
                csvEscape(r.studentName),
                csvEscape(r.className),
                csvEscape(r.dateIso),
                csvEscape(r.semester),
                csvEscape(r.attendanceStatus),
                csvEscape(r.predicate),
                csvEscape(r.note)
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    // --- Full JSON Workspace Backup & Restore ---
    fun buildFullBackupJson(
        school: SchoolSettings?,
        classes: List<SchoolClass>,
        students: List<Student>,
        staff: List<StaffMember>,
        schedules: List<TeachingSchedule>,
        events: List<AcademicEvent>,
        grades: List<StudentGrade>,
        modules: List<LearningModule>,
        extracurriculars: List<Extracurricular>
    ): String {
        val root = JSONObject()
        root.put("app", "AdminGuru_SMAN1_Cilamaya")
        root.put("version", 1)

        if (school != null) {
            root.put(
                "school",
                JSONObject().apply {
                    put("schoolName", school.schoolName)
                    put("npsn", school.npsn)
                    put("nss", school.nss)
                    put("accreditation", school.accreditation)
                    put("address", school.address)
                    put("website", school.website)
                    put("email", school.email)
                    put("kopLine1", school.kopLine1)
                    put("kopLine2", school.kopLine2)
                    put("kopLine3", school.kopLine3)
                    put("principalName", school.principalName)
                    put("principalNip", school.principalNip)
                    put("principalSignatureText", school.principalSignatureText)
                    put("subjectTeacherTitle", school.subjectTeacherTitle)
                    put("subjectTeacherName", school.subjectTeacherName)
                    put("subjectTeacherNip", school.subjectTeacherNip)
                    put("subjectTeacherSignatureText", school.subjectTeacherSignatureText)
                    put("signatureCity", school.signatureCity)
                    put("academicYear", school.academicYear)
                    put("activeSemester", school.activeSemester)
                }
            )
        }

        root.put("classes", JSONArray().apply {
            classes.forEach { c ->
                put(JSONObject().apply {
                    put("className", c.className)
                    put("gradeLevel", c.gradeLevel)
                    put("major", c.major)
                    put("homeroomTeacher", c.homeroomTeacher)
                    put("room", c.room)
                    put("capacity", c.capacity)
                })
            }
        })

        root.put("students", JSONArray().apply {
            students.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("nis", s.nis)
                    put("nisn", s.nisn)
                    put("fullName", s.fullName)
                    put("className", s.className)
                    put("gradeLevel", s.gradeLevel)
                    put("gender", s.gender)
                    put("parentPhone", s.parentPhone)
                })
            }
        })

        root.put("staff", JSONArray().apply {
            staff.forEach { st ->
                put(JSONObject().apply {
                    put("nip", st.nip)
                    put("fullName", st.fullName)
                    put("role", st.role)
                    put("subjectOrUnit", st.subjectOrUnit)
                    put("assignedClass", st.assignedClass)
                    put("phone", st.phone)
                    put("employmentStatus", st.employmentStatus)
                })
            }
        })

        root.put("schedules", JSONArray().apply {
            schedules.forEach { sc ->
                put(JSONObject().apply {
                    put("dayOfWeek", sc.dayOfWeek)
                    put("startTime", sc.startTime)
                    put("endTime", sc.endTime)
                    put("subject", sc.subject)
                    put("className", sc.className)
                    put("room", sc.room)
                    put("topic", sc.topic)
                })
            }
        })

        root.put("events", JSONArray().apply {
            events.forEach { ev ->
                put(JSONObject().apply {
                    put("title", ev.title)
                    put("dateIso", ev.dateIso)
                    put("category", ev.category)
                    put("notes", ev.notes)
                })
            }
        })

        root.put("grades", JSONArray().apply {
            grades.forEach { g ->
                put(JSONObject().apply {
                    put("studentId", g.studentId)
                    put("studentName", g.studentName)
                    put("className", g.className)
                    put("subject", g.subject)
                    put("semester", g.semester)
                    put("h1", g.h1)
                    put("h2", g.h2)
                    put("h3", g.h3)
                    put("taskScore", g.taskScore)
                    put("pts", g.pts)
                    put("pas", g.pas)
                    put("finalScore", g.finalScore)
                    put("predicate", g.predicate)
                    put("teacherNote", g.teacherNote)
                })
            }
        })

        root.put("modules", JSONArray().apply {
            modules.forEach { m ->
                put(JSONObject().apply {
                    put("title", m.title)
                    put("className", m.className)
                    put("subject", m.subject)
                    put("moduleType", m.moduleType)
                    put("description", m.description)
                    put("dueDateIso", m.dueDateIso)
                    put("attachmentLink", m.attachmentLink)
                    put("totalStudents", m.totalStudents)
                })
            }
        })

        root.put("extracurriculars", JSONArray().apply {
            extracurriculars.forEach { e ->
                put(JSONObject().apply {
                    put("name", e.name)
                    put("coachName", e.coachName)
                    put("scheduleDay", e.scheduleDay)
                    put("scheduleTime", e.scheduleTime)
                    put("location", e.location)
                })
            }
        })

        return root.toString(2)
    }

    fun parseFullBackupJson(jsonText: String): Result<ParsedBackupData> {
        return try {
            val root = JSONObject(jsonText)

            val schoolObj = root.optJSONObject("school")
            val school = schoolObj?.let { s ->
                SchoolSettings(
                    schoolName = s.optString("schoolName", "SMA NEGERI 1 CILAMAYA"),
                    npsn = s.optString("npsn", "20217787"),
                    nss = s.optString("nss", "301022111001"),
                    accreditation = s.optString("accreditation", "A (Unggul)"),
                    address = s.optString("address", "Jl. Raya Cilamaya No. 1"),
                    website = s.optString("website", "sman1cilamaya.sch.id"),
                    email = s.optString("email", "info@sman1cilamaya.sch.id"),
                    kopLine1 = s.optString("kopLine1", "PEMERINTAH DAERAH PROVINSI JAWA BARAT"),
                    kopLine2 = s.optString("kopLine2", "DINAS PENDIDIKAN"),
                    kopLine3 = s.optString("kopLine3", ""),
                    principalName = s.optString("principalName", "Drs. H. Ahmad Fauzi, M.Pd."),
                    principalNip = s.optString("principalNip", "NIP. 19680512 199403 1 007"),
                    principalSignatureText = s.optString("principalSignatureText", "Drs. H. Ahmad Fauzi, M.Pd."),
                    subjectTeacherTitle = s.optString("subjectTeacherTitle", "Guru Mata Pelajaran"),
                    subjectTeacherName = s.optString("subjectTeacherName", "Dra. Siti Aminah, M.Pd."),
                    subjectTeacherNip = s.optString("subjectTeacherNip", "NIP. 19850615 201001 2 004"),
                    subjectTeacherSignatureText = s.optString("subjectTeacherSignatureText", "Dra. Siti Aminah, M.Pd."),
                    signatureCity = s.optString("signatureCity", "Cilamaya, Karawang"),
                    academicYear = s.optString("academicYear", "2026/2027"),
                    activeSemester = s.optString("activeSemester", "Ganjil").let { if (it == "Genap") "Genap" else "Ganjil" }
                )
            }

            val classes = buildList {
                val arr = root.optJSONArray("classes") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("className")
                    if (name.length >= 2) {
                        add(
                            SchoolClass(
                                className = name,
                                gradeLevel = o.optString("gradeLevel", "X").let { if (it in setOf("X", "XI", "XII")) it else "X" },
                                major = o.optString("major", "Kurikulum Merdeka").ifBlank { "Kurikulum Merdeka" },
                                homeroomTeacher = o.optString("homeroomTeacher"),
                                room = o.optString("room", "R.101").ifBlank { "R.101" },
                                capacity = o.optLong("capacity", 36L).coerceIn(1L, 100L)
                            )
                        )
                    }
                }
            }

            val students = buildList {
                val arr = root.optJSONArray("students") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("fullName")
                    val nis = o.optString("nis")
                    if (name.length >= 2 && nis.isNotBlank()) {
                        add(
                            Student(
                                id = o.optString("id"),
                                nis = nis,
                                nisn = o.optString("nisn"),
                                fullName = name,
                                className = o.optString("className", "X-1"),
                                gradeLevel = o.optString("gradeLevel", "X").let { if (it in setOf("X", "XI", "XII")) it else "X" },
                                gender = o.optString("gender", "L").let { if (it == "P") "P" else "L" },
                                parentPhone = o.optString("parentPhone")
                            )
                        )
                    }
                }
            }

            val staff = buildList {
                val arr = root.optJSONArray("staff") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("fullName")
                    val unit = o.optString("subjectOrUnit")
                    if (name.length >= 2 && unit.isNotBlank()) {
                        add(
                            StaffMember(
                                nip = o.optString("nip"),
                                fullName = name,
                                role = o.optString("role", "Guru Mapel"),
                                subjectOrUnit = unit,
                                assignedClass = o.optString("assignedClass"),
                                phone = o.optString("phone"),
                                employmentStatus = o.optString("employmentStatus", "PNS")
                            )
                        )
                    }
                }
            }

            val schedules = buildList {
                val arr = root.optJSONArray("schedules") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val subj = o.optString("subject")
                    val cls = o.optString("className")
                    if (subj.isNotBlank() && cls.isNotBlank()) {
                        add(
                            TeachingSchedule(
                                dayOfWeek = o.optString("dayOfWeek", "Senin"),
                                startTime = o.optString("startTime", "07:00"),
                                endTime = o.optString("endTime", "08:30"),
                                subject = subj,
                                className = cls,
                                room = o.optString("room", "R.101"),
                                topic = o.optString("topic")
                            )
                        )
                    }
                }
            }

            val events = buildList {
                val arr = root.optJSONArray("events") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title")
                    if (title.length >= 2) {
                        add(
                            AcademicEvent(
                                title = title,
                                dateIso = o.optString("dateIso", "2026-12-15"),
                                category = o.optString("category", "KEGIATAN"),
                                notes = o.optString("notes")
                            )
                        )
                    }
                }
            }

            val grades = buildList {
                val arr = root.optJSONArray("grades") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val stName = o.optString("studentName")
                    if (stName.length >= 2) {
                        val h1 = o.optDouble("h1", 0.0).coerceIn(0.0, 100.0)
                        val h2 = o.optDouble("h2", 0.0).coerceIn(0.0, 100.0)
                        val h3 = o.optDouble("h3", 0.0).coerceIn(0.0, 100.0)
                        val task = o.optDouble("taskScore", 0.0).coerceIn(0.0, 100.0)
                        val pts = o.optDouble("pts", 0.0).coerceIn(0.0, 100.0)
                        val pas = o.optDouble("pas", 0.0).coerceIn(0.0, 100.0)
                        val fin = StudentGrade.computeFinalScore(h1, h2, h3, task, pts, pas)
                        add(
                            StudentGrade(
                                studentId = o.optString("studentId", "stu_${i + 1}"),
                                studentName = stName,
                                className = o.optString("className", "X-1"),
                                subject = o.optString("subject", "Matematika"),
                                semester = o.optString("semester", "Ganjil").let { if (it == "Genap") "Genap" else "Ganjil" },
                                h1 = h1,
                                h2 = h2,
                                h3 = h3,
                                taskScore = task,
                                pts = pts,
                                pas = pas,
                                finalScore = fin,
                                predicate = StudentGrade.computePredicate(fin),
                                teacherNote = o.optString("teacherNote")
                            )
                        )
                    }
                }
            }

            val modules = buildList {
                val arr = root.optJSONArray("modules") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title")
                    if (title.length >= 2) {
                        add(
                            LearningModule(
                                title = title,
                                className = o.optString("className", "X-1"),
                                subject = o.optString("subject", "Matematika"),
                                moduleType = o.optString("moduleType", "MATERI"),
                                description = o.optString("description"),
                                dueDateIso = o.optString("dueDateIso"),
                                attachmentLink = o.optString("attachmentLink"),
                                totalStudents = o.optLong("totalStudents", 32L).coerceIn(1L, 500L)
                            )
                        )
                    }
                }
            }

            val extracurriculars = buildList {
                val arr = root.optJSONArray("extracurriculars") ?: return@buildList
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("name")
                    if (name.length >= 2) {
                        add(
                            Extracurricular(
                                name = name,
                                coachName = o.optString("coachName", "Pembina"),
                                scheduleDay = o.optString("scheduleDay", "Sabtu"),
                                scheduleTime = o.optString("scheduleTime", "08:00 - 10:00"),
                                location = o.optString("location", "Lapangan Utama")
                            )
                        )
                    }
                }
            }

            Result.success(
                ParsedBackupData(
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
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Composable
fun SchoolLogoImage(
    customLogoBase64: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val imageBitmap: ImageBitmap? = remember(customLogoBase64) {
        if (customLogoBase64.isNullOrBlank()) null
        else DataTransferHelper.getOrDecodeLogoBitmap(customLogoBase64)
    }
    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_logo_sman1_cilamaya),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}
