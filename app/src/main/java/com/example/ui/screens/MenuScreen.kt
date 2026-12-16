package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.FilledTonalButton
import com.example.ui.components.AppIcons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SchoolLogoImage
import com.example.data.SchoolSettings
import com.example.ui.components.GlossyCard
import com.example.ui.components.GlossyHeroGradientBox
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.AzurePermit
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SkyTint

data class AdminMenuItem(
    val number: Int,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accentColor: Color,
    val tag: String,
    val onClick: () -> Unit,
    val secondaryActionLabel: String? = null,
    val onSecondaryClick: (() -> Unit)? = null
)

@Composable
fun MenuScreen(
    school: SchoolSettings?,
    classCount: Int,
    studentCount: Int,
    staffCount: Int,
    gradeCount: Int,
    attendanceCount: Int,
    moduleCount: Int,
    scheduleCount: Int,
    eskulRecordCount: Int,
    onOpenSchoolProfile: () -> Unit,
    onOpenStaff: () -> Unit,
    onOpenStudents: () -> Unit,
    onOpenClasses: () -> Unit,
    onOpenGrades: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenPerangkat: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenDataTransfer: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenEskul: () -> Unit,
    onOpenTeacherProfile: () -> Unit
) {
    val currentSchool = school ?: SchoolSettings()

    val menuItems = listOf(
        AdminMenuItem(
            number = 1,
            title = "Data Sekolah & Upload Logo",
            subtitle = "Identitas sekolah, NPSN, alamat & unggah logo resmi",
            badge = if (currentSchool.customLogoBase64.isNotBlank()) "Logo Kustom" else "SMANSA",
            icon = AppIcons.AccountBalance,
            accentColor = RoyalNavy,
            tag = "menu_item_school_logo",
            onClick = onOpenSchoolProfile
        ),
        AdminMenuItem(
            number = 2,
            title = "Data Guru & Staf Pengajar",
            subtitle = "Direktori pendidik, NIP, mapel & wali kelas",
            badge = "$staffCount Guru/Staf",
            icon = AppIcons.Badge,
            accentColor = AzurePermit,
            tag = "menu_item_staff",
            onClick = onOpenStaff
        ),
        AdminMenuItem(
            number = 3,
            title = "Data Siswa (Impor, Export & Unduh)",
            subtitle = "Kelola peserta didik, impor CSV, export & template",
            badge = "$studentCount Siswa",
            icon = AppIcons.School,
            accentColor = Color(0xFF0D9488),
            tag = "menu_item_students",
            onClick = onOpenStudents
        ),
        AdminMenuItem(
            number = 4,
            title = "Data Kelas (X, XI, XII)",
            subtitle = "Rombongan belajar, wali kelas, ruang & kapasitas",
            badge = "$classCount Kelas",
            icon = AppIcons.ClassRoom,
            accentColor = AcademicGold,
            tag = "menu_item_classes",
            onClick = onOpenClasses
        ),
        AdminMenuItem(
            number = 5,
            title = "Data Nilai (Import, Export & Template)",
            subtitle = "Unduh template CSV, impor massal & ekspor data nilai",
            badge = "$gradeCount Data Nilai",
            icon = AppIcons.Grading,
            accentColor = Color(0xFF4F46E5),
            tag = "menu_item_grade_data",
            onClick = onOpenGrades
        ),
        AdminMenuItem(
            number = 6,
            title = "Absen Siswa per Kelas",
            subtitle = "Absensi 1-klik Hadir, Izin, Sakit, Alfa per kelas",
            badge = "$attendanceCount Tercatat",
            icon = AppIcons.HowToReg,
            accentColor = EmeraldPresent,
            tag = "menu_item_attendance",
            onClick = onOpenAttendance
        ),
        AdminMenuItem(
            number = 7,
            title = "Penilaian Siswa",
            subtitle = "Input nilai harian H1-H3, Tugas, PTS, PAS/ASAS & rapor",
            badge = "E-Rapor",
            icon = AppIcons.Assessment,
            accentColor = RoyalNavy,
            tag = "menu_item_assessment",
            onClick = onOpenGrades
        ),
        AdminMenuItem(
            number = 8,
            title = "Perangkat Pembelajaran & Jadwal Ngajar",
            subtitle = "RPP/Modul Ajar, materi, tugas, kuis & jadwal mingguan",
            badge = "$moduleCount Modul • $scheduleCount Jam",
            icon = AppIcons.MenuBook,
            accentColor = Color(0xFFD97706),
            tag = "menu_item_perangkat_jadwal",
            onClick = onOpenPerangkat,
            secondaryActionLabel = "Jadwal Ngajar",
            onSecondaryClick = onOpenSchedule
        ),
        AdminMenuItem(
            number = 9,
            title = "Import & Export Data",
            subtitle = "Pusat cadangan JSON lengkap, CSV siswa, nilai & absensi",
            badge = "CSV & JSON",
            icon = AppIcons.CloudSync,
            accentColor = Color(0xFF0284C7),
            tag = "menu_item_data_transfer",
            onClick = onOpenDataTransfer
        ),
        AdminMenuItem(
            number = 10,
            title = "Laporan (TTD Kiri Kepsek, Kanan Guru Mapel)",
            subtitle = "Cetak PDF dengan kop sekolah & tanda tangan ganda dapat diedit",
            badge = "TTD Ganda",
            icon = AppIcons.PictureAsPdf,
            accentColor = Color(0xFFBE123C),
            tag = "menu_item_reports",
            onClick = onOpenReports
        ),
        AdminMenuItem(
            number = 11,
            title = "Nilai Eskul & Pembina",
            subtitle = "Absensi ekstrakurikuler, predikat keaktifan & ekspor CSV",
            badge = "$eskulRecordCount Catatan",
            icon = AppIcons.EmojiEvents,
            accentColor = Color(0xFF7C3AED),
            tag = "menu_item_eskul",
            onClick = onOpenEskul
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("menu_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlossyHeroGradientBox(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(56.dp)
                    ) {
                        SchoolLogoImage(
                            customLogoBase64 = currentSchool.customLogoBase64,
                            contentDescription = "Logo ${currentSchool.schoolName}",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Menu Administrasi Guru",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${currentSchool.schoolName} • TA ${currentSchool.academicYear}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge("11 Modul Lengkap", GoldSoft, AcademicGold)
                            StatusBadge("Siap Publikasi", EmeraldSoft, EmeraldPresent)
                        }
                    }
                }
            }
        }

        items(menuItems.size) { index ->
            val item = menuItems[index]
            GlossyCard(
                onClick = item.onClick,
                modifier = Modifier.testTag(item.tag)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(item.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = item.accentColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusBadge(
                                text = "${item.number}",
                                backgroundColor = SkyTint,
                                contentColor = RoyalNavy
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusBadge(
                                text = item.badge,
                                backgroundColor = item.accentColor.copy(alpha = 0.12f),
                                contentColor = item.accentColor
                            )
                            if (item.secondaryActionLabel != null && item.onSecondaryClick != null) {
                                FilledTonalButton(
                                    onClick = item.onSecondaryClick,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(AppIcons.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(item.secondaryActionLabel, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Extra quick card for Teacher Account & Security
        item {
            GlossyCard(
                onClick = onOpenTeacherProfile,
                modifier = Modifier.testTag("menu_item_teacher_profile")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RoyalNavy.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = RoyalNavy)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Profil Guru, Akun & Keamanan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Verifikasi identitas, PIN keamanan, 2FA & pengaturan akun",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
    }
}
