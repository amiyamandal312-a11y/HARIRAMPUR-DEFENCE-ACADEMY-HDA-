const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "amiyamandal312@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function sampleQuestionMap() {
  return {
    id: "math_1",
    section: "MATH",
    text: "What is 25% of 240?",
    options: ["50", "60", "70", "80"],
    correctIndex: 1,
    explanation: "25% of 240 = 60",
    translations: {
      en: {
        text: "What is 25% of 240?",
        options: ["50", "60", "70", "80"],
        explanation: "25% of 240 = 60",
      },
      hi: {
        text: "240 का 25% क्या है?",
        options: ["50", "60", "70", "80"],
        explanation: "240 का 25% = 60",
      },
      bn: {
        text: "240-এর 25% কত?",
        options: ["50", "60", "70", "80"],
        explanation: "240-এর 25% = 60",
      },
    },
  };
}

function validQuestionSetPayload(uid, email, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    title: "SSC GD Mock Set 1",
    description: "Full bilingual and Bengali practice set",
    published: true,
    questionCount: 1,
    createdByUid: uid,
    createdByEmail: email,
    questions: [sampleQuestionMap()],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validAttemptPayload(uid, overrides = {}) {
  return {
    userId: uid,
    questionSetId: "set_001",
    questionSetTitle: "SSC GD Mock Set 1",
    totalQuestions: 20,
    attempted: 15,
    correct: 12,
    wrong: 3,
    unattempted: 5,
    totalScore: 23.25,
    maxScore: 40.0,
    accuracyPercent: 80.0,
    totalTimeUsedSeconds: 540,
    createdAt: new Date(Date.now() - 1000),
    ...overrides,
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

test("Unauthenticated users cannot read or write question_sets or attempts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertFails(
    unauthDb.collection("question_sets").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb
      .collection("question_sets")
      .doc("set_1")
      .set(validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
});

test("Verified admin can create, update, list, and delete question_sets", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  const payload = validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL);
  await assertSucceeds(adminDb.collection("question_sets").doc("set_001").set(payload));

  // Admin partial update (cannot touch createdAt / createdByUid)
  await assertSucceeds(
    adminDb.collection("question_sets").doc("set_001").update({
      title: "SSC GD Mock Set 1 (Updated)",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can list all sets (published or draft)
  await assertSucceeds(adminDb.collection("question_sets").get());

  // Admin can delete
  await assertSucceeds(adminDb.collection("question_sets").doc("set_001").delete());
});

test("Email spoofing test: unverified admin email is strictly rejected", async () => {
  const spoofedDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  await assertFails(
    spoofedDb
      .collection("question_sets")
      .doc("spoof_set")
      .set(validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL))
  );
});

test("Regular authenticated user can read published sets via filtered query, but cannot write or read drafts or unfiltered list", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("question_sets")
      .doc("pub_1")
      .set(validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL, { published: true }));
    await db
      .collection("question_sets")
      .doc("draft_1")
      .set(validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL, { published: false }));
  });

  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  // Filtered query matching rule succeeds
  await assertSucceeds(
    aliceDb.collection("question_sets").where("published", "==", true).get()
  );

  // Direct get of published doc succeeds; draft doc fails
  await assertSucceeds(aliceDb.collection("question_sets").doc("pub_1").get());
  await assertFails(aliceDb.collection("question_sets").doc("draft_1").get());

  // Unfiltered list query fails for non-admin
  await assertFails(aliceDb.collection("question_sets").get());

  // Regular user cannot create, update, or delete any question set
  await assertFails(
    aliceDb
      .collection("question_sets")
      .doc("user_set")
      .set(validQuestionSetPayload(ALICE_UID, "alice@example.com"))
  );
  await assertFails(
    aliceDb
      .collection("question_sets")
      .doc("pub_1")
      .update({ title: "Hijacked", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(aliceDb.collection("question_sets").doc("pub_1").delete());
});

test("Admin shadow update, ghost fields, future timestamps, and out-of-bounds payloads are rejected", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  // Ghost field rejected
  await assertFails(
    adminDb
      .collection("question_sets")
      .doc("ghost_set")
      .set(validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL, { isVerified: true }))
  );

  // @DocumentId "id" key inside document payload rejected
  await assertFails(
    adminDb
      .collection("question_sets")
      .doc("id_poison")
      .set(validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL, { id: "id_poison" }))
  );

  // Future timestamp rejected
  await assertFails(
    adminDb
      .collection("question_sets")
      .doc("future_ts")
      .set(
        validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL, {
          createdAt: new Date(Date.now() + 60000),
        })
      )
  );

  // Immutable createdAt mutation on update rejected
  await assertSucceeds(
    adminDb
      .collection("question_sets")
      .doc("valid_set")
      .set(validQuestionSetPayload(ADMIN_UID, ADMIN_EMAIL))
  );
  await assertFails(
    adminDb.collection("question_sets").doc("valid_set").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("User attempts subcollection enforces strict owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attempts")
      .doc("att_1")
      .set(validAttemptPayload(ALICE_UID))
  );

  // Alice can list and get her own attempts
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").get()
  );

  // Attempts are immutable (update forbidden)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attempts")
      .doc("att_1")
      .update({ totalScore: 160 })
  );

  // Bob cannot read, write, or delete Alice's attempts
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attempts")
      .doc("att_2")
      .set(validAttemptPayload(BOB_UID))
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").delete()
  );
});
