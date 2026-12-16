package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.roundToInt

@Keep
@IgnoreExtraProperties
data class TeacherProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val nip: String = "",
    val nuptk: String = "",
    val phone: String = "",
    val subject: String = "Matematika",
    val homeroomClass: String = "",
    val extracurricularRole: String = "",
    val verificationStatus: String = "BELUM_VERIFIKASI",
    val verificationDocCode: String = "",
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val twoFactorEnabled: Boolean = true,
    val bio: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchoolSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val schoolName: String = "SMA NEGERI 1 CILAMAYA",
    val npsn: String = "20217787",
    val nss: String = "301022111001",
    val accreditation: String = "A (Unggul)",
    val address: String = "Jl. Raya Cilamaya No. 1, Kec. Cilamaya Wetan, Kab. Karawang, Jawa Barat 41384",
    val website: String = "sman1cilamaya.sch.id",
    val email: String = "info@sman1cilamaya.sch.id",
    val kopLine1: String = "PEMERINTAH DAERAH PROVINSI JAWA BARAT",
    val kopLine2: String = "DINAS PENDIDIKAN",
    val kopLine3: String = "CABANG DINAS PENDIDIKAN WILAYAH IV",
    val principalName: String = "Drs. H. Ahmad Fauzi, M.Pd.",
    val principalNip: String = "NIP. 19680512 199403 1 007",
    val principalSignatureText: String = "Drs. H. Ahmad Fauzi, M.Pd.",
    val subjectTeacherTitle: String = "Guru Mata Pelajaran",
    val subjectTeacherName: String = "Dra. Siti Aminah, M.Pd.",
    val subjectTeacherNip: String = "NIP. 19850615 201001 2 004",
    val subjectTeacherSignatureText: String = "Dra. Siti Aminah, M.Pd.",
    val signatureCity: String = "Cilamaya, Karawang",
    val academicYear: String = "2026/2027",
    val activeSemester: String = "Ganjil",
    val customLogoBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchoolClass(
    @DocumentId val id: String = "",
    val userId: String = "",
    val className: String = "X-1",
    val gradeLevel: String = "X",
    val major: String = "Kurikulum Merdeka",
    val homeroomTeacher: String = "",
    val room: String = "R.101",
    val capacity: Long = 36L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Student(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nis: String = "",
    val nisn: String = "",
    val fullName: String = "",
    val className: String = "X-1",
    val gradeLevel: String = "X",
    val gender: String = "L",
    val parentPhone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nip: String = "",
    val fullName: String = "",
    val role: String = "Guru Mapel",
    val subjectOrUnit: String = "",
    val assignedClass: String = "",
    val phone: String = "",
    val employmentStatus: String = "PNS",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeachingSchedule(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dayOfWeek: String = "Senin",
    val startTime: String = "07:00",
    val endTime: String = "08:30",
    val subject: String = "",
    val className: String = "X-1",
    val room: String = "R.101",
    val topic: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AcademicEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateIso: String = "2026-12-15",
    val category: String = "KEGIATAN",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class AttendanceStatus(val label: String, val shortCode: String) {
    HADIR("Hadir", "H"),
    IZIN("Izin", "I"),
    SAKIT("Sakit", "S"),
    ALFA("Alfa", "A");

    companion object {
        fun fromRaw(raw: String): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: HADIR
    }
}

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "X-1",
    val dateIso: String = "2026-12-15",
    val monthKey: String = "2026-12",
    val semester: String = "Ganjil",
    val status: String = "HADIR",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentGrade(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "X-1",
    val subject: String = "Matematika",
    val semester: String = "Ganjil",
    val h1: Double = 0.0,
    val h2: Double = 0.0,
    val h3: Double = 0.0,
    val taskScore: Double = 0.0,
    val pts: Double = 0.0,
    val pas: Double = 0.0,
    val finalScore: Double = 0.0,
    val predicate: String = "C",
    val teacherNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun computeFinalScore(
            h1: Double,
            h2: Double,
            h3: Double,
            taskScore: Double,
            pts: Double,
            pas: Double
        ): Double {
            val dailyAvg = (h1 + h2 + h3 + taskScore) / 4.0
            val raw = dailyAvg * 0.40 + pts * 0.25 + pas * 0.35
            return (raw * 10.0).roundToInt() / 10.0
        }

        fun computePredicate(finalScore: Double): String = when {
            finalScore >= 90.0 -> "A"
            finalScore >= 80.0 -> "B"
            finalScore >= 70.0 -> "C"
            else -> "D"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class LearningModule(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val className: String = "X-1",
    val subject: String = "Matematika",
    val moduleType: String = "MATERI",
    val description: String = "",
    val dueDateIso: String = "",
    val attachmentLink: String = "",
    val submissionCount: Long = 0L,
    val totalStudents: Long = 32L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val moduleId: String = "",
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Extracurricular(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val coachName: String = "",
    val scheduleDay: String = "Sabtu",
    val scheduleTime: String = "08:00",
    val location: String = "Lapangan SMAN 1 Cilamaya",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EskulRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eskulId: String = "",
    val eskulName: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val className: String = "X-1",
    val dateIso: String = "2026-12-15",
    val semester: String = "Ganjil",
    val attendanceStatus: String = "HADIR",
    val predicate: String = "Baik (B)",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
