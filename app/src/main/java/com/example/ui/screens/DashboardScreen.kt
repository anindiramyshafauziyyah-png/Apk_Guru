package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.EskulRecord
import com.example.data.LearningModule
import com.example.data.SchoolLogoImage
import com.example.data.SchoolSettings
import com.example.data.Student
import com.example.data.StudentGrade
import com.example.data.TeacherProfile
import com.example.data.TeachingSchedule
import com.example.ui.components.AppIcons
import com.example.ui.components.AttendanceDonutChart
import com.example.ui.components.GlossyCard
import com.example.ui.components.GlossyHeroGradientBox
import com.example.ui.components.GlossyStatTile
import com.example.ui.components.GradeDistributionBarChart
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint

data class QuickNavShortcut(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String
)

private val ShortcutIconShape = RoundedCornerShape(12.dp)

private val DashboardShortcuts: List<QuickNavShortcut> by lazy(LazyThreadSafetyMode.NONE) {
    listOf(
        QuickNavShortcut("Menu Lengkap", "11 Fitur Utama", AppIcons.Verified, RoyalNavy, "menu"),
        QuickNavShortcut("Absen 1-Klik", "H / I / S / A", AppIcons.HowToReg, EmeraldPresent, "attendance"),
        QuickNavShortcut("Penilaian", "H1-H3, PTS, PAS", AppIcons.Assessment, RoyalNavy, "grades"),
        QuickNavShortcut("Jadwal & Kalender", "Agenda Akademik", AppIcons.CalendarMonth, AzurePermit, "schedule"),
        QuickNavShortcut("Perangkat & Belajar", "RPP, Materi, Kuis", AppIcons.MenuBook, AcademicGold, "learning"),
        QuickNavShortcut("Pembina Eskul", "Absen & Predikat", AppIcons.EmojiEvents, Color(0xFF7C3AED), "eskul"),
        QuickNavShortcut("Sekolah, Kelas, Guru", "Siswa & Logo", AppIcons.Groups, Color(0xFF0D9488), "directory"),
        QuickNavShortcut("Import & Export", "CSV & Backup JSON", AppIcons.Assignment, Color(0xFF0284C7), "data_transfer"),
        QuickNavShortcut("Laporan Resmi", "TTD Kepsek & Guru", AppIcons.PictureAsPdf, Color(0xFFBE123C), "reports"),
        QuickNavShortcut("Profil Guru", "Akun & Verifikasi", Icons.Default.AccountCircle, Color(0xFF334155), "profile")
    )
}

private data class AttendanceKpi(
    val hadir: Int,
    val izin: Int,
    val sakit: Int,
    val alfa: Int,
    val hadirPct: Int
)

private data class GradeKpi(
    val avgFinal: Double,
    val avgH1: Double,
    val avgH2: Double,
    val avgH3: Double,
    val avgPts: Double,
    val avgPas: Double
)

@Composable
fun DashboardScreen(
    teacher: TeacherProfile?,
    school: SchoolSettings?,
    students: List<Student>,
    schedules: List<TeachingSchedule>,
    attendances: List<AttendanceRecord>,
    grades: List<StudentGrade>,
    modules: List<LearningModule>,
    eskulRecords: List<EskulRecord>,
    onNavigate: (String) -> Unit
) {
    val attKpi = remember(attendances) {
        var h = 0
        var i = 0
        var s = 0
        var a = 0
        for (rec in attendances) {
            when (rec.status) {
                AttendanceStatus.HADIR.name -> h++
                AttendanceStatus.IZIN.name -> i++
                AttendanceStatus.SAKIT.name -> s++
                AttendanceStatus.ALFA.name -> a++
            }
        }
        val pct = if (attendances.isEmpty()) 0 else (h * 100) / attendances.size.coerceAtLeast(1)
        AttendanceKpi(h, i, s, a, pct)
    }

    val gradeKpi = remember(grades) {
        if (grades.isEmpty()) {
            GradeKpi(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        } else {
            var sFin = 0.0
            var sH1 = 0.0
            var sH2 = 0.0
            var sH3 = 0.0
            var sPts = 0.0
            var sPas = 0.0
            for (g in grades) {
                sFin += g.finalScore
                sH1 += g.h1
                sH2 += g.h2
                sH3 += g.h3
                sPts += g.pts
                sPas += g.pas
            }
            val n = grades.size.toDouble()
            GradeKpi(sFin / n, sH1 / n, sH2 / n, sH3 / n, sPts / n, sPas / n)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hero") {
            GlossyHeroGradientBox(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.24f)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(54.dp)
                            ) {
                                SchoolLogoImage(
                                    customLogoBase64 = school?.customLogoBase64,
                                    contentDescription = "Logo ${school?.schoolName ?: "SMAN 1 Cilamaya"}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().padding(3.dp).clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = school?.schoolName ?: "SMA NEGERI 1 CILAMAYA",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "NPSN ${school?.npsn ?: "20217787"} • TA ${school?.academicYear ?: "2026/2027"} (${school?.activeSemester ?: "Ganjil"})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable { onNavigate("profile") }
                                .testTag("hero_profile_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Profil Guru",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Selamat bertugas,",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = teacher?.fullName?.ifBlank { "Pendidik SMAN 1 Cilamaya" } ?: "Pendidik SMAN 1 Cilamaya",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (teacher?.verificationStatus == "TERVERIFIKASI") {
                            Icon(
                                imageVector = AppIcons.Verified,
                                contentDescription = "Terverifikasi",
                                tint = LuminousGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(
                            text = teacher?.subject?.ifBlank { "Matematika" } ?: "Matematika",
                            backgroundColor = GoldSoft,
                            contentColor = AcademicGold
                        )
                        if (!teacher?.homeroomClass.isNullOrBlank()) {
                            StatusBadge(
                                text = "Wali ${teacher.homeroomClass}",
                                backgroundColor = SkyTint,
                                contentColor = RoyalNavy
                            )
                        }
                        StatusBadge(
                            text = if (teacher?.verificationStatus == "TERVERIFIKASI") "TERVERIFIKASI" else "PROSES",
                            backgroundColor = EmeraldSoft,
                            contentColor = EmeraldPresent
                        )
                    }
                }
            }
        }

        // Quick Module Strip
        item(key = "shortcuts") {
            Text(
                text = "Menu Cepat Administrasi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(DashboardShortcuts, key = { it.route }) { item ->
                    GlossyCard(
                        onClick = { onNavigate(item.route) },
                        modifier = Modifier
                            .width(138.dp)
                            .testTag("shortcut_${item.route}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(ShortcutIconShape)
                                .background(item.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Real-time KPI Grid
        item(key = "kpi_grid") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossyStatTile(
                    title = "Kehadiran",
                    value = "${attKpi.hadirPct}%",
                    subtitle = "${attKpi.hadir} dari ${attendances.size} tercatat",
                    icon = AppIcons.HowToReg,
                    accentColor = EmeraldPresent,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("attendance") }
                )
                GlossyStatTile(
                    title = "Rata-Rata Nilai",
                    value = String.format(java.util.Locale.US, "%.1f", gradeKpi.avgFinal),
                    subtitle = "${grades.size} rapor terpadu",
                    icon = AppIcons.Assessment,
                    accentColor = RoyalNavy,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("grades") }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossyStatTile(
                    title = "Total Siswa",
                    value = "${students.size}",
                    subtitle = "Kelas X, XI, XII",
                    icon = AppIcons.School,
                    accentColor = AzurePermit,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("directory") }
                )
                GlossyStatTile(
                    title = "Modul & Eskul",
                    value = "${modules.size} / ${eskulRecords.size}",
                    subtitle = "Aktif & dibina",
                    icon = AppIcons.Assignment,
                    accentColor = AcademicGold,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("learning") }
                )
            }
        }

        // Real-time Attendance Analytics Chart
        item(key = "att_chart") {
            GlossyCard(onClick = { onNavigate("attendance") }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Grafik Kehadiran Real-Time",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Rekap otomatis Hadir, Izin, Sakit, Alfa",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(
                        text = "LIVE",
                        backgroundColor = EmeraldSoft,
                        contentColor = EmeraldPresent
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                AttendanceDonutChart(
                    hadir = attKpi.hadir,
                    izin = attKpi.izin,
                    sakit = attKpi.sakit,
                    alfa = attKpi.alfa
                )
            }
        }

        // Grade Distribution Chart
        item(key = "grade_chart") {
            GlossyCard(onClick = { onNavigate("grades") }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Statistik Penilaian Digital",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Rata-rata H1, H2, H3, PTS & PAS/ASAS",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(
                        text = "E-RAPOR",
                        backgroundColor = GoldSoft,
                        contentColor = AcademicGold
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                GradeDistributionBarChart(
                    avgH1 = gradeKpi.avgH1,
                    avgH2 = gradeKpi.avgH2,
                    avgH3 = gradeKpi.avgH3,
                    avgPts = gradeKpi.avgPts,
                    avgPas = gradeKpi.avgPas
                )
            }
        }

        // Schedule Preview
        item(key = "schedule_preview") {
            GlossyCard(onClick = { onNavigate("schedule") }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(AppIcons.Schedule, contentDescription = null, tint = RoyalNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Jadwal Mengajar Terdekat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Lihat Semua",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalNavy,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (schedules.isEmpty()) {
                    Text(
                        text = "Belum ada jadwal tersimpan. Ketuk untuk menambah jadwal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    schedules.take(3).forEach { sch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${sch.dayOfWeek} • ${sch.startTime} - ${sch.endTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AcademicGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${sch.subject} (${sch.className})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            StatusBadge(
                                text = sch.room,
                                backgroundColor = SkyTint,
                                contentColor = RoyalNavy
                            )
                        }
                    }
                }
            }
        }
    }
}
