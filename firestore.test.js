const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pres_123";
const BOB_UID = "bob_rival_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCareerPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    presidentName: "Elena Vance",
    party: "CENTRIST",
    advisor: "ECONOMIST",
    status: "ACTIVE",
    termNumber: 1,
    currentWeek: 1,
    approval: 54.0,
    treasuryBillions: 120.0,
    gdpGrowth: 2.4,
    inflation: 2.6,
    unemployment: 4.5,
    stability: 72.0,
    congressSupport: 56.0,
    internationalStanding: 68.0,
    politicalCapital: 40,
    campaignFunds: 25.0,
    peakApproval: 54.0,
    billsSignedCount: 0,
    billsVetoedCount: 0,
    crisesResolvedCount: 0,
    electionsWon: 0,
    activePolicyIds: ["grid_modernization"],
    regionSupport: {
      north_belt: 51.0,
      capital_metro: 58.0,
      heartland: 48.0,
      sunbelt_coast: 53.0,
      mountain_west: 49.0,
      southern_ports: 52.0,
    },
    budgetRates: {
      taxRate: 28.0,
      defense: 50.0,
      healthcare: 55.0,
      infrastructure: 45.0,
      education: 50.0,
      energy: 45.0,
    },
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validLegacyPayload(uid, overrides = {}) {
  return {
    userId: uid,
    presidentName: "Elena Vance",
    party: "CENTRIST",
    termsServed: 2,
    electionsWon: 1,
    peakApproval: 74.5,
    finalApproval: 66.2,
    finalGdpGrowth: 3.4,
    finalInflation: 2.2,
    billsSignedCount: 14,
    crisesResolvedCount: 11,
    legacyScore: 842,
    legacyGrade: "A",
    legacyTitle: "The Architect of Stability",
    outcome: "Term-Limited Stateswoman",
    createdAt: new Date(Date.now() - 2000),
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

test("Unauthenticated user cannot read or write careers or legacyRecords", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("careers").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_1")
      .set(validCareerPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("legacyRecords")
      .doc("legacy_1")
      .set(validLegacyPayload(ALICE_UID))
  );
});

test("Owner can create, list, checkpoint-update, conclude, and cannot mutate concluded career", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const careerRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("careers")
    .doc("career_1");

  await assertSucceeds(careerRef.set(validCareerPayload(ALICE_UID)));

  // List query matching Kotlin repository observeCareers(userId)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("careers").get()
  );

  // Checkpoint partial update during ACTIVE term
  await assertSucceeds(
    careerRef.update({
      currentWeek: 24,
      approval: 61.5,
      peakApproval: 61.5,
      billsSignedCount: 3,
      politicalCapital: 55,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    careerRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field injection
  await assertFails(
    careerRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp tampering
  await assertFails(
    careerRef.update({
      currentWeek: 25,
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Conclude career (terminal state transition)
  await assertSucceeds(
    careerRef.update({
      status: "CONCLUDED",
      currentWeek: 208,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: subsequent update on CONCLUDED career must fail
  await assertFails(
    careerRef.update({
      approval: 99.0,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Cross-user isolation: Bob cannot read, list, update, or delete Alice's records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_1")
      .set(validCareerPayload(ALICE_UID))
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("careers").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_1")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_1")
      .update({ approval: 10.0, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_1")
      .delete()
  );
});

test("LegacyRecord: owner can create, list, delete; updates and extra @DocumentId id key are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const legacyCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("legacyRecords");

  await assertSucceeds(
    legacyCol.doc("legacy_1").set(validLegacyPayload(ALICE_UID))
  );
  await assertSucceeds(legacyCol.get());

  // Immutable: update must fail
  await assertFails(
    legacyCol.doc("legacy_1").update({ legacyScore: 999 })
  );

  // Reject @DocumentId 'id' key inside document body
  await assertFails(
    legacyCol
      .doc("legacy_2")
      .set(validLegacyPayload(ALICE_UID, { id: "legacy_2" }))
  );

  // Reject out-of-bounds legacyScore
  await assertFails(
    legacyCol
      .doc("legacy_3")
      .set(validLegacyPayload(ALICE_UID, { legacyScore: 9999 }))
  );

  await assertSucceeds(legacyCol.doc("legacy_1").delete());
});
