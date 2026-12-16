package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.AcademicEvent
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.EskulRecord
import com.example.data.Extracurricular
import com.example.data.LearningModule
import com.example.data.QuizQuestion
import com.example.data.SchoolClass
import com.example.data.SchoolSettings
import com.example.data.StaffMember
import com.example.data.Student
import com.example.data.StudentGrade
import com.example.data.TeacherProfile
import com.example.data.TeachingSchedule
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.SessionPinUnlockOverlay
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DataTransferScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.EskulScreen
import com.example.ui.screens.GradesScreen
import com.example.ui.screens.LearningScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ScheduleCalendarScreen
import com.example.ui.screens.TeacherProfileScreen
import com.example.ui.theme.AdminGuruTheme
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FeatureScreensRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleSchool = SchoolSettings(
        id = "school",
        schoolName = "SMA NEGERI 1 CILAMAYA",
        npsn = "20217787",
        principalName = "Drs. H. Ahmad Fauzi, M.Pd.",
        subjectTeacherName = "Dra. Siti Aminah, M.Pd.",
        activeSemester = "Ganjil"
    )

    private val sampleTeacher = TeacherProfile(
        id = "teacher",
        userId = "uid_1",
        fullName = "Dra. Siti Aminah, M.Pd.",
        email = "siti@sman1cilamaya.sch.id",
        nip = "198506152010012004",
        subject = "Matematika",
        homeroomClass = "XI-1",
        verificationStatus = "TERVERIFIKASI",
        verificationDocCode = "SK-SMAN1-2026"
    )

    private val sampleStudents = listOf(
        Student(id = "stu1", nis = "242510001", fullName = "Anindira Mysha", className = "X-1", gradeLevel = "X", gender = "P"),
        Student(id = "stu2", nis = "232410011", fullName = "Hendra Wijaya", className = "XI-1", gradeLevel = "XI", gender = "L")
    )

    @Before
    fun ensureFirebaseInitialized() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            val initialized = FirebaseApp.initializeApp(ctx)
            if (initialized == null) {
                val fallbackOptions = com.google.firebase.FirebaseOptions.Builder()
                    .setApplicationId("1:000000000000:android:0000000000000000")
                    .setApiKey("AIzaSyDummyKeyForLocalRobolectricTestOnly")
                    .setProjectId("dummy-test-project")
                    .build()
                FirebaseApp.initializeApp(ctx, fallbackOptions)
            }
        }
    }

    @Test
    fun `auth screen supports pin text input inline keypad validation and tabs`() {
        composeRule.setContent {
            AdminGuruTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }

        // Click PIN input and type digits
        composeRule.onNodeWithTag("login_pin_input").performClick()
        composeRule.onNodeWithTag("login_pin_input").performTextInput("12")

        // Open inline keypad and append digits + backspace + clear
        composeRule.onNodeWithTag("toggle_pin_keypad_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("inline_pin_keypad").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("pin_key_3").performScrollTo().performClick()
        composeRule.onNodeWithTag("pin_key_4").performScrollTo().performClick()
        composeRule.onNodeWithTag("pin_key_DEL").performScrollTo().performClick()

        // Toggle visibility
        composeRule.onNodeWithTag("toggle_pin_visibility_button").performScrollTo().performClick()

        // Partial 3-digit PIN must show clear validation error on Login button click
        composeRule.onNodeWithTag("login_google_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()

        // Clear PIN using keypad C button
        composeRule.onNodeWithTag("pin_key_C").performScrollTo().performClick()

        // Switch to Daftar Guru tab and check validation + IME Next/Done action
        composeRule.onNodeWithTag("auth_tab_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("register_google_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()

        // Pressing Next on reg_name_input and Done on reg_phone_input must validate/advance smoothly
        composeRule.onNodeWithTag("reg_name_input").performScrollTo().performClick()
        composeRule.onNodeWithTag("reg_name_input").performImeAction()
        composeRule.onNodeWithTag("reg_phone_input").performScrollTo().performClick()
        composeRule.onNodeWithTag("reg_phone_input").performImeAction()
        composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()

        // Switch to Pemulihan tab and test reset local PIN + verification
        composeRule.onNodeWithTag("auth_tab_2").performScrollTo().performClick()
        composeRule.onNodeWithTag("reset_local_pin_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_info_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("verify_recovery_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_info_banner").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `session pin unlock overlay rejects wrong pin and unlocks on exact 6 digits`() {
        var unlocked = false
        composeRule.setContent {
            AdminGuruTheme {
                SessionPinUnlockOverlay(
                    expectedPin = "654321",
                    teacherName = "Dra. Siti Aminah",
                    onUnlocked = { unlocked = true },
                    onSignOutFallback = {}
                )
            }
        }

        // Wrong 6-digit PIN
        repeat(6) { composeRule.onNodeWithTag("pin_key_1").performScrollTo().performClick() }
        composeRule.onNodeWithText("PIN salah. Coba lagi.").performScrollTo().assertIsDisplayed()
        assertTrue(!unlocked)

        // Correct 6-digit PIN
        listOf("6", "5", "4", "3", "2", "1").forEach { digit ->
            composeRule.onNodeWithTag("pin_key_$digit").performScrollTo().performClick()
        }
        assertTrue(unlocked)
    }

    @Test
    fun `menu screen exposes all 11 required features and teacher profile`() {
        val clicked = mutableListOf<String>()
        composeRule.setContent {
            AdminGuruTheme {
                MenuScreen(
                    school = sampleSchool,
                    classCount = 6,
                    studentCount = 16,
                    staffCount = 7,
                    gradeCount = 7,
                    attendanceCount = 12,
                    moduleCount = 4,
                    scheduleCount = 7,
                    eskulRecordCount = 3,
                    onOpenSchoolProfile = { clicked.add("school") },
                    onOpenStaff = { clicked.add("staff") },
                    onOpenStudents = { clicked.add("students") },
                    onOpenClasses = { clicked.add("classes") },
                    onOpenGrades = { clicked.add("grades") },
                    onOpenAttendance = { clicked.add("attendance") },
                    onOpenPerangkat = { clicked.add("perangkat") },
                    onOpenSchedule = { clicked.add("schedule") },
                    onOpenDataTransfer = { clicked.add("transfer") },
                    onOpenReports = { clicked.add("reports") },
                    onOpenEskul = { clicked.add("eskul") },
                    onOpenTeacherProfile = { clicked.add("profile") }
                )
            }
        }

        val allTags = listOf(
            "menu_item_school_logo",
            "menu_item_staff",
            "menu_item_students",
            "menu_item_classes",
            "menu_item_grade_data",
            "menu_item_attendance",
            "menu_item_assessment",
            "menu_item_perangkat_jadwal",
            "menu_item_data_transfer",
            "menu_item_reports",
            "menu_item_eskul",
            "menu_item_teacher_profile"
        )

        allTags.forEach { tag ->
            composeRule.onNodeWithTag("menu_screen").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag).performClick()
        }

        assertEquals(
            listOf("school", "staff", "students", "classes", "grades", "attendance", "grades", "perangkat", "transfer", "reports", "eskul", "profile"),
            clicked
        )
    }

    @Test
    fun `dashboard renders school stats and navigates via shortcuts`() {
        var navigatedRoute = ""
        composeRule.setContent {
            AdminGuruTheme {
                DashboardScreen(
                    teacher = sampleTeacher,
                    school = sampleSchool,
                    students = sampleStudents,
                    schedules = listOf(TeachingSchedule(id = "s1", dayOfWeek = "Senin", startTime = "07:15", endTime = "08:45", subject = "Matematika", className = "X-1")),
                    attendances = listOf(AttendanceRecord(id = "a1", studentId = "stu1", status = "HADIR")),
                    grades = listOf(StudentGrade(id = "g1", studentId = "stu1", finalScore = 90.0)),
                    modules = listOf(LearningModule(id = "m1", title = "Modul 1")),
                    eskulRecords = listOf(EskulRecord(id = "e1", studentId = "stu1")),
                    onNavigate = { navigatedRoute = it }
                )
            }
        }

        composeRule.onNodeWithText("SMA NEGERI 1 CILAMAYA").assertIsDisplayed()
        composeRule.onNodeWithTag("shortcut_attendance").performClick()
        assertEquals("attendance", navigatedRoute)
    }

    @Test
    fun `attendance screen supports one click status and validates date format`() {
        var lastStatus: AttendanceStatus? = null
        var markedAllCount = 0
        composeRule.setContent {
            AdminGuruTheme {
                AttendanceScreen(
                    students = sampleStudents,
                    attendances = emptyList(),
                    school = sampleSchool,
                    onMarkAttendance = { _, _, _, status -> lastStatus = status },
                    onMarkAllPresent = { list, _, _ -> markedAllCount = list.size }
                )
            }
        }

        composeRule.onNodeWithTag("attendance_screen").performScrollToNode(hasTestTag("attendance_student_stu1"))
        composeRule.onNodeWithTag("att_btn_stu1_HADIR").performScrollTo().performClick()
        assertEquals(AttendanceStatus.HADIR, lastStatus)
        composeRule.onNodeWithTag("att_btn_stu1_IZIN").performScrollTo().performClick()
        assertEquals(AttendanceStatus.IZIN, lastStatus)
        composeRule.onNodeWithTag("att_btn_stu1_SAKIT").performScrollTo().performClick()
        assertEquals(AttendanceStatus.SAKIT, lastStatus)
        composeRule.onNodeWithTag("att_btn_stu1_ALFA").performScrollTo().performClick()
        assertEquals(AttendanceStatus.ALFA, lastStatus)

        composeRule.onNodeWithTag("attendance_screen").performScrollToNode(hasTestTag("mark_all_present_button"))
        composeRule.onNodeWithTag("mark_all_present_button").performScrollTo().assertIsEnabled().performClick()
        assertEquals(2, markedAllCount)

        // Invalid date disables action
        composeRule.onNodeWithTag("attendance_date_input").performScrollTo().performTextReplacement("2026-12")
        composeRule.onNodeWithTag("mark_all_present_button").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun `grades screen filters by active subject and saves updated score`() {
        var savedSubject = ""
        var savedFinal = 0.0
        val grades = listOf(
            StudentGrade(id = "g_mat", studentId = "stu1", studentName = "Anindira Mysha", subject = "Matematika", semester = "Ganjil", h1 = 92.0, h2 = 92.0, h3 = 92.0, taskScore = 92.0, pts = 92.0, pas = 94.0, finalScore = 92.7, predicate = "A"),
            StudentGrade(id = "g_fis", studentId = "stu1", studentName = "Anindira Mysha", subject = "Fisika", semester = "Ganjil", h1 = 76.0, h2 = 76.0, h3 = 76.0, taskScore = 76.0, pts = 76.0, pas = 76.0, finalScore = 76.0, predicate = "C")
        )

        composeRule.setContent {
            AdminGuruTheme {
                GradesScreen(
                    students = sampleStudents.take(1),
                    grades = grades,
                    teacher = sampleTeacher,
                    school = sampleSchool,
                    onSaveGrade = { _, subj, _, h1, h2, h3, task, pts, pas, _ ->
                        savedSubject = subj
                        savedFinal = StudentGrade.computeFinalScore(h1, h2, h3, task, pts, pas)
                    }
                )
            }
        }

        // Initially filtered by teacher subject ("Matematika")
        composeRule.onNodeWithTag("grades_screen").performScrollToNode(hasText("Rapor 92.7 (A)"))
        composeRule.onNodeWithText("Rapor 92.7 (A)").performScrollTo().assertIsDisplayed()

        // Switch subject to Fisika and verify it shows Fisika grade instead of Matematika
        composeRule.onNodeWithTag("grades_screen").performScrollToNode(hasText("Mata Pelajaran Penilaian"))
        composeRule.onNodeWithText("Mata Pelajaran Penilaian").performScrollTo().performTextReplacement("Fisika")
        composeRule.onNodeWithTag("grades_screen").performScrollToNode(hasText("Rapor 76.0 (C)"))
        composeRule.onNodeWithText("Rapor 76.0 (C)").performScrollTo().assertIsDisplayed()

        // Edit and save grade
        composeRule.onNodeWithTag("edit_grade_stu1").performScrollTo().performClick()
        composeRule.onNodeWithText("Simpan Nilai").performClick()
        assertEquals("Fisika", savedSubject)
        assertTrue(savedFinal > 0.0)
    }

    @Test
    fun `schedule calendar screen updates selected date and adds schedule and event`() {
        var addedSchedule: TeachingSchedule? = null
        var addedEvent: AcademicEvent? = null
        composeRule.setContent {
            AdminGuruTheme {
                ScheduleCalendarScreen(
                    schedules = emptyList(),
                    events = emptyList(),
                    onSaveSchedule = { addedSchedule = it },
                    onDeleteSchedule = {},
                    onAddEvent = { addedEvent = it },
                    onDeleteEvent = {}
                )
            }
        }

        composeRule.onNodeWithTag("calendar_day_20").performClick()
        composeRule.onNodeWithText("Tanggal terpilih: 2026-12-20").assertIsDisplayed()

        composeRule.onNodeWithTag("add_schedule_button").performClick()
        composeRule.onNodeWithText("Simpan").performClick()
        assertNotNull(addedSchedule)

        composeRule.onNodeWithTag("add_event_button").performClick()
        composeRule.onNodeWithText("Judul Agenda").performTextInput("Ujian Praktek")
        composeRule.onNodeWithText("Simpan").performClick()
        assertEquals("Ujian Praktek", addedEvent?.title)
        assertEquals("2026-12-20", addedEvent?.dateIso)
    }

    @Test
    fun `learning screen supports interactive quiz scoring retake and adding modules`() {
        var createdModule: LearningModule? = null
        val quizMod = LearningModule(id = "mod_q", title = "Kuis ASAS", moduleType = "KUIS", subject = "Matematika")
        val questions = listOf(
            QuizQuestion(id = "q1", moduleId = "mod_q", questionText = "2 + 2 = ?", optionA = "3", optionB = "4", optionC = "5", optionD = "6", correctIndex = 1L)
        )

        composeRule.setContent {
            AdminGuruTheme {
                LearningScreen(
                    initialTab = "KUIS",
                    modules = listOf(quizMod),
                    quizQuestions = questions,
                    teacher = sampleTeacher,
                    onAddModule = { createdModule = it },
                    onRecordSubmission = {},
                    onAddQuizQuestion = {}
                )
            }
        }

        // Open quiz, answer correctly, compute score, then retake
        composeRule.onNodeWithTag("run_quiz_mod_q").performClick()
        composeRule.onNodeWithText("4").performClick()
        composeRule.onNodeWithText("Selesai & Hitung Nilai").performClick()
        composeRule.onNodeWithText("Skor Kuis Interaktif: 100 / 100 (1 dari 1 benar)").assertIsDisplayed()
        composeRule.onNodeWithText("Ulangi Kuis").performClick()
        composeRule.onNodeWithText("Selesai & Hitung Nilai").assertIsDisplayed()
        composeRule.onNodeWithText("Batal").performClick()

        // Create module
        composeRule.onNodeWithTag("add_module_button").performClick()
        composeRule.onNodeWithText("Judul Materi / Tugas / Kuis").performTextInput("RPP Modul Ajar")
        composeRule.onNodeWithText("Publikasikan").performClick()
        assertEquals("RPP Modul Ajar", createdModule?.title)
    }

    @Test
    fun `directory screen covers students classes staff and school logo tabs`() {
        var addedStudent: Student? = null
        var savedClass: SchoolClass? = null
        var addedStaff: StaffMember? = null
        var updatedSchool: SchoolSettings? = null

        composeRule.setContent {
            AdminGuruTheme {
                DirectoryScreen(
                    initialSection = 0,
                    classes = listOf(SchoolClass(id = "c1", className = "X-1", gradeLevel = "X")),
                    students = sampleStudents,
                    staff = listOf(StaffMember(id = "st1", fullName = "Budi Santoso", role = "Guru Mapel", subjectOrUnit = "Penjas")),
                    school = sampleSchool,
                    onAddStudent = { addedStudent = it },
                    onImportStudents = {},
                    onSaveSchoolClass = { savedClass = it },
                    onDeleteSchoolClass = {},
                    onAddStaff = { addedStaff = it },
                    onUpdateSchoolSettings = { updatedSchool = it },
                    onUpdateSchoolLogo = {},
                    onShowMessage = {}
                )
            }
        }

        // Student tab
        composeRule.onNodeWithTag("add_student_button").performClick()
        composeRule.onNodeWithText("Nama Lengkap Siswa").performTextInput("Rafi Ahmad")
        composeRule.onNodeWithText("NIS").performTextInput("252610099")
        composeRule.onNodeWithText("Simpan").performClick()
        assertEquals("Rafi Ahmad", addedStudent?.fullName)

        // Class tab
        composeRule.onNodeWithTag("dir_tab_1").performClick()
        composeRule.onNodeWithTag("add_class_button").performClick()
        composeRule.onNodeWithText("Nama Kelas (misal: X-3)").performTextInput("X-3")
        composeRule.onNodeWithText("Simpan").performClick()
        assertEquals("X-3", savedClass?.className)

        // Staff tab
        composeRule.onNodeWithTag("dir_tab_2").performClick()
        composeRule.onNodeWithTag("add_staff_button").performClick()
        composeRule.onNodeWithText("Nama Lengkap & Gelar").performTextInput("Dewi Sartika, S.Pd.")
        composeRule.onNodeWithText("Mata Pelajaran / Unit").performTextInput("Kimia")
        composeRule.onNodeWithText("Simpan").performClick()
        assertEquals("Dewi Sartika, S.Pd.", addedStaff?.fullName)

        // School & Logo tab
        composeRule.onNodeWithTag("dir_tab_3").performClick()
        composeRule.onNodeWithTag("directory_screen").performScrollToNode(hasTestTag("upload_school_logo_button"))
        composeRule.onNodeWithTag("upload_school_logo_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("directory_screen").performScrollToNode(hasTestTag("edit_school_data_button"))
        composeRule.onNodeWithTag("edit_school_data_button").performScrollTo().performClick()
        composeRule.onNodeWithText("Simpan Data").performClick()
        assertNotNull(updatedSchool)
    }

    @Test
    fun `eskul screen saves predicate and creates new extracurricular`() {
        var addedEskul: Extracurricular? = null
        var savedPredicate = ""
        composeRule.setContent {
            AdminGuruTheme {
                EskulScreen(
                    extracurriculars = listOf(Extracurricular(id = "esk1", name = "Pramuka", coachName = "Budi")),
                    eskulRecords = emptyList(),
                    students = sampleStudents.take(1),
                    school = sampleSchool,
                    onAddExtracurricular = { addedEskul = it },
                    onSaveEskulRecord = { _, _, _, _, _, pred, _ -> savedPredicate = pred }
                )
            }
        }

        composeRule.onNodeWithTag("eskul_screen").performScrollToNode(hasText("Atur Predikat & Catatan Pembina"))
        composeRule.onNodeWithText("Atur Predikat & Catatan Pembina").performScrollTo().performClick()
        composeRule.onNodeWithText("Sangat Baik (A)").performClick()
        composeRule.onNodeWithText("Simpan Penilaian").performClick()
        assertEquals("Sangat Baik (A)", savedPredicate)

        composeRule.onNodeWithTag("eskul_screen").performScrollToNode(hasTestTag("add_eskul_button"))
        composeRule.onNodeWithTag("add_eskul_button").performScrollTo().performClick()
        composeRule.onNodeWithText("Nama Ekstrakurikuler").performTextInput("Basket SMANSA")
        composeRule.onNodeWithText("Simpan").performClick()
        assertEquals("Basket SMANSA", addedEskul?.name)
    }

    @Test
    fun `reports screen shows dual editable signatures and all 4 report tabs`() {
        var updatedSchool: SchoolSettings? = null
        composeRule.setContent {
            AdminGuruTheme {
                ReportsScreen(
                    school = sampleSchool,
                    teacher = sampleTeacher,
                    students = sampleStudents,
                    attendances = emptyList(),
                    grades = emptyList(),
                    eskulRecords = emptyList(),
                    onUpdateSchoolSettings = { updatedSchool = it }
                )
            }
        }

        // Check all 4 tabs
        composeRule.onNodeWithTag("report_tab_1").performClick()
        composeRule.onNodeWithTag("report_tab_2").performClick()
        composeRule.onNodeWithTag("report_tab_3").performClick()
        composeRule.onNodeWithTag("report_tab_0").performClick()

        // Scroll to dual signatures (left Kepala Sekolah, right Guru Mapel)
        composeRule.onNodeWithTag("reports_screen").performScrollToNode(hasTestTag("signature_left_principal"))
        composeRule.onNodeWithTag("signature_left_principal").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("signature_right_teacher").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("reports_screen").performScrollToNode(hasTestTag("edit_kop_button"))
        composeRule.onNodeWithTag("edit_kop_button").performScrollTo().performClick()
        composeRule.onNodeWithText("Simpan Kop & TTD").performClick()
        assertNotNull(updatedSchool)
    }

    @Test
    fun `teacher profile validates 6 digit pin and saves profile`() {
        var savedPin = ""
        var savedName = ""
        composeRule.setContent {
            AdminGuruTheme {
                TeacherProfileScreen(
                    teacher = sampleTeacher,
                    school = sampleSchool,
                    isSaving = false,
                    onSaveProfile = { name, _, _, _, _, _, _, _ -> savedName = name },
                    onUpdateSecurity = { _, _, _, pinHash, _ -> savedPin = pinHash },
                    onSignOut = {}
                )
            }
        }

        composeRule.onNodeWithTag("profile_screen").performScrollToNode(hasTestTag("save_profile_button"))
        composeRule.onNodeWithTag("save_profile_button").performScrollTo().performClick()
        assertEquals("Dra. Siti Aminah, M.Pd.", savedName)

        composeRule.onNodeWithTag("profile_screen").performScrollToNode(hasTestTag("profile_pin_switch"))
        composeRule.onNodeWithTag("profile_pin_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("profile_screen").performScrollToNode(hasTestTag("verify_identity_button"))
        composeRule.onNodeWithTag("verify_identity_button").performScrollTo().performClick()
        composeRule.onNodeWithText("Masukkan tepat 6 digit angka untuk mengaktifkan Kunci PIN").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("profile_screen").performScrollToNode(hasTestTag("profile_pin_field"))
        composeRule.onNodeWithTag("profile_pin_field").performScrollTo().performTextInput("123456")
        composeRule.onNodeWithTag("profile_screen").performScrollToNode(hasTestTag("verify_identity_button"))
        composeRule.onNodeWithTag("verify_identity_button").performScrollTo().performClick()
        assertEquals("123456", savedPin)
    }

    @Test
    fun `data transfer screen renders backup json and csv buttons`() {
        composeRule.setContent {
            AdminGuruTheme {
                DataTransferScreen(
                    school = sampleSchool,
                    teacher = sampleTeacher,
                    classes = emptyList(),
                    students = sampleStudents,
                    staff = emptyList(),
                    schedules = emptyList(),
                    events = emptyList(),
                    attendances = emptyList(),
                    grades = emptyList(),
                    modules = emptyList(),
                    extracurriculars = emptyList(),
                    eskulRecords = emptyList(),
                    onImportStudents = {},
                    onImportGrades = {},
                    onImportFullBackup = {},
                    onShowMessage = {}
                )
            }
        }

        composeRule.onNodeWithTag("export_full_json_button").assertIsDisplayed()
        composeRule.onNodeWithTag("import_full_json_button").assertIsDisplayed()
        composeRule.onNodeWithTag("data_transfer_screen").performScrollToNode(hasTestTag("download_student_template_button"))
        composeRule.onNodeWithTag("download_student_template_button").assertIsDisplayed()
        composeRule.onNodeWithTag("data_transfer_screen").performScrollToNode(hasTestTag("download_grades_template_button"))
        composeRule.onNodeWithTag("download_grades_template_button").assertIsDisplayed()
        composeRule.onNodeWithTag("data_transfer_screen").performScrollToNode(hasTestTag("export_attendance_csv_button"))
        composeRule.onNodeWithTag("export_attendance_csv_button").assertIsDisplayed()
    }
}
