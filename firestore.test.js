const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated user cannot read or write user accounts or history", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set({
        userId: ALICE_UID,
        verifiedEmail: "alice@gmail.com",
        authStatus: "Terautentikasi",
        membershipStatus: "Belum dapat diverifikasi",
        registeredAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("verification_history")
      .get()
  );
});

test("Owner can create, read, and partially update own UserAccount while immutable fields stay locked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set({
        userId: ALICE_UID,
        verifiedEmail: "alice@gmail.com",
        authStatus: "Terautentikasi",
        membershipStatus: "Belum dapat diverifikasi",
        registeredAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update allowed
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        authStatus: "Terverifikasi",
        membershipStatus: "Belum dapat diverifikasi",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Immutable registeredAt mutation must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        registeredAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Ghost field injection must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        isAdmin: true,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Listing /users root collection must fail
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user access to user account and verification history is denied", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .set({
        userId: BOB_UID,
        verifiedEmail: "bob@gmail.com",
        authStatus: "Terautentikasi",
        membershipStatus: "Belum dapat diverifikasi",
        registeredAt: created,
        updatedAt: created,
      });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("verification_history")
      .doc("entry_1")
      .set({
        userId: BOB_UID,
        maskedEmail: "bo***@gmail.com",
        verificationStatus: "BERHASIL_DIVERIFIKASI",
        membershipStatus: "Belum dapat diverifikasi",
        statusMessage: "Akun Google terverifikasi.",
        checkedAt: created,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({ authStatus: "Hacked" })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("verification_history")
      .get()
  );
});

test("Owner can list empty or populated verification_history, create valid entries, and cannot tamper/update entries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const historyCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("verification_history");

  // Empty list query must succeed
  await assertSucceeds(historyCol.get());

  const now = new Date(Date.now() - 1000);
  await assertSucceeds(
    historyCol.doc("entry_1").set({
      userId: ALICE_UID,
      maskedEmail: "al***@gmail.com",
      verificationStatus: "BERHASIL_DIVERIFIKASI",
      membershipStatus: "Belum dapat diverifikasi",
      statusMessage: "Kepemilikan akun Google terverifikasi. Status keanggotaan belum dapat diverifikasi.",
      checkedAt: now,
    })
  );

  // Ordered query matching AccountRepository
  await assertSucceeds(historyCol.orderBy("checkedAt", "desc").get());

  // Append-only: update must fail
  await assertFails(
    historyCol.doc("entry_1").update({
      membershipStatus: "Premium",
    })
  );

  // Invalid enum must fail
  await assertFails(
    historyCol.doc("entry_2").set({
      userId: ALICE_UID,
      maskedEmail: "al***@gmail.com",
      verificationStatus: "FAKE_STATUS",
      membershipStatus: "Belum dapat diverifikasi",
      statusMessage: "Invalid status",
      checkedAt: now,
    })
  );

  // Future timestamp must fail
  await assertFails(
    historyCol.doc("entry_3").set({
      userId: ALICE_UID,
      maskedEmail: "al***@gmail.com",
      verificationStatus: "GAGAL_VERIFIKASI",
      membershipStatus: "Belum dapat diverifikasi",
      statusMessage: "Future check",
      checkedAt: new Date(Date.now() + 60000),
    })
  );

  // @DocumentId `id` field in payload must fail
  await assertFails(
    historyCol.doc("entry_4").set({
      id: "entry_4",
      userId: ALICE_UID,
      maskedEmail: "al***@gmail.com",
      verificationStatus: "GAGAL_VERIFIKASI",
      membershipStatus: "Belum dapat diverifikasi",
      statusMessage: "Extra id key",
      checkedAt: now,
    })
  );

  // Owner delete succeeds
  await assertSucceeds(historyCol.doc("entry_1").delete());
});
