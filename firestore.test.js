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
const CHARLIE_UID = "charlie_uid_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function authedDb(uid, emailVerified = true) {
  return testEnv
    .authenticatedContext(uid, {
      email: `${uid}@example.com`,
      email_verified: emailVerified,
    })
    .firestore();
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

test("Unauthenticated & unverified users are denied across users, ledgers, months, and invites", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const unverifiedDb = authedDb(ALICE_UID, false);
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unverifiedDb.collection("users").doc(ALICE_UID).get());

  await assertFails(
    unverifiedDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      activeLedgerId: "ledger_alice_1",
      personalLedgerId: "ledger_alice_1",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(unauthDb.collection("ledgers").doc("ledger_alice_1").get());
  await assertFails(
    unauthDb
      .collection("ledgers")
      .doc("ledger_alice_1")
      .collection("months")
      .doc("2026-11")
      .get()
  );
  await assertFails(unauthDb.collection("invites").doc("MT123456").get());
});

test("Owner bootstrap flow (ledger -> user profile -> invite -> month bucket) succeeds and matches CloudSyncRepository payloads", async () => {
  const aliceDb = authedDb(ALICE_UID);
  const past = new Date(Date.now() - 5000);
  const ledgerId = "ledger_alice_1";
  const inviteCode = "MTABC123";

  // 1. Create personal ledger
  await assertSucceeds(
    aliceDb.collection("ledgers").doc(ledgerId).set({
      id: ledgerId,
      name: "Family Wallet",
      ownerId: ALICE_UID,
      inviteCode,
      memberUids: [ALICE_UID],
      memberProfiles: { [ALICE_UID]: "Alice" },
      activeMonths: ["2026-11"],
      budgetsByMonth: {
        "2026-11": { Food: 3000000, Transport: 1500000 },
      },
      customCategories: {},
      savingsGoals: {
        goal_1: {
          id: "goal_1",
          name: "Emergency Fund",
          targetAmount: 25000000,
          savedAmount: 14500000,
          icon: "piggy",
          color: "emerald",
          createdAt: 1700000000000,
        },
      },
      memberAvatars: { [ALICE_UID]: "preset:p-emerald" },
      familyAvatar: "preset:f-home",
      createdAt: past,
      updatedAt: past,
    })
  );

  // 2. Create user profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      activeLedgerId: ledgerId,
      personalLedgerId: ledgerId,
      photoData: "preset:p-emerald",
      createdAt: past,
      updatedAt: past,
    })
  );

  // 3. Create invite lookup
  await assertSucceeds(
    aliceDb.collection("invites").doc(inviteCode).set({
      code: inviteCode,
      ledgerId,
      ledgerName: "Family Wallet",
      ownerId: ALICE_UID,
      active: true,
      createdAt: past,
    })
  );

  // 4. Create month bucket
  await assertSucceeds(
    aliceDb
      .collection("ledgers")
      .doc(ledgerId)
      .collection("months")
      .doc("2026-11")
      .set({
        monthKey: "2026-11",
        ledgerId,
        transactions: {
          tx_1: {
            id: "tx_1",
            type: "expense",
            amount: 45000,
            category: "Food",
            description: "Lunch",
            date: "2026-11-28",
            createdAt: 1700000000000,
            imageData: "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD/",
            updatedByUid: ALICE_UID,
          },
        },
        updatedByUid: ALICE_UID,
        updatedAt: past,
      })
  );

  // Read back single documents
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("ledgers").doc(ledgerId).get());
  await assertSucceeds(
    aliceDb
      .collection("ledgers")
      .doc(ledgerId)
      .collection("months")
      .doc("2026-11")
      .get()
  );

  // Collection listing is strictly disabled on top-level collections and months
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("ledgers").get());
  await assertFails(aliceDb.collection("invites").get());
  await assertFails(
    aliceDb.collection("ledgers").doc(ledgerId).collection("months").get()
  );
});

test("Cross-user isolation: non-member cannot read or modify another user's profile, ledger, or months", async () => {
  const aliceDb = authedDb(ALICE_UID);
  const bobDb = authedDb(BOB_UID);
  const past = new Date(Date.now() - 5000);
  const ledgerId = "ledger_alice_private";

  await aliceDb.collection("ledgers").doc(ledgerId).set({
    id: ledgerId,
    name: "Alice Wallet",
    ownerId: ALICE_UID,
    inviteCode: "MTPRV123",
    memberUids: [ALICE_UID],
    memberProfiles: { [ALICE_UID]: "Alice" },
    activeMonths: [],
    budgetsByMonth: {},
    createdAt: past,
    updatedAt: past,
  });

  await aliceDb.collection("users").doc(ALICE_UID).set({
    uid: ALICE_UID,
    displayName: "Alice",
    email: "alice@example.com",
    activeLedgerId: ledgerId,
    personalLedgerId: ledgerId,
    createdAt: past,
    updatedAt: past,
  });

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("ledgers").doc(ledgerId).get());
  await assertFails(
    bobDb.collection("ledgers").doc(ledgerId).update({
      name: "Bob Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb
      .collection("ledgers")
      .doc(ledgerId)
      .collection("months")
      .doc("2026-11")
      .get()
  );
});

test("Invite code join, member updates, invite rotation, and non-owner leave flow match CloudSyncRepository", async () => {
  const aliceDb = authedDb(ALICE_UID);
  const bobDb = authedDb(BOB_UID);
  const past = new Date(Date.now() - 5000);
  const aliceLedger = "ledger_alice_shared";
  const bobLedger = "ledger_bob_personal";
  const inviteCode = "MTSHR123";
  const rotatedCode = "MTROT999";

  // Bootstrap Alice ledger + invite
  await assertSucceeds(
    aliceDb.collection("ledgers").doc(aliceLedger).set({
      id: aliceLedger,
      name: "Shared Home",
      ownerId: ALICE_UID,
      inviteCode,
      memberUids: [ALICE_UID],
      memberProfiles: { [ALICE_UID]: "Alice" },
      activeMonths: [],
      budgetsByMonth: {},
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("invites").doc(inviteCode).set({
      code: inviteCode,
      ledgerId: aliceLedger,
      ledgerName: "Shared Home",
      ownerId: ALICE_UID,
      active: true,
      createdAt: past,
    })
  );

  // Bootstrap Bob profile + personal ledger
  await assertSucceeds(
    bobDb.collection("ledgers").doc(bobLedger).set({
      id: bobLedger,
      name: "Bob Personal",
      ownerId: BOB_UID,
      inviteCode: "MTBOB123",
      memberUids: [BOB_UID],
      memberProfiles: { [BOB_UID]: "Bob" },
      activeMonths: [],
      budgetsByMonth: {},
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      uid: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      activeLedgerId: bobLedger,
      personalLedgerId: bobLedger,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob looks up active invite and joins Alice's ledger
  await assertSucceeds(bobDb.collection("invites").doc(inviteCode).get());
  await assertSucceeds(
    bobDb.collection("ledgers").doc(aliceLedger).update({
      memberUids: [ALICE_UID, BOB_UID],
      memberProfiles: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      lastJoinCode: inviteCode,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      activeLedgerId: aliceLedger,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Charlie cannot join with a bogus invite code
  const charlieDb = authedDb(CHARLIE_UID);
  await assertFails(
    charlieDb.collection("ledgers").doc(aliceLedger).update({
      memberUids: [ALICE_UID, BOB_UID, CHARLIE_UID],
      memberProfiles: {
        [ALICE_UID]: "Alice",
        [BOB_UID]: "Bob",
        [CHARLIE_UID]: "Charlie",
      },
      lastJoinCode: "MTBOGUS1",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Joined member (Bob) can add a transaction month & update budgets
  await assertSucceeds(
    bobDb
      .collection("ledgers")
      .doc(aliceLedger)
      .collection("months")
      .doc("2026-11")
      .set({
        monthKey: "2026-11",
        ledgerId: aliceLedger,
        transactions: {
          tx_bob: {
            id: "tx_bob",
            type: "expense",
            amount: 90000,
            category: "Bills",
            description: "Water bill",
            date: "2026-11-29",
            createdAt: 1700000000000,
            updatedByUid: BOB_UID,
          },
        },
        updatedByUid: BOB_UID,
        updatedAt: new Date(Date.now() - 1000),
      })
  );
  await assertSucceeds(
    bobDb.collection("ledgers").doc(aliceLedger).update({
      activeMonths: ["2026-11"],
      budgetsByMonth: { "2026-11": { Bills: 500000 } },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-owner (Bob) CANNOT rotate invite code or delete ledger
  await assertFails(
    bobDb.collection("ledgers").doc(aliceLedger).update({
      inviteCode: rotatedCode,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("ledgers").doc(aliceLedger).delete());

  // Owner (Alice) CAN create new invite, deactivate old invite, and rotate inviteCode
  await assertSucceeds(
    aliceDb.collection("invites").doc(rotatedCode).set({
      code: rotatedCode,
      ledgerId: aliceLedger,
      ledgerName: "Shared Home",
      ownerId: ALICE_UID,
      active: true,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("invites").doc(inviteCode).update({
      active: false,
      ledgerName: "Shared Home",
    })
  );
  await assertSucceeds(
    aliceDb.collection("ledgers").doc(aliceLedger).update({
      inviteCode: rotatedCode,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-owner (Bob) leaves shared ledger cleanly
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      activeLedgerId: bobLedger,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("ledgers").doc(aliceLedger).update({
      memberUids: [ALICE_UID],
      memberProfiles: { [ALICE_UID]: "Alice" },
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Validation guards reject future timestamps, immutable field tampering, and invalid avatar URLs", async () => {
  const aliceDb = authedDb(ALICE_UID);
  const past = new Date(Date.now() - 5000);
  const future = new Date(Date.now() + 120000);
  const ledgerId = "ledger_alice_guard";

  await assertFails(
    aliceDb.collection("ledgers").doc(ledgerId).set({
      id: ledgerId,
      name: "Guard Test",
      ownerId: ALICE_UID,
      inviteCode: "MTGRD123",
      memberUids: [ALICE_UID],
      memberProfiles: { [ALICE_UID]: "Alice" },
      activeMonths: [],
      budgetsByMonth: {},
      createdAt: future,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("ledgers").doc(ledgerId).set({
      id: ledgerId,
      name: "Guard Test",
      ownerId: ALICE_UID,
      inviteCode: "MTGRD123",
      memberUids: [ALICE_UID],
      memberProfiles: { [ALICE_UID]: "Alice" },
      activeMonths: [],
      budgetsByMonth: {},
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cannot mutate ownerId or createdAt
  await assertFails(
    aliceDb.collection("ledgers").doc(ledgerId).update({
      ownerId: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("ledgers").doc(ledgerId).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid familyAvatar URL
  await assertFails(
    aliceDb.collection("ledgers").doc(ledgerId).update({
      familyAvatar: "https://evil.example.com/pic.png",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
