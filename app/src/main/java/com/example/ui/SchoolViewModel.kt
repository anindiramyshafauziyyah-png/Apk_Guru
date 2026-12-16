package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicEvent
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.EskulRecord
import com.example.data.Extracurricular
import com.example.data.LearningModule
import com.example.data.ParsedBackupData
import com.example.data.QuizQuestion
import com.example.data.SchoolClass
import com.example.data.SchoolRepository
import com.example.data.SchoolSettings
import com.example.data.StaffMember
import com.example.data.Student
import com.example.data.StudentGrade
import com.example.data.TeacherProfile
import com.example.data.TeacherRegistrationDraft
import com.example.data.TeachingSchedule
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SchoolViewModel(
    private val repository: SchoolRepository,
    val currentUserId: String,
    private val userEmail: String?,
    private val userDisplayName: String?,
    private val registrationDraft: TeacherRegistrationDraft?
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded(currentUserId, userDisplayName, userEmail, registrationDraft)
                .onFailure { err ->
                    _feedbackMessage.value = "Gagal menyiapkan data awal: ${err.localizedMessage ?: "Kesalahan jaringan"}"
                }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(tag: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tag", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val teacherProfile: StateFlow<UiState<TeacherProfile?>> =
        repository.observeTeacherProfile(currentUserId).toUiStateFlow("profil guru")

    val schoolSettings: StateFlow<UiState<SchoolSettings?>> =
        repository.observeSchoolSettings(currentUserId).toUiStateFlow("identitas sekolah")

    val schoolClasses: StateFlow<UiState<List<SchoolClass>>> =
        repository.observeSchoolClasses(currentUserId).toUiStateFlow("data kelas")

    val students: StateFlow<UiState<List<Student>>> =
        repository.observeStudents(currentUserId).toUiStateFlow("data siswa")

    val staff: StateFlow<UiState<List<StaffMember>>> =
        repository.observeStaff(currentUserId).toUiStateFlow("data guru & staf")

    val schedules: StateFlow<UiState<List<TeachingSchedule>>> =
        repository.observeSchedules(currentUserId).toUiStateFlow("jadwal pelajaran")

    val academicEvents: StateFlow<UiState<List<AcademicEvent>>> =
        repository.observeAcademicEvents(currentUserId).toUiStateFlow("kalender akademik")

    val attendances: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeAttendances(currentUserId).toUiStateFlow("absensi siswa")

    val grades: StateFlow<UiState<List<StudentGrade>>> =
        repository.observeGrades(currentUserId).toUiStateFlow("penilaian siswa")

    val learningModules: StateFlow<UiState<List<LearningModule>>> =
        repository.observeLearningModules(currentUserId).toUiStateFlow("pembelajaran online")

    val quizQuestions: StateFlow<UiState<List<QuizQuestion>>> =
        repository.observeQuizQuestions(currentUserId).toUiStateFlow("soal kuis")

    val extracurriculars: StateFlow<UiState<List<Extracurricular>>> =
        repository.observeExtracurriculars(currentUserId).toUiStateFlow("ekstrakurikuler")

    val eskulRecords: StateFlow<UiState<List<EskulRecord>>> =
        repository.observeEskulRecords(currentUserId).toUiStateFlow("absen & nilai eskul")

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun runMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isSaving.value = true
            block()
                .onSuccess { _feedbackMessage.value = successMessage }
                .onFailure { err ->
                    _feedbackMessage.value = "Operasi gagal: ${err.localizedMessage ?: "Periksa koneksi/data"}"
                }
            _isSaving.value = false
        }
    }

    fun updateProfile(
        fullName: String,
        nip: String,
        nuptk: String,
        phone: String,
        subject: String,
        homeroomClass: String,
        extracurricularRole: String,
        bio: String
    ) = runMutation("Profil guru berhasil diperbarui") {
        repository.updateTeacherProfile(
            currentUserId, fullName, nip, nuptk, phone, subject, homeroomClass, extracurricularRole, bio
        )
    }

    fun updateSecurityAndVerification(
        verificationStatus: String,
        verificationDocCode: String,
        pinEnabled: Boolean,
        pinHash: String,
        twoFactorEnabled: Boolean
    ) = runMutation("Keamanan & verifikasi identitas diperbarui") {
        repository.updateTeacherSecurityAndVerification(
            currentUserId, verificationStatus, verificationDocCode, pinEnabled, pinHash, twoFactorEnabled
        )
    }

    fun saveSchoolSettings(settings: SchoolSettings, message: String = "Pengaturan sekolah & tanda tangan disimpan") =
        runMutation(message) {
            repository.saveSchoolSettings(currentUserId, settings)
        }

    fun updateSchoolLogo(base64: String) = runMutation(
        if (base64.isBlank()) "Logo sekolah dikembalikan ke default" else "Logo sekolah berhasil diunggah"
    ) {
        repository.updateSchoolLogoBase64(currentUserId, base64)
    }

    fun saveSchoolClass(schoolClass: SchoolClass) = runMutation("Data kelas ${schoolClass.className} disimpan") {
        repository.saveSchoolClass(currentUserId, schoolClass)
    }

    fun deleteSchoolClass(classId: String) = runMutation("Data kelas dihapus") {
        repository.deleteDocument(currentUserId, "classes", classId)
    }

    fun saveStudent(student: Student) = runMutation("Data siswa disimpan") {
        repository.upsertStudent(currentUserId, student)
    }

    fun importStudents(list: List<Student>) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.importStudentsBatch(currentUserId, list)
                .onSuccess { count -> _feedbackMessage.value = "Berhasil mengimpor $count data siswa" }
                .onFailure { err -> _feedbackMessage.value = "Impor siswa gagal: ${err.localizedMessage ?: "Format tidak valid"}" }
            _isSaving.value = false
        }
    }

    fun importGrades(list: List<StudentGrade>) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.importGradesBatch(currentUserId, list)
                .onSuccess { count -> _feedbackMessage.value = "Berhasil mengimpor $count data nilai" }
                .onFailure { err -> _feedbackMessage.value = "Impor nilai gagal: ${err.localizedMessage ?: "Format tidak valid"}" }
            _isSaving.value = false
        }
    }

    fun importFullBackup(backup: ParsedBackupData) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.importFullBackup(currentUserId, backup)
                .onSuccess { msg -> _feedbackMessage.value = msg }
                .onFailure { err -> _feedbackMessage.value = "Restore data gagal: ${err.localizedMessage ?: "Berkas tidak valid"}" }
            _isSaving.value = false
        }
    }

    fun showMessage(msg: String) {
        _feedbackMessage.value = msg
    }

    fun addStaff(staffMember: StaffMember) = runMutation("Data guru/staf ditambahkan") {
        repository.addStaffMember(currentUserId, staffMember)
    }

    fun saveSchedule(schedule: TeachingSchedule) = runMutation("Jadwal pelajaran disimpan") {
        repository.saveSchedule(currentUserId, schedule)
    }

    fun deleteSchedule(scheduleId: String) = runMutation("Jadwal dihapus") {
        repository.deleteDocument(currentUserId, "schedules", scheduleId)
    }

    fun addAcademicEvent(event: AcademicEvent) = runMutation("Agenda kalender akademik ditambahkan") {
        repository.addAcademicEvent(currentUserId, event)
    }

    fun deleteAcademicEvent(eventId: String) = runMutation("Agenda dihapus") {
        repository.deleteDocument(currentUserId, "academic_events", eventId)
    }

    fun markOneClickAttendance(
        student: Student,
        dateIso: String,
        semester: String,
        status: AttendanceStatus,
        note: String = ""
    ) = runMutation("${student.fullName}: ${status.label}") {
        repository.markOneClickAttendance(currentUserId, student, dateIso, semester, status, note)
    }

    fun markAllPresent(
        students: List<Student>,
        dateIso: String,
        semester: String
    ) = runMutation("Semua siswa (${students.size}) ditandai Hadir") {
        repository.markAllPresentForClass(currentUserId, students, dateIso, semester)
    }

    fun saveStudentGrade(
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
    ) = runMutation("Nilai ${student.fullName} tersimpan") {
        repository.upsertStudentGrade(
            currentUserId, student, subject, semester, h1, h2, h3, taskScore, pts, pas, teacherNote
        )
    }

    fun addLearningModule(module: LearningModule) = runMutation("Modul pembelajaran dipublikasikan") {
        repository.addLearningModule(currentUserId, module)
    }

    fun recordModuleSubmission(module: LearningModule) = runMutation("Pengiriman tugas dicatat") {
        repository.incrementSubmissionCount(currentUserId, module.id, module.submissionCount, module.totalStudents)
    }

    fun addQuizQuestion(question: QuizQuestion) = runMutation("Soal kuis ditambahkan") {
        repository.addQuizQuestion(currentUserId, question)
    }

    fun addExtracurricular(eskul: Extracurricular) = runMutation("Ekstrakurikuler ditambahkan") {
        repository.addExtracurricular(currentUserId, eskul)
    }

    fun saveEskulRecord(
        eskul: Extracurricular,
        student: Student,
        dateIso: String,
        semester: String,
        attendanceStatus: AttendanceStatus,
        predicate: String,
        note: String
    ) = runMutation("Absen & predikat eskul ${student.fullName} disimpan") {
        repository.saveEskulRecord(
            currentUserId, eskul, student, dateIso, semester, attendanceStatus, predicate, note
        )
    }

    private companion object {
        const val TAG = "SchoolViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
