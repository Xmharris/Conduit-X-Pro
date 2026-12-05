const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "gen-lang-client-0988955274";
const DATABASE_ID = "ai-studio-android-youcondu-89d70e2e-f5dc-40ad-be00-5de3e4d8ebb6";

let testEnv;

function getDb(context) {
  return context.firestore();
}

function validTs() {
  return new Date(Date.now() - 2000);
}

function validReportPayload(db, uid = "tester_alice", overrides = {}) {
  return {
    reporterUid: uid,
    reporterName: "Alice Field Tester",
    reporterEmail: "alice@example.com",
    title: "3-Point Saddle mark overlaps on small screen",
    description: "When entering 4.5 inch height on a compact screen, the center mark callout clips slightly.",
    stepsToReproduce: "1. Open Bending tab\n2. Select 3-Point Saddle\n3. Enter 4.5 height",
    category: "DIAGRAMS",
    severity: "MEDIUM",
    status: "OPEN",
    releaseVersion: "3.0",
    versionCode: 3,
    deviceModel: "Google Pixel 8",
    androidVersion: "Android 15 (SDK 35)",
    activeTab: "Bending",
    themeMode: "DARK",
    attachmentAttached: true,
    createdAt: validTs(),
    updatedAt: validTs(),
    ...overrides,
  };
}

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: "127.0.0.1",
      port: 8085,
      rules: fs.readFileSync("firestore.rules", "utf8"),
    },
  });
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test.after(async () => {
  await testEnv.cleanup();
});

test("unauthenticated user is denied read and write", async () => {
  const unauthDb = getDb(testEnv.unauthenticatedContext());
  await assertFails(unauthDb.collection("bugReports").doc("rep_1").set(validReportPayload(unauthDb, "anon")));
  await assertFails(unauthDb.collection("bugReports").doc("rep_1").get());
  await assertFails(unauthDb.collection("bugReports").get());
});

test("tester can submit valid bug report and query only their own reports", async () => {
  const aliceDb = getDb(testEnv.authenticatedContext("tester_alice", {
    email: "alice@example.com",
    email_verified: true,
  }));

  const bobDb = getDb(testEnv.authenticatedContext("tester_bob", {
    email: "bob@example.com",
    email_verified: true,
  }));

  await assertSucceeds(aliceDb.collection("bugReports").doc("rep_alice_1").set(validReportPayload(aliceDb, "tester_alice")));
  await assertSucceeds(bobDb.collection("bugReports").doc("rep_bob_1").set(validReportPayload(bobDb, "tester_bob")));

  // Alice can read her own report and list with where("reporterUid", "==", "tester_alice")
  await assertSucceeds(aliceDb.collection("bugReports").doc("rep_alice_1").get());
  const aliceList = await assertSucceeds(
    aliceDb.collection("bugReports").where("reporterUid", "==", "tester_alice").get()
  );
  assert.equal(aliceList.size, 1);

  // Alice CANNOT read Bob's report or run an unfiltered collection list
  await assertFails(aliceDb.collection("bugReports").doc("rep_bob_1").get());
  await assertFails(aliceDb.collection("bugReports").get());
});

test("tester cannot spoof another UID, initial status, triageNote, extra fields, or future timestamps", async () => {
  const aliceDb = getDb(testEnv.authenticatedContext("tester_alice", {
    email: "alice@example.com",
    email_verified: true,
  }));

  // Spoofed UID
  await assertFails(aliceDb.collection("bugReports").doc("rep_bad_1").set(validReportPayload(aliceDb, "tester_bob")));
  // Non-OPEN initial status
  await assertFails(aliceDb.collection("bugReports").doc("rep_bad_2").set(validReportPayload(aliceDb, "tester_alice", { status: "RESOLVED" })));
  // triageNote on create
  await assertFails(aliceDb.collection("bugReports").doc("rep_bad_3").set(validReportPayload(aliceDb, "tester_alice", { triageNote: "self-approved" })));
  // Unknown extra field
  await assertFails(aliceDb.collection("bugReports").doc("rep_bad_4").set(validReportPayload(aliceDb, "tester_alice", { admin: true })));
  // Future timestamp
  const futureDate = new Date(Date.now() + 60 * 60 * 1000);
  await assertFails(aliceDb.collection("bugReports").doc("rep_bad_5").set(validReportPayload(aliceDb, "tester_alice", { createdAt: futureDate })));
});

test("tester can edit own open report, cannot tamper status/immutable fields, and is locked out once RESOLVED", async () => {
  const aliceDb = getDb(testEnv.authenticatedContext("tester_alice", {
    email: "alice@example.com",
    email_verified: true,
  }));

  const adminDb = getDb(testEnv.authenticatedContext("admin_uid", {
    email: "xavierhatesgmail@gmail.com",
    email_verified: true,
  }));

  await assertSucceeds(aliceDb.collection("bugReports").doc("rep_edit_1").set(validReportPayload(aliceDb, "tester_alice")));

  // Valid owner edit
  await assertSucceeds(aliceDb.collection("bugReports").doc("rep_edit_1").update({
    title: "Updated saddle label overlap title",
    severity: "HIGH",
    updatedAt: validTs(),
  }));

  // Owner CANNOT change status or releaseVersion
  await assertFails(aliceDb.collection("bugReports").doc("rep_edit_1").update({
    status: "RESOLVED",
    updatedAt: validTs(),
  }));
  await assertFails(aliceDb.collection("bugReports").doc("rep_edit_1").update({
    releaseVersion: "9.9",
    updatedAt: validTs(),
  }));

  // Admin can read all reports and triage to RESOLVED with triageNote
  const allReports = await assertSucceeds(adminDb.collection("bugReports").get());
  assert.equal(allReports.size, 1);

  await assertSucceeds(adminDb.collection("bugReports").doc("rep_edit_1").update({
    status: "RESOLVED",
    triageNote: "Fixed label padding in v3.1 candidate.",
    updatedAt: validTs(),
  }));

  // Once RESOLVED, owner can no longer edit or delete the ticket
  await assertFails(aliceDb.collection("bugReports").doc("rep_edit_1").update({
    title: "Trying to edit resolved bug",
    updatedAt: validTs(),
  }));
  await assertFails(aliceDb.collection("bugReports").doc("rep_edit_1").delete());
});

test("owner can delete own OPEN report, and unverified admin email is rejected", async () => {
  const aliceDb = getDb(testEnv.authenticatedContext("tester_alice", {
    email: "alice@example.com",
    email_verified: true,
  }));

  const unverifiedAdminDb = getDb(testEnv.authenticatedContext("fake_admin", {
    email: "xavierhatesgmail@gmail.com",
    email_verified: false,
  }));

  await assertSucceeds(aliceDb.collection("bugReports").doc("rep_del_1").set(validReportPayload(aliceDb, "tester_alice")));
  await assertFails(unverifiedAdminDb.collection("bugReports").doc("rep_del_1").get());
  await assertSucceeds(aliceDb.collection("bugReports").doc("rep_del_1").delete());
});
