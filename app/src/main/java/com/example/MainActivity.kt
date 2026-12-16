package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.SchoolRepository
import com.example.data.TeacherRegistrationDraft
import com.example.data.UiState
import com.example.ui.SchoolViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.SessionPinUnlockOverlay
import com.example.ui.auth.signOutUser
import com.example.ui.components.AppIcons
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import kotlinx.coroutines.delay

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_MENU = "menu"
const val ROUTE_ATTENDANCE = "attendance"
const val ROUTE_GRADES = "grades"
const val ROUTE_SCHEDULE = "schedule"
const val ROUTE_LEARNING = "learning"
const val ROUTE_DIRECTORY = "directory"
const val ROUTE_ESKUL = "eskul"
const val ROUTE_DATA_TRANSFER = "data_transfer"
const val ROUTE_REPORTS = "reports"
const val ROUTE_PROFILE = "profile"

data class NavDestinationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AdminGuruTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var pendingDraft by remember { mutableStateOf<TeacherRegistrationDraft?>(null) }
    var pinVerifiedOnSignIn by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser == null) {
                pinVerifiedOnSignIn = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { draft ->
                pendingDraft = draft
                pinVerifiedOnSignIn = true
                currentUser = Firebase.auth.currentUser
            },
            onBeforeAuthLaunch = { draft ->
                pendingDraft = draft
                pinVerifiedOnSignIn = true
            }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: SchoolViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) as Application
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        runCatching {
                            db.firestoreSettings = firestoreSettings {
                                setLocalCacheSettings(
                                    persistentCacheSettings {
                                        setSizeBytes(30L * 1024L * 1024L)
                                    }
                                )
                            }
                        }
                        SchoolViewModel(
                            repository = SchoolRepository(db, context = app),
                            currentUserId = uid,
                            userEmail = user.email,
                            userDisplayName = user.displayName,
                            registrationDraft = pendingDraft
                        )
                    }
                }
            )
            AuthenticatedAppShell(
                viewModel = viewModel,
                initialPinUnlocked = pinVerifiedOnSignIn
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticatedAppShell(
    viewModel: SchoolViewModel,
    initialPinUnlocked: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DASHBOARD
    val snackbarHostState = remember { SnackbarHostState() }

    var directoryInitialSection by remember { mutableIntStateOf(0) }
    var learningInitialTab by remember { mutableStateOf("SEMUA") }
    var sessionPinUnlocked by remember { mutableStateOf(initialPinUnlocked) }

    var enableSecondaryStreams by remember { mutableStateOf(false) }
    LaunchedEffect(currentRoute) {
        if (!enableSecondaryStreams) {
            if (currentRoute != ROUTE_DASHBOARD) {
                enableSecondaryStreams = true
            } else {
                delay(700L)
                enableSecondaryStreams = true
            }
        }
    }

    val teacherState by viewModel.teacherProfile.collectAsStateWithLifecycle()
    val schoolState by viewModel.schoolSettings.collectAsStateWithLifecycle()
    val studentsState by viewModel.students.collectAsStateWithLifecycle()
    val schedulesState by viewModel.schedules.collectAsStateWithLifecycle()
    val attendancesState by viewModel.attendances.collectAsStateWithLifecycle()
    val gradesState by viewModel.grades.collectAsStateWithLifecycle()
    val modulesState by viewModel.learningModules.collectAsStateWithLifecycle()
    val eskulRecordsState by viewModel.eskulRecords.collectAsStateWithLifecycle()

    val classesState by if (enableSecondaryStreams) {
        viewModel.schoolClasses.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<com.example.data.SchoolClass>>>(UiState.Success(emptyList())) }
    }
    val staffState by if (enableSecondaryStreams) {
        viewModel.staff.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<com.example.data.StaffMember>>>(UiState.Success(emptyList())) }
    }
    val eventsState by if (enableSecondaryStreams) {
        viewModel.academicEvents.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<com.example.data.AcademicEvent>>>(UiState.Success(emptyList())) }
    }
    val questionsState by if (enableSecondaryStreams) {
        viewModel.quizQuestions.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<com.example.data.QuizQuestion>>>(UiState.Success(emptyList())) }
    }
    val eskulState by if (enableSecondaryStreams) {
        viewModel.extracurriculars.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf<UiState<List<com.example.data.Extracurricular>>>(UiState.Success(emptyList())) }
    }

    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val teacher = (teacherState as? UiState.Success)?.data
    val school = (schoolState as? UiState.Success)?.data
    val classes = (classesState as? UiState.Success)?.data.orEmpty()
    val students = (studentsState as? UiState.Success)?.data.orEmpty()
    val staff = (staffState as? UiState.Success)?.data.orEmpty()
    val schedules = (schedulesState as? UiState.Success)?.data.orEmpty()
    val events = (eventsState as? UiState.Success)?.data.orEmpty()
    val attendances = (attendancesState as? UiState.Success)?.data.orEmpty()
    val grades = (gradesState as? UiState.Success)?.data.orEmpty()
    val modules = (modulesState as? UiState.Success)?.data.orEmpty()
    val questions = (questionsState as? UiState.Success)?.data.orEmpty()
    val extracurriculars = (eskulState as? UiState.Success)?.data.orEmpty()
    val eskulRecords = (eskulRecordsState as? UiState.Success)?.data.orEmpty()

    val primaryNavItems = remember {
        listOf(
            NavDestinationItem(ROUTE_DASHBOARD, "Beranda", AppIcons.Dashboard),
            NavDestinationItem(ROUTE_MENU, "Menu", AppIcons.GridView),
            NavDestinationItem(ROUTE_ATTENDANCE, "Absensi", AppIcons.HowToReg),
            NavDestinationItem(ROUTE_GRADES, "Nilai", AppIcons.Assessment),
            NavDestinationItem(ROUTE_REPORTS, "Laporan", AppIcons.PictureAsPdf)
        )
    }

    val railAllItems = remember(primaryNavItems) {
        primaryNavItems + listOf(
            NavDestinationItem(ROUTE_SCHEDULE, "Jadwal", AppIcons.CalendarMonth),
            NavDestinationItem(ROUTE_LEARNING, "Belajar", AppIcons.MenuBook),
            NavDestinationItem(ROUTE_ESKUL, "Eskul", AppIcons.EmojiEvents),
            NavDestinationItem(ROUTE_DIRECTORY, "Sekolah", AppIcons.Groups),
            NavDestinationItem(ROUTE_DATA_TRANSFER, "Transfer", AppIcons.CloudSync),
            NavDestinationItem(ROUTE_PROFILE, "Profil", Icons.Default.AccountCircle)
        )
    }

    val navigateTo: (String) -> Unit = { route ->
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(ROUTE_DASHBOARD) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val openDirectorySection: (Int) -> Unit = { section ->
        directoryInitialSection = section
        navigateTo(ROUTE_DIRECTORY)
    }

    val screenTitle = when (currentRoute) {
        ROUTE_DASHBOARD -> "Dashboard Guru"
        ROUTE_MENU -> "Menu Administrasi"
        ROUTE_ATTENDANCE -> "Absensi 1-Klik"
        ROUTE_GRADES -> "Penilaian & Data Nilai"
        ROUTE_SCHEDULE -> "Jadwal & Kalender"
        ROUTE_LEARNING -> "Perangkat & E-Learning"
        ROUTE_DIRECTORY -> "Sekolah, Kelas & Guru"
        ROUTE_ESKUL -> "Pembina & Nilai Eskul"
        ROUTE_DATA_TRANSFER -> "Import & Export Data"
        ROUTE_REPORTS -> "Laporan Resmi"
        ROUTE_PROFILE -> "Profil & Keamanan"
        else -> "Admin Guru"
    }

    val requiresPinLock = teacher != null && teacher.pinEnabled && teacher.pinHash.length == 6 && !sessionPinUnlocked
    if (requiresPinLock) {
        SessionPinUnlockOverlay(
            expectedPin = teacher!!.pinHash,
            teacherName = teacher.fullName.ifBlank { "Guru SMAN 1 Cilamaya" },
            onUnlocked = { sessionPinUnlocked = true },
            onSignOutFallback = { signOutUser(credentialManager, scope) }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail {
                    railAllItems.forEach { item ->
                        NavigationRailItem(
                            selected = currentRoute == item.route,
                            onClick = { navigateTo(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = screenTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = school?.schoolName ?: "SMAN 1 CILAMAYA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { navigateTo(ROUTE_MENU) },
                                modifier = Modifier.testTag("top_menu_button")
                            ) {
                                Icon(AppIcons.GridView, contentDescription = "Menu Lengkap")
                            }
                            IconButton(
                                onClick = { navigateTo(ROUTE_PROFILE) },
                                modifier = Modifier.testTag("top_profile_button")
                            ) {
                                Icon(Icons.Default.AccountCircle, contentDescription = "Profil Guru")
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            primaryNavItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTo(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                if (studentsState is UiState.Loading && schoolState is UiState.Loading) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Menyiapkan ruang kerja SMAN 1 Cilamaya...",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                } else {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_DASHBOARD,
                        enterTransition = { fadeIn(animationSpec = tween(100)) },
                        exitTransition = { fadeOut(animationSpec = tween(80)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(100)) },
                        popExitTransition = { fadeOut(animationSpec = tween(80)) },
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(ROUTE_DASHBOARD) {
                            DashboardScreen(
                                teacher = teacher,
                                school = school,
                                students = students,
                                schedules = schedules,
                                attendances = attendances,
                                grades = grades,
                                modules = modules,
                                eskulRecords = eskulRecords,
                                onNavigate = { route ->
                                    if (route == ROUTE_LEARNING) learningInitialTab = "SEMUA"
                                    navigateTo(route)
                                }
                            )
                        }
                        composable(ROUTE_MENU) {
                            BackHandler { navigateTo(ROUTE_DASHBOARD) }
                            MenuScreen(
                                school = school,
                                classCount = classes.size,
                                studentCount = students.size,
                                staffCount = staff.size,
                                gradeCount = grades.size,
                                attendanceCount = attendances.size,
                                moduleCount = modules.size,
                                scheduleCount = schedules.size,
                                eskulRecordCount = eskulRecords.size,
                                onOpenSchoolProfile = { openDirectorySection(3) },
                                onOpenStaff = { openDirectorySection(2) },
                                onOpenStudents = { openDirectorySection(0) },
                                onOpenClasses = { openDirectorySection(1) },
                                onOpenGrades = { navigateTo(ROUTE_GRADES) },
                                onOpenAttendance = { navigateTo(ROUTE_ATTENDANCE) },
                                onOpenPerangkat = {
                                    learningInitialTab = "PERANGKAT"
                                    navigateTo(ROUTE_LEARNING)
                                },
                                onOpenSchedule = { navigateTo(ROUTE_SCHEDULE) },
                                onOpenDataTransfer = { navigateTo(ROUTE_DATA_TRANSFER) },
                                onOpenReports = { navigateTo(ROUTE_REPORTS) },
                                onOpenEskul = { navigateTo(ROUTE_ESKUL) },
                                onOpenTeacherProfile = { navigateTo(ROUTE_PROFILE) }
                            )
                        }
                        composable(ROUTE_ATTENDANCE) {
                            BackHandler { navigateTo(ROUTE_DASHBOARD) }
                            AttendanceScreen(
                                students = students,
                                attendances = attendances,
                                school = school,
                                onMarkAttendance = { st, date, sem, status ->
                                    viewModel.markOneClickAttendance(st, date, sem, status)
                                },
                                onMarkAllPresent = { list, date, sem ->
                                    viewModel.markAllPresent(list, date, sem)
                                }
                            )
                        }
                        composable(ROUTE_GRADES) {
                            BackHandler { navigateTo(ROUTE_DASHBOARD) }
                            GradesScreen(
                                students = students,
                                grades = grades,
                                teacher = teacher,
                                school = school,
                                onSaveGrade = { st, subj, sem, h1, h2, h3, task, pts, pas, note ->
                                    viewModel.saveStudentGrade(st, subj, sem, h1, h2, h3, task, pts, pas, note)
                                },
                                onImportGrades = { viewModel.importGrades(it) },
                                onShowMessage = { viewModel.showMessage(it) }
                            )
                        }
                        composable(ROUTE_SCHEDULE) {
                            BackHandler { navigateTo(ROUTE_MENU) }
                            ScheduleCalendarScreen(
                                schedules = schedules,
                                events = events,
                                onSaveSchedule = { viewModel.saveSchedule(it) },
                                onDeleteSchedule = { viewModel.deleteSchedule(it) },
                                onAddEvent = { viewModel.addAcademicEvent(it) },
                                onDeleteEvent = { viewModel.deleteAcademicEvent(it) }
                            )
                        }
                        composable(ROUTE_LEARNING) {
                            BackHandler { navigateTo(ROUTE_MENU) }
                            LearningScreen(
                                initialTab = learningInitialTab,
                                modules = modules,
                                quizQuestions = questions,
                                teacher = teacher,
                                onAddModule = { viewModel.addLearningModule(it) },
                                onRecordSubmission = { viewModel.recordModuleSubmission(it) },
                                onAddQuizQuestion = { viewModel.addQuizQuestion(it) },
                                onOpenSchedule = { navigateTo(ROUTE_SCHEDULE) }
                            )
                        }
                        composable(ROUTE_DIRECTORY) {
                            BackHandler { navigateTo(ROUTE_MENU) }
                            DirectoryScreen(
                                initialSection = directoryInitialSection,
                                classes = classes,
                                students = students,
                                staff = staff,
                                school = school,
                                onAddStudent = { viewModel.saveStudent(it) },
                                onImportStudents = { viewModel.importStudents(it) },
                                onSaveSchoolClass = { viewModel.saveSchoolClass(it) },
                                onDeleteSchoolClass = { viewModel.deleteSchoolClass(it) },
                                onAddStaff = { viewModel.addStaff(it) },
                                onUpdateSchoolSettings = { updated ->
                                    viewModel.saveSchoolSettings(updated, "Identitas data sekolah diperbarui")
                                },
                                onUpdateSchoolLogo = { base64 -> viewModel.updateSchoolLogo(base64) },
                                onShowMessage = { viewModel.showMessage(it) }
                            )
                        }
                        composable(ROUTE_ESKUL) {
                            BackHandler { navigateTo(ROUTE_MENU) }
                            EskulScreen(
                                extracurriculars = extracurriculars,
                                eskulRecords = eskulRecords,
                                students = students,
                                school = school,
                                onAddExtracurricular = { viewModel.addExtracurricular(it) },
                                onSaveEskulRecord = { eskul, st, date, sem, att, pred, note ->
                                    viewModel.saveEskulRecord(eskul, st, date, sem, att, pred, note)
                                },
                                onShowMessage = { viewModel.showMessage(it) }
                            )
                        }
                        composable(ROUTE_DATA_TRANSFER) {
                            BackHandler { navigateTo(ROUTE_MENU) }
                            DataTransferScreen(
                                school = school,
                                teacher = teacher,
                                classes = classes,
                                students = students,
                                staff = staff,
                                schedules = schedules,
                                events = events,
                                attendances = attendances,
                                grades = grades,
                                modules = modules,
                                extracurriculars = extracurriculars,
                                eskulRecords = eskulRecords,
                                onImportStudents = { viewModel.importStudents(it) },
                                onImportGrades = { viewModel.importGrades(it) },
                                onImportFullBackup = { viewModel.importFullBackup(it) },
                                onShowMessage = { viewModel.showMessage(it) }
                            )
                        }
                        composable(ROUTE_REPORTS) {
                            BackHandler { navigateTo(ROUTE_DASHBOARD) }
                            ReportsScreen(
                                school = school,
                                teacher = teacher,
                                students = students,
                                attendances = attendances,
                                grades = grades,
                                eskulRecords = eskulRecords,
                                onUpdateSchoolSettings = { updated ->
                                    viewModel.saveSchoolSettings(updated, "Kop sekolah & TTD ganda disimpan")
                                }
                            )
                        }
                        composable(ROUTE_PROFILE) {
                            BackHandler { navigateTo(ROUTE_DASHBOARD) }
                            TeacherProfileScreen(
                                teacher = teacher,
                                school = school,
                                isSaving = isSaving,
                                onSaveProfile = { name, nip, nuptk, phone, subj, homeroom, eskul, bio ->
                                    viewModel.updateProfile(name, nip, nuptk, phone, subj, homeroom, eskul, bio)
                                },
                                onUpdateSecurity = { status, code, pinOn, pinHash, twoFa ->
                                    viewModel.updateSecurityAndVerification(status, code, pinOn, pinHash, twoFa)
                                },
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
