package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.TeacherRegistrationDraft
import com.example.ui.components.AppIcons
import com.example.ui.components.GlossyCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.EmeraldPresent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalNavy
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val PIN_PREFS_NAME = "admin_guru_pin_prefs"
private const val KEY_DEVICE_PIN_PREFIX = "pin_uid_"
private const val KEY_LAST_PIN = "last_local_pin"

object LocalPinStorage {
    fun getSavedPin(context: Context, uid: String? = null): String {
        val prefs = context.getSharedPreferences(PIN_PREFS_NAME, Context.MODE_PRIVATE)
        if (!uid.isNullOrBlank()) {
            val perUid = prefs.getString("$KEY_DEVICE_PIN_PREFIX$uid", "").orEmpty()
            if (perUid.isNotBlank()) return perUid
        }
        return prefs.getString(KEY_LAST_PIN, "").orEmpty()
    }

    fun savePin(context: Context, uid: String?, pin: String) {
        val prefs = context.getSharedPreferences(PIN_PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            if (!uid.isNullOrBlank()) {
                putString("$KEY_DEVICE_PIN_PREFIX$uid", pin)
            }
            if (pin.length == 6) {
                putString(KEY_LAST_PIN, pin)
            } else if (pin.isEmpty()) {
                remove(KEY_LAST_PIN)
            }
            apply()
        }
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Suppress("DiscouragedApi")
private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
): Job {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return Job().apply { complete() }
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return Job().apply { complete() }
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onUnauthenticated()
        return Job().apply { complete() }
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Konteks Activity tidak ditemukan untuk membuka Google Sign-In")
        return
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onAuthError("Konfigurasi Google Sign-In (google-services.json) belum tersedia pada build ini")
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    scope.launch {
        try {
            // Request 1: Standard Google Sign-In button flow (single credential option)
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val primaryRequest = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            val credential = try {
                credentialManager.getCredential(activity, primaryRequest).credential
            } catch (_: NoCredentialException) {
                // Request 2 (Fallback): Authorized/unfiltered Google ID option in separate single-option request
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest).credential
            }

            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Tipe kredensial Google tidak didukung oleh perangkat.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (_: NoCredentialException) {
            onAuthError(
                "Tidak ada akun Google yang tersedia di perangkat ini. Tambahkan akun Google di Setelan Perangkat > Sandi & Akun lalu coba masuk lagi."
            )
        } catch (_: GetCredentialUnsupportedException) {
            onAuthError(
                "Layanan Google Credential Manager tidak tersedia pada perangkat ini. Pastikan Google Play Services aktif."
            )
        } catch (_: GetCredentialProviderConfigurationException) {
            onAuthError(
                "Penyedia autentikasi Google belum siap pada perangkat. Perbarui Google Play Services atau periksa akun Google perangkat."
            )
        } catch (e: GetCredentialException) {
            Log.e("Auth", "CredentialManager error: ${e.type} - ${e.message}", e)
            onAuthError(e.errorMessage?.toString() ?: e.localizedMessage ?: "Gagal membuka dialog Google Sign-In.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Gagal masuk dengan Google. Periksa koneksi internet Anda.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: (TeacherRegistrationDraft?) -> Unit,
    onBeforeAuthLaunch: (TeacherRegistrationDraft?) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val pinFocusRequester = remember { FocusRequester() }
    val regNameFocus = remember { FocusRequester() }
    val regNipFocus = remember { FocusRequester() }
    val regNuptkFocus = remember { FocusRequester() }
    val regSubjectFocus = remember { FocusRequester() }
    val regHomeroomFocus = remember { FocusRequester() }
    val regEskulFocus = remember { FocusRequester() }
    val regPhoneFocus = remember { FocusRequester() }
    val recoveryEmailFocus = remember { FocusRequester() }
    val recoveryNipFocus = remember { FocusRequester() }
    val credentialManager = remember { CredentialManager.create(context) }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Masuk, 1: Daftar, 2: Pemulihan
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var userInteracted by remember { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }

    // Security PIN & Registration fields
    val savedLocalPin = remember { LocalPinStorage.getSavedPin(context) }
    var securityPinInput by remember { mutableStateOf("") }
    var showPinText by remember { mutableStateOf(false) }
    var showInlineKeypad by remember { mutableStateOf(false) }

    var regFullName by remember { mutableStateOf("") }
    var regNip by remember { mutableStateOf("") }
    var regNuptk by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regSubject by remember { mutableStateOf("Matematika") }
    var regHomeroom by remember { mutableStateOf("XI-1") }
    var regEskul by remember { mutableStateOf("Pembina KIR") }

    // Recovery form state
    var recoveryEmail by remember { mutableStateOf("") }
    var recoveryNip by remember { mutableStateOf("") }

    fun markInteractedAndCancelAuto() {
        if (!userInteracted) {
            userInteracted = true
            autoSignInJob?.cancel()
            autoSignInJob = null
        }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser != null) {
            onAuthSuccess(null)
            return@LaunchedEffect
        }
        // Delay slightly after initial window sync & skip if user has started interacting
        delay(850)
        if (!userInteracted && !isLoading) {
            autoSignInJob = attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    if (!userInteracted) onAuthSuccess(null)
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    fun launchGoogleLogin(draft: TeacherRegistrationDraft?) {
        markInteractedAndCancelAuto()
        keyboardController?.hide()
        focusManager.clearFocus()
        errorMessage = null
        infoMessage = null

        val enteredPin = securityPinInput.trim()
        if (selectedTab == 0) {
            if (enteredPin.isNotEmpty() && enteredPin.length != 6) {
                errorMessage = "PIN harus tepat 6 digit angka, atau kosongkan bila belum mengatur PIN."
                return
            }
            if (savedLocalPin.length == 6 && enteredPin.isNotEmpty() && enteredPin != savedLocalPin) {
                errorMessage = "PIN lokal tidak cocok dengan perangkat ini. Periksa kembali 6 digit PIN Anda."
                return
            }
        }

        onBeforeAuthLaunch(draft)
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                if (enteredPin.length == 6) {
                    LocalPinStorage.savePin(context, Firebase.auth.currentUser?.uid, enteredPin)
                }
                isLoading = false
                onAuthSuccess(draft)
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
                infoMessage = "Proses masuk dibatalkan. Silakan pilih akun Google Anda untuk masuk."
            }
        )
    }

    fun submitRegistration() {
        markInteractedAndCancelAuto()
        if (regFullName.trim().length < 2) {
            errorMessage = "Masukkan nama lengkap guru minimal 2 karakter"
            regNameFocus.requestFocus()
            return
        }
        val draft = TeacherRegistrationDraft(
            fullName = regFullName.trim(),
            nip = regNip.trim(),
            nuptk = regNuptk.trim(),
            phone = regPhone.trim(),
            subject = regSubject.trim().ifBlank { "Matematika" },
            homeroomClass = regHomeroom.trim(),
            extracurricularRole = regEskul.trim()
        )
        launchGoogleLogin(draft)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RoyalNavy, RoyalBlue, MaterialTheme.colorScheme.background)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // School Crest & Header
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(86.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_logo_sman1_cilamaya),
                        contentDescription = "Logo SMAN 1 Cilamaya",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().padding(4.dp).clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "SMAN 1 CILAMAYA",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Sistem Administrasi Guru Terpadu • NPSN 20217787",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "KEAMANAN OAUTH 2.0",
                        backgroundColor = GoldSoft,
                        contentColor = AcademicGold
                    )
                    StatusBadge(
                        text = "CLOUD TERENKRIPSI",
                        backgroundColor = EmeraldSoft,
                        contentColor = EmeraldPresent
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            GlossyCard(
                modifier = Modifier.widthIn(max = 560.dp)
            ) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Masuk", "Daftar Guru", "Pemulihan").forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = selectedTab == index,
                            onClick = {
                                markInteractedAndCancelAuto()
                                selectedTab = index
                                errorMessage = null
                                infoMessage = null
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 3),
                            modifier = Modifier.testTag("auth_tab_$index")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                when (selectedTab) {
                    0 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = AppIcons.VerifiedUser,
                                    contentDescription = null,
                                    tint = RoyalNavy
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Portal Masuk Pendidik & Pembina",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Masuk langsung dengan akun Google sekolah/pribadi Anda. Jika sudah memiliki PIN keamanan 6 digit, Anda dapat memasukkannya atau memakai papan angka di bawah.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = securityPinInput,
                                onValueChange = { input ->
                                    markInteractedAndCancelAuto()
                                    val digitsOnly = input.filter { it.isDigit() }.take(6)
                                    securityPinInput = digitsOnly
                                    errorMessage = null
                                },
                                label = { Text("PIN Keamanan Lokal (Opsional, 6 digit)") },
                                placeholder = { Text("Kosongkan jika masuk langsung via Google") },
                                leadingIcon = { Icon(AppIcons.Key, contentDescription = null) },
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                markInteractedAndCancelAuto()
                                                showPinText = !showPinText
                                            },
                                            modifier = Modifier.testTag("toggle_pin_visibility_button")
                                        ) {
                                            Icon(
                                                imageVector = if (showPinText) AppIcons.VisibilityOff else AppIcons.Visibility,
                                                contentDescription = if (showPinText) "Sembunyikan PIN" else "Tampilkan PIN"
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                markInteractedAndCancelAuto()
                                                showInlineKeypad = !showInlineKeypad
                                            },
                                            modifier = Modifier.testTag("toggle_pin_keypad_button")
                                        ) {
                                            Icon(
                                                imageVector = AppIcons.Dialpad,
                                                contentDescription = "Buka Papan Angka PIN",
                                                tint = if (showInlineKeypad) RoyalNavy else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                visualTransformation = if (showPinText) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { launchGoogleLogin(null) },
                                    onNext = { launchGoogleLogin(null) },
                                    onGo = { launchGoogleLogin(null) },
                                    onSend = { launchGoogleLogin(null) }
                                ),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(pinFocusRequester)
                                    .onFocusChanged { state ->
                                        if (state.isFocused) {
                                            markInteractedAndCancelAuto()
                                        }
                                    }
                                    .testTag("login_pin_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        markInteractedAndCancelAuto()
                                        showInlineKeypad = !showInlineKeypad
                                        pinFocusRequester.requestFocus()
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("auth_pin_keypad_hint")
                                ) {
                                    Icon(AppIcons.Dialpad, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (showInlineKeypad) "Tutup Keypad PIN" else "Ketuk untuk Input PIN 6 Digit",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                if (securityPinInput.isNotEmpty()) {
                                    TextButton(
                                        onClick = {
                                            markInteractedAndCancelAuto()
                                            securityPinInput = ""
                                            errorMessage = null
                                        }
                                    ) {
                                        Text("Hapus (${securityPinInput.length}/6)", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }

                            if (showInlineKeypad) {
                                InlinePinKeypad(
                                    currentPin = securityPinInput,
                                    onAppendDigit = { digit ->
                                        markInteractedAndCancelAuto()
                                        if (securityPinInput.length < 6) {
                                            securityPinInput += digit
                                            errorMessage = null
                                        }
                                    },
                                    onBackspace = {
                                        markInteractedAndCancelAuto()
                                        if (securityPinInput.isNotEmpty()) {
                                            securityPinInput = securityPinInput.dropLast(1)
                                            errorMessage = null
                                        }
                                    },
                                    onClear = {
                                        markInteractedAndCancelAuto()
                                        securityPinInput = ""
                                    }
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = AppIcons.Security,
                                        contentDescription = null,
                                        tint = EmeraldPresent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Perlindungan Zero-Trust aktif: data absensi, nilai rapor, & eskul hanya dapat diakses oleh akun Google terautentikasi.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Button(
                                onClick = { launchGoogleLogin(null) },
                                enabled = !isLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("login_google_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Menghubungkan...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(AppIcons.AdminPanelSettings, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Masuk dengan Google", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    1 -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcons.PersonAdd, contentDescription = null, tint = RoyalNavy)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Registrasi Akun Guru Baru",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Lengkapi identitas kepegawaian lalu tautkan akun Google resmi untuk mengaktifkan ruang kerja SMAN 1 Cilamaya.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = regFullName,
                                onValueChange = {
                                    markInteractedAndCancelAuto()
                                    regFullName = it
                                    errorMessage = null
                                },
                                label = { Text("Nama Lengkap & Gelar") },
                                placeholder = { Text("Contoh: Dra. Siti Aminah, M.Pd.") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { regNipFocus.requestFocus() },
                                    onDone = { regNipFocus.requestFocus() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(regNameFocus)
                                    .testTag("reg_name_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = regNip,
                                    onValueChange = { markInteractedAndCancelAuto(); regNip = it },
                                    label = { Text("NIP") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { regNuptkFocus.requestFocus() },
                                        onDone = { regNuptkFocus.requestFocus() }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(regNipFocus)
                                )
                                OutlinedTextField(
                                    value = regNuptk,
                                    onValueChange = { markInteractedAndCancelAuto(); regNuptk = it },
                                    label = { Text("NUPTK") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { regSubjectFocus.requestFocus() },
                                        onDone = { regSubjectFocus.requestFocus() }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(regNuptkFocus)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = regSubject,
                                    onValueChange = { markInteractedAndCancelAuto(); regSubject = it },
                                    label = { Text("Mata Pelajaran") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(
                                        onNext = { regHomeroomFocus.requestFocus() },
                                        onDone = { regHomeroomFocus.requestFocus() }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(regSubjectFocus)
                                )
                                OutlinedTextField(
                                    value = regHomeroom,
                                    onValueChange = { markInteractedAndCancelAuto(); regHomeroom = it },
                                    label = { Text("Wali Kelas") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(
                                        onNext = { regEskulFocus.requestFocus() },
                                        onDone = { regEskulFocus.requestFocus() }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(regHomeroomFocus)
                                )
                            }
                            OutlinedTextField(
                                value = regEskul,
                                onValueChange = { markInteractedAndCancelAuto(); regEskul = it },
                                label = { Text("Peran Pembina Eskul") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { regPhoneFocus.requestFocus() },
                                    onDone = { regPhoneFocus.requestFocus() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(regEskulFocus)
                            )
                            OutlinedTextField(
                                value = regPhone,
                                onValueChange = { markInteractedAndCancelAuto(); regPhone = it },
                                label = { Text("No. WhatsApp Aktif") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { submitRegistration() },
                                    onNext = { submitRegistration() },
                                    onGo = { submitRegistration() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(regPhoneFocus)
                                    .testTag("reg_phone_input")
                            )

                            Button(
                                onClick = { submitRegistration() },
                                enabled = !isLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = AcademicGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("register_google_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Icon(AppIcons.Badge, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Daftar & Tautkan Akun Google", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcons.LockReset, contentDescription = null, tint = RoyalNavy)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pemulihan Akses & Keamanan Lanjut",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Autentikasi SMAN 1 Cilamaya dilindungi oleh Google Identity Protection. Anda juga dapat mereset PIN lokal perangkat jika lupa.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = recoveryEmail,
                                onValueChange = { markInteractedAndCancelAuto(); recoveryEmail = it },
                                label = { Text("Email Akun Guru") },
                                placeholder = { Text("nama@sman1cilamaya.sch.id") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { recoveryNipFocus.requestFocus() },
                                    onDone = { recoveryNipFocus.requestFocus() }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(recoveryEmailFocus)
                            )
                            OutlinedTextField(
                                value = recoveryNip,
                                onValueChange = { markInteractedAndCancelAuto(); recoveryNip = it },
                                label = { Text("NIP / Kode Verifikasi SK") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        keyboardController?.hide()
                                        focusManager.clearFocus()
                                    },
                                    onNext = {
                                        keyboardController?.hide()
                                        focusManager.clearFocus()
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(recoveryNipFocus)
                            )

                            OutlinedButton(
                                onClick = {
                                    markInteractedAndCancelAuto()
                                    val uri = Uri.parse("https://accounts.google.com/signin/recovery")
                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                    try {
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        infoMessage = "Buka accounts.google.com/signin/recovery pada browser Anda."
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_google_recovery_button")
                            ) {
                                Icon(AppIcons.Shield, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Buka Pemulihan Akun Google")
                            }

                            OutlinedButton(
                                onClick = {
                                    markInteractedAndCancelAuto()
                                    LocalPinStorage.savePin(context, null, "")
                                    securityPinInput = ""
                                    infoMessage = "PIN lokal pada perangkat ini telah direset. Silakan masuk ulang menggunakan Google."
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reset_local_pin_button")
                            ) {
                                Icon(AppIcons.Key, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reset PIN Keamanan Lokal")
                            }

                            Button(
                                onClick = {
                                    markInteractedAndCancelAuto()
                                    if (recoveryEmail.isBlank() && recoveryNip.isBlank()) {
                                        infoMessage = "Anda dapat langsung verifikasi ulang identitas melalui Google Sign-In pada tab Masuk."
                                    } else {
                                        infoMessage = "Data pemulihan dicatat. Lanjutkan verifikasi akun via tab Masuk dengan Google."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("verify_recovery_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Verifikasi Status Pemulihan")
                            }
                        }
                    }
                }

                errorMessage?.let { err ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_error_banner")
                    ) {
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                infoMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = GoldSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auth_info_banner")
                    ) {
                        Text(
                            text = msg,
                            color = Color(0xFF78350F),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Jl. Raya Cilamaya No. 1, Karawang • Akreditasi A (Unggul)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun InlinePinKeypad(
    currentPin: String,
    onAppendDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inline_pin_keypad")
    ) {
        // 6-dot PIN indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            repeat(6) { idx ->
                val filled = idx < currentPin.length
                Surface(
                    shape = CircleShape,
                    color = if (filled) RoyalNavy else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (filled) RoyalNavy else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(14.dp)
                ) {}
            }
        }

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("C", "0", "DEL")
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                when (key) {
                                    "C" -> onClear()
                                    "DEL" -> onBackspace()
                                    else -> onAppendDigit(key)
                                }
                            }
                            .testTag("pin_key_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (key == "DEL") {
                                Icon(
                                    imageVector = AppIcons.Backspace,
                                    contentDescription = "Hapus 1 digit PIN",
                                    modifier = Modifier.size(20.dp),
                                    tint = RoyalNavy
                                )
                            } else {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (key == "C") AcademicGold else RoyalNavy
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionPinUnlockOverlay(
    expectedPin: String,
    teacherName: String,
    onUnlocked: () -> Unit,
    onSignOutFallback: () -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(RoyalNavy, RoyalBlue))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
            .testTag("session_pin_lock_overlay"),
        contentAlignment = Alignment.Center
    ) {
        GlossyCard(modifier = Modifier.widthIn(max = 460.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Icon(
                    imageVector = AppIcons.Key,
                    contentDescription = null,
                    tint = RoyalNavy,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = "Kunci Keamanan Guru",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Masukkan PIN 6 digit untuk membuka ruang kerja $teacherName",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                InlinePinKeypad(
                    currentPin = enteredPin,
                    onAppendDigit = { d ->
                        if (enteredPin.length < 6) {
                            val next = enteredPin + d
                            enteredPin = next
                            pinError = null
                            if (next.length == 6) {
                                if (next == expectedPin) {
                                    onUnlocked()
                                } else {
                                    pinError = "PIN salah. Coba lagi."
                                    enteredPin = ""
                                }
                            }
                        }
                    },
                    onBackspace = {
                        if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                        pinError = null
                    },
                    onClear = {
                        enteredPin = ""
                        pinError = null
                    }
                )
                pinError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                TextButton(
                    onClick = onSignOutFallback,
                    modifier = Modifier.testTag("pin_unlock_signout_button")
                ) {
                    Text("Ganti Akun / Lupa PIN? Masuk Ulang dengan Google")
                }
            }
        }
    }
}
