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

// --- 1. GLOBAL SAFETY NET & UNAUTHENTICATED ACCESS ---
test("Unauthenticated user: cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      totalQuizScore: 0,
      totalAnswered: 0,
      completedTopics: ["step1"],
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topicProgress")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizAttempts")
      .get()
  );
  await assertFails(unauthDb.collection("unknown_collection").doc("x").get());
});

// --- 2. USER PROFILE CREATE, PARTIAL UPDATE & SECURITY BOUNDS ---
test("Authenticated owner: valid Kotlin UserLabProfile create & partial updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Mirror Kotlin UserLabProfile create payload (no `id` field, optional nulls omitted)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Lab",
      totalQuizScore: 0,
      totalAnswered: 0,
      completedTopics: ["step1"],
      playgroundText: "A",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Read own profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Scoped list query matches allow list rule
  await assertSucceeds(
    aliceDb.collection("users").where("userId", "==", ALICE_UID).get()
  );

  // Partial update: quiz totals + completedTopics + playgroundText
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalQuizScore: 30,
      totalAnswered: 4,
      completedTopics: ["step1", "step2"],
      playgroundText: "HELLO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial update: completedTopics only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      completedTopics: ["step1", "step2", "step3"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Partial update: profile metadata only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Coder",
      photoUrl: "https://example.com/avatar.png",
      updatedAt: new Date(Date.now() - 250),
    })
  );
});

test("UserLabProfile: rejects ghost fields, immutable mutation, future timestamps, and extra id", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Lab",
      totalQuizScore: 0,
      totalAnswered: 0,
      completedTopics: ["step1"],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Shadow update with ghost field (role escalation)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalQuizScore: 50,
      totalAnswered: 5,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Negative score / out-of-bounds score
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalQuizScore: -10,
      totalAnswered: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Unfiltered list on /users must fail
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user isolation: Alice cannot read, list, create, or mutate Bob's profile", async () => {
  const bobCreated = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      totalQuizScore: 100,
      totalAnswered: 10,
      completedTopics: ["step1"],
      createdAt: bobCreated,
      updatedAt: bobCreated,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").where("userId", "==", BOB_UID).get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      totalQuizScore: 999,
      totalAnswered: 10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: ALICE_UID,
      displayName: "Spoof",
      totalQuizScore: 0,
      totalAnswered: 0,
      completedTopics: [],
      createdAt: bobCreated,
      updatedAt: bobCreated,
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());
});

// --- 3. TOPIC PROGRESS SUBCOLLECTION ---
test("TopicProgress subcollection: owner create, update, list succeed; cross-user & invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollection list query succeeds cleanly (no existing() crash)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topicProgress")
      .get()
  );

  // Valid create matching sanitized topicId ("morse_code")
  const topicRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("topicProgress")
    .doc("morse_code");

  await assertSucceeds(
    topicRef.set({
      userId: ALICE_UID,
      topic: "Morse Code",
      score: 10,
      answered: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    topicRef.update({
      score: 20,
      answered: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject topic rename or userId spoofing
  await assertFails(
    topicRef.update({
      topic: "ASCII",
      score: 20,
      answered: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId `id` field inside map
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topicProgress")
      .doc("ascii")
      .set({
        id: "ascii",
        userId: ALICE_UID,
        topic: "ASCII",
        score: 10,
        answered: 1,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user read/list/write blocked
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topicProgress")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topicProgress")
      .doc("morse_code")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topicProgress")
      .doc("ascii")
      .set({
        userId: BOB_UID,
        topic: "ASCII",
        score: 10,
        answered: 1,
        createdAt: created,
        updatedAt: created,
      })
  );
});

// --- 4. QUIZ ATTEMPTS SUBCOLLECTION ---
test("QuizAttempts subcollection: owner create & list succeed; updates are immutable; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const attemptRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("quizAttempts")
    .doc("attempt_1");

  await assertSucceeds(
    attemptRef.set({
      userId: ALICE_UID,
      topic: "ASCII",
      score: 40,
      totalQuestions: 4,
      createdAt: created,
    })
  );

  // Ordered query matching Kotlin repository
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizAttempts")
      .orderBy("createdAt", "desc")
      .limit(10)
      .get()
  );

  // Immutable: update must fail even for owner
  await assertFails(attemptRef.update({ score: 100 }));

  // Cross-user list/create blocked
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizAttempts")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizAttempts")
      .doc("attempt_2")
      .set({
        userId: BOB_UID,
        topic: "BCD",
        score: 20,
        totalQuestions: 4,
        createdAt: created,
      })
  );
});
