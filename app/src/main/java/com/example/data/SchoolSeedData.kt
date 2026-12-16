package com.example.data

import com.google.firebase.firestore.FieldValue

data class TeacherRegistrationDraft(
    val fullName: String = "",
    val nip: String = "",
    val nuptk: String = "",
    val phone: String = "",
    val subject: String = "Matematika",
    val homeroomClass: String = "XI-1",
    val extracurricularRole: String = "Pembina KIR"
)

object SchoolSeedData {
    fun buildSchoolSettingsMap(userId: String): Map<String, Any> = mapOf(
        "userId" to userId,
        "schoolName" to "SMA NEGERI 1 CILAMAYA",
        "npsn" to "20217787",
        "nss" to "301022111001",
        "accreditation" to "A (Unggul)",
        "address" to "Jl. Raya Cilamaya No. 1, Kec. Cilamaya Wetan, Kab. Karawang, Jawa Barat 41384",
        "website" to "sman1cilamaya.sch.id",
        "email" to "info@sman1cilamaya.sch.id",
        "kopLine1" to "PEMERINTAH DAERAH PROVINSI JAWA BARAT",
        "kopLine2" to "DINAS PENDIDIKAN",
        "kopLine3" to "CABANG DINAS PENDIDIKAN WILAYAH IV",
        "principalName" to "Drs. H. Ahmad Fauzi, M.Pd.",
        "principalNip" to "NIP. 19680512 199403 1 007",
        "principalSignatureText" to "Drs. H. Ahmad Fauzi, M.Pd.",
        "subjectTeacherTitle" to "Guru Mata Pelajaran",
        "subjectTeacherName" to "Dra. Siti Aminah, M.Pd.",
        "subjectTeacherNip" to "NIP. 19850615 201001 2 004",
        "subjectTeacherSignatureText" to "Dra. Siti Aminah, M.Pd.",
        "signatureCity" to "Cilamaya, Karawang",
        "academicYear" to "2026/2027",
        "activeSemester" to "Ganjil",
        "customLogoBase64" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun seedClasses(userId: String): List<Pair<String, Map<String, Any>>> = listOf(
        "cls_x1" to classMap(userId, "X-1", "X", "Kurikulum Merdeka", "Budi Santoso, S.Pd.", "R.101", 36L),
        "cls_x2" to classMap(userId, "X-2", "X", "Kurikulum Merdeka", "Faisal Hakim, S.Kom.", "R.102", 36L),
        "cls_xi1" to classMap(userId, "XI-1", "XI", "Sains & Teknologi", "Rina Kartika, M.Si.", "R.201", 36L),
        "cls_xi2" to classMap(userId, "XI-2", "XI", "Sosial & Bahasa", "Nurul Hidayah, S.Pd.", "R.202", 36L),
        "cls_xii1" to classMap(userId, "XII-1", "XII", "IPA Unggulan", "Hj. Ratna Dewi, S.Pd., M.Pd.", "R.301", 34L),
        "cls_xii2" to classMap(userId, "XII-2", "XII", "IPS Terpadu", "Dedi Supriadi, S.E.", "R.302", 34L)
    )

    private fun classMap(
        userId: String,
        className: String,
        gradeLevel: String,
        major: String,
        homeroomTeacher: String,
        room: String,
        capacity: Long
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "className" to className,
        "gradeLevel" to gradeLevel,
        "major" to major,
        "homeroomTeacher" to homeroomTeacher,
        "room" to room,
        "capacity" to capacity,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun seedStudents(userId: String): List<Pair<String, Map<String, Any>>> = listOf(
        "stu_x1_01" to studentMap(userId, "242510001", "0091234501", "Anindira Mysha Fauziyyah", "X-1", "X", "P", "081280010001"),
        "stu_x1_02" to studentMap(userId, "242510002", "0091234502", "Bagas Pratama Putra", "X-1", "X", "L", "081280010002"),
        "stu_x1_03" to studentMap(userId, "242510003", "0091234503", "Citra Lestari Putri", "X-1", "X", "P", "081280010003"),
        "stu_x1_04" to studentMap(userId, "242510004", "0091234504", "Dimas Aditya Nugraha", "X-1", "X", "L", "081280010004"),
        "stu_x1_05" to studentMap(userId, "242510005", "0091234505", "Elsa Nurhaliza", "X-1", "X", "P", "081280010005"),
        "stu_x2_01" to studentMap(userId, "242510006", "0091234506", "Fajar Maulana Akbar", "X-2", "X", "L", "081280010006"),
        "stu_x2_02" to studentMap(userId, "242510007", "0091234507", "Gita Permata Sari", "X-2", "X", "P", "081280010007"),
        "stu_xi1_01" to studentMap(userId, "232410011", "0081234511", "Hendra Wijaya Kusuma", "XI-1", "XI", "L", "081280010011"),
        "stu_xi1_02" to studentMap(userId, "232410012", "0081234512", "Intan Ayu Rahmawati", "XI-1", "XI", "P", "081280010012"),
        "stu_xi1_03" to studentMap(userId, "232410013", "0081234513", "Jihan Nabila Azzahra", "XI-1", "XI", "P", "081280010013"),
        "stu_xi1_04" to studentMap(userId, "232410014", "0081234514", "Kevin Ardiansyah", "XI-1", "XI", "L", "081280010014"),
        "stu_xi2_01" to studentMap(userId, "232410015", "0081234515", "Laila Nuraini", "XI-2", "XI", "P", "081280010015"),
        "stu_xii1_01" to studentMap(userId, "222310021", "0071234521", "Muhammad Rizky Ramadhan", "XII-1", "XII", "L", "081280010021"),
        "stu_xii1_02" to studentMap(userId, "222310022", "0071234522", "Nadia Kusuma Wardani", "XII-1", "XII", "P", "081280010022"),
        "stu_xii1_03" to studentMap(userId, "222310023", "0071234523", "Oki Setiawan", "XII-1", "XII", "L", "081280010023"),
        "stu_xii2_01" to studentMap(userId, "222310024", "0071234524", "Putri Maharani", "XII-2", "XII", "P", "081280010024")
    )

    private fun studentMap(
        userId: String,
        nis: String,
        nisn: String,
        fullName: String,
        className: String,
        gradeLevel: String,
        gender: String,
        parentPhone: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "nis" to nis,
        "nisn" to nisn,
        "fullName" to fullName,
        "className" to className,
        "gradeLevel" to gradeLevel,
        "gender" to gender,
        "parentPhone" to parentPhone,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun seedStaff(userId: String): List<Pair<String, Map<String, Any>>> = listOf(
        "stf_01" to staffMap(userId, "196805121994031007", "Drs. H. Ahmad Fauzi, M.Pd.", "Kepala Sekolah", "Manajemen Sekolah", "-", "08112345001", "PNS"),
        "stf_02" to staffMap(userId, "197508172002122004", "Hj. Ratna Dewi, S.Pd., M.Pd.", "Wakasek Kurikulum", "Bahasa Indonesia", "XII-1", "08112345002", "PNS"),
        "stf_03" to staffMap(userId, "198103222008011006", "Budi Santoso, S.Pd.", "Pembina Eskul", "Pendidikan Jasmani", "X-1", "08112345003", "PNS"),
        "stf_04" to staffMap(userId, "198709142014022003", "Rina Kartika, M.Si.", "Wali Kelas", "Fisika", "XI-1", "08112345004", "PNS"),
        "stf_05" to staffMap(userId, "199204052020121009", "Faisal Hakim, S.Kom.", "Guru Mapel", "Informatika", "X-2", "08112345005", "PPPK"),
        "stf_06" to staffMap(userId, "199511182022212002", "Nurul Hidayah, S.Pd.", "Guru Mapel", "Bahasa Inggris", "XI-2", "08112345006", "PPPK"),
        "stf_07" to staffMap(userId, "", "Dedi Supriadi, S.E.", "Staf TU", "Tata Usaha & Dapodik", "-", "08112345007", "Honorer")
    )

    private fun staffMap(
        userId: String,
        nip: String,
        fullName: String,
        role: String,
        subjectOrUnit: String,
        assignedClass: String,
        phone: String,
        status: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "nip" to nip,
        "fullName" to fullName,
        "role" to role,
        "subjectOrUnit" to subjectOrUnit,
        "assignedClass" to assignedClass,
        "phone" to phone,
        "employmentStatus" to status,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun seedSchedules(userId: String, subject: String): List<Pair<String, Map<String, Any>>> = listOf(
        "sch_01" to scheduleMap(userId, "Senin", "07:15", "08:45", subject, "X-1", "R.101", "Persamaan & Fungsi Kuadrat"),
        "sch_02" to scheduleMap(userId, "Senin", "09:00", "10:30", subject, "XI-1", "R.201", "Matriks & Transformasi Geometri"),
        "sch_03" to scheduleMap(userId, "Selasa", "07:15", "08:45", subject, "XII-1", "R.301", "Limit & Turunan Fungsi"),
        "sch_04" to scheduleMap(userId, "Rabu", "10:45", "12:15", subject, "X-2", "R.102", "Sistem Pertidaksamaan Linear"),
        "sch_05" to scheduleMap(userId, "Kamis", "08:45", "10:15", subject, "XI-2", "R.202", "Barisan dan Deret Geometri"),
        "sch_06" to scheduleMap(userId, "Jumat", "07:30", "09:00", subject, "XII-2", "R.302", "Statistika & Peluang"),
        "sch_07" to scheduleMap(userId, "Sabtu", "08:00", "10:00", "Pembinaan Eskul KIR", "X-XI-XII", "Lab IPA", "Riset Ilmiah Remaja")
    )

    private fun scheduleMap(
        userId: String,
        day: String,
        start: String,
        end: String,
        subject: String,
        className: String,
        room: String,
        topic: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "dayOfWeek" to day,
        "startTime" to start,
        "endTime" to end,
        "subject" to subject,
        "className" to className,
        "room" to room,
        "topic" to topic,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun seedAcademicEvents(userId: String): List<Pair<String, Map<String, Any>>> = listOf(
        "evt_01" to mapOf(
            "userId" to userId,
            "title" to "Penilaian Akhir Semester (PAS/ASAS) Ganjil",
            "dateIso" to "2026-12-15",
            "category" to "UJIAN",
            "notes" to "Pelaksanaan ASAS berbasis digital seluruh kelas X, XI, XII",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "evt_02" to mapOf(
            "userId" to userId,
            "title" to "Rapat Pleno Kenaikan & Pengisian E-Rapor",
            "dateIso" to "2026-12-18",
            "category" to "RAPAT",
            "notes" to "Bertempat di Aula SMAN 1 Cilamaya pukul 09.00 WIB",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "evt_03" to mapOf(
            "userId" to userId,
            "title" to "Pembagian Rapor Semester Ganjil",
            "dateIso" to "2026-12-22",
            "category" to "KEGIATAN",
            "notes" to "Kehadiran orang tua/wali siswa kelas X, XI, XII",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "evt_04" to mapOf(
            "userId" to userId,
            "title" to "Pelantikan Pengurus Ekstrakurikuler",
            "dateIso" to "2026-12-19",
            "category" to "ESKUL",
            "notes" to "Lapangan Upacara SMAN 1 Cilamaya",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun seedAttendances(userId: String): List<Pair<String, Map<String, Any>>> {
        val today = "2026-12-15"
        val month = "2026-12"
        return listOf(
            "att_x1_01_$today" to attMap(userId, "stu_x1_01", "Anindira Mysha Fauziyyah", "X-1", today, month, "HADIR"),
            "att_x1_02_$today" to attMap(userId, "stu_x1_02", "Bagas Pratama Putra", "X-1", today, month, "HADIR"),
            "att_x1_03_$today" to attMap(userId, "stu_x1_03", "Citra Lestari Putri", "X-1", today, month, "IZIN"),
            "att_x1_04_$today" to attMap(userId, "stu_x1_04", "Dimas Aditya Nugraha", "X-1", today, month, "SAKIT"),
            "att_x1_05_$today" to attMap(userId, "stu_x1_05", "Elsa Nurhaliza", "X-1", today, month, "HADIR"),
            "att_xi1_01_$today" to attMap(userId, "stu_xi1_01", "Hendra Wijaya Kusuma", "XI-1", today, month, "HADIR"),
            "att_xi1_02_$today" to attMap(userId, "stu_xi1_02", "Intan Ayu Rahmawati", "XI-1", today, month, "HADIR"),
            "att_xi1_03_$today" to attMap(userId, "stu_xi1_03", "Jihan Nabila Azzahra", "XI-1", today, month, "HADIR"),
            "att_xi1_04_$today" to attMap(userId, "stu_xi1_04", "Kevin Ardiansyah", "XI-1", today, month, "ALFA"),
            "att_xii1_01_$today" to attMap(userId, "stu_xii1_01", "Muhammad Rizky Ramadhan", "XII-1", today, month, "HADIR"),
            "att_xii1_02_$today" to attMap(userId, "stu_xii1_02", "Nadia Kusuma Wardani", "XII-1", today, month, "HADIR"),
            "att_xii1_03_$today" to attMap(userId, "stu_xii1_03", "Oki Setiawan", "XII-1", today, month, "HADIR")
        )
    }

    private fun attMap(
        userId: String,
        studentId: String,
        studentName: String,
        className: String,
        dateIso: String,
        monthKey: String,
        status: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "studentId" to studentId,
        "studentName" to studentName,
        "className" to className,
        "dateIso" to dateIso,
        "monthKey" to monthKey,
        "semester" to "Ganjil",
        "status" to status,
        "note" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun seedGrades(userId: String, subject: String): List<Pair<String, Map<String, Any>>> = listOf(
        gradeMap(userId, "grd_x1_01", "stu_x1_01", "Anindira Mysha Fauziyyah", "X-1", subject, 92.0, 94.0, 90.0, 93.0, 91.0, 95.0, "Sangat tekun dan aktif berdiskusi"),
        gradeMap(userId, "grd_x1_02", "stu_x1_02", "Bagas Pratama Putra", "X-1", subject, 82.0, 85.0, 84.0, 86.0, 83.0, 87.0, "Perkembangan pemahaman sangat baik"),
        gradeMap(userId, "grd_x1_03", "stu_x1_03", "Citra Lestari Putri", "X-1", subject, 88.0, 86.0, 89.0, 90.0, 87.0, 88.0, "Konsisten menyelesaikan tugas tepat waktu"),
        gradeMap(userId, "grd_x1_04", "stu_x1_04", "Dimas Aditya Nugraha", "X-1", subject, 74.0, 78.0, 76.0, 80.0, 75.0, 79.0, "Perlu latihan tambahan pada soal uraian"),
        gradeMap(userId, "grd_xi1_01", "stu_xi1_01", "Hendra Wijaya Kusuma", "XI-1", subject, 86.0, 88.0, 84.0, 87.0, 85.0, 89.0, "Penguasaan konsep matriks sangat baik"),
        gradeMap(userId, "grd_xi1_02", "stu_xi1_02", "Intan Ayu Rahmawati", "XI-1", subject, 90.0, 92.0, 91.0, 94.0, 90.0, 92.0, "Siap mengikuti seleksi olimpiade"),
        gradeMap(userId, "grd_xii1_01", "stu_xii1_01", "Muhammad Rizky Ramadhan", "XII-1", subject, 89.0, 90.0, 88.0, 91.0, 88.0, 93.0, "Siap menghadapi ujian kelulusan")
    )

    private fun gradeMap(
        userId: String,
        docId: String,
        studentId: String,
        studentName: String,
        className: String,
        subject: String,
        h1: Double,
        h2: Double,
        h3: Double,
        task: Double,
        pts: Double,
        pas: Double,
        note: String
    ): Pair<String, Map<String, Any>> {
        val finalScore = StudentGrade.computeFinalScore(h1, h2, h3, task, pts, pas)
        val pred = StudentGrade.computePredicate(finalScore)
        return docId to mapOf(
            "userId" to userId,
            "studentId" to studentId,
            "studentName" to studentName,
            "className" to className,
            "subject" to subject,
            "semester" to "Ganjil",
            "h1" to h1,
            "h2" to h2,
            "h3" to h3,
            "taskScore" to task,
            "pts" to pts,
            "pas" to pas,
            "finalScore" to finalScore,
            "predicate" to pred,
            "teacherNote" to note,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    fun seedLearningModules(userId: String, subject: String): List<Pair<String, Map<String, Any>>> = listOf(
        "mod_01" to mapOf(
            "userId" to userId,
            "title" to "Modul 1: Ringkasan Konsep & Latihan Terpadu",
            "className" to "X-1",
            "subject" to subject,
            "moduleType" to "MATERI",
            "description" to "Slide interaktif dan lembar ringkasan materi Bab 3 beserta contoh pembahasan soal kontekstual.",
            "dueDateIso" to "2026-12-20",
            "attachmentLink" to "https://sman1cilamaya.sch.id/elearning/modul-1",
            "submissionCount" to 28L,
            "totalStudents" to 32L,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "mod_02" to mapOf(
            "userId" to userId,
            "title" to "Tugas Proyek Portofolio Harian",
            "className" to "XI-1",
            "subject" to subject,
            "moduleType" to "TUGAS",
            "description" to "Siswa mengunggah laporan penyelesaian masalah berbasis studi kasus lingkungan sekitar Cilamaya.",
            "dueDateIso" to "2026-12-17",
            "attachmentLink" to "https://sman1cilamaya.sch.id/elearning/tugas-proyek",
            "submissionCount" to 24L,
            "totalStudents" to 30L,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "mod_03" to mapOf(
            "userId" to userId,
            "title" to "Kuis Interaktif Persiapan ASAS",
            "className" to "XII-1",
            "subject" to subject,
            "moduleType" to "KUIS",
            "description" to "Kuis evaluasi mandiri 3 butir soal pilihan ganda dengan penilaian otomatis.",
            "dueDateIso" to "2026-12-16",
            "attachmentLink" to "",
            "submissionCount" to 29L,
            "totalStudents" to 31L,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "mod_04" to mapOf(
            "userId" to userId,
            "title" to "Modul Ajar / RPP Kurikulum Merdeka",
            "className" to "X-1",
            "subject" to subject,
            "moduleType" to "PERANGKAT",
            "description" to "Perangkat pembelajaran lengkap: ATP, CP, Modul Ajar berdiferensiasi, LKPD, dan rubrik asesmen formatif.",
            "dueDateIso" to "2026-12-30",
            "attachmentLink" to "https://sman1cilamaya.sch.id/perangkat/modul-ajar",
            "submissionCount" to 1L,
            "totalStudents" to 1L,
            "published" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun seedQuizQuestions(userId: String): List<Pair<String, Map<String, Any>>> = listOf(
        "q_01" to mapOf(
            "userId" to userId,
            "moduleId" to "mod_03",
            "questionText" to "Jika f(x) = 2x^2 - 8x + 6, maka nilai minimum fungsi tersebut adalah...",
            "optionA" to "-4",
            "optionB" to "-2",
            "optionC" to "2",
            "optionD" to "6",
            "correctIndex" to 1L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "q_02" to mapOf(
            "userId" to userId,
            "moduleId" to "mod_03",
            "questionText" to "Turunan pertama dari fungsi g(x) = 3x^3 - 5x + 7 adalah...",
            "optionA" to "9x^2 - 5",
            "optionB" to "9x^2 + 7",
            "optionC" to "3x^2 - 5",
            "optionD" to "6x^2 - 5",
            "correctIndex" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "q_03" to mapOf(
            "userId" to userId,
            "moduleId" to "mod_03",
            "questionText" to "Nilai rata-rata dari data 75, 80, 85, 90, 95 adalah...",
            "optionA" to "82",
            "optionB" to "84",
            "optionC" to "85",
            "optionD" to "86",
            "correctIndex" to 2L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun seedExtracurriculars(userId: String): List<Pair<String, Map<String, Any>>> = listOf(
        "esk_pramuka" to mapOf(
            "userId" to userId,
            "name" to "Pramuka Ambalan Cilamaya",
            "coachName" to "Budi Santoso, S.Pd.",
            "scheduleDay" to "Sabtu",
            "scheduleTime" to "08:00 - 10:30",
            "location" to "Lapangan Utama SMAN 1 Cilamaya",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "esk_paskibra" to mapOf(
            "userId" to userId,
            "name" to "Paskibra Satria Cilamaya",
            "coachName" to "Faisal Hakim, S.Kom.",
            "scheduleDay" to "Jumat",
            "scheduleTime" to "15:00 - 17:00",
            "location" to "Lapangan Upacara",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "esk_kir" to mapOf(
            "userId" to userId,
            "name" to "Karya Ilmiah Remaja (KIR)",
            "coachName" to "Rina Kartika, M.Si.",
            "scheduleDay" to "Rabu",
            "scheduleTime" to "14:30 - 16:30",
            "location" to "Lab IPA Terpadu",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "esk_pmr" to mapOf(
            "userId" to userId,
            "name" to "Palang Merah Remaja (PMR)",
            "coachName" to "Nurul Hidayah, S.Pd.",
            "scheduleDay" to "Kamis",
            "scheduleTime" to "15:00 - 16:30",
            "location" to "Ruang UKS & Aula",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )

    fun seedEskulRecords(userId: String): List<Pair<String, Map<String, Any>>> = listOf(
        "eskr_01" to mapOf(
            "userId" to userId,
            "eskulId" to "esk_pramuka",
            "eskulName" to "Pramuka Ambalan Cilamaya",
            "studentId" to "stu_x1_01",
            "studentName" to "Anindira Mysha Fauziyyah",
            "className" to "X-1",
            "dateIso" to "2026-12-12",
            "semester" to "Ganjil",
            "attendanceStatus" to "HADIR",
            "predicate" to "Sangat Baik (A)",
            "note" to "Aktif memimpin regu putri saat latihan pionering",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "eskr_02" to mapOf(
            "userId" to userId,
            "eskulId" to "esk_paskibra",
            "eskulName" to "Paskibra Satria Cilamaya",
            "studentId" to "stu_x1_02",
            "studentName" to "Bagas Pratama Putra",
            "className" to "X-1",
            "dateIso" to "2026-12-11",
            "semester" to "Ganjil",
            "attendanceStatus" to "HADIR",
            "predicate" to "Sangat Baik (A)",
            "note" to "Disiplin baris-berbaris sangat baik",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ),
        "eskr_03" to mapOf(
            "userId" to userId,
            "eskulId" to "esk_kir",
            "eskulName" to "Karya Ilmiah Remaja (KIR)",
            "studentId" to "stu_xi1_02",
            "studentName" to "Intan Ayu Rahmawati",
            "className" to "XI-1",
            "dateIso" to "2026-12-09",
            "semester" to "Ganjil",
            "attendanceStatus" to "HADIR",
            "predicate" to "Baik (B)",
            "note" to "Menyusun proposal riset energi terbarukan",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    )
}
