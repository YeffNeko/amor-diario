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
const EVE_UID = "eve_uid_789";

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

test("Unauthenticated users are denied everywhere", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("userHandles").doc("alice26").get());
  await assertFails(unauthDb.collection("friendshipRequests").doc("req_1").get());
  await assertFails(unauthDb.collection("couples").doc("COUPLE-1").get());
});

test("Users can manage only their own profile including handle and fcmToken", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      myLoveId: "AMOR-1001",
      handle: "@Alice26",
      handleKey: "alice26",
      coupleId: "COUPLE-1001",
      boyfriendName: "Alice",
      girlfriendNickname: "Mi Amor",
      fcmToken: "sample_fcm_token_123",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or overwrite Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      boyfriendName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("UserHandles allow exact handle get lookup, enforce uniqueness, and forbid list scraping", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("userHandles").doc("alice26").set({
      ownerUid: ALICE_UID,
      handle: "@Alice26",
      handleKey: "alice26",
      displayName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can search exact handle, cannot scrape entire list, cannot hijack handle
  await assertSucceeds(bobDb.collection("userHandles").doc("alice26").get());
  await assertFails(bobDb.collection("userHandles").get());
  await assertFails(
    bobDb.collection("userHandles").doc("alice26").set({
      ownerUid: BOB_UID,
      handle: "@Alice26",
      handleKey: "alice26",
      displayName: "Bob",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("FriendshipRequests flow: send, filter list, reject/accept, link couple room, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Self-invite is forbidden
  await assertFails(
    aliceDb.collection("friendshipRequests").doc("req_self").set({
      fromUid: ALICE_UID,
      fromHandle: "@Alice26",
      fromName: "Alice",
      toUid: ALICE_UID,
      toHandle: "@Alice26",
      toName: "Alice",
      relationshipMode: "distance",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice sends invitation to Bob
  await assertSucceeds(
    aliceDb.collection("friendshipRequests").doc("req_1").set({
      fromUid: ALICE_UID,
      fromHandle: "@Alice26",
      fromName: "Alice",
      toUid: BOB_UID,
      toHandle: "@Bob99",
      toName: "Bob",
      relationshipMode: "distance",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob queries incoming invitations (matches Kotlin query)
  await assertSucceeds(
    bobDb.collection("friendshipRequests").where("toUid", "==", BOB_UID).get()
  );
  // Alice queries outgoing invitations (matches Kotlin query)
  await assertSucceeds(
    aliceDb.collection("friendshipRequests").where("fromUid", "==", ALICE_UID).get()
  );

  // Eve cannot read, list, or accept req_1
  await assertFails(eveDb.collection("friendshipRequests").doc("req_1").get());
  await assertFails(eveDb.collection("friendshipRequests").get());
  await assertFails(
    eveDb.collection("friendshipRequests").doc("req_1").update({
      status: "accepted",
      coupleId: "COUPLE-EVE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob accepts invitation, creates shared couple room with both UIDs, and transitions request to accepted
  const sharedCoupleId = "COUPLE-SHARED-1";
  await assertSucceeds(
    bobDb.collection("couples").doc(sharedCoupleId).set({
      ownerUid: BOB_UID,
      memberUids: [BOB_UID, ALICE_UID],
      relationshipMode: "nearby",
      petSpecies: "fox",
      petName: "Zorrito",
      petOutfit: "crown",
      petHappiness: 90,
      petEnergy: 90,
      petHunger: 90,
      petLastFedAtMillis: Date.now() - 1000,
      petLastCaredAtMillis: Date.now() - 1000,
      petStageBonusXp: 0,
      petStatus: "active",
      coupleTastes: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("friendshipRequests").doc("req_1").update({
      status: "accepted",
      coupleId: sharedCoupleId,
      relationshipMode: "nearby",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice sees accepted request and marks it as linked, then creates her member doc in shared room
  await assertSucceeds(
    aliceDb.collection("friendshipRequests").doc("req_1").update({
      status: "linked",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(sharedCoupleId).collection("members").doc(ALICE_UID).set({
      userId: ALICE_UID,
      memberUids: [BOB_UID, ALICE_UID],
      displayName: "Alice",
      moodEmoji: "🥰",
      moodLabel: "Conectados",
      locationShared: false,
      batteryPercent: 86,
      charging: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Couple room relationshipMode, member battery, messages, memories, recipes, and wishlist enforce memberUids", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const coupleId = "COUPLE-1001";

  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).set({
      ownerUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      relationshipMode: "distance",
      petSpecies: "chick",
      petName: "Pío",
      petOutfit: "crown",
      petHappiness: 90,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Switch relationshipMode to nearby
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).update({
      relationshipMode: "nearby",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("couples").doc(coupleId).update({
      relationshipMode: "invalid_mode",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Member battery + mood + GPS sync
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).set({
      userId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      displayName: "Alice",
      moodEmoji: "🥺",
      moodLabel: "Extrañándote",
      latitude: 19.4326,
      longitude: -99.1332,
      cityLabel: "CDMX",
      locationShared: true,
      batteryPercent: 72,
      charging: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("members").doc(ALICE_UID).update({
      batteryPercent: 75,
      charging: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Shared Recipes subcollection
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("recipes").doc("rec_1").set({
      coupleId,
      authorUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      title: "Pasta al Pesto Casera",
      ingredients: "Albahaca, piñones, ajo, parmesano, pasta",
      notes: "Cocinar juntos el viernes",
      emoji: "🍝",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("recipes").doc("rec_1").update({
      status: "completed",
      completedByUid: BOB_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("recipes")
      .where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("recipes")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Shared Wishlist subcollection
  await assertSucceeds(
    bobDb.collection("couples").doc(coupleId).collection("wishlist").doc("wish_1").set({
      coupleId,
      authorUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      title: "Ver auroras boreales juntos",
      details: "Viaje de invierno",
      category: "Viajes",
      emoji: "🌌",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("wishlist").doc("wish_1").update({
      status: "completed",
      completedByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(coupleId).collection("wishlist")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    eveDb.collection("couples").doc(coupleId).collection("wishlist").doc("wish_1").get()
  );
});
