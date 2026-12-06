const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_bcs_01";
const BOB_UID = "bob_bcs_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    examTarget: "51st BCS Preliminary",
    daysLeft: 90,
    levelAndSubject: "3rd-year undergraduate, Physics",
    campus: "Curzon Hall, TSC, Central Shaheed Minar",
    homeDistrict: "Dhaka",
    strengths: "Mechanics, Optics, Probability",
    hobbies: "Guitar, Cricket",
    avoidAnchors: "",
    starterSeeded: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validNotePayload(uid, now) {
  return {
    userId: uid,
    subjectId: "bangladesh_affairs",
    topicTitle: "ভাষা আন্দোলন (১৯৪৭–১৯৫৬)",
    mode: "TOPIC_FROM_SCRATCH",
    importanceStars: 5,
    sharePercent: "8%",
    expectedMarks: "≈2 of 25 (BCS Prelim)",
    examsSeen: ["BCS", "Bank", "PSC"],
    buildsOn: "দেশভাগ ১৯৪৭",
    connectsTo: "১৯৫৪ যুক্তফ্রন্ট, ১৯৭১",
    studyTimeMinutes: 60,
    dataAsOf: "2026-12",
    hookQuestion: "১৯৪৮ সালে উর্দু একমাত্র রাষ্ট্রভাষা ঘোষণার পরও কীভাবে ১৯৫৬ সালে বাংলা রাষ্ট্রভাষা হলো?",
    storyTitle: "আমতলার সকাল",
    storyBody: "২১ ফেব্রুয়ারি ১৯৫২, আমতলায় ছাত্ররা ১৪৪ ধারা ভাঙার সিদ্ধান্ত নেয়।",
    storyReconstructionNote: "(দৃশ্যটি পুনর্নির্মিত; ঘটনা, তারিখ ও স্থান ঐতিহাসিক।)",
    preTestItems: [{ question: "কবে বাংলা রাষ্ট্রভাষা হয়?", answer: "১৯৫৬" }],
    storyTerms: [{ termBn: "১৪৪ ধারা", termEn: "Section 144", meaning: "জমায়েত নিষিদ্ধ", nameClue: "", hook: "সমাবেশে তালা" }],
    mapNodes: [{ id: "n1", label: "১৯৪৮ ঘোষণা", dateLabel: "১৯৪৮", role: "cause", arrowLabel: "ক্ষোভ", arrowSymbol: "⇒" }],
    keyTerms: [{ termBn: "রাষ্ট্রভাষা", termEn: "State Language", meaning: "সরকারি ভাষা", decoder: "", hook: "" }],
    factCards: [{ title: "১৯৫৬ সংবিধান", fact: "অনুচ্ছেদ ২১৪", why: "১৯৫৪ যুক্তফ্রন্টের বিজয়", anchorLink: "লিপ ইয়ার", neighbourLink: "১৯৫২", crossSubjectLink: "", examAngle: "গৃহীত বনাম কার্যকর", provenance: "Explanation" }],
    causeEffectChains: [{ title: "ভাষা থেকে জাতি", level: "L3", background: "জনসংখ্যা বনাম ক্ষমতা", trigger: "নাজিমুদ্দিনের ঘোষণা", mechanism: "১৪৪ ধারা ভঙ্গ", immediateEffect: "শহীদ মিনার", longTermEffect: "১৯৫৬ সংবিধান", significanceToday: "অনুচ্ছেদ ৩", counterfactual: "উর্দু-একমাত্র নীতি না থাকলে ঘটত না" }],
    neuralWebHubs: [{ hub: "২১ ফেব্রুয়ারি ১৯৫২", links: "৮ ফাল্গুন · শহীদ মিনার · UNESCO ১৯৯৯" }],
    bridgeList: [{ targetSubject: "বাংলা সাহিত্য", bridgeText: "মুনীর চৌধুরীর কবর নাটক (১৯৫৩)" }],
    mnemonics: [{ device: "বিশ্বকাপ ছন্দ: ৪৮ → ৫২ → ৫৬", encodes: "ভাষা আন্দোলনের ৩ ধাপ", decodeLines: ["৪৮: ঘোষণা", "৫২: রক্ত", "৫৬: স্বীকৃতি"], scene: "প্রতি ৪ বছরে বিশ্বকাপের মতো ধাপ", whyItSticks: "লিপ ইয়ার ও বিশ্বকাপ ছন্দ", score: 11, orderGate: "passed" }],
    confusionBreakers: [{ title: "১৯৪৮-এর দুই ভাষণ", labelA: "রেসকোর্স", labelB: "কার্জন হল", rows: [{ point: "তারিখ", a: "২১ মার্চ", b: "২৪ মার্চ", cue: "জনসভা আগে, সমাবর্তন পরে" }] }],
    examRadarItems: [{ tag: "[BCS-45 · 2023]", examFamily: "BCS", question: "কবে UNESCO স্বীকৃতি দেয়?", options: ["১৯৯৮", "১৯৯৯", "২০০০", "২০০১"], correctIndex: 1, whyCorrect: "১৭ নভেম্বর ১৯৯৯", distractorBreakdown: "২০০০ প্রথম পালন", relatedNext: "প্যারিস সদর দপ্তর", trapAndVariation: "ঘোষণা বনাম প্রথম পালন" }],
    cadreInsight: "সংবিধান অনুচ্ছেদ ৩ এবং বাংলা ভাষা প্রচলন আইন ১৯৮৭।",
    retrievalWhyQuestions: [{ question: "২১ ফেব্রুয়ারি তারিখটি কেন বাছা হয়?", answer: "বাজেট অধিবেশন ছিল" }],
    retrievalCuedItems: [{ prompt: "১৯৫৬ সংবিধানের অনুচ্ছেদ ২__", answer: "২১৪" }],
    retrievalMcqs: [{ question: "আন্তর্জাতিক মাতৃভাষা দিবস প্রথম পালিত হয়?", options: ["১৯৯৯", "২০০০", "২০০১", "১৯৯৮"], correctIndex: 1, explanation: "ঘোষণা ১৯৯৯, প্রথম পালন ২০০০", anchor: "২০০০ সাল" }],
    retrievalReverseQuestions: [{ question: "২৯ ফেব্রুয়ারি ১৯৫৬ কেন মনে রাখা সহজ?", answer: "লিপ ইয়ারের দিন" }],
    quickRevisionLines: ["১৯৪৮ → ১৯৫২ → ১৯৫৬ (৪ বছর পরপর)"],
    topTraps: ["রেসকোর্স ২১ মার্চ বনাম কার্জন হল ২৪ মার্চ"],
    sources: ["Banglapedia — Language Movement"],
    reviewCount: 0,
    nextReviewEpochMs: Date.now() + 86400000,
    createdAt: now,
    updatedAt: now,
  };
}

function validErrorLogPayload(uid, now) {
  return {
    userId: uid,
    noteId: "starter_language_movement",
    subjectId: "bangladesh_affairs",
    topicTitle: "ভাষা আন্দোলন (১৯৪৭–১৯৫৬)",
    question: "আন্তর্জাতিক মাতৃভাষা দিবস প্রথম পালিত হয় কোন সালে?",
    correctAnswer: "২০০০",
    explanation: "ঘোষণা ১৭ নভেম্বর ১৯৯৯, প্রথম পালন ২১ ফেব্রুয়ারি ২০০০।",
    reasonCode: "C",
    consecutiveCorrect: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validMnemonicPayload(uid, now) {
  return {
    userId: uid,
    noteId: "starter_language_movement",
    subjectId: "bangladesh_affairs",
    topicTitle: "ভাষা আন্দোলন (১৯৪৭–১৯৫৬)",
    device: "বিশ্বকাপ ছন্দ: ১৯৪৮ → ১৯৫২ → ১৯৫৬",
    encodes: "ভাষা আন্দোলনের তিনটি প্রধান ধাপ",
    score: 11,
    createdAt: now,
    updatedAt: now,
  };
}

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

test("Unauthenticated user cannot read or write profiles, notes, errorLogs, or mnemonics", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, now)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set(validNotePayload(ALICE_UID, now))
  );
  await assertFails(db.collection("users").doc(ALICE_UID).collection("errorLogs").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("mnemonics").get());
});

test("Owner can create, read, and partially update UserProfile; shadow & future timestamp fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      daysLeft: 75,
      campus: "Curzon Hall, TSC",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost/shadow field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      daysLeft: 60,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject user listing
  await assertFails(aliceDb.collection("users").get());
});

test("Owner can create, list, update reviewCount, and delete StudyNote; extra id key & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty list query on subcollection succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());

  // Create note
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set(validNotePayload(ALICE_UID, created))
  );

  // Partial review check-in update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      reviewCount: 1,
      nextReviewEpochMs: Date.now() + 345600000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject extra @DocumentId 'id' key in payload
  const badNote = Object.assign({ id: "note_2" }, validNotePayload(ALICE_UID, created));
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set(badNote)
  );

  // Cross-user isolation: Bob cannot read, list, update, or delete Alice's notes
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      reviewCount: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());

  // Owner can delete
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete());
});

test("Owner can manage ErrorLog and MnemonicRegister with strict enum & bounds validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // ErrorLog create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("errorLogs").doc("err_1").set(validErrorLogPayload(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("errorLogs").doc("err_1").update({
      reasonCode: "R",
      consecutiveCorrect: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Invalid reasonCode rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("errorLogs").doc("err_1").update({
      reasonCode: "X",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Cross-user blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("errorLogs").get());

  // MnemonicRegister create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mnemonics").doc("mn_1").set(validMnemonicPayload(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mnemonics").doc("mn_1").update({
      score: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Out-of-bounds score (>12) rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("mnemonics").doc("mn_1").update({
      score: 15,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mnemonics").get());
});
