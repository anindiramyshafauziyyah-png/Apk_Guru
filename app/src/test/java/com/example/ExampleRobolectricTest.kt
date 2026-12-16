package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AttendanceRecord
import com.example.data.DataTransferHelper
import com.example.data.EskulRecord
import com.example.data.SchoolClass
import com.example.data.SchoolSettings
import com.example.data.Student
import com.example.data.StudentGrade
import com.example.ui.components.AppIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Admin Guru", appName)
    }

    @Test
    fun `all bundled app icons parse path data without error`() {
        val icons = listOf(
            AppIcons.Assignment,
            AppIcons.Backspace,
            AppIcons.Logout,
            AppIcons.AccountBalance,
            AppIcons.AdminPanelSettings,
            AppIcons.Assessment,
            AppIcons.Badge,
            AppIcons.CalendarMonth,
            AppIcons.CalendarToday,
            AppIcons.ClassRoom,
            AppIcons.CloudDownload,
            AppIcons.CloudSync,
            AppIcons.Dashboard,
            AppIcons.DeleteOutline,
            AppIcons.Description,
            AppIcons.Dialpad,
            AppIcons.DoneAll,
            AppIcons.Download,
            AppIcons.EmojiEvents,
            AppIcons.Event,
            AppIcons.FileUpload,
            AppIcons.Grading,
            AppIcons.GridView,
            AppIcons.Groups,
            AppIcons.HowToReg,
            AppIcons.Key,
            AppIcons.LockReset,
            AppIcons.MenuBook,
            AppIcons.PersonAdd,
            AppIcons.PhotoLibrary,
            AppIcons.PictureAsPdf,
            AppIcons.Print,
            AppIcons.Quiz,
            AppIcons.RestartAlt,
            AppIcons.Room,
            AppIcons.Save,
            AppIcons.Schedule,
            AppIcons.School,
            AppIcons.Security,
            AppIcons.Shield,
            AppIcons.TableChart,
            AppIcons.Verified,
            AppIcons.VerifiedUser,
            AppIcons.Visibility,
            AppIcons.VisibilityOff
        )
        assertEquals(45, icons.size)
        icons.forEach { vector ->
            assertTrue("Icon ${vector.name} has empty root", vector.root.size > 0)
        }
    }

    @Test
    fun `student csv export and parse roundtrip`() {
        val sample = listOf(
            Student(
                id = "stu_1",
                nis = "252610001",
                nisn = "0091112223",
                fullName = "Anindira Mysha",
                className = "X-1",
                gradeLevel = "X",
                gender = "P",
                parentPhone = "081234567890"
            )
        )
        val csv = DataTransferHelper.exportStudentsCsv(sample)
        val parsed = DataTransferHelper.parseStudentsCsv(csv)
        assertEquals(1, parsed.size)
        assertEquals("252610001", parsed.first().nis)
        assertEquals("Anindira Mysha", parsed.first().fullName)
        assertEquals("X", parsed.first().gradeLevel)
        assertEquals("P", parsed.first().gender)

        // Semicolon delimited Excel Indonesia format + template check
        val template = DataTransferHelper.buildStudentTemplateCsv()
        assertTrue(DataTransferHelper.parseStudentsCsv(template).isNotEmpty())
        val semiParsed = DataTransferHelper.parseStudentsCsv("NIS;NISN;Nama Lengkap;Kelas;Tingkat;L/P;No HP Orang Tua\n252610077;0099887766;Budi, S.;XI-2;XI;L;0811223344")
        assertEquals(1, semiParsed.size)
        assertEquals("Budi, S.", semiParsed.first().fullName)
    }

    @Test
    fun `grades csv template and boundary predicates compute accurately`() {
        val students = listOf(
            Student(id = "stu_1", nis = "252610001", fullName = "Bagas Pratama", className = "XI-1", gradeLevel = "XI")
        )
        val template = DataTransferHelper.buildGradesTemplateCsv(students, "Matematika", "Ganjil")
        val parsed = DataTransferHelper.parseGradesCsv(template, students, "Matematika", "Ganjil")
        assertEquals(1, parsed.size)
        assertEquals("stu_1", parsed.first().studentId)
        assertEquals("Bagas Pratama", parsed.first().studentName)
        assertTrue(parsed.first().finalScore > 80.0)
        assertEquals("B", parsed.first().predicate)

        assertEquals("A", StudentGrade.computePredicate(100.0))
        assertEquals("A", StudentGrade.computePredicate(90.0))
        assertEquals("B", StudentGrade.computePredicate(89.9))
        assertEquals("B", StudentGrade.computePredicate(80.0))
        assertEquals("C", StudentGrade.computePredicate(70.0))
        assertEquals("D", StudentGrade.computePredicate(69.9))
        assertEquals(100.0, StudentGrade.computeFinalScore(100.0, 100.0, 100.0, 100.0, 100.0, 100.0), 0.01)
    }

    @Test
    fun `attendance and eskul csv exports include all fields`() {
        val attCsv = DataTransferHelper.exportAttendanceCsv(
            listOf(
                AttendanceRecord(
                    id = "att_1",
                    studentId = "stu_1",
                    studentName = "Anindira Mysha",
                    className = "X-1",
                    dateIso = "2026-12-16",
                    semester = "Ganjil",
                    status = "HADIR",
                    note = "Tepat waktu"
                )
            )
        )
        assertTrue(attCsv.contains("Anindira Mysha"))
        assertTrue(attCsv.contains("HADIR"))

        val eskulCsv = DataTransferHelper.exportEskulCsv(
            listOf(
                EskulRecord(
                    id = "esk_1",
                    eskulName = "Pramuka",
                    studentName = "Anindira Mysha",
                    className = "X-1",
                    semester = "Ganjil",
                    predicate = "Sangat Baik (A)",
                    note = "Aktif memimpin regu"
                )
            )
        )
        assertTrue(eskulCsv.contains("Pramuka"))
        assertTrue(eskulCsv.contains("Sangat Baik (A)"))
    }

    @Test
    fun `full backup json export and parse preserves dual signatures and classes`() {
        val school = SchoolSettings(
            schoolName = "SMA NEGERI 1 CILAMAYA",
            principalName = "Drs. H. Ahmad Fauzi, M.Pd.",
            subjectTeacherName = "Dra. Siti Aminah, M.Pd."
        )
        val classes = listOf(SchoolClass(className = "X-1", gradeLevel = "X", major = "Kurikulum Merdeka"))
        val json = DataTransferHelper.buildFullBackupJson(
            school = school,
            classes = classes,
            students = emptyList(),
            staff = emptyList(),
            schedules = emptyList(),
            events = emptyList(),
            grades = emptyList(),
            modules = emptyList(),
            extracurriculars = emptyList()
        )
        val parsed = DataTransferHelper.parseFullBackupJson(json).getOrThrow()
        assertEquals("SMA NEGERI 1 CILAMAYA", parsed.school?.schoolName)
        assertEquals("Dra. Siti Aminah, M.Pd.", parsed.school?.subjectTeacherName)
        assertEquals(1, parsed.classes.size)
        assertEquals("X-1", parsed.classes.first().className)
    }
}
