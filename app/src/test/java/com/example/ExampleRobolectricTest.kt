package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DataTransferHelper
import com.example.data.SchoolClass
import com.example.data.SchoolSettings
import com.example.data.Student
import com.example.data.StudentGrade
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
    }

    @Test
    fun `grades csv template and parse computes final score and predicate`() {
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
        assertEquals("A", StudentGrade.computePredicate(92.0))
    }
}
