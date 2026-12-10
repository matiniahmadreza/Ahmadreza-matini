const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("vocabProgress").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      currentLevel: "A1",
      dailyGoalMinutes: 35,
      streakDays: 1,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile create, partial update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ali",
      currentLevel: "A1",
      dailyGoalMinutes: 35,
      streakDays: 1,
      lastActiveDate: "2026-12-10",
      lastLessonId: "gram_alphabet",
      lastLessonTitle: "الفبای ارمنی شرقی",
      darkThemeMode: "SYSTEM",
      ttsSpeechRate: 0.9,
      completedGrammarIds: [],
      completedConversationIds: [],
      weakTopics: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 40,
      currentLevel: "A2",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      currentLevel: "A1",
      dailyGoalMinutes: 30,
      streakDays: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ streakDays: 99, updatedAt: new Date(Date.now() - 1000) }));
});

test("VocabProgress & Leitner box create, update, and shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").doc("v_barev").set({
      userId: ALICE_UID,
      armenian: "Բարև",
      persianPronunciation: "باِرِو",
      persianMeaning: "سلام",
      englishMeaning: "Hello",
      partOfSpeech: "عبارت",
      category: "GREETINGS",
      exampleArmenian: "Բարև ձեզ",
      examplePronunciation: "باِرِو دزِز",
      exampleTranslation: "سلام به شما",
      difficulty: "A1",
      learningStatus: "LEARNING",
      inLeitner: true,
      leitnerBox: 1,
      nextReviewEpochMs: 1700000000000,
      lastReviewEpochMs: 1699913600000,
      favorite: true,
      custom: false,
      deleted: false,
      customListName: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").get()
  );

  // Move between boxes
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").doc("v_barev").update({
      leitnerBox: 2,
      learningStatus: "REVIEW",
      nextReviewEpochMs: 1700172800000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").doc("v_bad").set({
      id: "v_bad",
      userId: ALICE_UID,
      armenian: "տուն",
      persianPronunciation: "تون",
      persianMeaning: "خانه",
      category: "HOUSE_RENTING",
      difficulty: "A1",
      learningStatus: "NEW",
      inLeitner: false,
      leitnerBox: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot list or read Alice's vocab
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("vocabProgress").get());
});

test("Resources, QuizResults, DailyPlans, and TutorMessages CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("resources").doc("res_haylingua").set({
      userId: ALICE_UID,
      title: "Haylingua",
      creator: "Haylingua",
      level: "A1",
      contentType: "پادکست",
      persianDescription: "توضیح",
      duration: "5 min",
      url: "https://haylingua.am",
      topics: ["الفبا"],
      saved: true,
      completed: false,
      progressPercent: 40,
      personalNote: "عالی بود",
      custom: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizResults").doc("quiz_1").set({
      userId: ALICE_UID,
      topic: "احوالپرسی",
      exerciseType: "MULTIPLE_CHOICE",
      score: 90,
      totalQuestions: 10,
      correctCount: 9,
      mistakes: ["ծիրան|زردآلو|سیب"],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyPlans").doc("2026-12-10").set({
      userId: ALICE_UID,
      dateKey: "2026-12-10",
      goalMinutes: 35,
      completedTaskIds: ["task_leitner", "task_vocab"],
      minutesCompleted: 20,
      notes: "مرور امروز",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tutorMessages").doc("msg_1").set({
      userId: ALICE_UID,
      role: "user",
      text: "تفاوت ուր و որտեղ چیه؟",
      topic: "grammar",
      createdAt: now,
      updatedAt: now,
    })
  );
});
