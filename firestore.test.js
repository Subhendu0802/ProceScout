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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any PriceScout data", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("comparisons").get()
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("affiliateClicks").get()
  );
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("watchlist").doc("w1").set({
      userId: ALICE_UID,
      productId: "sony_xm5",
      title: "Sony WH-1000XM5",
      category: "Audio",
      lowestStore: "Amazon",
      currentPriceCents: 29800,
      targetPriceCents: 27500,
      originalPriceCents: 39999,
      alertsEnabled: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("UserProfile: owner create/update works; plan escalation and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      plan: "free",
      proWaitlistJoined: false,
      preferredBillingCycle: "annual",
      showSponsoredDeals: true,
      amazonTag: "pricescout-20",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      proWaitlistJoined: true,
      preferredBillingCycle: "monthly",
      amazonTag: "alice-deals-20",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject self-assigned plan escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      plan: "pro",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject Bob reading or updating Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Watchlist: owner CRUD and empty list succeed; extra keys & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Empty list query works without inspecting existing()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );

  // Valid create (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("sony_xm5")
      .set({
        userId: ALICE_UID,
        productId: "sony_xm5",
        title: "Sony WH-1000XM5",
        category: "Audio",
        lowestStore: "Amazon",
        currentPriceCents: 29800,
        targetPriceCents: 27500,
        originalPriceCents: 39999,
        alertsEnabled: true,
        notes: "Wait for holiday drop",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject ghost `id` key on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("bad_doc")
      .set({
        id: "bad_doc",
        userId: ALICE_UID,
        productId: "bad",
        title: "Bad Item",
        category: "Audio",
        lowestStore: "Amazon",
        currentPriceCents: 1000,
        targetPriceCents: 900,
        originalPriceCents: 1200,
        alertsEnabled: true,
        createdAt: now,
        updatedAt: now,
      })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("sony_xm5")
      .update({
        targetPriceCents: 26000,
        alertsEnabled: false,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("sony_xm5")
      .update({
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Cross-user denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("sony_xm5")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("watchlist").get()
  );

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("watchlist")
      .doc("sony_xm5")
      .delete()
  );
});

test("Comparisons and AffiliateClicks: owner writes succeed; immutable clicks reject update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("comparisons")
      .doc("comp_1")
      .set({
        userId: ALICE_UID,
        productName: "Mechanical Keyboard",
        category: "Accessories",
        lowestStore: "Best Buy",
        lowestPriceCents: 11900,
        highestPriceCents: 14900,
        storeCount: 3,
        offersSummary: [
          "Best Buy|$119.00",
          "Amazon|$129.00",
          "Target|$149.00",
        ],
        createdAt: now,
        updatedAt: now,
      })
  );

  // Reject highest < lowest
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("comparisons")
      .doc("comp_bad")
      .set({
        userId: ALICE_UID,
        productName: "Invalid Price Range",
        category: "Audio",
        lowestStore: "Amazon",
        lowestPriceCents: 20000,
        highestPriceCents: 10000,
        storeCount: 2,
        offersSummary: ["Amazon|$200.00"],
        createdAt: now,
        updatedAt: now,
      })
  );

  // Affiliate click log create
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("affiliateClicks")
      .doc("clk_1")
      .set({
        userId: ALICE_UID,
        productId: "sony_xm5",
        productTitle: "Sony WH-1000XM5",
        storeName: "Amazon",
        priceCents: 29800,
        commissionRatePct: 3.0,
        estimatedCommissionCents: 894,
        sponsored: false,
        createdAt: now,
      })
  );

  // Reject updates to immutable click logs
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("affiliateClicks")
      .doc("clk_1")
      .update({
        estimatedCommissionCents: 99999,
      })
  );
});
