package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import com.example.ui.components.AppIcons
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.SchoolLogoImage
import com.example.data.SchoolSettings
import com.example.data.TeacherProfile
import com.example.ui.auth.LocalPinStorage
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CrimsonAlfa
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalNavy

@Composable
fun TeacherProfileScreen(
    teacher: TeacherProfile?,
    school: SchoolSettings?,
    isSaving: Boolean,
    onSaveProfile: (
        fullName: String,
        nip: String,
        nuptk: String,
        phone: String,
        subject: String,
        homeroomClass: String,
        extracurricularRole: String,
        bio: String
    ) -> Unit,
    onUpdateSecurity: (
        verificationStatus: String,
        verificationDocCode: String,
        pinEnabled: Boolean,
        pinHash: String,
        twoFactorEnabled: Boolean
    ) -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember(teacher) { mutableStateOf(teacher?.fullName ?: "") }
    var nip by remember(teacher) { mutableStateOf(teacher?.nip ?: "") }
    var nuptk by remember(teacher) { mutableStateOf(teacher?.nuptk ?: "") }
    var phone by remember(teacher) { mutableStateOf(teacher?.phone ?: "") }
    var subject by remember(teacher) { mutableStateOf(teacher?.subject ?: "") }
    var homeroomClass by remember(teacher) { mutableStateOf(teacher?.homeroomClass ?: "") }
    var extracurricularRole by remember(teacher) { mutableStateOf(teacher?.extracurricularRole ?: "") }
    var bio by remember(teacher) { mutableStateOf(teacher?.bio ?: "") }

    val context = LocalContext.current
    var docCode by remember(teacher) { mutableStateOf(teacher?.verificationDocCode ?: "") }
    var pinEnabled by remember(teacher) { mutableStateOf(teacher?.pinEnabled ?: false) }
    var pinCode by remember(teacher) { mutableStateOf(teacher?.pinHash ?: "") }
    var showPin by remember { mutableStateOf(false) }
    var twoFactorEnabled by remember(teacher) { mutableStateOf(teacher?.twoFactorEnabled ?: true) }
    var profileError by remember { mutableStateOf<String?>(null) }
    var securityError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        item {
            GlossyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = RoyalNavy.copy(alpha = 0.1f),
                        modifier = Modifier.size(64.dp)
                    ) {
                        SchoolLogoImage(
                            customLogoBase64 = school?.customLogoBase64,
                            contentDescription = "Logo ${school?.schoolName ?: "SMAN 1 Cilamaya"}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().padding(4.dp).clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = teacher?.fullName?.ifBlank { "Profil Guru" } ?: "Profil Guru",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = teacher?.email ?: "-",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val verified = teacher?.verificationStatus == "TERVERIFIKASI"
                        StatusBadge(
                            text = if (verified) "IDENTITAS TERVERIFIKASI" else teacher?.verificationStatus ?: "MENUNGGU",
                            backgroundColor = if (verified) EmeraldSoft else GoldSoft,
                            contentColor = if (verified) EmeraldPresent else AcademicGold
                        )
                    }
                }
            }
        }

        // Biodata & Assignment Editor
        item {
            GlossyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Badge, contentDescription = null, tint = RoyalNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Manajemen Profil & Jabatan Guru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Nama Lengkap & Gelar") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_field")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nip,
                            onValueChange = { nip = it },
                            label = { Text("NIP") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = nuptk,
                            onValueChange = { nuptk = it },
                            label = { Text("NUPTK") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text("Mata Pelajaran") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = homeroomClass,
                            onValueChange = { homeroomClass = it },
                            label = { Text("Wali Kelas") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = extracurricularRole,
                            onValueChange = { extracurricularRole = it },
                            label = { Text("Pembina Eskul") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("No. HP / WhatsApp") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Catatan / Bio Pendidik") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    profileError?.let { err ->
                        Text(err, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            if (fullName.trim().length < 2) {
                                profileError = "Nama lengkap minimal 2 karakter"
                                return@Button
                            }
                            if (subject.trim().isEmpty()) {
                                profileError = "Mata pelajaran wajib diisi"
                                return@Button
                            }
                            profileError = null
                            onSaveProfile(
                                fullName, nip, nuptk, phone, subject, homeroomClass, extracurricularRole, bio
                            )
                        },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button")
                    ) {
                        Icon(AppIcons.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Perubahan Profil", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Identity Verification & Security Settings
        item {
            GlossyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.VerifiedUser, contentDescription = null, tint = EmeraldPresent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Verifikasi Identitas & Pengaturan Akun",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = docCode,
                    onValueChange = { docCode = it },
                    label = { Text("Nomor SK Mengajar / Kode Verifikasi") },
                    placeholder = { Text("Contoh: SK-SMAN1CLM-2026") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(AppIcons.Security, contentDescription = null, tint = RoyalNavy)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Verifikasi 2-Langkah Google", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Perlindungan kredensial perangkat aktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(checked = twoFactorEnabled, onCheckedChange = { twoFactorEnabled = it })
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = AcademicGold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Kunci PIN Keamanan Guru", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Aktifkan PIN 6 digit untuk proteksi rapor",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = pinEnabled,
                        onCheckedChange = { pinEnabled = it },
                        modifier = Modifier.testTag("profile_pin_switch")
                    )
                }

                if (pinEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pinCode,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                pinCode = it
                                securityError = null
                            }
                        },
                        label = { Text("PIN Keamanan (6 digit)") },
                        leadingIcon = { Icon(AppIcons.Key, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPin = !showPin }) {
                                Icon(
                                    imageVector = if (showPin) AppIcons.VisibilityOff else AppIcons.Visibility,
                                    contentDescription = if (showPin) "Sembunyikan PIN" else "Tampilkan PIN"
                                )
                            }
                        },
                        visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_pin_field")
                    )
                }

                securityError?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(err, color = CrimsonAlfa, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (pinEnabled && pinCode.trim().length != 6) {
                            securityError = "Masukkan tepat 6 digit angka untuk mengaktifkan Kunci PIN"
                            return@Button
                        }
                        securityError = null
                        LocalPinStorage.savePin(
                            context = context,
                            uid = teacher?.userId,
                            pin = if (pinEnabled) pinCode.trim() else ""
                        )
                        val nextStatus = if (docCode.trim().length >= 4 && nip.trim().length >= 8) {
                            "TERVERIFIKASI"
                        } else {
                            "MENUNGGU"
                        }
                        onUpdateSecurity(
                            nextStatus,
                            docCode,
                            pinEnabled,
                            if (pinEnabled) pinCode.trim() else "",
                            twoFactorEnabled
                        )
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPresent),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("verify_identity_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ajukan & Simpan Verifikasi Identitas", fontWeight = FontWeight.Bold)
                }
            }
        }

        // School Identity Info Card
        item {
            GlossyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.School, contentDescription = null, tint = RoyalNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Identitas Satuan Pendidikan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = school?.schoolName ?: "SMA NEGERI 1 CILAMAYA",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "NPSN: ${school?.npsn ?: "20217787"} • Akreditasi: ${school?.accreditation ?: "A (Unggul)"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AcademicGold,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = school?.address ?: "Jl. Raya Cilamaya No. 1, Karawang, Jawa Barat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kepala Sekolah: ${school?.principalName ?: "Drs. H. Ahmad Fauzi, M.Pd."}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlfa),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(AppIcons.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Akun Guru", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
