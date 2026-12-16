const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "teacher_alice_123";
const BOB_UID = "teacher_bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("attendances").doc("att_1").set({
      userId: ALICE_UID,
      studentId: "stu_1",
      studentName: "Rizky Pratama",
      className: "X-1",
      dateIso: "2026-12-15",
      monthKey: "2026-12",
      semester: "Ganjil",
      status: "HADIR",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("TeacherProfile: owner create/update succeeds; ghost field & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Dra. Siti Aminah, M.Pd.",
      email: "siti@sman1cilamaya.sch.id",
      nip: "197804122005012008",
      subject: "Matematika",
      homeroomClass: "XI-1",
      verificationStatus: "TERVERIFIKASI",
      pinEnabled: false,
      twoFactorEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "081234567890",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "089999999",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("SchoolSettings, Students, Attendance, Grades, LearningModules, Eskul: Kotlin payloads succeed & cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // SchoolSettings with dual signatures & custom logo
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("school_settings").doc("profile").set({
      userId: ALICE_UID,
      schoolName: "SMA NEGERI 1 CILAMAYA",
      npsn: "20217787",
      accreditation: "A (Unggul)",
      address: "Jl. Raya Cilamaya No. 1, Kab. Karawang",
      kopLine1: "PEMERINTAH DAERAH PROVINSI JAWA BARAT",
      kopLine2: "DINAS PENDIDIKAN",
      principalName: "Drs. H. Ahmad Fauzi, M.Pd.",
      principalNip: "NIP. 19680512 199403 1 007",
      principalSignatureText: "Drs. H. Ahmad Fauzi, M.Pd.",
      subjectTeacherTitle: "Guru Mata Pelajaran",
      subjectTeacherName: "Dra. Siti Aminah, M.Pd.",
      subjectTeacherNip: "NIP. 19850615 201001 2 004",
      subjectTeacherSignatureText: "Dra. Siti Aminah, M.Pd.",
      signatureCity: "Cilamaya, Karawang",
      academicYear: "2026/2027",
      activeSemester: "Ganjil",
      customLogoBase64: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // SchoolClass
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("classes").doc("cls_x1").set({
      userId: ALICE_UID,
      className: "X-1",
      gradeLevel: "X",
      major: "Kurikulum Merdeka",
      homeroomTeacher: "Budi Santoso, S.Pd.",
      room: "R.101",
      capacity: 36,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("classes").get());

  // Student
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_x1_01").set({
      userId: ALICE_UID,
      nis: "242510001",
      fullName: "Anindira Mysha Fauziyyah",
      className: "X-1",
      gradeLevel: "X",
      gender: "P",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject `@DocumentId` "id" field on write
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("students").doc("stu_bad").set({
      id: "stu_bad",
      userId: ALICE_UID,
      nis: "242510002",
      fullName: "Bad Payload",
      className: "X-1",
      gradeLevel: "X",
      gender: "L",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Attendance
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attendances").doc("att_1").set({
      userId: ALICE_UID,
      studentId: "stu_x1_01",
      studentName: "Anindira Mysha Fauziyyah",
      className: "X-1",
      dateIso: "2026-12-15",
      monthKey: "2026-12",
      semester: "Ganjil",
      status: "HADIR",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Grades (H1, H2, H3, Tugas, PTS, PAS)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("grades").doc("grd_1").set({
      userId: ALICE_UID,
      studentId: "stu_x1_01",
      studentName: "Anindira Mysha Fauziyyah",
      className: "X-1",
      subject: "Matematika",
      semester: "Ganjil",
      h1: 88,
      h2: 90,
      h3: 92,
      taskScore: 91,
      pts: 89,
      pas: 93,
      finalScore: 90.7,
      predicate: "A",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject score > 100
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("grades").doc("grd_bad").set({
      userId: ALICE_UID,
      studentId: "stu_x1_01",
      studentName: "Anindira Mysha Fauziyyah",
      className: "X-1",
      subject: "Matematika",
      semester: "Ganjil",
      h1: 105,
      h2: 90,
      h3: 92,
      taskScore: 91,
      pts: 89,
      pas: 93,
      finalScore: 90.7,
      predicate: "A",
      createdAt: created,
      updatedAt: created,
    })
  );

  // LearningModule & QuizQuestion
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_modules").doc("mod_1").set({
      userId: ALICE_UID,
      title: "Fungsi Kuadrat & Grafik",
      className: "X-1",
      subject: "Matematika",
      moduleType: "KUIS",
      submissionCount: 18,
      totalStudents: 32,
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_questions").doc("q_1").set({
      userId: ALICE_UID,
      moduleId: "mod_1",
      questionText: "Sumbu simetri dari f(x) = x^2 - 4x + 3 adalah...",
      optionA: "x = 1",
      optionB: "x = 2",
      optionC: "x = -2",
      optionD: "x = 4",
      correctIndex: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Eskul & EskulRecord
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("extracurriculars").doc("esk_1").set({
      userId: ALICE_UID,
      name: "Pramuka",
      coachName: "Budi Santoso, S.Pd.",
      scheduleDay: "Sabtu",
      scheduleTime: "08:00",
      location: "Lapangan Utama SMAN 1 Cilamaya",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("eskul_records").doc("eskr_1").set({
      userId: ALICE_UID,
      eskulId: "esk_1",
      eskulName: "Pramuka",
      studentId: "stu_x1_01",
      studentName: "Anindira Mysha Fauziyyah",
      className: "X-1",
      dateIso: "2026-12-12",
      semester: "Ganjil",
      attendanceStatus: "HADIR",
      predicate: "Sangat Baik (A)",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List queries succeed for owner, fail for another user
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("students").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("grades").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("eskul_records").get());
});
