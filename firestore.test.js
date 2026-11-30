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
const WEEK_KEY = "2026-W48";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Andrei Elev",
    avatarIndex: 2,
    leagueCode: "LICEU7",
    xp: 120,
    coins: 50,
    streakDays: 3,
    lastActiveDate: "2026-11-28",
    dailyChallengeDate: "2026-11-28",
    completedVideoIds: ["vid_actions"],
    unlockedBadges: ["first_step"],
    completedDailyIds: ["daily_video"],
    simulationsCompleted: 1,
    mistakesCorrected: 2,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLeaderboardEntry(uid, ts, league = "LICEU7") {
  return {
    userId: uid,
    weekKey: WEEK_KEY,
    displayName: "Andrei Elev",
    avatarIndex: 2,
    leagueCode: league,
    weeklyXp: 240,
    bestReturnPercent: 8.5,
    disciplineScore: 92,
    isPublic: true,
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated users are denied on all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, ts))
  );
  await assertFails(
    unauth
      .collection("weekly_leaderboard")
      .where("isPublic", "==", true)
      .where("weekKey", "==", WEEK_KEY)
      .get()
  );
});

test("Owner can create and partially update UserProfile; ghost fields and cross-user access fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 200,
      coins: 90,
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

  // Ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      xp: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User simulation runs: owner can create/list/delete; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const simPayload = {
    userId: ALICE_UID,
    scenarioId: "nvda_ai_2024",
    scenarioTitle: "Boom-ul AI NVIDIA",
    finalPortfolioValue: 11240.5,
    returnPercent: 12.4,
    disciplineScore: 88,
    mistakesCount: 1,
    xpEarned: 140,
    feedbackSummary: "Diversificare bună, ai evitat panic selling.",
    createdAt: ts,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("simulations").doc("sim_1").set(simPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("simulations").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("simulations").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("simulations")
      .doc("sim_1")
      .update({ xpEarned: 9999 })
  );
});

test("Weekly leaderboard: owner can publish/update own entry; filtered public query succeeds; unfiltered query and tampering fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);
  const entryId = `${WEEK_KEY}_${ALICE_UID}`;

  await assertSucceeds(
    aliceDb
      .collection("weekly_leaderboard")
      .doc(entryId)
      .set(validLeaderboardEntry(ALICE_UID, ts))
  );

  // Wrong document ID fails
  await assertFails(
    aliceDb
      .collection("weekly_leaderboard")
      .doc(`${WEEK_KEY}_${BOB_UID}`)
      .set(validLeaderboardEntry(ALICE_UID, ts))
  );

  // Owner update succeeds
  await assertSucceeds(
    aliceDb.collection("weekly_leaderboard").doc(entryId).update({
      weeklyXp: 360,
      bestReturnPercent: 14.2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user update fails
  await assertFails(
    bobDb.collection("weekly_leaderboard").doc(entryId).update({
      weeklyXp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    bobDb
      .collection("weekly_leaderboard")
      .where("isPublic", "==", true)
      .where("weekKey", "==", WEEK_KEY)
      .get()
  );

  // Unfiltered query must fail
  await assertFails(bobDb.collection("weekly_leaderboard").get());
});
