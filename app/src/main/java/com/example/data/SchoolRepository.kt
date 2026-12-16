package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SchoolRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val context: Context? = null
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            resolveFirestoreDatabaseId(context.applicationContext)
        ),
        context = context.applicationContext
    )

    companion object {
        @Suppress("DiscouragedApi")
        fun resolveFirestoreDatabaseId(context: Context): String {
            val resId = context.resources.getIdentifier("firestore_database_id", "string", context.packageName)
            if (resId != 0) {
                val value = runCatching { context.getString(resId) }.getOrNull()?.trim()
                if (!value.isNullOrEmpty()) return value
            }
            return "(default)"
        }
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    private fun userDoc(uid: String): DocumentReference = db.collection("users").document(uid)

    private fun <T> observeCollection(
        uid: String,
        subcollection: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid) { "Sesi akun berubah." }
        val path = "users/$uid/$subcollection"
        emitAll(
            userDoc(uid).collection(subcollection)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTeacherProfile(uid: String): Flow<TeacherProfile?> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid) { "Sesi akun berubah." }
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(TeacherProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeSchoolSettings(uid: String): Flow<SchoolSettings?> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid) { "Sesi akun berubah." }
        val path = "users/$uid/school_settings/profile"
        emitAll(
            userDoc(uid).collection("school_settings").document("profile")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(SchoolSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeSchoolClasses(uid: String): Flow<List<SchoolClass>> =
        observeCollection(uid, "classes", SchoolClass::class.java)

    fun observeStudents(uid: String): Flow<List<Student>> =
        observeCollection(uid, "students", Student::class.java)

    fun observeStaff(uid: String): Flow<List<StaffMember>> =
        observeCollection(uid, "staff", StaffMember::class.java)

    fun observeSchedules(uid: String): Flow<List<TeachingSchedule>> =
        observeCollection(uid, "schedules", TeachingSchedule::class.java)

    fun observeAcademicEvents(uid: String): Flow<List<AcademicEvent>> =
        observeCollection(uid, "academic_events", AcademicEvent::class.java)

    fun observeAttendances(uid: String): Flow<List<AttendanceRecord>> =
        observeCollection(uid, "attendances", AttendanceRecord::class.java)

    fun observeGrades(uid: String): Flow<List<StudentGrade>> =
        observeCollection(uid, "grades", StudentGrade::class.java)

    fun observeLearningModules(uid: String): Flow<List<LearningModule>> =
        observeCollection(uid, "learning_modules", LearningModule::class.java)

    fun observeQuizQuestions(uid: String): Flow<List<QuizQuestion>> =
        observeCollection(uid, "quiz_questions", QuizQuestion::class.java)

    fun observeExtracurriculars(uid: String): Flow<List<Extracurricular>> =
        observeCollection(uid, "extracurriculars", Extracurricular::class.java)

    fun observeEskulRecords(uid: String): Flow<List<EskulRecord>> =
        observeCollection(uid, "eskul_records", EskulRecord::class.java)

    suspend fun ensureSeeded(
        uid: String,
        displayName: String?,
        email: String?,
        draft: TeacherRegistrationDraft?
    ): Result<Unit> {
        val rootPath = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Sesi akun berubah." }

            val prefs = context?.applicationContext?.getSharedPreferences(
                "adminguru_seed_prefs",
                Context.MODE_PRIVATE
            )
            val seedPrefKey = "seed_v2_$uid"
            if (draft == null && prefs?.getBoolean(seedPrefKey, false) == true) {
                return Result.success(Unit)
            }

            val teacherSnapshot = userDoc(uid).get().await()
            val settingsRef = userDoc(uid).collection("school_settings").document("profile")
            val settingsSnapshot = settingsRef.get().await()

            val batch = db.batch()
            var hasWrites = false
            val resolvedName = draft?.fullName?.takeIf { it.length >= 2 }
                ?: displayName?.takeIf { it.length >= 2 }
                ?: "Guru SMAN 1 Cilamaya"
            val resolvedEmail = email?.takeIf { it.length >= 3 } ?: "guru@sman1cilamaya.sch.id"
            val resolvedSubject = draft?.subject?.takeIf { it.isNotBlank() } ?: "Matematika"

            if (!teacherSnapshot.exists()) {
                val teacherPayload = mapOf(
                    "userId" to uid,
                    "fullName" to resolvedName.take(80),
                    "email" to resolvedEmail.take(120),
                    "nip" to (draft?.nip ?: "198506152010012004").take(30),
                    "nuptk" to (draft?.nuptk ?: "7947763664200012").take(30),
                    "phone" to (draft?.phone ?: "081290001234").take(30),
                    "subject" to resolvedSubject.take(60),
                    "homeroomClass" to (draft?.homeroomClass ?: "XI-1").take(30),
                    "extracurricularRole" to (draft?.extracurricularRole ?: "Pembina KIR").take(60),
                    "verificationStatus" to if (!draft?.nip.isNullOrBlank()) "MENUNGGU" else "TERVERIFIKASI",
                    "verificationDocCode" to "SK-SMAN1CLM-2026",
                    "pinEnabled" to false,
                    "pinHash" to "",
                    "twoFactorEnabled" to true,
                    "bio" to "Pendidik aktif di SMA Negeri 1 Cilamaya, Kabupaten Karawang.",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(userDoc(uid), teacherPayload)
                hasWrites = true
            }

            if (!settingsSnapshot.exists()) {
                batch.set(settingsRef, SchoolSeedData.buildSchoolSettingsMap(uid))

                SchoolSeedData.seedClasses(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("classes").document(id), payload)
                }
                SchoolSeedData.seedStudents(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("students").document(id), payload)
                }
                SchoolSeedData.seedStaff(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("staff").document(id), payload)
                }
                SchoolSeedData.seedSchedules(uid, resolvedSubject).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("schedules").document(id), payload)
                }
                SchoolSeedData.seedAcademicEvents(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("academic_events").document(id), payload)
                }
                SchoolSeedData.seedAttendances(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("attendances").document(id), payload)
                }
                SchoolSeedData.seedGrades(uid, resolvedSubject).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("grades").document(id), payload)
                }
                SchoolSeedData.seedLearningModules(uid, resolvedSubject).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("learning_modules").document(id), payload)
                }
                SchoolSeedData.seedQuizQuestions(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("quiz_questions").document(id), payload)
                }
                SchoolSeedData.seedExtracurriculars(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("extracurriculars").document(id), payload)
                }
                SchoolSeedData.seedEskulRecords(uid).forEach { (id, payload) ->
                    batch.set(userDoc(uid).collection("eskul_records").document(id), payload)
                }
                hasWrites = true
            } else {
                // Backfill Data Kelas for existing accounts created before Data Kelas feature
                val existingClasses = userDoc(uid).collection("classes").limit(1).get().await()
                if (existingClasses.isEmpty) {
                    SchoolSeedData.seedClasses(uid).forEach { (id, payload) ->
                        batch.set(userDoc(uid).collection("classes").document(id), payload)
                    }
                    hasWrites = true
                }
            }

            if (hasWrites) {
                batch.commit().await()
            }
            prefs?.edit()?.putBoolean(seedPrefKey, true)?.apply()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, rootPath)
            Result.failure(e)
        }
    }

    suspend fun updateTeacherProfile(
        uid: String,
        fullName: String,
        nip: String,
        nuptk: String,
        phone: String,
        subject: String,
        homeroomClass: String,
        extracurricularRole: String,
        bio: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            require(requireUserId() == uid)
            require(fullName.trim().length in 2..80) { "Nama guru wajib 2-80 karakter" }
            require(subject.trim().length in 1..60) { "Mata pelajaran wajib diisi" }

            userDoc(uid).update(
                mapOf(
                    "fullName" to fullName.trim().take(80),
                    "nip" to nip.trim().take(30),
                    "nuptk" to nuptk.trim().take(30),
                    "phone" to phone.trim().take(30),
                    "subject" to subject.trim().take(60),
                    "homeroomClass" to homeroomClass.trim().take(30),
                    "extracurricularRole" to extracurricularRole.trim().take(60),
                    "bio" to bio.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTeacherSecurityAndVerification(
        uid: String,
        verificationStatus: String,
        verificationDocCode: String,
        pinEnabled: Boolean,
        pinHash: String,
        twoFactorEnabled: Boolean
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            require(requireUserId() == uid)
            require(verificationStatus in setOf("TERVERIFIKASI", "MENUNGGU", "BELUM_VERIFIKASI"))
            userDoc(uid).update(
                mapOf(
                    "verificationStatus" to verificationStatus,
                    "verificationDocCode" to verificationDocCode.trim().take(40),
                    "pinEnabled" to pinEnabled,
                    "pinHash" to pinHash.take(64),
                    "twoFactorEnabled" to twoFactorEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSchoolSettings(uid: String, settings: SchoolSettings): Result<Unit> {
        val path = "users/$uid/school_settings/profile"
        return try {
            require(requireUserId() == uid)
            require(settings.schoolName.trim().length >= 2) { "Nama sekolah tidak valid" }
            require(settings.principalName.trim().length >= 2) { "Nama kepala sekolah tidak valid" }
            val sem = if (settings.activeSemester == "Genap") "Genap" else "Ganjil"

            userDoc(uid).collection("school_settings").document("profile").update(
                mapOf(
                    "kopLine1" to settings.kopLine1.trim().take(100).ifBlank { "PEMERINTAH DAERAH PROVINSI JAWA BARAT" },
                    "kopLine2" to settings.kopLine2.trim().take(100).ifBlank { "DINAS PENDIDIKAN" },
                    "kopLine3" to settings.kopLine3.trim().take(100),
                    "schoolName" to settings.schoolName.trim().take(100),
                    "npsn" to settings.npsn.trim().take(20).ifBlank { "20217787" },
                    "nss" to settings.nss.trim().take(30),
                    "accreditation" to settings.accreditation.trim().take(30).ifBlank { "A (Unggul)" },
                    "address" to settings.address.trim().take(200).ifBlank { "Jl. Raya Cilamaya" },
                    "website" to settings.website.trim().take(100),
                    "email" to settings.email.trim().take(100),
                    "principalName" to settings.principalName.trim().take(100),
                    "principalNip" to settings.principalNip.trim().take(40).ifBlank { "-" },
                    "principalSignatureText" to settings.principalSignatureText.trim().take(100).ifBlank { settings.principalName.trim().take(100) },
                    "subjectTeacherTitle" to settings.subjectTeacherTitle.trim().take(60),
                    "subjectTeacherName" to settings.subjectTeacherName.trim().take(100),
                    "subjectTeacherNip" to settings.subjectTeacherNip.trim().take(40),
                    "subjectTeacherSignatureText" to settings.subjectTeacherSignatureText.trim().take(100),
                    "signatureCity" to settings.signatureCity.trim().take(60).ifBlank { "Cilamaya" },
                    "academicYear" to settings.academicYear.trim().take(20).ifBlank { "2026/2027" },
                    "activeSemester" to sem,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSchoolLogoBase64(uid: String, base64: String): Result<Unit> {
        val path = "users/$uid/school_settings/profile"
        return try {
            require(requireUserId() == uid)
            require(base64.length <= 120_000) { "Ukuran logo melebihi batas" }
            userDoc(uid).collection("school_settings").document("profile").update(
                mapOf(
                    "customLogoBase64" to base64,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSchoolClass(uid: String, schoolClass: SchoolClass): Result<Unit> {
        val docId = schoolClass.id.ifBlank { "cls_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        val path = "users/$uid/classes/$docId"
        return try {
            require(requireUserId() == uid)
            require(schoolClass.className.trim().length in 2..20) { "Nama kelas wajib 2-20 karakter" }
            val grade = schoolClass.gradeLevel.takeIf { it in setOf("X", "XI", "XII") } ?: "X"
            val major = schoolClass.major.trim().take(40).ifBlank { "Kurikulum Merdeka" }
            val room = schoolClass.room.trim().take(30).ifBlank { "R.101" }
            val cap = schoolClass.capacity.coerceIn(1L, 100L)
            val ref = userDoc(uid).collection("classes").document(docId)
            if (schoolClass.id.isBlank()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "className" to schoolClass.className.trim().take(20),
                        "gradeLevel" to grade,
                        "major" to major,
                        "homeroomTeacher" to schoolClass.homeroomTeacher.trim().take(80),
                        "room" to room,
                        "capacity" to cap,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "className" to schoolClass.className.trim().take(20),
                        "gradeLevel" to grade,
                        "major" to major,
                        "homeroomTeacher" to schoolClass.homeroomTeacher.trim().take(80),
                        "room" to room,
                        "capacity" to cap,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStudent(uid: String, student: Student): Result<Unit> {
        val docId = student.id.ifBlank { "stu_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        val path = "users/$uid/students/$docId"
        return try {
            require(requireUserId() == uid)
            require(student.nis.trim().length in 1..25) { "NIS wajib diisi" }
            require(student.fullName.trim().length in 2..80) { "Nama siswa minimal 2 karakter" }
            val ref = userDoc(uid).collection("students").document(docId)
            if (student.id.isBlank()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "nis" to student.nis.trim().take(25),
                        "nisn" to student.nisn.trim().take(25),
                        "fullName" to student.fullName.trim().take(80),
                        "className" to student.className.trim().take(20),
                        "gradeLevel" to student.gradeLevel.takeIf { it in setOf("X", "XI", "XII") }.orEmpty().ifBlank { "X" },
                        "gender" to student.gender.takeIf { it in setOf("L", "P") }.orEmpty().ifBlank { "L" },
                        "parentPhone" to student.parentPhone.trim().take(30),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "nis" to student.nis.trim().take(25),
                        "nisn" to student.nisn.trim().take(25),
                        "fullName" to student.fullName.trim().take(80),
                        "className" to student.className.trim().take(20),
                        "gradeLevel" to student.gradeLevel.takeIf { it in setOf("X", "XI", "XII") }.orEmpty().ifBlank { "X" },
                        "gender" to student.gender.takeIf { it in setOf("L", "P") }.orEmpty().ifBlank { "L" },
                        "parentPhone" to student.parentPhone.trim().take(30),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addStaffMember(uid: String, staff: StaffMember): Result<Unit> {
        val docId = "stf_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "users/$uid/staff/$docId"
        return try {
            require(requireUserId() == uid)
            require(staff.fullName.trim().length in 2..80) { "Nama staf wajib diisi" }
            require(staff.subjectOrUnit.trim().isNotBlank()) { "Mapel/Unit wajib diisi" }
            userDoc(uid).collection("staff").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "nip" to staff.nip.trim().take(30),
                    "fullName" to staff.fullName.trim().take(80),
                    "role" to staff.role.trim().take(50).ifBlank { "Guru Mapel" },
                    "subjectOrUnit" to staff.subjectOrUnit.trim().take(80),
                    "assignedClass" to staff.assignedClass.trim().take(40),
                    "phone" to staff.phone.trim().take(30),
                    "employmentStatus" to staff.employmentStatus.takeIf { it in setOf("PNS", "PPPK", "Honorer") }.orEmpty().ifBlank { "PNS" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSchedule(uid: String, schedule: TeachingSchedule): Result<Unit> {
        val docId = schedule.id.ifBlank { "sch_${UUID.randomUUID().toString().replace("-", "").take(12)}" }
        val path = "users/$uid/schedules/$docId"
        return try {
            require(requireUserId() == uid)
            require(schedule.subject.trim().isNotBlank()) { "Mata pelajaran wajib diisi" }
            require(schedule.className.trim().isNotBlank()) { "Kelas wajib diisi" }
            val ref = userDoc(uid).collection("schedules").document(docId)
            if (schedule.id.isBlank()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "dayOfWeek" to schedule.dayOfWeek,
                        "startTime" to schedule.startTime.trim().take(10),
                        "endTime" to schedule.endTime.trim().take(10),
                        "subject" to schedule.subject.trim().take(60),
                        "className" to schedule.className.trim().take(20),
                        "room" to schedule.room.trim().take(40).ifBlank { "R.101" },
                        "topic" to schedule.topic.trim().take(120),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "dayOfWeek" to schedule.dayOfWeek,
                        "startTime" to schedule.startTime.trim().take(10),
                        "endTime" to schedule.endTime.trim().take(10),
                        "subject" to schedule.subject.trim().take(60),
                        "className" to schedule.className.trim().take(20),
                        "room" to schedule.room.trim().take(40).ifBlank { "R.101" },
                        "topic" to schedule.topic.trim().take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(uid: String, subcollection: String, docId: String): Result<Unit> {
        val path = "users/$uid/$subcollection/$docId"
        return try {
            require(requireUserId() == uid)
            require(docId.isNotBlank())
            userDoc(uid).collection(subcollection).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addAcademicEvent(uid: String, event: AcademicEvent): Result<Unit> {
        val docId = "evt_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "users/$uid/academic_events/$docId"
        return try {
            require(requireUserId() == uid)
            require(event.title.trim().length in 2..100) { "Judul agenda minimal 2 karakter" }
            userDoc(uid).collection("academic_events").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "title" to event.title.trim().take(100),
                    "dateIso" to event.dateIso.trim().take(12),
                    "category" to event.category.takeIf { it in setOf("UJIAN", "LIBUR", "RAPAT", "ESKUL", "KEGIATAN") }.orEmpty().ifBlank { "KEGIATAN" },
                    "notes" to event.notes.trim().take(200),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markOneClickAttendance(
        uid: String,
        student: Student,
        dateIso: String,
        semester: String,
        status: AttendanceStatus,
        note: String = ""
    ): Result<Unit> {
        val cleanDate = dateIso.trim()
        val safeDocId = "att_${student.id}_${cleanDate.replace("-", "")}"
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(120)
        val path = "users/$uid/attendances/$safeDocId"
        val monthKey = cleanDate.take(7)
        return try {
            require(requireUserId() == uid)
            require(cleanDate.length in 8..12 && monthKey.length in 6..10) {
                "Format tanggal absensi harus YYYY-MM-DD"
            }
            val docRef = userDoc(uid).collection("attendances").document(safeDocId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "status" to status.name,
                        "note" to note.trim().take(160),
                        "semester" to semester,
                        "monthKey" to monthKey,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(80),
                        "className" to student.className.take(20),
                        "dateIso" to dateIso.take(12),
                        "monthKey" to monthKey.take(10),
                        "semester" to semester,
                        "status" to status.name,
                        "note" to note.trim().take(160),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllPresentForClass(
        uid: String,
        students: List<Student>,
        dateIso: String,
        semester: String
    ): Result<Unit> {
        val path = "users/$uid/attendances"
        return try {
            require(requireUserId() == uid)
            if (students.isEmpty()) return Result.success(Unit)
            val cleanDate = dateIso.trim()
            val monthKey = cleanDate.take(7)
            require(cleanDate.length in 8..12 && monthKey.length in 6..10) {
                "Format tanggal absensi harus YYYY-MM-DD"
            }

            // Single query instead of N sequential document reads
            val existingIds = userDoc(uid).collection("attendances")
                .whereEqualTo("dateIso", cleanDate.take(12))
                .get()
                .await()
                .documents
                .map { it.id }
                .toSet()

            students.chunked(350).forEach { chunk ->
                val batch = db.batch()
                for (student in chunk) {
                    val safeDocId = "att_${student.id}_${cleanDate.replace("-", "")}"
                        .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                        .take(120)
                    val ref = userDoc(uid).collection("attendances").document(safeDocId)
                    if (safeDocId in existingIds) {
                        batch.update(
                            ref,
                            mapOf(
                                "status" to AttendanceStatus.HADIR.name,
                                "semester" to semester,
                                "monthKey" to monthKey.take(10),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "studentId" to student.id,
                                "studentName" to student.fullName.take(80),
                                "className" to student.className.take(20),
                                "dateIso" to cleanDate.take(12),
                                "monthKey" to monthKey.take(10),
                                "semester" to semester,
                                "status" to AttendanceStatus.HADIR.name,
                                "note" to "",
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertStudentGrade(
        uid: String,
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
    ): Result<Unit> {
        val safeSubj = subject.lowercase().replace(Regex("[^a-z0-9]"), "_").take(24)
        val docId = "grd_${student.id}_${safeSubj}_${semester.lowercase()}".take(120)
        val path = "users/$uid/grades/$docId"
        return try {
            require(requireUserId() == uid)
            val cH1 = h1.coerceIn(0.0, 100.0)
            val cH2 = h2.coerceIn(0.0, 100.0)
            val cH3 = h3.coerceIn(0.0, 100.0)
            val cTask = taskScore.coerceIn(0.0, 100.0)
            val cPts = pts.coerceIn(0.0, 100.0)
            val cPas = pas.coerceIn(0.0, 100.0)
            val finalScore = StudentGrade.computeFinalScore(cH1, cH2, cH3, cTask, cPts, cPas)
            val predicate = StudentGrade.computePredicate(finalScore)

            val ref = userDoc(uid).collection("grades").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "h1" to cH1,
                        "h2" to cH2,
                        "h3" to cH3,
                        "taskScore" to cTask,
                        "pts" to cPts,
                        "pas" to cPas,
                        "finalScore" to finalScore,
                        "predicate" to predicate,
                        "teacherNote" to teacherNote.trim().take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(80),
                        "className" to student.className.take(20),
                        "subject" to subject.trim().take(60),
                        "semester" to semester,
                        "h1" to cH1,
                        "h2" to cH2,
                        "h3" to cH3,
                        "taskScore" to cTask,
                        "pts" to cPts,
                        "pas" to cPas,
                        "finalScore" to finalScore,
                        "predicate" to predicate,
                        "teacherNote" to teacherNote.trim().take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addLearningModule(uid: String, module: LearningModule): Result<Unit> {
        val docId = "mod_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "users/$uid/learning_modules/$docId"
        return try {
            require(requireUserId() == uid)
            require(module.title.trim().length in 2..120) { "Judul modul minimal 2 karakter" }
            userDoc(uid).collection("learning_modules").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "title" to module.title.trim().take(120),
                    "className" to module.className.trim().take(20),
                    "subject" to module.subject.trim().take(60),
                    "moduleType" to module.moduleType.takeIf { it in setOf("MATERI", "TUGAS", "KUIS", "PERANGKAT") }.orEmpty().ifBlank { "MATERI" },
                    "description" to module.description.trim().take(600),
                    "dueDateIso" to module.dueDateIso.trim().take(20),
                    "attachmentLink" to module.attachmentLink.trim().take(250),
                    "submissionCount" to module.submissionCount.coerceIn(0L, 500L),
                    "totalStudents" to module.totalStudents.coerceIn(1L, 500L),
                    "published" to module.published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementSubmissionCount(uid: String, moduleId: String, current: Long, max: Long): Result<Unit> {
        val path = "users/$uid/learning_modules/$moduleId"
        return try {
            require(requireUserId() == uid)
            val nextVal = (current + 1L).coerceAtMost(max)
            userDoc(uid).collection("learning_modules").document(moduleId).update(
                mapOf(
                    "submissionCount" to nextVal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addQuizQuestion(uid: String, question: QuizQuestion): Result<Unit> {
        val docId = "q_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "users/$uid/quiz_questions/$docId"
        return try {
            require(requireUserId() == uid)
            require(question.questionText.trim().length >= 2)
            userDoc(uid).collection("quiz_questions").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "moduleId" to question.moduleId.trim(),
                    "questionText" to question.questionText.trim().take(400),
                    "optionA" to question.optionA.trim().take(150).ifBlank { "Pilihan A" },
                    "optionB" to question.optionB.trim().take(150).ifBlank { "Pilihan B" },
                    "optionC" to question.optionC.trim().take(150).ifBlank { "Pilihan C" },
                    "optionD" to question.optionD.trim().take(150).ifBlank { "Pilihan D" },
                    "correctIndex" to question.correctIndex.coerceIn(0L, 3L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addExtracurricular(uid: String, eskul: Extracurricular): Result<Unit> {
        val docId = "esk_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "users/$uid/extracurriculars/$docId"
        return try {
            require(requireUserId() == uid)
            require(eskul.name.trim().length in 2..80) { "Nama eskul minimal 2 karakter" }
            userDoc(uid).collection("extracurriculars").document(docId).set(
                mapOf(
                    "userId" to uid,
                    "name" to eskul.name.trim().take(80),
                    "coachName" to eskul.coachName.trim().take(80).ifBlank { "Pembina SMAN 1 Cilamaya" },
                    "scheduleDay" to eskul.scheduleDay.trim().take(20).ifBlank { "Sabtu" },
                    "scheduleTime" to eskul.scheduleTime.trim().take(20).ifBlank { "08:00 - 10:00" },
                    "location" to eskul.location.trim().take(80).ifBlank { "Lapangan Utama" },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveEskulRecord(
        uid: String,
        eskul: Extracurricular,
        student: Student,
        dateIso: String,
        semester: String,
        attendanceStatus: AttendanceStatus,
        predicate: String,
        note: String
    ): Result<Unit> {
        val cleanDate = dateIso.trim()
        val docId = "eskr_${eskul.id}_${student.id}_${cleanDate.replace("-", "")}"
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(120)
        val path = "users/$uid/eskul_records/$docId"
        val validPredicate = predicate.takeIf {
            it in setOf("Sangat Baik (A)", "Baik (B)", "Cukup (C)", "Kurang (D)")
        } ?: "Baik (B)"
        return try {
            require(requireUserId() == uid)
            require(cleanDate.length in 8..12) { "Format tanggal kegiatan eskul harus YYYY-MM-DD" }
            val ref = userDoc(uid).collection("eskul_records").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "attendanceStatus" to attendanceStatus.name,
                        "predicate" to validPredicate,
                        "note" to note.trim().take(200),
                        "semester" to semester,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "eskulId" to eskul.id,
                        "eskulName" to eskul.name.take(80),
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(80),
                        "className" to student.className.take(20),
                        "dateIso" to dateIso.take(12),
                        "semester" to semester,
                        "attendanceStatus" to attendanceStatus.name,
                        "predicate" to validPredicate,
                        "note" to note.trim().take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun importStudentsBatch(uid: String, students: List<Student>): Result<Int> {
        val path = "users/$uid/students"
        return try {
            require(requireUserId() == uid)
            if (students.isEmpty()) return Result.success(0)

            val existingSnap = userDoc(uid).collection("students").get().await()
            val idByNis = existingSnap.documents.mapNotNull { doc ->
                val nis = doc.getString("nis")
                if (!nis.isNullOrBlank()) nis to doc.id else null
            }.toMap()
            val existingIds = existingSnap.documents.map { it.id }.toSet()

            var imported = 0
            students.chunked(350).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { st ->
                    val cleanNis = st.nis.trim().take(25)
                    val cleanName = st.fullName.trim().take(80)
                    if (cleanNis.isBlank() || cleanName.length < 2) return@forEach
                    val docId = st.id.takeIf { it.isNotBlank() && it in existingIds }
                        ?: idByNis[cleanNis]
                        ?: "stu_${cleanNis.replace(Regex("[^a-zA-Z0-9_-]"), "_")}".take(120)
                    val ref = userDoc(uid).collection("students").document(docId)
                    val grade = st.gradeLevel.takeIf { it in setOf("X", "XI", "XII") } ?: "X"
                    val gender = st.gender.takeIf { it in setOf("L", "P") } ?: "L"
                    val cls = st.className.trim().take(20).ifBlank { "$grade-1" }
                    if (docId in existingIds) {
                        batch.update(
                            ref,
                            mapOf(
                                "nis" to cleanNis,
                                "nisn" to st.nisn.trim().take(25),
                                "fullName" to cleanName,
                                "className" to cls,
                                "gradeLevel" to grade,
                                "gender" to gender,
                                "parentPhone" to st.parentPhone.trim().take(30),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "nis" to cleanNis,
                                "nisn" to st.nisn.trim().take(25),
                                "fullName" to cleanName,
                                "className" to cls,
                                "gradeLevel" to grade,
                                "gender" to gender,
                                "parentPhone" to st.parentPhone.trim().take(30),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    imported++
                }
                batch.commit().await()
            }
            Result.success(imported)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun importGradesBatch(uid: String, grades: List<StudentGrade>): Result<Int> {
        val path = "users/$uid/grades"
        return try {
            require(requireUserId() == uid)
            if (grades.isEmpty()) return Result.success(0)

            val existingIds = userDoc(uid).collection("grades").get().await().documents.map { it.id }.toSet()
            var imported = 0
            grades.chunked(350).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { g ->
                    if (g.studentName.trim().length < 2) return@forEach
                    val safeSubj = g.subject.lowercase().replace(Regex("[^a-z0-9]"), "_").take(24)
                    val safeStudent = g.studentId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(60)
                    val sem = if (g.semester == "Genap") "Genap" else "Ganjil"
                    val docId = "grd_${safeStudent}_${safeSubj}_${sem.lowercase()}".take(120)
                    val ref = userDoc(uid).collection("grades").document(docId)
                    val cH1 = g.h1.coerceIn(0.0, 100.0)
                    val cH2 = g.h2.coerceIn(0.0, 100.0)
                    val cH3 = g.h3.coerceIn(0.0, 100.0)
                    val cTask = g.taskScore.coerceIn(0.0, 100.0)
                    val cPts = g.pts.coerceIn(0.0, 100.0)
                    val cPas = g.pas.coerceIn(0.0, 100.0)
                    val fin = StudentGrade.computeFinalScore(cH1, cH2, cH3, cTask, cPts, cPas)
                    val pred = StudentGrade.computePredicate(fin)

                    if (docId in existingIds) {
                        batch.update(
                            ref,
                            mapOf(
                                "h1" to cH1,
                                "h2" to cH2,
                                "h3" to cH3,
                                "taskScore" to cTask,
                                "pts" to cPts,
                                "pas" to cPas,
                                "finalScore" to fin,
                                "predicate" to pred,
                                "teacherNote" to g.teacherNote.trim().take(200),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "studentId" to g.studentId.trim().take(120).ifBlank { safeStudent },
                                "studentName" to g.studentName.trim().take(80),
                                "className" to g.className.trim().take(20).ifBlank { "X-1" },
                                "subject" to g.subject.trim().take(60).ifBlank { "Matematika" },
                                "semester" to sem,
                                "h1" to cH1,
                                "h2" to cH2,
                                "h3" to cH3,
                                "taskScore" to cTask,
                                "pts" to cPts,
                                "pas" to cPas,
                                "finalScore" to fin,
                                "predicate" to pred,
                                "teacherNote" to g.teacherNote.trim().take(200),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    imported++
                }
                batch.commit().await()
            }
            Result.success(imported)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun importFullBackup(uid: String, backup: ParsedBackupData): Result<String> {
        return try {
            require(requireUserId() == uid)
            var count = 0
            backup.school?.let { sch ->
                saveSchoolSettings(uid, sch).getOrThrow()
                count++
            }
            if (backup.students.isNotEmpty()) {
                count += importStudentsBatch(uid, backup.students).getOrThrow()
            }
            if (backup.grades.isNotEmpty()) {
                count += importGradesBatch(uid, backup.grades).getOrThrow()
            }
            backup.classes.forEach { cls ->
                saveSchoolClass(uid, cls).onSuccess { count++ }
            }
            backup.staff.forEach { st ->
                addStaffMember(uid, st).onSuccess { count++ }
            }
            backup.schedules.forEach { sc ->
                saveSchedule(uid, sc).onSuccess { count++ }
            }
            backup.events.forEach { ev ->
                addAcademicEvent(uid, ev).onSuccess { count++ }
            }
            backup.modules.forEach { mod ->
                addLearningModule(uid, mod).onSuccess { count++ }
            }
            backup.extracurriculars.forEach { esk ->
                addExtracurricular(uid, esk).onSuccess { count++ }
            }
            Result.success("Berhasil mengimpor $count entri cadangan data")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }
}
